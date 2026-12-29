"""验证主线只对纯文档采用站点检查，发行必须经过同一修订的完整构建。"""
from pathlib import Path
import unittest
from unittest.mock import patch

from baseline import baseline, docs_without_build_changes


class BaselineTests(unittest.TestCase):
    def test_docs_require_complete_evidence(self):
        docs = [{"filename": "README.md", "status": "modified"}]
        self.assertTrue(docs_without_build_changes(docs))
        self.assertFalse(docs_without_build_changes([]))
        for name in ("site/package-lock.json", ".github/workflows/documentation.yml", "site/build-showcase.sh",
                     "modules/ui/core/src/commonMain/kotlin/Example.kt", "scripts/ci.sh", "gradle/libs.versions.toml"):
            with self.subTest(path=name):
                self.assertFalse(docs_without_build_changes(docs + [{"filename": name, "status": "added"}]))
        with patch("baseline.git_paths_only", return_value=False):
            self.assertEqual(baseline("a" * 40), "full")
        with patch("baseline.git_paths_only", return_value=True):
            self.assertEqual(baseline(""), "full")
            self.assertEqual(baseline("a" * 40), "docs")

    def test_gate_and_release_jobs(self):
        workflows = Path(__file__).resolve().parents[1] / "workflows"
        gate = (workflows / "gate.yml").read_text()
        for mode in ("candidate", "integration"):
            self.assertIn("gate.py checkout --mode " + mode, gate)
        self.assertEqual(gate.count('bash "$TRUSTED_CHECKS_ROOT/scripts/ci.sh" --quick'), 2)
        self.assertNotIn("macos-", gate)
        self.assertIn("needs: [prepare, policy-review, candidate, integration]", gate)
        release = (workflows / "release.yml").read_text()
        self.assertIn("steps.context.outputs.eligible == 'false'", release)
        self.assertIn("uses: ./.github/workflows/validate.yml", release)
        self.assertIn("if: needs.context.outputs.eligible == 'true'", release)
        self.assertIn('test "$(git rev-parse HEAD)" = "$RELEASE_SHA"', release)
        self.assertIn('bash scripts/ci.sh "-PreleaseVersionCode=$VERSION_CODE"', release)
        self.assertIn("sign:\n    needs: [context, build]", release)
        self.assertIn("tag:\n    needs: [context, build, sign]", release)
        validate = (workflows / "validate.yml").read_text()
        self.assertIn("workflow_call:", validate)
        self.assertNotIn("push:", validate)
        self.assertIn("run: bash scripts/ci.sh", validate)
