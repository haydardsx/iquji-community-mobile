"""读取发行合并事实，并在 GitHub 草稿发行中持久化可恢复状态。"""
import argparse
import json
import os
from pathlib import Path
import re
import subprocess
import tomllib

PREFIX = "<!-- mobile-release-state\n"
SUFFIX = "\n-->"


def github(route, method="GET", payload=None):
    command = ["gh", "api", route, "--method", method]
    if payload is not None:
        command += ["--input", "-"]
    result = subprocess.run(command, input=json.dumps(payload) if payload is not None else None,
                            text=True, capture_output=True)
    if result.returncode:
        raise RuntimeError(f"GitHub API failed for {method} {route.split('?')[0]}")
    return json.loads(result.stdout) if result.stdout.strip() else None


def pages(route):
    page = 1
    while True:
        items = github(f"{route}{'&' if '?' in route else '?'}per_page=100&page={page}")
        yield from items
        if len(items) < 100:
            break
        page += 1


def validate_release(pr, repository, sha, version):
    return (pr.get("merged_at") is not None and pr.get("merge_commit_sha") == sha
            and pr["base"]["ref"] == "main" and pr["base"]["repo"]["full_name"] == repository
            and pr["head"].get("repo", {}).get("full_name") == repository
            and pr["head"]["ref"] == f"release/{version}")


def version_code(version):
    major, minor, patch = map(int, version.split("."))
    if major > 2099 or minor > 999 or patch > 999 or (major, minor, patch) == (0, 0, 0):
        raise ValueError("Version exceeds Android versionCode bounds")
    return major * 1_000_000 + minor * 1_000 + patch


def release_context(repository, sha, root):
    if not re.fullmatch(r"[0-9a-f]{40}", sha):
        raise ValueError("Expected an exact main commit")
    version = tomllib.loads((root / "gradle/libs.versions.toml").read_text())["versions"]["mobile"]
    if not re.fullmatch(r"(?:0|[1-9][0-9]*)\.(?:0|[1-9][0-9]*)\.(?:0|[1-9][0-9]*)", version):
        raise ValueError("Expected a stable release version")
    matches = []
    for summary in pages(f"repos/{repository}/commits/{sha}/pulls"):
        pr = github(f"repos/{repository}/pulls/{summary['number']}")
        if validate_release(pr, repository, sha, version):
            matches.append(pr)
    if len(matches) > 1:
        raise ValueError("Ambiguous release merge")
    if not matches:
        return None
    # rebase 合并时旧版本分支 SHA 不等于 main SHA，必须以合并事实为准。
    if subprocess.run(["git", "merge-base", "--is-ancestor", sha, "origin/main"], capture_output=True).returncode:
        raise ValueError("Release commit is not reachable from main")
    number = matches[0]["number"]
    return {"version": version, "commit": sha, "pull_request": number, "version_code": version_code(version)}


def read_state(body):
    if PREFIX not in body:
        raise ValueError("Existing release has no recoverable state")
    return json.loads(body.split(PREFIX, 1)[1].split(SUFFIX, 1)[0])


def state_body(state):
    version = state["version"]
    return (f"IQuji Community Mobile {version}\n\n"
            f"Source commit: `{state['commit']}`.\n\n"
            f"[English release notes](https://github.com/haydardsx/iquji-community-mobile/blob/v{version}/CHANGELOG.md) · "
            f"[简体中文](https://github.com/haydardsx/iquji-community-mobile/blob/v{version}/CHANGELOG.zh-CN.md)\n\n"
            "Downloads include an Android demo APK and an iOS Simulator arm64 framework.\n\n"
            + PREFIX + json.dumps(state, sort_keys=True) + SUFFIX)


def ensure_release(repository, context):
    tag = "v" + context["version"]
    matches = [release for release in pages(f"repos/{repository}/releases") if release["tag_name"] == tag]
    if len(matches) > 1:
        raise ValueError("Duplicate release tag")
    if matches:
        release = matches[0]
        state = read_state(release.get("body") or "")
        if any(state.get(key) != value for key, value in context.items()):
            raise ValueError("Version already belongs to another source commit")
        return release, state
    state = {**context, "central_phase": "ready", "demo_complete": False}
    release = github(f"repos/{repository}/releases", "POST", {
        "tag_name": tag, "target_commitish": context["commit"], "name": tag,
        "draft": True, "body": state_body(state), "generate_release_notes": False,
    })
    return release, state


def save_state(repository, release, state, complete=False):
    github(f"repos/{repository}/releases/{release['id']}", "PATCH",
           {"body": state_body(state), "draft": bool(release.get("draft", True)) and not complete})


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--sha", required=True)
    parser.add_argument("--root", type=Path, default=Path.cwd())
    args = parser.parse_args()
    context = release_context(os.environ["GITHUB_REPOSITORY"], args.sha, args.root)
    if path := os.environ.get("GITHUB_OUTPUT"):
        with open(path, "a") as output:
            output.write(f"eligible={'true' if context else 'false'}\n")
            for key, value in (context or {}).items():
                output.write(f"{key}={value}\n")
    print(json.dumps(context or {"eligible": False}))
