"""使用 Python 在各平台生成不含符号链接、硬链接或本机属主信息的 Pages 归档。"""
import argparse
import os
from pathlib import Path
import tarfile
import tempfile


def package_pages(source, destination):
    source = Path(source).resolve(strict=True)
    destination = Path(destination).resolve()
    if not source.is_dir():
        raise ValueError("The Pages source must be a directory")
    if destination == source or source in destination.parents:
        raise ValueError("The Pages archive must be outside its source directory")

    def public_member(member):
        resolved = (source / member.name).resolve(strict=True)
        if resolved != source and source not in resolved.parents:
            raise ValueError("Pages links must stay inside the source directory")
        if not (member.isfile() or member.isdir()):
            raise ValueError("Pages archives may contain only files and directories")
        member.uid = member.gid = 0
        member.uname = member.gname = ""
        member.mode = 0o755 if member.isdir() else 0o644
        return member

    # 临时归档只有在完整写入后才替换目标，失败时保留原归档并删除残留。
    descriptor, temporary = tempfile.mkstemp(prefix=".pages-", suffix=".tar", dir=destination.parent)
    os.close(descriptor)
    temporary = Path(temporary)
    try:
        with tarfile.open(temporary, "w", dereference=True) as archive:
            archive.add(source, arcname=".", filter=public_member)
        temporary.replace(destination)
    finally:
        temporary.unlink(missing_ok=True)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("source", type=Path)
    parser.add_argument("destination", type=Path)
    args = parser.parse_args()
    package_pages(args.source, args.destination)
