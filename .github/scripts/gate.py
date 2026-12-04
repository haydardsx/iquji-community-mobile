"""从可信 main 调度双门禁，并将成功状态绑定到 PR 和目标基线。"""
import argparse
import json
import os
from pathlib import Path
import subprocess
import tomllib

from conventions import RELEASE, commits
from gate_policy import CONTEXTS, SHA, description, docs_only, maintenance_only, policy_changed, snapshot, unchanged
from github_api import GitHub


def output(name, value):
    if "\n" in str(value):
        raise ValueError("Invalid workflow output")
    with open(os.environ["GITHUB_OUTPUT"], "a") as stream:
        stream.write(f"{name}={value}\n")


def sealed(api, branch):
    if not RELEASE.fullmatch(branch):
        return False
    for pr in api.pages("pulls?state=closed&base=main"):
        if pr["head"]["ref"] == branch and pr.get("merged_at"):
            return True
    return False


def pull_files(api, pr):
    files = list(api.pages(f"pulls/{int(pr['number'])}/files"))
    count = pr.get("changed_files")
    # GitHub 最多返回 3000 个文件；缺页或缺失计数时不允许缩小验证范围。
    if (type(count) is not int or count < 1 or count > 3000 or len(files) != count or
            len({item["filename"] for item in files}) != count):
        raise ValueError("The complete pull request file list is required")
    return files


def read_snapshot(api, number):
    pr = api.repo("GET", f"pulls/{int(number)}")
    branch = pr["head"]["ref"] if pr["base"]["ref"] == "main" else pr["base"]["ref"]
    closed = sealed(api, branch)
    files = pull_files(api, pr)
    state = snapshot(pr, api.repository, closed, files)
    # 分页读取期间不能接受来源、目标、标题或状态已经变化的 PR。
    unchanged(state, snapshot(api.repo("GET", f"pulls/{int(number)}"), api.repository, closed, files))
    return state


def trusted_main(api):
    if (os.environ.get("GITHUB_REF") != "refs/heads/main" or
            os.environ.get("GITHUB_EVENT_NAME") != "workflow_dispatch"):
        raise ValueError("Only the main workflow may operate the gate")
    current = api.repo("GET", "git/ref/heads/main")["object"]["sha"]
    if current != os.environ["GITHUB_SHA"]:
        raise ValueError("The trusted main policy changed; dispatch a new run")


def prepare(api, number):
    trusted_main(api)
    state = read_snapshot(api, number)
    # JSON 保留为单行输出；SHA 和分支仍分别经过策略校验。
    output("snapshot", json.dumps(state, ensure_ascii=True))
    for field in ("number", "head", "base"):
        output(field, state[field])
    output("policy", "true" if state["policy"] else "false")
    output("lane", state["lane"])


def git_paths_only(base, head, allowed):
    """核对独立维护提交的实际 Git 路径和文件类型，不接受隐藏代码提交。"""
    def git(*args):
        return subprocess.check_output(["git", *args])
    if subprocess.run(["git", "merge-base", "--is-ancestor", base, head], capture_output=True).returncode:
        return False

    def changed(before, after):
        fields = git("diff", "--name-status", "--no-renames", "-z", before, after).decode().split("\0")[:-1]
        files = []
        for index in range(0, len(fields), 2):
            status, path = fields[index:index + 2]
            kind = {"A": "added", "M": "modified", "D": "removed"}.get(status)
            if kind is None:
                return None
            for revision in (before, after):
                entry = git("ls-tree", "-z", revision, "--", ":(literal)" + path)
                if entry and not entry.startswith((b"100644 blob ", b"100755 blob ")):
                    return None
            files.append({"filename": path, "status": kind})
        return files

    combined = changed(base, head)
    if combined is None or not allowed(combined):
        return False
    for line in git("rev-list", "--parents", f"{base}..{head}").decode().splitlines():
        revisions = line.split()
        if len(revisions) != 2:
            return False
        files = changed(revisions[1], revisions[0])
        if files is None or (files and not allowed(files)):
            return False
    return True


def git_docs_only(base, head):
    return git_paths_only(base, head, docs_only)


def git_maintenance_only(base, head):
    return git_paths_only(base, head, maintenance_only)


def checkout(state, mode, destination):
    directory = Path(destination).resolve()
    directory.mkdir(parents=True, exist_ok=False)
    def git(*args):
        return subprocess.check_output(["git", "-C", str(directory), *args], text=True).strip()
    git("init", "-q")
    git("config", "user.name", "IQuji Community")
    git("config", "user.email", "community@iqu.lol")
    repository = state["repository"]
    if not all(SHA.fullmatch(state[key]) for key in ("head", "base")):
        raise ValueError("Invalid commit")
    git("remote", "add", "origin", f"https://github.com/{repository}.git")
    git("fetch", "--no-tags", "origin", state["base"])
    git("fetch", "--no-tags", "origin", f"refs/pull/{int(state['number'])}/head")
    fetched = git("rev-parse", "FETCH_HEAD")
    if fetched != state["head"]:
        raise ValueError("The candidate moved before checkout")
    git("checkout", "--detach", state["head"])
    previous = Path.cwd()
    os.chdir(directory)
    try:
        commits(state["base"], state["head"])
        changed_paths = git("diff", "--name-only", "--no-renames", "-z",
                            f"{state['base']}...{state['head']}").split("\0")
        if policy_changed(path for path in changed_paths if path) and not state["policy"]:
            raise ValueError("Changed policy files require a new gate run with maintainer approval")
        if state["lane"] == "docs" and not git_docs_only(state["base"], state["head"]):
            raise ValueError("The documentation lane requires only regular documentation files on the current baseline")
        if state["lane"] == "maintenance" and not git_maintenance_only(state["base"], state["head"]):
            raise ValueError("Maintenance changes must stay within the reviewed non-publishing paths")
        if state["target"] == "main" and state["lane"] == "full":
            version = tomllib.loads(Path("gradle/libs.versions.toml").read_text())["versions"]["mobile"]
            if version != state["source"].removeprefix("release/"):
                raise ValueError("Release branch and project version must match")
            baseline = tomllib.loads(git("show", state["base"] + ":gradle/libs.versions.toml"))["versions"]["mobile"]
            if tuple(map(int, version.split("."))) <= tuple(map(int, baseline.split("."))):
                raise ValueError("Release version must be newer than main")
        if mode == "integration":
            git("checkout", "--detach", state["base"])
            git("merge", "--no-ff", "--no-edit", state["head"],
                "-m", "test(mobile): verify the candidate against the target baseline")
    finally:
        os.chdir(previous)


def finish(api, state, candidate, integration):
    trusted_main(api)
    current = read_snapshot(api, state["number"])
    unchanged(state, current)
    success = candidate == integration == "success"
    url = f"https://github.com/{api.repository}/actions/runs/{os.environ['GITHUB_RUN_ID']}"
    for context in CONTEXTS:
        api.repo("POST", f"statuses/{state['head']}", {
            "state": "success" if success else "failure", "context": context,
            "description": description(state), "target_url": url,
        })
    if not success:
        raise ValueError("Both build stages must succeed")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("command", choices=("prepare", "checkout", "finish"))
    parser.add_argument("--pr", type=int)
    parser.add_argument("--mode", choices=("candidate", "integration"))
    parser.add_argument("--directory", default="candidate")
    args = parser.parse_args()
    if args.command == "prepare":
        prepare(GitHub(), args.pr)
    else:
        state = json.loads(os.environ["GATE_SNAPSHOT"])
        if args.command == "checkout":
            checkout(state, args.mode, args.directory)
        else:
            finish(GitHub(), state, os.environ["CANDIDATE_RESULT"], os.environ["INTEGRATION_RESULT"])
