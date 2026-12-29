"""按变更文件提示结构审查，行数不作为失败条件。"""
import json
from pathlib import Path
import subprocess
import sys


def guidance(lines):
    if lines > 1000:
        return "Review structure before merge. Keep a cohesive file when its responsibilities are clear."
    if lines > 800:
        return "Check for mixed responsibilities, excessive coupling and unclear organization."
    if lines > 600:
        return "Assess responsibilities, internal structure and maintainability."
    return None


def review(base):
    changed = subprocess.check_output([
        "git", "diff", "--no-renames", "--diff-filter=AM", "--name-only", "-z", base, "HEAD",
    ]).decode().split("\0")
    for name in changed:
        path = Path(name)
        if path.suffix not in {".kt", ".kts", ".java", ".swift", ".sh", ".py", ".ts", ".tsx", ".js", ".mjs", ".css", ".yml"}:
            continue
        if path.is_symlink() or not path.is_file():
            continue
        with path.open("rb") as source:
            lines = sum(1 for _ in source)
        if message := guidance(lines):
            print(f"Agent review {json.dumps(name)} ({lines} lines) — {message}")


if __name__ == "__main__":
    review(sys.argv[1])
