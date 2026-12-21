"""门禁、状态绑定与分支生命周期的纯策略。"""
import hashlib
import json
from pathlib import PurePosixPath
import re

from conventions import BRANCH, RELEASE, message, route

SHA = re.compile(r"[0-9a-f]{40}")
CONTEXTS = ("mobile/candidate", "mobile/integration")
POLICY_PATHS = (".github/", ".githooks/", "scripts/")
DOC_ROOT_FILES = frozenset(
    name + language + ".md"
    for name in ("README", "CONTRIBUTING", "CODE_OF_CONDUCT", "SECURITY", "CHANGELOG")
    for language in ("", ".zh-CN")
)


def documentation_path(path):
    if (not isinstance(path, str) or not path or "\\" in path or
            any(ord(char) < 32 or ord(char) == 127 for char in path)):
        return False
    parts = path.split("/")
    if any(part in ("", ".", "..") for part in parts):
        return False
    if path == "UI.md" or path in DOC_ROOT_FILES:
        return True
    if path == ".github/workflows/documentation.yml":
        return True
    suffix = PurePosixPath(path).suffix
    return ((len(parts) > 1 and parts[0] == "docs" and suffix == ".md") or
            (len(parts) > 1 and parts[0] == "site"))


def paths_only(files, allowed):
    # 同时检查重命名前后的路径，不能把代码移入文档目录来绕过发行门禁。
    if not files:
        return False
    for item in files:
        if item.get("status") not in ("added", "modified", "removed", "renamed"):
            return False
        if not allowed(item.get("filename")):
            return False
        old = item.get("previous_filename")
        if item["status"] == "renamed" and not old:
            return False
        if old is not None and not allowed(old):
            return False
    return True


def docs_only(files):
    return paths_only(files, documentation_path)


REPOSITORY_FILES = frozenset({
    ".editorconfig", ".gitattributes", ".gitignore", "AGENTS.md", "AGENTS.zh-CN.md",
})
RETIRED_MANIFEST = "repositories.json"
TEST_SOURCE_SETS = frozenset({
    "commonTest", "androidHostTest", "androidUnitTest", "androidInstrumentedTest",
    "androidDeviceTest", "iosTest", "iosArm64Test", "iosSimulatorArm64Test", "test",
})


def maintenance_path(path):
    if documentation_path(path):
        return True
    if (not isinstance(path, str) or not path or "\\" in path or
            any(ord(char) < 32 or ord(char) == 127 for char in path)):
        return False
    parts = path.split("/")
    if any(part in ("", ".", "..") for part in parts):
        return False
    if path in REPOSITORY_FILES:
        return True
    if parts[0] in (".github", ".githooks") and len(parts) > 1:
        return True
    # 本目录仅存放验证与发行编排，不作为库或 demo 的运行时输入。
    if len(parts) == 2 and parts[0] == "scripts" and PurePosixPath(path).suffix in (".py", ".sh"):
        return True
    for prefix in (("modules", "ui"), ("demo",)):
        if tuple(parts[:len(prefix)]) == prefix and "src" in parts:
            index = parts.index("src")
            return index + 2 < len(parts) and parts[index + 1] in TEST_SOURCE_SETS
    return False


def maintenance_only(files):
    # 部署流程会在合并后复核同一差异。只允许清除旧清单，不能恢复、修改或改名。
    if not files:
        return False
    return all(
        (item.get("filename") == RETIRED_MANIFEST and item.get("status") == "removed"
         and "previous_filename" not in item)
        or paths_only([item], maintenance_path)
        for item in files
    )


def standalone_lane(files):
    if docs_only(files):
        return "docs"
    if maintenance_only(files):
        return "maintenance"
    return None


def files_digest(files):
    manifest = sorted((item["filename"], item["status"], item.get("previous_filename", ""),
                       item.get("sha", "")) for item in files)
    return hashlib.sha256(json.dumps(manifest, separators=(",", ":")).encode()).hexdigest()


def snapshot(pr, repository, sealed=False, files=None):
    if pr.get("state") != "open" or pr.get("draft") or pr.get("merged"):
        raise ValueError("The pull request must be open and ready for review")
    source = pr["head"]["ref"]
    target = pr["base"]["ref"]
    same = pr["head"]["repo"]["full_name"] == repository
    # 来源路由与标题来自 API，不能使用工作流输入中的声明。
    lane = standalone_lane(files) if BRANCH.fullmatch(source) and target == "main" else None
    route(source, target, same_repository=same, sealed=sealed, docs_only=lane == "docs",
          maintenance_only=lane == "maintenance")
    message(pr["title"])
    result = {
        "number": str(pr["number"]), "source": source, "target": target,
        "head": pr["head"]["sha"], "base": pr["base"]["sha"],
        "repository": repository, "title": pr["title"],
        "lane": lane or "full",
        "files_digest": files_digest(files) if files is not None else "",
        "policy": policy_changed(path for item in (files or [])
                                 for path in (item["filename"], item.get("previous_filename")) if path),
    }
    if not all(SHA.fullmatch(result[field]) for field in ("head", "base")):
        raise ValueError("Invalid source or target commit")
    return result


def unchanged(expected, current):
    if expected != current:
        raise ValueError("The pull request changed; run both gates again")


def description(pr):
    # 相同基线 SHA 也可能属于不同目标分支；路由变化必须重新验证对应通道。
    route = json.dumps([pr["source"], pr["target"], pr["lane"]], separators=(",", ":"))
    digest = hashlib.sha256(route.encode()).hexdigest()
    return f"PR #{pr['number']} base {pr['base']} route {digest}"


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


def may_delete(pr, repository, current_sha, files=None):
    target = pr["base"]["ref"]
    documentation = target == "main" and maintenance_only(files)
    return bool(pr.get("merged") and (RELEASE.fullmatch(target) or documentation) and
                BRANCH.fullmatch(pr["head"]["ref"]) and
                pr["head"]["repo"]["full_name"] == repository and
                current_sha == pr["head"]["sha"])


def policy_changed(paths):
    return any(path in REPOSITORY_FILES or path == RETIRED_MANIFEST or
               path.startswith(POLICY_PATHS) or path.startswith("gradle/") or
               (path.startswith("site/") and not path.startswith("site/docs/")) or
               path.endswith((".gradle", ".gradle.kts")) or
               path in ("gradlew", "gradlew.bat", "gradle.properties", "site/build-showcase.sh",
                        "site/check.py", "site/package.json", "site/package-lock.json")
               for path in paths)
