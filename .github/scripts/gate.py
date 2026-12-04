"""从可信 main 调度双门禁，并将成功状态绑定到 PR 和目标基线。"""
import argparse
import json
import os
from pathlib import Path
import subprocess
import tomllib

from conventions import RELEASE, commits
from gate_policy import CONTEXTS, SHA, description, maintenance, policy_changed, snapshot, unchanged
from github_api import GitHub


def output(name, value):
    if "\n" in str(value):
        raise ValueError("Invalid workflow output")
    with open(os.environ["GITHUB_OUTPUT"], "a") as stream:
        stream.write(f"{name}={value}\n")


def sealed(api, branch):
    if branch == "main":
        return False
    for pr in api.pages("pulls?state=closed&base=main"):
        if pr["head"]["ref"] == branch and pr.get("merged_at"):
            return True
    return False


def read_snapshot(api, number):
    pr = api.repo("GET", f"pulls/{int(number)}")
    branch = pr["head"]["ref"] if pr["base"]["ref"] == "main" else pr["base"]["ref"]
    return snapshot(pr, api.repository, sealed(api, branch))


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
    files = api.pages(f"pulls/{int(number)}/files")
    changed = policy_changed(item["filename"] for item in files)
    # JSON 保留为单行输出；SHA 和分支仍分别经过策略校验。
    output("snapshot", json.dumps(state, ensure_ascii=True))
    for field in ("number", "head", "base"):
        output(field, state[field])
    output("policy", "true" if changed else "false")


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
        if state["target"] == "main" and not RELEASE.fullmatch(state["source"]):
            if not maintenance(state["base"], state["head"]):
                raise ValueError("Product changes require a versioned release branch")
        elif state["target"] == "main":
            version = tomllib.loads(Path("gradle/libs.versions.toml").read_text())["versions"]["mobile"]
            if version != state["source"].removeprefix("release/"):
                raise ValueError("Release branch and project version must match")
            baseline = tomllib.loads(git("show", state["base"] + ":gradle/libs.versions.toml"))["versions"]["mobile"]
            release = tuple(map(int, version.split(".")))
            previous_version = tuple(map(int, baseline.split(".")))
            tagged = git("ls-remote", "--refs", "origin", f"refs/tags/v{version}")
            if tagged or release < previous_version:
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
