"""用虚构 PR 验证公开门禁和分支保护的边界。"""
import os
from pathlib import Path
import subprocess
import tempfile
import unittest
from unittest.mock import patch

from conventions import commits, message, route
from configure_github import configuration
from gate_policy import description, maintenance, may_delete, policy_changed, snapshot, unchanged, verified_statuses

REPO = "example/mobile"
HEAD = "a" * 40
BASE = "b" * 40


def pull():
    return {"number": 4, "state": "open", "draft": False, "merged": False,
            "title": "feat(mobile): add a component",
            "head": {"ref": "feat/add-component", "sha": HEAD, "repo": {"full_name": REPO}},
            "base": {"ref": "release/0.2.1", "sha": BASE}}


def statuses(pr):
    return [{"context": context, "state": "success", "description": description(pr),
             "creator": {"login": "sample-gate[bot]", "type": "Bot"},
             "target_url": "https://github.com/example/mobile/actions/runs/123"}
            for context in ("mobile/candidate", "mobile/integration")]


def run(_):
    return {"event": "workflow_dispatch", "head_branch": "main",
            "path": ".github/workflows/gate.yml", "conclusion": "success"}


class GatePolicyTests(unittest.TestCase):
    def test_english_commit_body_is_required(self):
        message("fix(mobile): correct the border\n\nPreserve the current API.")
        for value in ("fix(mobile): 修复边框", "fix(mobile): fix border\n\n修复边框", "fix: update", "fix(web): update"):
            with self.subTest(value=value), self.assertRaises(ValueError):
                message(value)

    def test_every_contribution_targets_a_release(self):
        for kind in ("feat", "fix", "docs", "ci", "chore"):
            route(f"{kind}/example", "release/0.2.1")
            with self.assertRaises(ValueError):
                route(f"{kind}/example", "main")
        route("release/0.2.1", "main")
        with self.assertRaises(ValueError):
            route("release/0.2.1", "main", same_repository=False)
        with self.assertRaises(ValueError):
            route("release/0.2.1", "main", sealed=True)
        with self.assertRaises(ValueError):
            route("fix/example", "release/0.2.1", sealed=True)

    def test_base_source_and_title_changes_invalidate_snapshot(self):
        original = snapshot(pull(), REPO)
        for key in ("head", "base", "title", "target"):
            changed = dict(original, **{key: "changed"})
            with self.subTest(key=key), self.assertRaises(ValueError):
                unchanged(original, changed)

    def test_maintenance_diff_excludes_library_and_dependency_changes(self):
        def entry(name, mode=b"100644"):
            return b":000000 " + mode + b" 0000000 1234567 A\0" + name + b"\0"
        for diff, allowed in (
            (entry(b"site/docs/index.md"), True),
            (entry(b"site/showcase/src/Example.kt"), True),
            (entry(b"site/package-lock.json"), False),
            (entry(b".github/workflows/pages.yml"), True),
            (entry(b"README.md", b"120000"), False),
            (entry(b"README.md") + entry(b"modules/ui/widgets/src/MyComponent.kt"), False),
            (entry(b"gradle/libs.versions.toml"), False),
        ):
            with self.subTest(diff=diff), patch("gate_policy.subprocess.check_output", return_value=diff):
                self.assertEqual(maintenance(BASE, HEAD), allowed)

    def test_status_is_bound_to_app_pr_base_and_trusted_run(self):
        pr = snapshot(pull(), REPO)
        verified_statuses(statuses(pr), pr, "sample-gate[bot]", run, REPO)
        mutations = [
            ("state", "failure"), ("description", "another PR"),
            ("creator", {"login": "github-actions[bot]", "type": "Bot"}),
            ("target_url", "https://example.org/actions/runs/123"),
        ]
        for key, value in mutations:
            forged = statuses(pr)
            forged[0][key] = value
            with self.subTest(key=key), self.assertRaises(ValueError):
                verified_statuses(forged, pr, "sample-gate[bot]", run, REPO)
        with self.assertRaises(ValueError):
            verified_statuses(statuses(pr), dict(pr, number="5"), "sample-gate[bot]", run, REPO)
        with self.assertRaises(ValueError):
            verified_statuses(statuses(pr), pr, "sample-gate[bot]",
                              lambda _: dict(run(None), head_branch="feat/forgery"), REPO)
        with self.assertRaises(ValueError):
            verified_statuses(statuses(pr), pr, "sample-gate[bot]",
                              lambda _: dict(run(None), conclusion="failure"), REPO)

    def test_policy_change_invalidates_previous_success(self):
        pr = snapshot(pull(), REPO)
        with self.assertRaises(ValueError):
            verified_statuses(statuses(pr), pr, "sample-gate[bot]",
                              lambda _: dict(run(None), head_sha="c" * 40), REPO, BASE)

    def test_newer_failure_cannot_reuse_old_success(self):
        pr = snapshot(pull(), REPO)
        stale = statuses(pr)
        newest = dict(stale[0], state="failure")
        with self.assertRaises(ValueError):
            verified_statuses([newest] + stale, pr, "sample-gate[bot]", run, REPO)

    def test_cleanup_is_selective_and_checks_source_sha(self):
        pr = pull()
        self.assertFalse(may_delete(pr, REPO, HEAD))
        pr["merged"] = True
        self.assertTrue(may_delete(pr, REPO, HEAD))
        self.assertFalse(may_delete(pr, REPO, "c" * 40))
        pr["head"]["ref"] = "release/0.2.1"
        self.assertFalse(may_delete(pr, REPO, HEAD))
        pr["head"]["ref"] = "main"
        self.assertFalse(may_delete(pr, REPO, HEAD))

    def test_policy_files_require_owner_approval(self):
        self.assertTrue(policy_changed(["scripts/ci.sh"]))
        self.assertTrue(policy_changed(["modules/ui/core/build.gradle.kts"]))
        self.assertTrue(policy_changed([".github/workflows/gate.yml"]))
        self.assertFalse(policy_changed(["modules/ui/core/Example.kt"]))

    def test_commit_range_reads_full_bodies_and_identity(self):
        with tempfile.TemporaryDirectory() as directory:
            def git(*args):
                return subprocess.check_output(["git", "-C", directory, *args], text=True,
                                               stderr=subprocess.DEVNULL).strip()
            git("init", "-b", "main")
            git("config", "user.name", "IQuji Community")
            git("config", "user.email", "community@iqu.lol")
            git("commit", "--allow-empty", "-m", "chore(mobile): initialize the project")
            base = git("rev-parse", "HEAD")
            git("commit", "--allow-empty", "-m", "fix(mobile): fix the component")
            previous = Path.cwd()
            os.chdir(directory)
            try:
                commits(base)
                git("commit", "--allow-empty", "-m", "fix(mobile): fix another component", "-m", "修复示例")
                with self.assertRaises(ValueError):
                    commits(base)
            finally:
                os.chdir(previous)

    def test_source_sha_lease_preserves_new_commits(self):
        with tempfile.TemporaryDirectory() as directory:
            working, remote = Path(directory) / "working", Path(directory) / "remote.git"
            def command(*args):
                return subprocess.run(["git", *map(str, args)], text=True, capture_output=True)
            self.assertEqual(command("init", "--bare", remote).returncode, 0)
            self.assertEqual(command("init", "-b", "feat/example", working).returncode, 0)
            def git(*args):
                result = command("-C", working, *args)
                self.assertEqual(result.returncode, 0, result.stderr)
                return result.stdout.strip()
            git("config", "user.name", "IQuji Community")
            git("config", "user.email", "community@iqu.lol")
            git("commit", "--allow-empty", "-m", "feat(mobile): add an example")
            expected = git("rev-parse", "HEAD")
            git("push", remote, "HEAD")
            git("commit", "--allow-empty", "-m", "fix(mobile): update the example")
            current = git("rev-parse", "HEAD")
            git("push", remote, "HEAD")
            failed = command("-C", working, "push", f"--force-with-lease=refs/heads/feat/example:{expected}",
                             remote, ":refs/heads/feat/example")
            self.assertNotEqual(failed.returncode, 0)
            self.assertIn(current, git("ls-remote", remote, "refs/heads/feat/example"))
            git("push", f"--force-with-lease=refs/heads/feat/example:{current}", remote, ":refs/heads/feat/example")
            self.assertEqual(git("ls-remote", remote, "refs/heads/feat/example"), "")

    def test_rules_are_bound_to_app_and_never_allow_core_bypass(self):
        requests = configuration(1234, 5678)
        rules = [item["body"] for item in requests if item["path"] == "rulesets"]
        core = next(rule for rule in rules if rule["name"] == "Mobile protected branches")
        self.assertEqual(core["bypass_actors"], [])
        checks = next(rule["parameters"] for rule in core["rules"] if rule["type"] == "required_status_checks")
        self.assertTrue(checks["strict_required_status_checks_policy"])
        self.assertTrue(all(check["integration_id"] == 1234 for check in checks["required_status_checks"]))
        updates = next(rule for rule in rules if rule["name"] == "Mobile controlled updates")
        self.assertEqual(updates["bypass_actors"][0]["actor_id"], 1234)
        policies = [item["body"] for item in requests if item["path"].endswith("deployment-branch-policies")]
        self.assertTrue(all(item == {"name": "main", "type": "branch"} for item in policies))


if __name__ == "__main__":
    unittest.main()
