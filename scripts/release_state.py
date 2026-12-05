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


def context_matches(state, context):
    # 旧发行没有独立 demo 决策，按原先必发 demo 的行为兼容。
    return all(state.get(key, True if key == "demo_required" else None) == value
               for key, value in context.items())


def changelog_section(root, filename, version):
    content = (root / filename).read_text()
    heading = re.search(r"^## \[?" + re.escape(version) + r"\]?(?:[ \t]+-.*)?[ \t]*$", content, re.M)
    if not heading:
        raise ValueError(f"{filename} must describe release {version}")
    following = content[heading.end():]
    section = re.split(r"^## ", following, maxsplit=1, flags=re.M)[0].strip()
    if not section:
        raise ValueError(f"{filename} has empty release notes")
    return section


def demo_runtime_path(path):
    parts = Path(path).parts
    if path.startswith(("demo/", "modules/")):
        if "src" in parts and parts.index("src") + 1 < len(parts):
            source_index = parts.index("src") + 1
            source_set = parts[source_index].lower()
            if source_set.startswith("test") or source_set.endswith("test"):
                return False
            if {"resources", "res", "assets"}.intersection(parts[source_index + 1:]):
                return True
        if "docs" in parts:
            return False
        return Path(path).suffix not in (".md", ".mdx")
    if Path(path).suffix in (".md", ".mdx"):
        return False
    return (path in {"build.gradle.kts", "settings.gradle.kts", "gradle.properties", "gradlew", "gradlew.bat",
                     "LICENSE", "scripts/sign_release.py"}
            or path.startswith(("buildSrc/", "build-logic/", "gradle/", "licenses/")))


def demo_changed(root, baseline, sha):
    paths = subprocess.check_output(["git", "-C", str(root), "diff", "--no-renames", "--name-only", "-z", baseline, sha],
                                    text=True).split("\0")
    for path in paths:
        if not demo_runtime_path(path):
            continue
        if path == "gradle/libs.versions.toml":
            catalogs = []
            for commit in (baseline, sha):
                result = subprocess.run(["git", "-C", str(root), "show", f"{commit}:{path}"],
                                        text=True, capture_output=True)
                if result.returncode:
                    return True
                catalog = tomllib.loads(result.stdout)
                catalog.get("versions", {}).pop("mobile", None)
                catalogs.append(catalog)
            if catalogs[0] == catalogs[1]:
                continue
        return True
    return False


def demo_baseline(releases, root, sha):
    candidates = []
    for release in releases:
        if release.get("draft") or release.get("prerelease"):
            continue
        try:
            state = read_state(release.get("body") or "")
        except (ValueError, KeyError):
            continue
        if not isinstance(state, dict):
            continue
        commit = state.get("commit", "")
        if (not state.get("demo_complete") or not state.get("demo_required", True)
                or state.get("central_phase") != "published"
                or release.get("tag_name") != "v" + state.get("version", "")
                or not re.fullmatch(r"[0-9a-f]{40}", commit) or commit == sha):
            continue
        if subprocess.run(["git", "-C", str(root), "merge-base", "--is-ancestor", commit, sha],
                          capture_output=True).returncode:
            continue
        distance = int(subprocess.check_output(["git", "-C", str(root), "rev-list", "--count", f"{commit}..{sha}"],
                                               text=True))
        candidates.append((distance, commit))
    return min(candidates)[1] if candidates else None


def release_context(repository, sha, root):
    if not re.fullmatch(r"[0-9a-f]{40}", sha):
        raise ValueError("Expected an exact main commit")
    version = tomllib.loads((root / "gradle/libs.versions.toml").read_text())["versions"]["mobile"]
    if not re.fullmatch(r"(?:0|[1-9][0-9]*)\.(?:0|[1-9][0-9]*)\.(?:0|[1-9][0-9]*)", version):
        raise ValueError("Expected a stable release version")
    # 公开发行的最小版本为 0.2.1，恢复入口遵守相同边界。
    if tuple(map(int, version.split("."))) < (0, 2, 1):
        raise ValueError("Versions before the first public release 0.2.1 cannot be published")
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
    if subprocess.run(["git", "-C", str(root), "merge-base", "--is-ancestor", sha, "origin/main"], capture_output=True).returncode:
        raise ValueError("Release commit is not reachable from main")
    number = matches[0]["number"]
    context = {"version": version, "commit": sha, "pull_request": number, "version_code": version_code(version)}
    releases = list(pages(f"repos/{repository}/releases"))
    current = matching_releases(releases, version)
    if current:
        state = read_state(current[0].get("body") or "")
        if not context_matches(state, context):
            raise ValueError("Version already belongs to another source commit")
        # 重试复用首次决定，后续发行不会改变该版本的 demo 基线或说明。
        return {**context, **{key: state[key] for key in (
            "demo_required", "demo_baseline", "demo_release_tag", "release_notes_en", "release_notes_zh") if key in state}}
    baseline = demo_baseline(releases, root, sha)
    demo_tag = None
    for release in releases if baseline else []:
        try:
            state = read_state(release.get("body") or "")
        except ValueError:
            continue
        if (state.get("commit") == baseline and state.get("demo_complete")
                and release.get("tag_name") == "v" + state.get("version", "")):
            demo_tag = release["tag_name"]
            break
    return {**context, "demo_required": version == "0.2.1" or baseline is None or demo_changed(root, baseline, sha),
            "demo_baseline": baseline, "demo_release_tag": demo_tag,
            "release_notes_en": changelog_section(root, "CHANGELOG.md", version),
            "release_notes_zh": changelog_section(root, "CHANGELOG.zh-CN.md", version)}


def read_state(body):
    body = body.rstrip()
    if PREFIX not in body or not body.endswith(SUFFIX):
        raise ValueError("Existing release has no recoverable state")
    # 发行说明可能包含状态格式示例；只有末尾的完整状态块具有权威性。
    state = json.loads(body.rsplit(PREFIX, 1)[1][:-len(SUFFIX)])
    if not isinstance(state, dict):
        raise ValueError("Existing release has invalid recoverable state")
    return state


def state_body(state):
    version = state["version"]
    notes = ""
    if state.get("release_notes_en") and state.get("release_notes_zh"):
        notes = f"## English\n\n{state['release_notes_en']}\n\n## 简体中文\n\n{state['release_notes_zh']}\n\n"
    downloads = ("Downloads include an Android demo APK and an iOS Simulator arm64 framework.\n\n"
                 if state.get("demo_required", True) else
                 "This release updates the libraries without new demo downloads. Use the most recent release with demo assets.\n\n"
                 "本次发行更新组件库，不新增 demo 下载；请使用最近一次包含 demo 附件的发行。\n\n")
    if not state.get("demo_required", True) and state.get("demo_release_tag"):
        downloads += (f"[Demo downloads / demo 下载]"
                      f"(https://github.com/haydardsx/iquji-community-mobile/releases/tag/{state['demo_release_tag']})\n\n")
    return (f"IQuji Community Mobile {version}\n\n"
            f"Source commit: `{state['commit']}`.\n\n"
            f"[English release notes](https://github.com/haydardsx/iquji-community-mobile/blob/v{version}/CHANGELOG.md) · "
            f"[简体中文](https://github.com/haydardsx/iquji-community-mobile/blob/v{version}/CHANGELOG.zh-CN.md)\n\n"
            + notes + downloads
            + PREFIX + json.dumps(state, sort_keys=True) + SUFFIX)


def matching_releases(releases, version):
    tag = "v" + version
    matches = []
    for release in releases:
        observed_tag = release.get("tag_name", "")
        if observed_tag == tag:
            matches.append(release)
            continue
        named = release.get("name") == tag
        untagged = release.get("draft") and observed_tag.startswith("untagged-")
        if named and not untagged:
            raise ValueError("Release name is already bound to another tag")
        if not untagged:
            continue
        try:
            state = read_state(release.get("body") or "")
        except ValueError:
            if named:
                raise
            continue
        reserved = state.get("version") == version
        if named or reserved:
            if not (named and reserved):
                raise ValueError("Untagged release name and reserved version differ")
            matches.append(release)
    if len(matches) > 1:
        raise ValueError("Duplicate release reservations; reconcile the original state before retrying")
    return matches


def ensure_release(repository, context):
    tag = "v" + context["version"]
    matches = matching_releases(pages(f"repos/{repository}/releases"), context["version"])
    if matches:
        release = matches[0]
        state = read_state(release.get("body") or "")
        if not context_matches(state, context):
            raise ValueError("Version already belongs to another source commit")
        if release["tag_name"] != tag:
            # 名称、版本与完整上下文均匹配后，只修复原草稿，不创建新发行或重传 Central。
            release = save_state(repository, release, state)
        return release, state
    state = {**context, "central_phase": "ready", "demo_complete": False}
    release = github(f"repos/{repository}/releases", "POST", {
        "tag_name": tag, "target_commitish": context["commit"], "name": tag,
        "draft": True, "body": state_body(state), "generate_release_notes": False,
    })
    return release, state


def recovery_run():
    values = {field: os.environ.get("GITHUB_" + field.upper()) for field in ("run_id", "run_attempt")}
    if os.environ.get("GITHUB_ACTIONS") == "true" or any(value is not None for value in values.values()):
        if not all(isinstance(value, str) and re.fullmatch(r"[1-9][0-9]*", value) for value in values.values()):
            raise ValueError("Release recovery requires a valid workflow run and attempt")
    return values


def recovery_snapshot(repository, context):
    # 只有可信前置作业可读取草稿；快照仅承载恢复所需的公开发行状态。
    matches = matching_releases(pages(f"repos/{repository}/releases"), context["version"])
    release = None
    if matches:
        existing = matches[0]
        state = read_state(existing.get("body") or "")
        if not context_matches(state, context):
            raise ValueError("Version already belongs to another source commit")
        # 快照保存由已核验上下文确定的稳定标签；签名恢复不需要修改草稿。
        release = {"tag_name": "v" + context["version"], "state": state}
    return {"repository": repository, "context": context, "release": release, **recovery_run()}


def save_state(repository, release, state, complete=False):
    tag = "v" + state["version"]
    draft = bool(release.get("draft", True)) and not complete
    updated = github(f"repos/{repository}/releases/{release['id']}", "PATCH", {
        "tag_name": tag, "target_commitish": state["commit"], "name": tag,
        "body": state_body(state), "draft": draft,
    })
    if (updated.get("id") != release["id"] or updated.get("tag_name") != tag
            or updated.get("name") != tag or updated.get("draft") != draft
            or read_state(updated.get("body") or "") != state):
        raise ValueError("GitHub did not preserve the exact release identity and state")
    return updated


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--sha", required=True)
    parser.add_argument("--root", type=Path, default=Path.cwd())
    parser.add_argument("--recovery-file", type=Path)
    args = parser.parse_args()
    context = release_context(os.environ["GITHUB_REPOSITORY"], args.sha, args.root)
    if args.recovery_file and context:
        snapshot = recovery_snapshot(os.environ["GITHUB_REPOSITORY"], context)
        args.recovery_file.write_text(json.dumps(snapshot, indent=2) + "\n")
    if path := os.environ.get("GITHUB_OUTPUT"):
        with open(path, "a") as output:
            output.write(f"eligible={'true' if context else 'false'}\n")
            for key in ("version", "commit", "version_code", "demo_required"):
                if context and key in context:
                    value = context[key]
                    output.write(f"{key}={str(value).lower() if isinstance(value, bool) else value}\n")
    print(json.dumps(context or {"eligible": False}))
