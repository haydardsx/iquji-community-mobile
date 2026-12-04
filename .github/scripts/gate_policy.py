"""门禁、状态绑定与分支生命周期的纯策略。"""
import json
import os
from pathlib import Path
import re
import subprocess

from conventions import BRANCH, RELEASE, message, route

SHA = re.compile(r"[0-9a-f]{40}")
CONTEXTS = ("mobile/candidate", "mobile/integration")
POLICY_PATHS = (".github/", ".githooks/", "scripts/")


def snapshot(pr, repository, sealed=False):
    if pr.get("state") != "open" or pr.get("draft") or pr.get("merged"):
        raise ValueError("The pull request must be open and ready for review")
    source = pr["head"]["ref"]
    target = pr["base"]["ref"]
    same = pr["head"]["repo"]["full_name"] == repository
    # 来源路由与标题来自 API，不能使用工作流输入中的声明。
    route(source, target, same_repository=same, sealed=sealed, maintenance=True)
    message(pr["title"])
    result = {
        "number": str(pr["number"]), "source": source, "target": target,
        "head": pr["head"]["sha"], "base": pr["base"]["sha"],
        "repository": repository, "title": pr["title"],
    }
    if not all(SHA.fullmatch(result[field]) for field in ("head", "base")):
        raise ValueError("Invalid source or target commit")
    return result


def unchanged(expected, current):
    if expected != current:
        raise ValueError("The pull request changed; run both gates again")


def description(pr):
    return f"PR #{pr['number']} base {pr['base']}"


def verified_statuses(statuses, pr, bot_login, run_lookup, repository, trusted_sha=None):
    latest = {}
    for status in statuses:
        latest.setdefault(status["context"], status)
    runs = set()
    for context in CONTEXTS:
        status = latest.get(context, {})
        if (status.get("state") != "success" or
                status.get("creator", {}).get("login") != bot_login or
                status.get("creator", {}).get("type") != "Bot" or
                status.get("description") != description(pr)):
            raise ValueError("Required App status is missing, stale or belongs to another pull request")
        match = re.fullmatch(rf"https://github\.com/{re.escape(repository)}/actions/runs/([0-9]+)",
                             status.get("target_url", ""))
        if not match:
            raise ValueError("The status must identify a trusted gate run")
        runs.add(match[1])
    if len(runs) != 1:
        raise ValueError("Both statuses must come from the same gate run")
    run = run_lookup(runs.pop())
    if (run.get("event") != "workflow_dispatch" or run.get("head_branch") != "main" or
            run.get("path") != ".github/workflows/gate.yml" or run.get("conclusion") != "success"):
        raise ValueError("The gate run is not a successful trusted main workflow")
    if trusted_sha is not None and run.get("head_sha") != trusted_sha:
        raise ValueError("The trusted policy changed; run both gates again")


def may_delete(pr, repository, current_sha):
    return bool(pr.get("merged") and RELEASE.fullmatch(pr["base"]["ref"]) and
                BRANCH.fullmatch(pr["head"]["ref"]) and
                pr["head"]["repo"]["full_name"] == repository and
                current_sha == pr["head"]["sha"])


def policy_changed(paths):
    return any(path.startswith(POLICY_PATHS) or path.startswith("gradle/") or
               path.endswith((".gradle", ".gradle.kts")) or
               path in ("gradlew", "gradlew.bat", "gradle.properties", "site/build-showcase.sh",
                        "site/check.py", "site/package.json", "site/package-lock.json")
               for path in paths)


def maintenance(base, head):
    changes = subprocess.check_output([
        "git", "diff", "--no-renames", "--raw", "-z", base + "..." + head, "--",
    ]).split(b"\0")
    if len(changes) < 3 or changes.pop() != b"":
        return False
    fields = iter(changes)
    for header, filename in zip(fields, fields, strict=True):
        before, after, *_ = header.lstrip(b":").split()
        if not {before, after} <= {b"100644", b"100755", b"000000"}:
            return False
        path = filename.decode("utf-8")
        site = path.startswith("site/") and not path.endswith((
            "/package.json", "/package-lock.json", "/gradle.properties", ".gradle", ".gradle.kts", ".versions.toml",
        ))
        test = re.search(r"/src/(?:commonTest|androidHostTest|iosSimulatorArm64Test)/", path) is not None
        if not (
            site or test or path.startswith((".github/", ".githooks/", "scripts/")) or
            path in {".gitignore", ".gitattributes", ".editorconfig"} or
            path.endswith(".md") and ("/" not in path or path.startswith("docs/"))
        ):
            return False
    return True


if __name__ == "__main__":
    event = json.loads(Path(os.environ["GITHUB_EVENT_PATH"]).read_bytes())
    state = snapshot(event["pull_request"], os.environ["GITHUB_REPOSITORY"])
    if state["target"] == "main" and not RELEASE.fullmatch(state["source"]):
        if not maintenance(state["base"], state["head"]):
            raise SystemExit("Product changes require a versioned release branch")
