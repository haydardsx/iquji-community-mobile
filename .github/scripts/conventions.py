"""校验公开提交的英文说明、项目身份和分支路由。"""
import argparse
from pathlib import Path
import re
import subprocess
import unicodedata

TYPES = "feat|fix|perf|refactor|build|test|ci|docs|style|chore|revert"
BRANCH = re.compile(rf"(?:{TYPES})/[a-z0-9]+(?:-[a-z0-9]+)*")
RELEASE = re.compile(r"release/(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)")
SUBJECT = re.compile(rf"(?:{TYPES})\(mobile\)!?: [A-Za-z][^\n]*")
IDENTITY = ("IQuji Community", "community@iqu.lol")
GATE_COMMITTER = ("iquji-community-mobile-gates[bot]",
                  "364698251+iquji-community-mobile-gates[bot]@users.noreply.github.com")


def english(text):
    # 机械检查阻止非拉丁字母；英文语义仍由维护者审阅。
    return all(not char.isalpha() or "LATIN" in unicodedata.name(char, "") for char in text)


def message(text):
    text = text.strip()
    if not text or not SUBJECT.fullmatch(text.splitlines()[0]) or not english(text):
        raise ValueError("Use an English Conventional Commit with the mobile scope, including the body")


def route(source, target, *, same_repository=True, sealed=False, docs_only=False, maintenance_only=False):
    if target == "main":
        if sealed:
            raise ValueError("Published release branches cannot be reused")
        documentation = BRANCH.fullmatch(source) and (docs_only or maintenance_only)
        if not same_repository or not (RELEASE.fullmatch(source) or documentation):
            raise ValueError("Main accepts a release/X.Y.Z branch or a verified non-publishing maintenance contribution")
    elif RELEASE.fullmatch(target):
        if sealed:
            raise ValueError("Published release branches are sealed")
        if not BRANCH.fullmatch(source):
            raise ValueError("Use a typed contribution branch to target a release branch")
    else:
        raise ValueError("The target must be main or release/X.Y.Z")


def commits(base, head="HEAD"):
    revisions = subprocess.check_output(["git", "rev-list", f"{base}..{head}"], text=True).splitlines()
    if not revisions:
        raise ValueError("No candidate commits")
    for revision in revisions:
        fields = subprocess.check_output(
            ["git", "show", "-s", "--format=%an%x00%ae%x00%cn%x00%ce%x00%B", revision],
            text=True).split("\0", 4)
        author, email, committer, committer_email, body = fields
        if (author, email) != IDENTITY or (committer, committer_email) not in (
                IDENTITY, ("GitHub", "noreply@github.com"), GATE_COMMITTER):
            raise ValueError("Use the project author and committer identity for every commit")
        message(body)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--message-file", type=Path)
    parser.add_argument("--base")
    parser.add_argument("--head", default="HEAD")
    args = parser.parse_args()
    try:
        if args.message_file:
            message(args.message_file.read_text())
        elif args.base:
            commits(args.base, args.head)
        else:
            parser.error("provide --message-file or --base")
    except ValueError as error:
        parser.exit(1, f"Commit policy failed: {error}\n")
