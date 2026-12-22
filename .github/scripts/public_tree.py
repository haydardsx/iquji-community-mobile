"""检查待公开的 Git 快照、提交身份及发行目录。"""
import argparse
import io
from pathlib import Path, PurePosixPath
import re
import stat
import struct
import sys
import subprocess
from zipfile import BadZipFile, ZipFile
from conventions import GATE_COMMITTER

PROJECT = b"community@iqu.lol"
GITHUB = b"noreply@github.com"
SENSITIVE = re.compile(
    rb"""(?:/(?:Users|home)/[^/'"\s\x00]+/|[A-Z]:\\Users\\[^\\'"\s\x00]+\\|"""
    rb"-----BEGIN (?:[A-Z0-9]+ )*PRIVATE KEY-----|"
    rb"\b(?:gh[pousr]_[A-Za-z0-9]{28,}|github_pat_[A-Za-z0-9_]{40,}|npm_[A-Za-z0-9]{36,}|AKIA[A-Z0-9]{16})\b|"
    rb"(?i:https?://(?:[^/@\s]+:[^/@\s]+@|(?:gitea|localhost)\.[^/\s]+))|"
    rb"(?i:\b(?:ssid|udid|team_id|serialnumber)\s*[:=]\s*[\"'][A-Za-z0-9]{8,}[\"']))"
)
CONTACT = re.compile(rb"(?<![A-Za-z0-9_.+-])[A-Za-z0-9_.+-]{1,64}@(?:[A-Za-z0-9-]{1,63}\.){1,126}[A-Za-z]{2,63}(?![A-Za-z0-9_-])")
PRIVATE_FILE = re.compile(
    r"(^|/)(?:\.git|\.svn|\.idea|\.gradle|\.kotlin|\.cache|\.build|node_modules|__pycache__|"
    r"local\.properties|\.npmrc|\.env(?:\..*)?|\.DS_Store|xcuserdata|"
    r"[^/]+\.(?:mobileprovision|p12|p8|jks|keystore|log|xcuserstate|xcresult|map))(/|$)", re.I
)
EXAMPLE_CONTACTS = (b"@example.com", b"@example.org", b"@example.net")
KOTLIN_SYMBOL_PREFIXES = (
    b"kotlin.", b"kotlinx.", b"androidx.compose.", b"com.iquji.mobile.community.component."
)


def git(*args):
    return subprocess.check_output(["git", "--no-replace-objects", *args])


ZIP_SUFFIXES = (".zip", ".jar", ".aar", ".klib")
KOTLIN_TYPE = re.compile(rb"(?:[a-z][A-Za-z0-9_]*\.)+[A-Z][A-Za-z0-9_]*")


def kotlin_binary_symbol(data, match, kotlin_ir, wasm):
    if not (kotlin_ir or wasm):
        return False
    local, domain = match[0].split(b"@", 1)
    if not domain.startswith(KOTLIN_SYMBOL_PREFIXES):
        return False
    if KOTLIN_TYPE.fullmatch(domain) and data[match.end():match.end() + 1] in (b"?", b"(", b"<", b"{"):
        return True
    return (wasm and local == b"js_code" and domain == b"androidx.compose.ui.platform"
            and data.startswith(b".activeElement_$external_prop_getter", match.end()))


def kotlin_label(data, match, source):
    """仅忽略 Kotlin 代码中的限定 this/super，不豁免字符串或注释。"""
    if not source or match[0].split(b"@", 1)[0] not in (b"this", b"super"):
        return False
    tokens = re.compile(rb'"""[\s\S]*?"""|"(?:\\.|[^"\\])*"|\x27(?:\\.|[^\x27\\])*\x27|//[^\n]*|/\*[\s\S]*?\*/')
    if any(token.start() <= match.start() < token.end() for token in tokens.finditer(data)):
        return False
    return bool(re.fullmatch(rb"(?:this|super)@[A-Za-z_][A-Za-z0-9_]*\.[A-Za-z_][A-Za-z0-9_]*", match[0]))


def inspect_bytes(data, *, kotlin_ir=False, wasm=False, source=False):
    if SENSITIVE.search(data):
        raise ValueError("private path, credential or local configuration")
    for match in CONTACT.finditer(data):
        email = match[0].lower()
        if email in (PROJECT, GITHUB) or email.endswith(EXAMPLE_CONTACTS):
            continue
        if not (kotlin_binary_symbol(data, match, kotlin_ir, wasm) or kotlin_label(data, match, source)):
            raise ValueError("unapproved contact address")


def inspect_name(name):
    if PRIVATE_FILE.search(name):
        raise ValueError("private path, credential or local configuration")
    inspect_bytes(name.encode())


def klib_entries(data):
    """KLIB 的数组在连续载荷前保存条目数与长度表。负数条目数表示使用变长长度。"""
    if len(data) < 4:
        raise ValueError("truncated KLIB table")
    count = int.from_bytes(data[:4], "big", signed=True)
    offset = 4
    if abs(count) > len(data) - offset:
        raise ValueError("invalid KLIB entry count")
    if count >= 0:
        end = offset + 4 * count
        if end > len(data):
            raise ValueError("truncated KLIB lengths")
        sizes = [item[0] for item in struct.iter_unpack(">I", data[offset:end])]
        offset = end
    else:
        sizes = []
        for _ in range(-count):
            size = 0
            for shift in range(0, 35, 7):
                if offset == len(data):
                    raise ValueError("truncated KLIB length")
                byte = data[offset]
                offset += 1
                size |= (byte & 127) << shift
                if byte < 128:
                    break
            else:
                raise ValueError("invalid KLIB length")
            sizes.append(size)
    if sum(sizes) != len(data) - offset:
        raise ValueError("invalid KLIB payload length")
    for size in sizes:
        yield data[offset:offset + size]
        offset += size


def dex_strings(data):
    """按 DEX 字符串表检查文本，避免把指令字节误识别为邮箱。"""
    if len(data) < 112 or data[7] != 0 or data[40:44] != b"\x78\x56\x34\x12":
        raise ValueError("invalid DEX header")
    count, offset = struct.unpack_from("<II", data, 56)
    if count > len(data) // 4 or offset + count * 4 > len(data):
        raise ValueError("invalid DEX string table")
    for index in range(count):
        position = struct.unpack_from("<I", data, offset + index * 4)[0]
        for _ in range(5):
            if position >= len(data):
                raise ValueError("truncated DEX string")
            byte = data[position]
            position += 1
            if byte < 128:
                break
        else:
            raise ValueError("invalid DEX string length")
        end = data.find(b"\0", position)
        if end < 0:
            raise ValueError("unterminated DEX string")
        yield data[position:end]


def inspect(data, name, *, kotlin_ir=False):
    inspect_name(name)
    if data[:4] in (b"PK\x03\x04", b"PK\x05\x06") or name.lower().endswith(ZIP_SUFFIXES):
        try:
            with ZipFile(io.BytesIO(data)) as archive:
                inspect_bytes(archive.comment)
                footer = b"PK\x05\x06"
                footer_at = len(data) - 22 - len(archive.comment)
                if data[footer_at:footer_at + 4] != footer or not data.startswith((b"PK\x03\x04", footer)):
                    raise ValueError("unexpected data outside ZIP archive")
                for entry in archive.infolist():
                    entry_name = entry.orig_filename
                    if ("\\" in entry_name or "\x00" in entry_name or entry_name.startswith("/")
                            or re.match(r"^[A-Za-z]:", entry_name) or ".." in PurePosixPath(entry_name).parts):
                        raise ValueError("non-relative archive entry")
                    inspect_name(entry_name)
                    inspect_bytes(entry.comment)
                    inspect_bytes(entry.extra)
                    kind = stat.S_IFMT(entry.external_attr >> 16)
                    if kind not in (0, stat.S_IFREG, stat.S_IFDIR):
                        raise ValueError("special file in archive")
                    if entry.is_dir() and entry.file_size:
                        raise ValueError("nonempty directory entry")
                    if not entry.is_dir():
                        if name.endswith(".klib") and entry_name == "default/ir/strings.knt":
                            for table in klib_entries(archive.read(entry)):
                                for literal in klib_entries(table):
                                    inspect_bytes(literal)
                            continue
                        is_ir = name.endswith(".klib") and entry_name == "default/ir/debugInfo.knd"
                        inspect(archive.read(entry), entry_name, kotlin_ir=is_ir)
        except (BadZipFile, RuntimeError, OSError) as error:
            raise ValueError("invalid or unreadable archive") from error
    else:
        if name.endswith(".dex") and data.startswith(b"dex\n"):
            if SENSITIVE.search(data):
                raise ValueError("private path, credential or local configuration")
            for literal in dex_strings(data):
                inspect_bytes(literal)
            return
        wasm = name.endswith(".wasm") and data.startswith(b"\x00asm\x01\x00\x00\x00")
        native = data.startswith((b"!<arch>\n", b"\xcf\xfa\xed\xfe", b"\xfe\xed\xfa\xcf"))
        inspect_bytes(data, kotlin_ir=kotlin_ir or native, wasm=wasm, source=name.endswith(".kt"))


def check_refs():
    refs = git("for-each-ref", "--format=%(refname)", "refs").splitlines()
    for ref in refs:
        inspect_name(ref.decode())
        obj = git("rev-parse", ref).strip()
        while git("cat-file", "-t", obj).strip() == b"tag":
            raw = git("cat-file", "tag", obj)
            inspect(raw, "tag")
            tagger = re.search(rb"^tagger (.+?) <([^>]+)> ", raw.partition(b"\n\n")[0], re.M)
            if not tagger or tagger.groups() != (b"IQuji Community", PROJECT):
                raise ValueError("unexpected tagger")
            target = re.search(rb"^object ([0-9a-f]+)$", raw, re.M)
            if not target:
                raise ValueError("invalid annotated tag")
            obj = target[1]
        if git("cat-file", "-t", obj).strip() != b"commit":
            raise ValueError("Git references must refer to commits")


def history_files(*revisions):
    for commit in git("rev-list", *revisions).decode().splitlines():
        raw_commit = git("cat-file", "commit", commit)
        inspect(raw_commit, "commit")
        metadata = git("show", "-s", "--format=%an%x00%ae%x00%cn%x00%ce%x00%B", commit)
        author, email, committer, committer_email, _ = metadata.split(b"\0", 4)
        if (author, email) != (b"IQuji Community", PROJECT):
            raise ValueError(f"unexpected author in {commit[:12]}")
        if (committer, committer_email) not in ((author, email), (b"GitHub", GITHUB),
                                               tuple(value.encode() for value in GATE_COMMITTER)):
            raise ValueError(f"unexpected committer in {commit[:12]}")
        yield from tree_files(commit)


def tree_files(tree, changed=None):
    for record in git("ls-tree", "-rz", tree).split(b"\0"):
        if not record:
            continue
        header, path = record.split(b"\t", 1)
        if changed is not None and path not in changed:
            continue
        mode, kind, blob = header.split()
        if kind != b"blob" or mode not in (b"100644", b"100755"):
            raise ValueError("unexpected submodule or symbolic link")
        yield blob, path.decode()


def check_files(files):
    seen = set()
    # 对象按需逐个读取，不把完整历史装入内存，也不为每个文件启动 Git。
    with subprocess.Popen(["git", "--no-replace-objects", "cat-file", "--batch"],
                          stdin=subprocess.PIPE, stdout=subprocess.PIPE) as process:
        for blob, name in files:
            inspect_name(name)
            key = (blob, PurePosixPath(name).suffix)
            if key in seen:
                continue
            process.stdin.write(blob + b"\n")
            process.stdin.flush()
            header = process.stdout.readline().split()
            if len(header) != 3 or header[:2] != [blob, b"blob"] or not header[2].isdigit():
                raise ValueError("unexpected Git object")
            size = int(header[2])
            data = process.stdout.read(size)
            if len(data) != size or process.stdout.read(1) != b"\n":
                raise ValueError("truncated Git object")
            try:
                inspect(data, name)
            except ValueError as error:
                raise ValueError(f"{blob[:12].decode()}: {error}") from None
            seen.add(key)
        process.stdin.close()
        if process.wait():
            raise ValueError("Git object scan failed")
    print(f"Checked {len(seen)} public Git file versions.")


def check_layout(tree):
    # 目录规则只适用于待提交或待验收的快照，历史和发行包仍按原有公开性规则检查。
    names = git("ls-tree", "-z", "--name-only", tree).split(b"\0")
    if any(name.lower() == b"resources" for name in names):
        raise ValueError("keep resources in their source sets, outside the repository root")


def check_history(revision, *, all_refs=False):
    check_layout(revision)
    revisions = ("--all", revision) if all_refs else (revision,)
    check_files(history_files(*revisions))


def check_staged():
    tree = git("write-tree").strip()
    check_layout(tree)
    changed = set(git("diff", "--name-only", "--no-renames", "-z", "HEAD", tree).split(b"\0"))
    check_files(tree_files(tree, changed))


def check_directory(directory):
    directory = Path(directory)
    if directory.is_symlink() or not directory.is_dir():
        raise ValueError("release output must be a real directory")
    inspect_name(directory.name)
    count = 0
    pending = [directory]
    while pending:
        for path in pending.pop().iterdir():
            relative = path.relative_to(directory).as_posix()
            inspect_name(relative)
            mode = path.lstat().st_mode
            if stat.S_ISDIR(mode):
                pending.append(path)
            elif stat.S_ISREG(mode):
                inspect(path.read_bytes(), relative)
                count += 1
            else:
                raise ValueError("symbolic link or special file in release output")
    if count == 0:
        raise ValueError("empty release directory")
    print(f"Checked {count} release files.")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("revision", nargs="?")
    parser.add_argument("--directory", type=Path)
    parser.add_argument("--all-refs", action="store_true")
    parser.add_argument("--staged", action="store_true")
    args = parser.parse_args()
    if not (args.revision or args.directory or args.all_refs or args.staged):
        parser.error("specify a Git revision or a release directory")
    try:
        if args.staged:
            check_staged()
        if args.all_refs:
            check_refs()
            check_history("HEAD", all_refs=True)
        if args.revision:
            check_history(args.revision)
        if args.directory:
            check_directory(args.directory)
    except ValueError as error:
        sys.exit(f"Public tree check failed: {error}")
    except OSError:
        sys.exit("Public tree check failed: unreadable file or directory")
