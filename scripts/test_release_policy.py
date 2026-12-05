"""验证独立 demo 发布决策、变更说明与无 demo 发行的恢复边界。"""
import hashlib
import json
from pathlib import Path
import subprocess
import tempfile
import unittest
from unittest.mock import patch

from publish_demo import publish
from release_state import (changelog_section, context_matches, demo_baseline, demo_changed,
                           demo_runtime_path, read_state, release_context, state_body)
from restore_release import restore
from sign_release import release_manifest, write_release_metadata


class ReleasePolicyTests(unittest.TestCase):
    def setUp(self):
        self.temporary = tempfile.TemporaryDirectory()
        self.addCleanup(self.temporary.cleanup)
        self.root = Path(self.temporary.name)
        self.git("init", "-b", "main")
        self.git("config", "user.name", "IQuji Community")
        self.git("config", "user.email", "community@iqu.lol")
        self.write("gradle/libs.versions.toml", '[versions]\nmobile = "1.2.3"\nkotlin = "2.0.0"\n')
        self.write("modules/ui/core/src/commonMain/kotlin/Example.kt", "class Example\n")
        for filename, note in (("CHANGELOG.md", "- Add an example component."),
                               ("CHANGELOG.zh-CN.md", "- 添加示例组件。")):
            self.write(filename, "# Changelog\n\n## [Unreleased]\n\nPending.\n\n## [1.2.3]\n\n" + note + "\n")
        self.base = self.commit()
        self.repository = "example/mobile"

    def git(self, *args):
        return subprocess.check_output(["git", "-C", str(self.root), *args], text=True,
                                       stderr=subprocess.DEVNULL).strip()

    def write(self, name, content):
        path = self.root / name
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(content)

    def commit(self):
        self.git("add", ".")
        self.git("commit", "--allow-empty", "-m", "chore(mobile): update the example")
        sha = self.git("rev-parse", "HEAD")
        self.git("update-ref", "refs/remotes/origin/main", sha)
        return sha

    def release(self, sha, version="1.2.2", **changes):
        state = {"version": version, "commit": sha, "central_phase": "published", "demo_complete": True,
                 **changes}
        return {"tag_name": "v" + version, "draft": False, "prerelease": False, "body": state_body(state)}

    def context(self, sha, releases=(), version="1.2.3", source=None):
        pr = {"number": 42, "merged_at": "2026-01-01T00:00:00Z", "merge_commit_sha": sha,
              "base": {"ref": "main", "repo": {"full_name": self.repository}},
              "head": {"ref": source or f"release/{version}", "repo": {"full_name": self.repository}}}
        def lists(route):
            return [{"number": 42}] if route.endswith("/pulls") else releases
        with patch("release_state.pages", side_effect=lists), patch("release_state.github", return_value=pr):
            return release_context(self.repository, sha, self.root)

    def test_docs_site_and_tests_do_not_trigger_demo(self):
        for name in ("docs/guide.md", "site/docs/en/index.mdx", "CHANGELOG.md", "gradle/README.md", "modules/ui/core/README.md",
                     "modules/ui/core/src/commonTest/kotlin/ExampleTest.kt", "demo/docs/guide.md"):
            with self.subTest(path=name):
                self.assertFalse(demo_runtime_path(name))
        self.write("site/docs/en/example.mdx", "# Example\n")
        self.assertFalse(demo_changed(self.root, self.base, self.commit()))

    def test_runtime_resources_and_build_inputs_trigger_demo(self):
        for name in ("demo/src/main/AndroidManifest.xml", "demo/shared/src/commonMain/resources/icon.png",
                     "demo/shared/src/commonMain/resources/docs/help.md", "demo/src/main/assets/help.md",
                     "modules/ui/core/src/commonMain/kotlin/Example.kt", "modules/ui/core/build.gradle.kts",
                     "build.gradle.kts", "settings.gradle.kts", "gradle.properties", "gradlew",
                     "gradle/wrapper/gradle-wrapper.properties", "build-logic/plugin.kt", "LICENSE"):
            with self.subTest(path=name):
                self.assertTrue(demo_runtime_path(name))
        self.write("modules/ui/core/src/commonMain/kotlin/Example.kt", "class ChangedExample\n")
        self.assertTrue(demo_changed(self.root, self.base, self.commit()))

    def test_unicode_and_newline_resource_names_are_not_hidden_by_git_quoting(self):
        self.write("demo/shared/src/commonMain/resources/示例\n帮助.md", "# Example bundled help\n")
        self.assertTrue(demo_changed(self.root, self.base, self.commit()))

    def test_catalog_ignores_only_mobile_version_and_formatting(self):
        self.write("gradle/libs.versions.toml", '# Example\n[versions]\nkotlin = "2.0.0"\nmobile = "1.2.4"\n')
        bumped = self.commit()
        self.assertFalse(demo_changed(self.root, self.base, bumped))
        self.write("gradle/libs.versions.toml", '[versions]\nmobile = "1.2.4"\nkotlin = "2.0.1"\n')
        self.assertTrue(demo_changed(self.root, bumped, self.commit()))

    def test_removing_runtime_code_still_triggers_demo(self):
        (self.root / "modules/ui/core/src/commonMain/kotlin/Example.kt").unlink()
        self.write("docs/Example.kt.md", "class Example\n")
        self.assertTrue(demo_changed(self.root, self.base, self.commit()))

    def test_baseline_is_nearest_successful_demo_not_latest_library_release(self):
        newer = self.commit()
        latest = self.commit()
        releases = [self.release(self.base), self.release(newer, "1.2.3", demo_required=False, demo_complete=False),
                    self.release(latest, "1.2.4", central_phase="deployed")]
        self.assertEqual(demo_baseline(releases, self.root, latest), self.base)
        releases.append(self.release(newer, "1.2.3"))
        self.assertEqual(demo_baseline(releases, self.root, latest), newer)

    def test_first_demo_and_first_public_version_are_always_required(self):
        self.assertTrue(self.context(self.base)["demo_required"])
        self.write("gradle/libs.versions.toml", '[versions]\nmobile = "0.2.1"\nkotlin = "2.0.0"\n')
        for filename in ("CHANGELOG.md", "CHANGELOG.zh-CN.md"):
            self.write(filename, (self.root / filename).read_text().replace("1.2.3", "0.2.1"))
        sha = self.commit()
        self.assertTrue(self.context(sha, [self.release(self.base)], "0.2.1")["demo_required"])

    def test_prepublic_versions_are_rejected_before_release_recovery(self):
        for version in ("0.0.1", "0.1.999", "0.2.0"):
            with self.subTest(version=version):
                self.write("gradle/libs.versions.toml", f'[versions]\nmobile = "{version}"\n')
                with patch("release_state.pages") as lists, patch("release_state.github") as api:
                    with self.assertRaisesRegex(ValueError, "first public release 0.2.1"):
                        release_context(self.repository, self.base, self.root)
                lists.assert_not_called()
                api.assert_not_called()

    def test_version_only_release_publishes_library_without_demo(self):
        self.write("gradle/libs.versions.toml", '[versions]\nmobile = "1.2.3"\nkotlin = "2.0.0"\n# formatting\n')
        sha = self.commit()
        result = self.context(sha, [self.release(self.base)])
        self.assertFalse(result["demo_required"])
        self.assertEqual(result["demo_baseline"], self.base)
        self.assertEqual(result["demo_release_tag"], "v1.2.2")
        self.assertIn("/releases/tag/v1.2.2", state_body(result))
        self.assertIn("Add an example", result["release_notes_en"])
        self.assertIn("添加示例", result["release_notes_zh"])

    def test_decision_compares_with_last_demo_across_library_only_releases(self):
        self.write("modules/ui/core/src/commonMain/kotlin/Example.kt", "class ChangedExample\n")
        library_commit = self.commit()
        self.write("docs/guide.md", "# Example documentation\n")
        current = self.commit()
        releases = [self.release(self.base, "1.2.1"),
                    self.release(library_commit, "1.2.2", demo_complete=False, demo_required=False)]
        result = self.context(current, releases)
        self.assertTrue(result["demo_required"])
        self.assertEqual(result["demo_baseline"], self.base)

    def test_nonrelease_main_merge_never_creates_release_context(self):
        for branch in ("docs/example", "feat/example", "fix/example"):
            with self.subTest(branch=branch):
                self.assertIsNone(self.context(self.base, source=branch))

    def test_retry_uses_reserved_decision_and_notes(self):
        context = self.context(self.base)
        context.update(demo_required=False, demo_baseline="b" * 40, release_notes_en="Original release notes")
        state = {**context, "central_phase": "deployed", "demo_complete": False}
        release = {"tag_name": "v1.2.3", "body": state_body(state)}
        with patch("release_state.demo_changed", side_effect=AssertionError("must not recompute")):
            self.assertEqual(self.context(self.base, [release]), context)
        state["commit"] = "c" * 40
        with self.assertRaisesRegex(ValueError, "another source"):
            self.context(self.base, [{**release, "body": state_body(state)}])

    def test_untagged_retry_keeps_original_decision_and_notes(self):
        context = self.context(self.base)
        context.update(demo_required=False, demo_baseline="b" * 40, release_notes_en="Original release notes")
        state = {**context, "central_phase": "deployed", "demo_complete": False}
        release = {"tag_name": "untagged-example", "name": "v1.2.3", "draft": True, "body": state_body(state)}
        with patch("release_state.demo_changed", side_effect=AssertionError("must not recompute")):
            self.assertEqual(self.context(self.base, [release]), context)

    def test_exact_version_notes_exclude_unreleased_and_other_versions(self):
        self.write("CHANGELOG.md", "## [Unreleased]\n\nPending\n\n## [1.2.3] - 2026-01-01\n\n### Fixed\n\n- Fix example.\n\n## [1.2.2]\n\nOlder\n")
        notes = changelog_section(self.root, "CHANGELOG.md", "1.2.3")
        self.assertEqual(notes, "### Fixed\n\n- Fix example.")
        with self.assertRaisesRegex(ValueError, "must describe"):
            changelog_section(self.root, "CHANGELOG.md", "1.2.30")
        body = state_body({"version": "1.2.3", "commit": self.base, "demo_required": False,
                           "release_notes_en": notes, "release_notes_zh": "- 修复示例。"})
        self.assertIn("## English\n\n### Fixed", body)
        self.assertIn("## 简体中文\n\n- 修复示例。", body)
        self.assertIn("without new demo downloads", body)

    def test_old_context_keeps_required_demo_default(self):
        old = {"version": "1.2.3", "commit": self.base}
        self.assertTrue(context_matches(old, {**old, "demo_required": True, "demo_baseline": None}))
        self.assertFalse(context_matches(old, {**old, "demo_required": False}))

    def test_release_notes_state_example_cannot_replace_the_final_state(self):
        state = {"version": "1.2.3", "commit": self.base,
                 "release_notes_en": "Example: <!-- mobile-release-state\n{}\n-->",
                 "release_notes_zh": "状态格式示例。"}
        self.assertEqual(read_state(state_body(state)), state)
        with self.assertRaisesRegex(ValueError, "no recoverable"):
            read_state(state_body(state) + "\nUnrelated appended text")

    def test_manifest_lists_demo_files_only_when_required(self):
        context = {"version": "1.2.3", "commit": self.base}
        self.write("community-mobile-demo-1.2.3.apk", "example APK")
        self.write("community-mobile-demo-1.2.3-ios-simulator-arm64.zip", "example framework")
        self.write("central.zip", "example Central bundle")
        self.assertEqual(len(release_manifest(self.root, context)["files"]), 2)
        self.assertEqual(release_manifest(self.root, {**context, "demo_required": False})["files"], {})

    def test_no_demo_release_finalizes_after_central_and_uploads_only_metadata(self):
        context = {"version": "1.2.3", "commit": self.base, "demo_required": False}
        manifest = {**context, "files": {}}
        self.write("release-manifest.json", json.dumps(manifest))
        self.write("SHA256SUMS", "")
        state = {**context, "central_phase": "published", "demo_complete": False}
        with patch("publish_demo.github", return_value={"object": {"type": "commit", "sha": self.base}}), \
                patch("publish_demo.ensure_release", return_value=({"id": 17, "assets": []}, state)), \
                patch("publish_demo.save_state") as save, patch("publish_demo.subprocess.run") as upload:
            publish(self.repository, context, self.root)
        names = [Path(call.args[0][4]).name for call in upload.call_args_list]
        self.assertEqual(names, ["release-manifest.json", "SHA256SUMS"])
        self.assertTrue(state["release_complete"])
        self.assertFalse(state["demo_complete"])
        self.assertTrue(save.call_args.kwargs["complete"])

    def test_metadata_only_release_checksums_the_manifest(self):
        context = {"version": "1.2.3", "commit": self.base, "demo_required": False}
        write_release_metadata(self.root, context)
        manifest = self.root / "release-manifest.json"
        self.assertEqual((self.root / "SHA256SUMS").read_text(),
                         hashlib.sha256(manifest.read_bytes()).hexdigest() + "  release-manifest.json\n")

    def test_no_demo_decision_rejects_nonempty_binary_manifest(self):
        context = {"version": "1.2.3", "commit": self.base, "demo_required": False}
        self.write("release-manifest.json", json.dumps({**context, "files": {"demo.apk": "0" * 64}}))
        state = {**context, "central_phase": "published"}
        with patch("publish_demo.github", return_value={"object": {"type": "commit", "sha": self.base}}), \
                patch("publish_demo.ensure_release", return_value=({"id": 17, "assets": []}, state)), \
                patch("publish_demo.subprocess.run") as upload:
            with self.assertRaisesRegex(ValueError, "must not publish"):
                publish(self.repository, context, self.root)
            upload.assert_not_called()

    def test_completed_no_demo_release_restores_without_original_bundle(self):
        context = {"version": "1.2.3", "commit": self.base, "demo_required": False}
        manifest = {**context, "files": {}}
        state = {**context, "central_phase": "published", "demo_complete": False,
                 "release_complete": True, "release_manifest": manifest}
        release = {"tag_name": "v1.2.3", "body": state_body(state)}
        output = self.root / "restored"
        def download(*_args, **_kwargs):
            (output / "release-manifest.json").write_text(json.dumps(manifest))
            (output / "SHA256SUMS").write_text("")
        with patch("restore_release.pages", return_value=[release]), \
                patch("restore_release.subprocess.run", side_effect=download), \
                patch("restore_release.github") as api:
            self.assertTrue(restore(self.repository, context, output))
            api.assert_not_called()
            self.assertFalse((output / "central.zip").exists())


if __name__ == "__main__":
    unittest.main()
