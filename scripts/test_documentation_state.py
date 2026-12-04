"""验证文档独立部署的合并事实、真实差异与旧任务拦截。"""
import copy
from pathlib import Path
import subprocess
import tempfile
import unittest
from unittest.mock import patch

from documentation_state import attested_base, documentation_context, is_current, validate_merge, validate_tree
from gate_policy import description


class DocumentationTests(unittest.TestCase):
    def setUp(self):
        self.sha = "a" * 40
        self.base = "b" * 40
        self.head = "c" * 40
        self.repository = "example/mobile"
        self.bot = "example-gates[bot]"
        self.pr = {
            "number": 17, "merged_at": "2026-01-01T00:00:00Z", "merged": True,
            "merge_commit_sha": self.sha, "commits": 1, "changed_files": 1,
            "base": {"ref": "main", "repo": {"full_name": self.repository}},
            "head": {"ref": "docs/update-guide", "sha": self.head,
                     "repo": {"full_name": self.repository}},
        }
        self.files = [{"filename": "README.md", "status": "modified"}]
        self.statuses = [{
            "context": context, "state": "success",
            "creator": {"login": self.bot, "type": "Bot"},
            "description": description({"number": "17", "base": self.base,
                                        "source": "docs/update-guide", "target": "main", "lane": "docs"}),
            "target_url": f"https://github.com/{self.repository}/actions/runs/99",
        } for context in ("mobile/candidate", "mobile/integration")]
        self.run = {"event": "workflow_dispatch", "head_branch": "main", "head_sha": self.base,
                    "path": ".github/workflows/gate.yml", "conclusion": "success"}
        test = self

        class FakeAPI:
            repository = test.repository

            def pages(self, path):
                if path == f"commits/{test.sha}/pulls":
                    return [{"number": 17}]
                if path == f"commits/{test.head}/statuses":
                    return test.statuses
                if path == "pulls/17/files":
                    return test.files
                raise AssertionError(path)

            def repo(self, method, path):
                assert method == "GET"
                if path == "git/ref/heads/main":
                    return {"object": {"sha": test.sha}}
                if path == "pulls/17":
                    return test.pr
                if path == "actions/runs/99":
                    return test.run
                raise AssertionError(path)

        self.api = FakeAPI()

    def test_only_exact_same_repository_merged_docs_pr_is_eligible(self):
        self.assertTrue(validate_merge(self.pr, self.repository, self.sha))
        for field, value in (("merged", False), ("merged_at", None), ("merge_commit_sha", self.base)):
            pr = {**self.pr, field: value}
            self.assertFalse(validate_merge(pr, self.repository, self.sha))
        for field, value in (("head", "release/0.2.1"), ("head", "unknown/component"),
                             ("base", "release/0.2.1")):
            pr = copy.deepcopy(self.pr)
            pr[field]["ref"] = value
            self.assertFalse(validate_merge(pr, self.repository, self.sha))
        pr = copy.deepcopy(self.pr)
        pr["head"]["repo"]["full_name"] = "example/fork"
        self.assertFalse(validate_merge(pr, self.repository, self.sha))
        pr = copy.deepcopy(self.pr)
        pr["head"]["ref"] = "feat/site-search"
        self.assertTrue(validate_merge(pr, self.repository, self.sha))

    def test_context_requires_real_files_and_a_verified_main_gate(self):
        with patch("documentation_state.validate_tree") as tree:
            context = documentation_context(self.api, self.sha, Path("example"), self.bot)
        self.assertEqual(context, {"commit": self.sha, "base": self.base, "pull_request": 17})
        tree.assert_called_once_with(Path("example"), self.base, self.sha, 1, "docs")
        self.files = [{"filename": "modules/ui/core/build.gradle.kts", "status": "modified"}]
        with self.assertRaisesRegex(ValueError, "allowlist"):
            documentation_context(self.api, self.sha, Path("example"), self.bot)

    def test_maintenance_without_documentation_does_not_deploy_pages(self):
        self.files = [{"filename": ".github/scripts/gate.py", "status": "modified"}]
        self.assertIsNone(documentation_context(self.api, self.sha, Path("example"), self.bot))

    def test_mixed_maintenance_pages_merge_uses_its_full_ci_attestation(self):
        self.files.append({"filename": "scripts/test_release.py", "status": "modified"})
        self.pr["changed_files"] = 2
        with self.assertRaises(ValueError):
            documentation_context(self.api, self.sha, Path("example"), self.bot)
        for status in self.statuses:
            status["description"] = description({"number": "17", "base": self.base,
                "source": "docs/update-guide", "target": "main", "lane": "maintenance"})
        with patch("documentation_state.validate_tree") as tree:
            self.assertIsNotNone(documentation_context(self.api, self.sha, Path("example"), self.bot))
        tree.assert_called_once_with(Path("example"), self.base, self.sha, 1, "maintenance")

    def test_release_merge_never_enters_documentation_lane(self):
        self.pr["head"]["ref"] = "release/0.2.1"
        self.assertIsNone(documentation_context(self.api, self.sha, Path("example"), self.bot))

    def test_renaming_site_source_into_maintenance_still_deploys_pages(self):
        self.files = [{"filename": "scripts/example.py", "status": "renamed",
                       "previous_filename": "site/example.py"}]
        for status in self.statuses:
            status["description"] = description({"number": "17", "base": self.base,
                "source": "docs/update-guide", "target": "main", "lane": "maintenance"})
        with patch("documentation_state.validate_tree") as tree:
            self.assertIsNotNone(documentation_context(self.api, self.sha, Path("example"), self.bot))
        tree.assert_called_once_with(Path("example"), self.base, self.sha, 1, "maintenance")

    def test_stale_sha_is_skipped_before_build_or_deployment(self):
        self.assertTrue(is_current(self.api, self.sha))
        self.assertFalse(is_current(self.api, self.base))
        with patch("documentation_state.validate_tree") as tree:
            self.assertIsNone(documentation_context(self.api, self.base, Path("example"), self.bot))
        tree.assert_not_called()
        with self.assertRaisesRegex(ValueError, "exact"):
            is_current(self.api, "main")

    def test_forged_failed_or_wrong_baseline_gate_cannot_deploy(self):
        self.assertEqual(attested_base(self.api, self.pr, self.bot), self.base)
        original = copy.deepcopy(self.statuses)
        for mutation in ({"state": "failure"}, {"creator": {"login": "example-other", "type": "User"}},
                         {"description": f"PR #18 base {self.base}"},
                         {"target_url": "https://github.com/example/other/actions/runs/99"}):
            self.statuses = [{**original[0], **mutation}, original[1]]
            with self.subTest(mutation=mutation), self.assertRaises(ValueError):
                attested_base(self.api, self.pr, self.bot)
        self.statuses = original
        self.run["head_sha"] = self.head
        with self.assertRaisesRegex(ValueError, "trusted policy changed"):
            attested_base(self.api, self.pr, self.bot)

    def test_release_target_attestation_cannot_be_reused_after_retargeting(self):
        old = description({"number": "17", "base": self.base, "source": "docs/update-guide",
                           "target": "release/0.2.1", "lane": "full"})
        for status in self.statuses:
            status["description"] = old
        with self.assertRaisesRegex(ValueError, "missing, stale"):
            attested_base(self.api, self.pr, self.bot)

    def test_real_rebase_diff_rejects_code_and_an_unchecked_baseline(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            def git(*args):
                return subprocess.check_output(["git", "-C", directory, *args], text=True,
                                               stderr=subprocess.DEVNULL).strip()
            git("init", "-q")
            git("config", "user.name", "IQuji Community")
            git("config", "user.email", "community@iqu.lol")
            (root / "README.md").write_text("Example documentation\n")
            git("add", ".")
            git("commit", "-qm", "docs(mobile): add an example guide")
            base = git("rev-parse", "HEAD")
            (root / "README.md").write_text("Updated example documentation\n")
            git("commit", "-qam", "docs(mobile): update the example guide")
            sha = git("rev-parse", "HEAD")
            validate_tree(root, base, sha, 1)
            with self.assertRaisesRegex(ValueError, "baseline"):
                validate_tree(root, sha, sha, 1)
            (root / "build.gradle.kts").write_text("// 示例配置\n")
            git("add", ".")
            git("commit", "-qm", "build(mobile): add example configuration")
            with self.assertRaisesRegex(ValueError, "allowlist"):
                validate_tree(root, base, git("rev-parse", "HEAD"), 2)


if __name__ == "__main__":
    unittest.main()
