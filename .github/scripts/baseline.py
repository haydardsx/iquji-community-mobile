"""仅将经过完整历史核验的纯文档变更交给独立站点检查。"""
import os

from gate import git_paths_only, output
from gate_policy import SHA, docs_only, policy_changed


def docs_without_build_changes(files):
    return docs_only(files) and not policy_changed(item["filename"] for item in files)


def baseline(base):
    if SHA.fullmatch(base) and git_paths_only(base, "HEAD", docs_without_build_changes):
        return "docs"
    return "full"


if __name__ == "__main__":
    output("baseline", baseline(os.environ.get("BASE_SHA", "")))
