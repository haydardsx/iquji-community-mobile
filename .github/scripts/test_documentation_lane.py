"""验证独立文档与 Pages 通道不接收组件、发行或门禁修改。"""
from copy import deepcopy
import os
from pathlib import Path
import subprocess
import tempfile
import unittest
from unittest.mock import patch

import branch_lifecycle
from conventions import route
from gate import git_docs_only, pull_files, read_snapshot, sealed
from gate_policy import description, docs_only, may_delete, policy_changed, snapshot, unchanged, verified_statuses

REPO = "example/mobile"
HEAD, BASE = "a" * 40, "b" * 40


def files(*paths):
    return [{"filename": path, "status": "modified", "sha": "c" * 40} for path in paths]


def pull(source="docs/update-guide", target="main"):
    return {"number": 7, "state": "open", "draft": False, "merged": False,
            "changed_files": 1, "title": "docs(mobile): clarify the guide",
            "head": {"ref": source, "sha": HEAD, "repo": {"full_name": REPO}},
            "base": {"ref": target, "sha": BASE, "repo": {"full_name": REPO}}}


class DocumentationPolicyTests(unittest.TestCase):
    def test_allowed_content_uses_independent_lane_on_main(self):
        allowed = files("README.md", "CHANGELOG.zh-CN.md", "docs/MAINTAINING.md",
                        "site/docs/en/index.mdx", "site/src/PhoneStage.tsx", "site/package-lock.json",
                        "site/docs/public/CNAME", ".github/workflows/documentation.yml")
        for source in ("docs/update-guide", "feat/site-search", "fix/site-navigation", "ci/pages-deployment"):
            with self.subTest(source=source):
                state = snapshot(pull(source), REPO, files=allowed)
                self.assertEqual(state["lane"], "docs")
                self.assertTrue(state["policy"])
        self.assertEqual(snapshot(pull("release/0.2.1"), REPO, files=allowed)["lane"], "full")
        self.assertEqual(snapshot(pull(target="release/0.2.1"), REPO, files=allowed)["lane"], "full")

    def test_branch_label_cannot_authorize_core_changes(self):
        blocked = ("modules/ui/core/build.gradle.kts", "demo/build.gradle.kts", "gradle/libs.versions.toml",
                   ".github/workflows/release.yml", ".github/scripts/gate.py", "scripts/docs-ci.sh",
                   "LICENSE", "THIRD_PARTY_NOTICES.md", "AGENTS.md", "docs/config.py",
                   "site/../gradle.properties", "/site/package.json", "site\\config.ts", "site/\nconfig.ts")
        for path in blocked:
            with self.subTest(path=path):
                self.assertFalse(docs_only(files("README.md", path)))
                with self.assertRaises(ValueError):
                    snapshot(pull(), REPO, files=files("README.md", path))
        for source in ("docs/update-guide", "feat/site-search"):
            with self.assertRaises(ValueError):
                route(source, "main")
            with self.assertRaises(ValueError):
                route(source, "main", docs_only=True, same_repository=False)

    def test_rename_checks_both_sides_and_unknown_changes_fail_closed(self):
        safe = {"filename": "site/docs/en/new.md", "previous_filename": "docs/old.md", "status": "renamed"}
        self.assertTrue(docs_only([safe]))
        for item in (dict(safe, previous_filename="scripts/check.py"),
                     dict(safe, filename="scripts/check.py"),
                     {"filename": "README.md", "status": "renamed"},
                     {"filename": "README.md", "status": "changed"},
                     {"filename": "README.md"}):
            with self.subTest(item=item):
                self.assertFalse(docs_only([item]))
        self.assertFalse(docs_only([]))

    def test_snapshot_binds_file_manifest_and_policy(self):
        original = snapshot(pull(), REPO, files=files("README.md"))
        for changed in (snapshot(pull(), REPO, files=files("site/package.json")),
                        dict(original, lane="full"), dict(original, policy=True)):
            with self.assertRaises(ValueError):
                unchanged(original, changed)
        self.assertFalse(policy_changed(["site/docs/en/button.mdx", "README.md"]))
        self.assertTrue(policy_changed(["site/src/PhoneStage.tsx"]))
        self.assertTrue(policy_changed([".github/workflows/documentation.yml"]))

    def test_signed_status_cannot_follow_pr_into_another_route(self):
        original = snapshot(pull(target="release/0.2.1"), REPO, files=files("README.md"))
        statuses = [{"context": context, "state": "success", "description": description(original),
                     "creator": {"login": "sample-gate[bot]", "type": "Bot"},
                     "target_url": "https://github.com/example/mobile/actions/runs/99"}
                    for context in ("mobile/candidate", "mobile/integration")]
        run = {"event": "workflow_dispatch", "head_branch": "main", "head_sha": BASE,
               "path": ".github/workflows/gate.yml", "conclusion": "success"}
        verified_statuses(statuses, original, "sample-gate[bot]", lambda _: run, REPO, BASE)
        for changed in (snapshot(pull(), REPO, files=files("README.md")),
                        dict(original, source="docs/renamed-guide"),
                        dict(original, target="release/0.2.2"), dict(original, lane="docs")):
            with self.subTest(changed=changed), self.assertRaises(ValueError):
                verified_statuses(statuses, changed, "sample-gate[bot]", lambda _: run, REPO, BASE)
        self.assertLessEqual(len(description(dict(original, number="2147483647"))), 140)

    def test_api_file_list_must_be_complete_and_unique(self):
        class API:
            def pages(self, _):
                return files("README.md")
        api = API()
        self.assertEqual(pull_files(api, pull()), files("README.md"))
        for count in (None, True, 0, 2, 3001):
            with self.subTest(count=count), self.assertRaises(ValueError):
                pull_files(api, dict(pull(), changed_files=count))
        api.pages = lambda _: files("README.md", "README.md")
        with self.assertRaises(ValueError):
            pull_files(api, dict(pull(), changed_files=2))

    def test_read_snapshot_rejects_retargeting_during_file_fetch(self):
        class API:
            repository = REPO
            def __init__(self):
                self.reads = 0
            def repo(self, method, path):
                self.reads += 1
                return pull(target="main" if self.reads == 1 else "release/0.2.1")
            def pages(self, path):
                return [] if path.startswith("pulls?") else files("README.md")
        with self.assertRaises(ValueError):
            read_snapshot(API(), 7)

    def test_cleanup_deletes_only_verified_merged_purpose_at_reviewed_sha(self):
        pr = dict(pull("feat/site-search"), merged=True)
        self.assertTrue(may_delete(pr, REPO, HEAD, files("site/src/Search.tsx")))
        self.assertFalse(may_delete(pr, REPO, HEAD, files("modules/ui/core/Component.kt")))
        self.assertFalse(may_delete(pr, REPO, HEAD))
        self.assertFalse(may_delete(pr, REPO, "c" * 40, files("README.md")))
        version = deepcopy(pr)
        version["head"]["ref"] = "release/0.2.1"
        self.assertFalse(may_delete(version, REPO, HEAD, files("README.md")))

    def test_only_merged_version_branches_are_sealed(self):
        class API:
            def pages(self, _):
                return [{"head": {"ref": "release/0.2.1"}, "merged_at": "2026-01-01T00:00:00Z"},
                        {"head": {"ref": "docs/update-guide"}, "merged_at": "2026-01-01T00:00:00Z"}]
        self.assertTrue(sealed(API(), "release/0.2.1"))
        self.assertFalse(sealed(API(), "docs/update-guide"))


class DocumentationGitTests(unittest.TestCase):
    def setUp(self):
        self.directory = tempfile.TemporaryDirectory()
        self.previous = Path.cwd()
        os.chdir(self.directory.name)
        self.git("init", "-q")
        self.git("config", "user.name", "IQuji Community")
        self.git("config", "user.email", "community@iqu.lol")
        Path("README.md").write_text("Example project\n")
        self.base = self.commit("docs(mobile): add the project guide")

    def tearDown(self):
        os.chdir(self.previous)
        self.directory.cleanup()

    def git(self, *args):
        return subprocess.check_output(["git", *args], text=True, stderr=subprocess.DEVNULL).strip()

    def commit(self, message):
        self.git("add", ".")
        self.git("commit", "-qm", message)
        return self.git("rev-parse", "HEAD")

    def test_regular_site_code_and_executable_build_script_are_allowed(self):
        Path("site/src").mkdir(parents=True)
        Path("site/src/Example.tsx").write_text("export const title = 'Example';\n")
        Path("site/build.sh").write_text("#!/bin/sh\nexit 0\n")
        Path("site/build.sh").chmod(0o755)
        head = self.commit("feat(mobile): add the documentation example")
        self.assertTrue(git_docs_only(self.base, head))

    def test_symlink_disguised_as_documentation_is_rejected(self):
        Path("docs").mkdir()
        Path("docs/example.md").symlink_to("../README.md")
        head = self.commit("docs(mobile): add the guide link")
        self.assertFalse(git_docs_only(self.base, head))

    def test_reverted_core_change_is_still_rejected(self):
        Path("modules").mkdir()
        Path("modules/Example.kt").write_text("val example = 1\n")
        self.commit("feat(mobile): add an example component")
        Path("modules/Example.kt").unlink()
        self.commit("revert(mobile): remove the example component")
        Path("README.md").write_text("Updated example project\n")
        head = self.commit("docs(mobile): improve the guide")
        self.assertFalse(git_docs_only(self.base, head))

    def test_current_baseline_and_linear_history_are_required(self):
        Path("README.md").write_text("Updated example project\n")
        candidate = self.commit("docs(mobile): improve the guide")
        self.git("checkout", "-qb", "docs/baseline", self.base)
        Path("CONTRIBUTING.md").write_text("Example contribution guide\n")
        baseline = self.commit("docs(mobile): add contribution guidance")
        self.assertFalse(git_docs_only(baseline, candidate))
        self.git("merge", "--no-ff", "-qm", "docs(mobile): combine the guides", candidate)
        self.assertFalse(git_docs_only(self.base, self.git("rev-parse", "HEAD")))


class DocumentationCleanupTests(unittest.TestCase):
    def test_merge_cleans_up_only_its_observed_main_revision(self):
        state = snapshot(pull(), REPO, files=files("README.md"))
        merged_sha = "c" * 40
        class API:
            repository = REPO
            def __init__(self, current):
                self.current = current
            def pages(self, _):
                return []
            def repo(self, method, path, body=None):
                if path == "pulls/7":
                    return pull()
                if path == "pulls/7/merge":
                    return {"merged": True, "sha": merged_sha}
                if path == "git/ref/heads/main":
                    return {"object": {"sha": self.current}}
                raise AssertionError(path)
        for current in (merged_sha, "d" * 40):
            with self.subTest(current=current), patch.dict(os.environ, {
                "GATE_APP_BOT_LOGIN": "sample-gate[bot]", "GITHUB_SHA": BASE,
            }), patch.object(branch_lifecycle, "trusted_main") as trusted, \
                    patch.object(branch_lifecycle, "read_snapshot", return_value=state), \
                    patch.object(branch_lifecycle, "verified_statuses"), \
                    patch.object(branch_lifecycle, "cleanup_merged") as cleanup:
                api = API(current)
                if current == merged_sha:
                    branch_lifecycle.merge(api, 7)
                    cleanup.assert_called_once_with(api, 7)
                else:
                    with self.assertRaises(ValueError):
                        branch_lifecycle.merge(api, 7)
                    cleanup.assert_not_called()
                trusted.assert_called_once_with(api)


if __name__ == "__main__":
    unittest.main()
