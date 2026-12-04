"""只在可信 main 中创建版本、合并已验证 PR 和清理已合入用途分支。"""
import argparse
import json
import os
import subprocess
from urllib.parse import quote

from conventions import BRANCH, RELEASE
from gate import pull_files, read_snapshot, sealed, trusted_main
from gate_policy import may_delete, unchanged, verified_statuses
from github_api import GitHub


def merge(api, number):
    trusted_main(api)
    existing = api.repo("GET", f"pulls/{number}")
    if existing.get("merged"):
        cleanup(api, number)
        return
    before = read_snapshot(api, number)
    statuses = list(api.pages(f"commits/{before['head']}/statuses"))
    verified_statuses(statuses, before, os.environ["GATE_APP_BOT_LOGIN"],
                      lambda run: api.repo("GET", f"actions/runs/{run}"), api.repository, os.environ["GITHUB_SHA"])
    # REST 合并以源 SHA 为条件；ruleset 的 strict 检查同时锁定最新目标基线。
    unchanged(before, read_snapshot(api, number))
    result = api.repo("PUT", f"pulls/{number}/merge", {
        "sha": before["head"], "merge_method": "rebase",
    })
    if not result.get("merged"):
        raise ValueError("GitHub refused the protected pull request merge")
    if before["target"] == "main" and before["lane"] in ("docs", "maintenance"):
        if api.repo("GET", "git/ref/heads/main")["object"]["sha"] != result["sha"]:
            raise ValueError("Main moved after the maintenance merge; run cleanup from the new main")
        cleanup_merged(api, number)
    elif before["target"] != "main":
        cleanup(api, number)


def cleanup(api, number):
    trusted_main(api)
    cleanup_merged(api, number)


def cleanup_merged(api, number):
    pr = api.repo("GET", f"pulls/{number}")
    branch = pr["head"]["ref"]
    if not pr.get("merged") or pr["head"]["repo"]["full_name"] != api.repository:
        return
    try:
        current = api.repo("GET", "git/ref/heads/" + quote(branch, safe=""))["object"]["sha"]
    except RuntimeError as error:
        if "HTTP 404" in str(error):
            return
        raise
    files = pull_files(api, pr) if pr["base"]["ref"] == "main" and BRANCH.fullmatch(branch) else None
    if not may_delete(pr, api.repository, current, files):
        return
    # REST 删除没有 SHA 条件，使用 Git 租约避免删掉合入后新增的提交。
    subprocess.run([
        "git", "-c", "credential.helper=", "push", "--porcelain",
        f"--force-with-lease=refs/heads/{branch}:{current}",
        f"https://github.com/{api.repository}.git", f":refs/heads/{branch}",
    ], check=True)


def create(api, branch):
    trusted_main(api)
    if not RELEASE.fullmatch(branch) or sealed(api, branch):
        raise ValueError("Use a new release/X.Y.Z branch")
    revision = api.repo("GET", "git/ref/heads/main")["object"]["sha"]
    api.repo("POST", "git/refs", {"ref": "refs/heads/" + branch, "sha": revision})


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("operation", choices=("merge", "cleanup", "create"))
    parser.add_argument("--pr", type=int)
    parser.add_argument("--branch")
    args = parser.parse_args()
    api = GitHub()
    if args.operation == "create":
        create(api, args.branch)
    elif args.pr is None or args.pr < 1:
        parser.error("provide a positive --pr")
    elif args.operation == "merge":
        merge(api, args.pr)
    else:
        cleanup(api, args.pr)
