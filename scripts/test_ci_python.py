"""验证可信门禁同时执行候选 Python 测试，并在失败时阻止后续构建。"""
import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest


class CandidatePythonTests(unittest.TestCase):
    def run_fixture(self, failing_candidate=False, invalid_candidate=False, quick=False):
        with tempfile.TemporaryDirectory() as directory:
            roots = {name: Path(directory) / name for name in ("trusted", "candidate")}
            for name, root in roots.items():
                for subdir in ("scripts", ".github/scripts", "site"):
                    (root / subdir).mkdir(parents=True)
                (root / "scripts/test_example.py").write_text(
                    "import unittest\nclass Example(unittest.TestCase):\n"
                    f"    def test_example(self):\n        print('{name} test executed')\n"
                    f"        self.assertTrue({not (failing_candidate and name == 'candidate')!r})\n")
            trusted, candidate = roots["trusted"], roots["candidate"]
            for root in roots.values():
                shutil.copyfile(root / "scripts/test_example.py", root / ".github/scripts/test_example.py")
            shutil.copyfile(Path(__file__).with_name("ci.sh"), trusted / "scripts/ci.sh")
            (trusted / ".github/scripts/public_tree.py").write_text("pass\n")
            (candidate / "gradlew").write_text("#!/bin/sh\nprintf 'build reached\\n'\nexit 42\n")
            (candidate / "gradlew").chmod(0o755)
            if invalid_candidate:
                (candidate / "scripts/unimported.py").write_text("def broken(\n")
            command = ["bash", str(trusted / "scripts/ci.sh")]
            environment = {**os.environ, "TRUSTED_CHECKS_ROOT": str(trusted)}
            if quick:
                command.append("--quick")
                environment["GATE_SNAPSHOT"] = '{"base":"example"}'
                environment["PATH"] = str(trusted) + os.pathsep + environment["PATH"]
                (trusted / ".github/scripts/source_review.py").write_text("print('review reached')\n")
                for tool in ("npm", "git"):
                    (trusted / tool).write_text('#!/bin/sh\necho "$@" >&2\n')
                    (trusted / tool).chmod(0o755)
            return subprocess.run(command, cwd=candidate,
                env=environment,
                text=True, stdout=subprocess.PIPE, stderr=subprocess.STDOUT)

    def test_quick_gate_checks_both_policies_and_the_lockfile_without_gradle(self):
        result = self.run_fixture(quick=True)
        self.assertEqual(result.returncode, 0, result.stdout)
        self.assertIn("trusted test executed", result.stdout)
        self.assertIn("candidate test executed", result.stdout)
        self.assertIn("review reached", result.stdout)
        self.assertIn("--offline --dry-run", result.stdout)
        self.assertIn("diff --exit-code HEAD -- site/package.json site/package-lock.json", result.stdout)
        self.assertNotIn("build reached", result.stdout)

    def test_both_trusted_and_candidate_tests_run_before_build(self):
        result = self.run_fixture()
        self.assertEqual(result.returncode, 42, result.stdout)
        self.assertIn("trusted test executed", result.stdout)
        self.assertIn("candidate test executed", result.stdout)
        self.assertIn("build reached", result.stdout)

    def test_candidate_failure_blocks_build(self):
        result = self.run_fixture(failing_candidate=True)
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("trusted test executed", result.stdout)
        self.assertIn("candidate test executed", result.stdout)
        self.assertNotIn("build reached", result.stdout)

    def test_unimported_candidate_syntax_error_blocks_build(self):
        result = self.run_fixture(invalid_candidate=True)
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("SyntaxError", result.stdout)
        self.assertNotIn("build reached", result.stdout)


if __name__ == "__main__":
    unittest.main()
