"""验证 Pages 归档跨平台展开链接，且失败时不产生可发布的残缺归档。"""
import os
from pathlib import Path
import tarfile
import tempfile
import unittest

from package_pages import package_pages


class PagesArchiveTests(unittest.TestCase):
    def setUp(self):
        self.directory = tempfile.TemporaryDirectory()
        self.addCleanup(self.directory.cleanup)
        self.root = Path(self.directory.name)
        self.source = self.root / "site"
        self.source.mkdir()
        self.destination = self.root / "artifact.tar"

    def test_links_expand_into_regular_public_files(self):
        (self.source / "assets").mkdir()
        content = b"Example public page\n"
        (self.source / "assets/index.html").write_bytes(content)
        (self.source / "linked.html").symlink_to("assets/index.html")
        os.link(self.source / "assets/index.html", self.source / "hardlinked.html")
        (self.source / "linked-assets").symlink_to("assets", target_is_directory=True)
        package_pages(self.source, self.destination)
        with tarfile.open(self.destination) as archive:
            for name in ("./assets/index.html", "./linked.html", "./hardlinked.html",
                         "./linked-assets/index.html"):
                self.assertEqual(archive.extractfile(name).read(), content)
            for member in archive.getmembers():
                self.assertTrue(member.isfile() or member.isdir())
                self.assertEqual((member.uid, member.gid, member.uname, member.gname), (0, 0, "", ""))
                self.assertEqual(member.mode, 0o755 if member.isdir() else 0o644)

    def test_broken_link_preserves_previous_archive_and_removes_temporary_output(self):
        self.destination.write_bytes(b"previous complete archive")
        (self.source / "index.html").write_text("Example page")
        (self.source / "missing.html").symlink_to("missing-target.html")
        with self.assertRaises(FileNotFoundError):
            package_pages(self.source, self.destination)
        self.assertEqual(self.destination.read_bytes(), b"previous complete archive")
        self.assertEqual(list(self.root.glob(".pages-*.tar")), [])

    def test_links_outside_source_cannot_include_other_files(self):
        (self.root / "unrelated.txt").write_text("Unrelated fictional content")
        (self.source / "linked.txt").symlink_to("../unrelated.txt")
        with self.assertRaisesRegex(ValueError, "inside"):
            package_pages(self.source, self.destination)
        self.assertFalse(self.destination.exists())
        self.assertEqual(list(self.root.glob(".pages-*.tar")), [])

    def test_archive_cannot_include_itself(self):
        with self.assertRaisesRegex(ValueError, "outside"):
            package_pages(self.source, self.source / "artifact.tar")
        self.assertEqual(list(self.source.iterdir()), [])

    def test_missing_source_does_not_create_archive(self):
        with self.assertRaises(FileNotFoundError):
            package_pages(self.root / "missing", self.destination)
        self.assertFalse(self.destination.exists())


if __name__ == "__main__":
    unittest.main()
