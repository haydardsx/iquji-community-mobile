"""验证公开树扫描器的二进制误报与文件系统边界。"""
from io import BytesIO
from pathlib import Path
import os
import stat
import subprocess
import struct
import tempfile
import unittest
from zipfile import ZIP_DEFLATED, ZipFile, ZipInfo

import public_tree


class PublicTree(unittest.TestCase):
    def test_staged_scan_uses_the_index_and_history_keeps_removed_blobs(self):
        with tempfile.TemporaryDirectory() as temporary:
            old = Path.cwd()
            os.chdir(temporary)
            def git(*args):
                subprocess.run(["git", "-c", "user.name=IQuji Community",
                                "-c", "user.email=community@iqu.lol", *args], check=True)
            try:
                git("init", "-q")
                git("commit", "--allow-empty", "-qm", "test(mobile): initialize sample")
                sample = Path("sample.txt")
                sample.write_bytes(b"person" + b"@private.invalid")
                git("add", ".")
                sample.write_bytes(b"example")
                with self.assertRaisesRegex(ValueError, "contact"):
                    public_tree.check_staged()
                git("commit", "-qm", "test(mobile): add sample")
                git("add", ".")
                public_tree.check_staged()
                git("commit", "-qm", "test(mobile): update sample")
                with self.assertRaisesRegex(ValueError, "contact"):
                    public_tree.check_history("HEAD")
                Path("linked").symlink_to(sample)
                git("add", ".")
                with self.assertRaisesRegex(ValueError, "symbolic link"):
                    public_tree.check_staged()
            finally:
                os.chdir(old)

    def test_root_resources_rule_applies_only_to_the_selected_snapshot(self):
        temporary = tempfile.TemporaryDirectory()
        self.addCleanup(temporary.cleanup)
        self.addCleanup(os.chdir, Path.cwd())
        os.chdir(temporary.name)

        def git(*args):
            subprocess.run(["git", "-c", "user.name=IQuji Community",
                            "-c", "user.email=community@iqu.lol", *args], check=True)

        git("init", "-q")
        git("commit", "--allow-empty", "-qm", "test(mobile): initialize sample")
        root_file = Path("resources/sample.txt")
        root_file.parent.mkdir()
        root_file.write_text("example")
        git("add", ".")
        nested = Path("site/showcase/src/wasmJsMain/resources/sample.txt")
        nested.parent.mkdir(parents=True)
        root_file.rename(nested)
        with self.assertRaisesRegex(ValueError, "repository root"):
            public_tree.check_staged()
        git("commit", "-qm", "test(mobile): add legacy sample")
        with self.assertRaisesRegex(ValueError, "repository root"):
            public_tree.check_history("HEAD")
        git("add", "-A")
        public_tree.check_staged()
        git("commit", "-qm", "test(mobile): move sample into source set")
        public_tree.check_history("HEAD", all_refs=True)

    def test_native_kotlin_symbols_do_not_hide_contacts(self):
        symbol = b"!<arch>\nmeasure" + b"@androidx.compose.ui.layout.MeasureScope(kotlin.collections.List)"
        public_tree.inspect(symbol, "Demo")
        with self.assertRaisesRegex(ValueError, "contact"):
            public_tree.inspect(symbol + b"\0person" + b"@private.invalid", "Demo")

    def test_dex_scans_strings_not_instruction_bytes(self):
        def dex(value):
            data = bytearray(116)
            data[:8] = b"dex\n035\0"
            data[40:44] = b"\x78\x56\x34\x12"
            struct.pack_into("<II", data, 56, 1, 112)
            struct.pack_into("<I", data, 112, 116)
            return bytes(data) + bytes([len(value)]) + value + b"\0" + b"random" + b"@bytes.invalid"
        public_tree.inspect(dex(b"hello"), "classes.dex")
        with self.assertRaisesRegex(ValueError, "contact"):
            public_tree.inspect(dex(b"person" + b"@private.invalid"), "classes.dex")
        with self.assertRaisesRegex(ValueError, "invalid DEX"):
            public_tree.inspect(b"dex\n035\0", "classes.dex")

    def test_kotlin_label_is_not_a_contact(self):
        label = b"this" + b"@Example.render()"
        public_tree.inspect(b"fun render() = " + label, "Example.kt")
        for content in (b'val email = "' + label + b'"', b"// " + label, b"/* " + label + b" */"):
            with self.subTest(content=content), self.assertRaisesRegex(ValueError, "contact"):
                public_tree.inspect(content, "Example.kt")
        with self.assertRaisesRegex(ValueError, "contact"):
            public_tree.inspect(label, "contact.txt")

    def test_kotlin_symbols_are_ignored_but_addresses_are_scanned(self):
        def check_klib(content):
            output = BytesIO()
            with ZipFile(output, "w", ZIP_DEFLATED) as archive:
                archive.writestr("default/ir/debugInfo.knd", content)
            public_tree.inspect(output.getvalue(), "library.klib")

        debug_info = b"\0name" + b"@kotlin.String(value)\0" + b"@kotlin.Int{}\0"
        check_klib(debug_info)
        wasm = b"\0asm\x01\0\0\0modifierLocalProvider" + b"@androidx.compose.ui.Modifier(value)"
        public_tree.inspect(wasm, "showcase/app.wasm")
        with self.assertRaisesRegex(ValueError, "contact"):
            check_klib(debug_info + b"person" + b"@example.invalid")
        with self.assertRaisesRegex(ValueError, "contact"):
            public_tree.inspect(wasm + b"\0person" + b"@example.invalid", "showcase/app.wasm")

    def test_klib_contacts_respect_string_boundaries(self):
        def scan(strings):
            joined = b"".join(strings)
            table = struct.pack(">i", -len(strings)) + bytes(map(len, strings)) + joined
            output = BytesIO()
            with ZipFile(output, "w") as archive:
                archive.writestr("default/ir/strings.knt", struct.pack(">II", 1, len(table)) + table)
            public_tree.inspect(output.getvalue(), "components.klib")

        scan([b"127@425L9", b"org.example.Composable"])
        with self.assertRaisesRegex(ValueError, "contact"):
            scan([b"127@425L9", b"org.example.Composable", b"person" + b"@example.invalid"])

    def test_archive_rejects_traversal_and_symbolic_links(self):
        for name, mode in (("../outside.txt", stat.S_IFREG), ("link", stat.S_IFLNK)):
            with self.subTest(name=name):
                output = BytesIO()
                with ZipFile(output, "w", ZIP_DEFLATED) as archive:
                    info = ZipInfo(name)
                    info.external_attr = (mode | 0o777) << 16
                    archive.writestr(info, "target" if mode == stat.S_IFLNK else "data")
                with self.assertRaises(ValueError):
                    public_tree.inspect(output.getvalue(), "release.zip")

    def test_directory_rejects_symlinks_and_empty_sensitive_paths(self):
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary) / "output"
            root.mkdir()
            (root / ".env.local").mkdir()
            with self.assertRaisesRegex(ValueError, "private path"):
                public_tree.check_directory(root)

            (root / ".env.local").rmdir()
            target = Path(temporary) / "target"
            target.mkdir()
            (root / "linked").symlink_to(target, target_is_directory=True)
            with self.assertRaisesRegex(ValueError, "symbolic link"):
                public_tree.check_directory(root)


if __name__ == "__main__":
    unittest.main()
