"""核对文档合并事实、双门禁及当前 main，阻止旧站点覆盖新内容。"""
import argparse
import json
import os
from pathlib import Path
import re
import subprocess
import sys

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / ".github/scripts"))
from conventions import BRANCH
from gate import git_docs_only, git_maintenance_only, pull_files
from gate_policy import CONTEXTS, SHA, documentation_path, standalone_lane, verified_statuses
from github_api import GitHub


def git(root, *arguments):
    return subprocess.check_output(["git", "-C", str(root), *arguments], text=True).strip()


def validate_merge(pr, repository, sha):
    return bool(pr.get("merged_at") and pr.get("merged") and pr.get("merge_commit_sha") == sha
                and pr["base"]["ref"] == "main"
                and pr["base"]["repo"]["full_name"] == repository
                and pr["head"].get("repo", {}).get("full_name") == repository
                and BRANCH.fullmatch(pr["head"]["ref"]))


def attested_base(api, pr, bot_login, lane="docs"):
    statuses = list(api.pages(f"commits/{pr['head']['sha']}/statuses"))
    candidate = next((item for item in statuses if item["context"] == CONTEXTS[0]), {})
    match = re.fullmatch(rf"PR #{int(pr['number'])} base ([0-9a-f]{{40}}) route [0-9a-f]{{64}}",
                         candidate.get("description", ""))
    if not match:
        raise ValueError("Missing documentation baseline attestation")
    base = match[1]
    state = {"number": str(pr["number"]), "base": base,
             "source": pr["head"]["ref"], "target": "main", "lane": lane}
    verified_statuses(statuses, state, bot_login,
                      lambda run: api.repo("GET", f"actions/runs/{run}"), api.repository, base)
    return base


def validate_tree(root, base, sha, commit_count, lane="docs"):
    # rebase 后提交 SHA 变化；验证 main 上的连续提交数和实际文件差异。
    if not isinstance(commit_count, int) or commit_count < 1:
        raise ValueError("Invalid documentation commit count")
    if git(root, "rev-parse", f"{sha}~{commit_count}") != base:
        raise ValueError("Documentation merge no longer matches the checked baseline")
    if git(root, "rev-list", "--merges", f"{base}..{sha}"):
        raise ValueError("Documentation must use a rebase merge")
    previous = Path.cwd()
    os.chdir(root)
    try:
        if not (git_docs_only if lane == "docs" else git_maintenance_only)(base, sha):
            raise ValueError("The merged tree contains changes outside the documentation allowlist")
    finally:
        os.chdir(previous)


def is_current(api, sha):
    if not SHA.fullmatch(sha):
        raise ValueError("Expected an exact main commit")
    return api.repo("GET", "git/ref/heads/main")["object"]["sha"] == sha


def documentation_context(api, sha, root, bot_login):
    if not is_current(api, sha):
        return None
    matches = []
    for summary in api.pages(f"commits/{sha}/pulls"):
        pr = api.repo("GET", f"pulls/{int(summary['number'])}")
        if validate_merge(pr, api.repository, sha):
            matches.append(pr)
    if len(matches) > 1:
        raise ValueError("Ambiguous documentation merge")
    if not matches:
        return None
    pr = matches[0]
    files = pull_files(api, pr)
    lane = standalone_lane(files)
    if lane is None:
        raise ValueError("The merged PR contains changes outside the maintenance allowlist")
    if not any(documentation_path(path) for item in files
               for path in (item["filename"], item.get("previous_filename", ""))):
        return None
    base = attested_base(api, pr, bot_login, lane)
    validate_tree(root, base, sha, pr["commits"], lane)
    return {"commit": sha, "base": base, "pull_request": pr["number"]}


def output(values):
    if path := os.environ.get("GITHUB_OUTPUT"):
        with open(path, "a") as stream:
            for key, value in values.items():
                if "\n" in str(value):
                    raise ValueError("Invalid workflow output")
                stream.write(f"{key}={value}\n")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--sha", required=True)
    parser.add_argument("--root", type=Path, default=Path.cwd())
    parser.add_argument("--current-only", action="store_true")
    args = parser.parse_args()
    if os.environ.get("GITHUB_REF") != "refs/heads/main":
        raise ValueError("Only the protected main workflow may deploy documentation")
    api = GitHub()
    if args.current_only:
        output({"deploy": "true" if is_current(api, args.sha) else "false"})
    elif args.sha != os.environ["GITHUB_SHA"]:
        # 旧运行不能借用新 main 的目标 SHA 来沿用已过期的工作流策略。
        output({"eligible": "false"})
        print(json.dumps({"eligible": False}))
    else:
        context = documentation_context(api, args.sha, args.root, os.environ["GATE_APP_BOT_LOGIN"])
        output({"eligible": "true" if context else "false", **(context or {})})
        print(json.dumps(context or {"eligible": False}))
