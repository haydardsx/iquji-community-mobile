"""验证维护通道不能夹带运行时代码，并保持完整门禁与分支租约。"""
from pathlib import Path
import unittest
import test_documentation_lane as documentation_tests
from test_documentation_lane import files, pull, REPO, HEAD
from gate import git_maintenance_only
from gate_policy import maintenance_only, snapshot, may_delete, standalone_lane


class MaintenancePolicyTests(unittest.TestCase):
    def test_tests_ci_and_repository_configuration_run_full_maintenance_checks(self):
        paths = (".github/workflows/release.yml", ".github/scripts/gate.py", ".githooks/commit-msg",
                 "scripts/ci.sh", "scripts/test_release.py", ".editorconfig", ".gitignore", "AGENTS.md",
                 "modules/ui/core/src/commonTest/kotlin/ExampleTest.kt",
                 "demo/shared/src/iosSimulatorArm64Test/kotlin/ExampleTest.kt")
        for path in paths:
            with self.subTest(path=path):
                state = snapshot(pull("chore/maintain-checks"), REPO, files=files(path))
                self.assertEqual(state["lane"], "maintenance")
                if not "/src/" in path:
                    self.assertTrue(state["policy"])
                self.assertTrue(may_delete(dict(pull(), merged=True), REPO, HEAD, files(path)))
        self.assertEqual(standalone_lane(files("README.md")), "docs")
        self.assertEqual(standalone_lane(files("README.md", "scripts/test_release.py")), "maintenance")

    def test_retired_manifest_can_only_be_removed(self):
        old = "repositories.json"
        removed = {"filename": old, "status": "removed"}
        state = snapshot(pull("ci/maintenance"), REPO, files=[removed, *files("CONTRIBUTING.md")])
        self.assertEqual(state["lane"], "maintenance")
        self.assertTrue(state["policy"])
        for change in (dict(removed, status="added"), dict(removed, status="modified"),
                       dict(removed, status="renamed", previous_filename="README.md"),
                       dict(removed, status="renamed", previous_filename=old, filename="README.md")):
            self.assertFalse(maintenance_only([change]))

    def test_runtime_dependencies_and_licenses_still_require_version_branch(self):
        for path in ("modules/ui/core/src/commonMain/kotlin/Example.kt", "demo/src/main/AndroidManifest.xml",
                     "modules/ui/core/build.gradle.kts", "gradle/libs.versions.toml", "build.gradle.kts",
                     "settings.gradle.kts", "gradle.properties", "LICENSE", "licenses/Apache-2.0.txt",
                     "scripts/../modules/Example.kt", "modules/ui/core/src/commonTest/../../commonMain/a.kt",
                     "modules/ui/core/src/commonMain/test/Example.kt"):
            with self.subTest(path=path):
                self.assertFalse(maintenance_only(files(path)))
                with self.assertRaises(ValueError):
                    snapshot(pull("ci/maintenance"), REPO, files=files("README.md", path))
        rename = [{"filename": "modules/ui/core/src/commonTest/kotlin/Example.kt", "status": "renamed",
                   "previous_filename": "modules/ui/core/src/commonMain/kotlin/Example.kt"}]
        self.assertFalse(maintenance_only(rename))
        self.assertEqual(snapshot(pull("ci/maintenance", "release/1.2.0"), REPO,
                                  files=files("scripts/test_release.py"))["lane"], "full")


class MaintenanceGitTests(unittest.TestCase):
    setUp = documentation_tests.DocumentationGitTests.setUp
    tearDown = documentation_tests.DocumentationGitTests.tearDown
    git = documentation_tests.DocumentationGitTests.git
    commit = documentation_tests.DocumentationGitTests.commit

    def test_actual_test_changes_are_allowed_but_hidden_runtime_changes_are_not(self):
        tests = Path("modules/ui/core/src/commonTest/kotlin")
        tests.mkdir(parents=True)
        (tests / "ExampleTest.kt").write_text("// 虚构测试\n")
        head = self.commit("test(mobile): cover the example behavior")
        self.assertTrue(git_maintenance_only(self.base, head))
        runtime = Path("modules/ui/core/src/commonMain/kotlin")
        runtime.mkdir(parents=True)
        (runtime / "Example.kt").write_text("val example = 1\n")
        self.commit("feat(mobile): add an example implementation")
        (runtime / "Example.kt").unlink()
        head = self.commit("revert(mobile): remove the example implementation")
        self.assertFalse(git_maintenance_only(self.base, head))

    def test_configuration_symlink_is_not_a_maintenance_exception(self):
        Path(".editorconfig").symlink_to("README.md")
        head = self.commit("chore(mobile): configure the example editor")
        self.assertFalse(git_maintenance_only(self.base, head))
