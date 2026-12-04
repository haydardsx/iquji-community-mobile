"""验证发行路由、不可变版本与 Central 中断恢复。"""
import copy
import hashlib
from io import BytesIO
import json
from pathlib import Path
import tempfile
from zipfile import ZipFile
import unittest
from unittest.mock import patch
from central_publish import next_action, publish as publish_central
from release_state import demo_inputs_changed, release_context, validate_release, read_state, state_body, version_code, save_state
from restore_release import restore
from tag_release import tag_release


class ReleaseTests(unittest.TestCase):
    def setUp(self):
        self.context = {"version": "1.2.3", "commit": "a" * 40, "pull_request": 42, "version_code": 1002003}
        self.repository = "example/mobile"
        self.pr = {"merged_at": "2026-01-01T00:00:00Z", "merge_commit_sha": "a" * 40,
                   "base": {"ref": "main", "repo": {"full_name": self.repository}},
                   "head": {"ref": "release/1.2.3", "repo": {"full_name": self.repository}}}

    def test_only_matching_release_merge_can_publish(self):
        self.assertTrue(validate_release(self.pr, self.repository, "a" * 40, "1.2.3"))
        for path, bad in (("head", "feat/example"), ("base", "release/1.2.3")):
            pr = copy.deepcopy(self.pr)
            pr[path]["ref"] = bad
            self.assertFalse(validate_release(pr, self.repository, "a" * 40, "1.2.3"))
        for change in ({"merged_at": None}, {"merge_commit_sha": "b" * 40}):
            self.assertFalse(validate_release({**self.pr, **change}, self.repository, "a" * 40, "1.2.3"))
        pr = copy.deepcopy(self.pr)
        pr["head"]["repo"]["full_name"] = "example/fork"
        self.assertFalse(validate_release(pr, self.repository, "a" * 40, "1.2.3"))

    def test_unknown_upload_never_reuploads(self):
        with self.assertRaisesRegex(ValueError, "unknown"):
            next_action({**self.context, "central_phase": "uploading"}, "a" * 40)
        self.assertEqual(next_action({**self.context, "central_phase": "deployed"}, "a" * 40), "deployed")
        self.assertEqual(next_action({**self.context, "central_phase": "published"}, "a" * 40), "published")
        with self.assertRaisesRegex(ValueError, "cannot change"):
            next_action({**self.context, "central_phase": "published"}, "b" * 40)

    def test_release_state_preserves_identity(self):
        state = {**self.context, "central_phase": "deployed", "deployment": "example"}
        self.assertEqual(read_state(state_body(state)), state)
        with self.assertRaisesRegex(ValueError, "no recoverable"):
            read_state("Unrelated release")

    def test_native_demo_ignores_docs_tests_and_only_release_version(self):
        before = '[versions]\nmobile = "1.2.2"\nkotlin = "2.3.0"\n'
        after = '[versions]\nmobile = "1.2.3"\nkotlin = "2.3.0"\n'
        changes = b"demo/README.md\0demo/shared/src/commonTest/Example.kt\0site/docs/index.md\0gradle/libs.versions.toml\0"
        with patch("release_state.subprocess.check_output", side_effect=[changes, before, after]):
            self.assertFalse(demo_inputs_changed("base", "head"))
        with patch("release_state.subprocess.check_output", return_value=b"demo/src/main/Example.kt\0"):
            self.assertTrue(demo_inputs_changed("base", "head"))
        with patch("release_state.subprocess.check_output", side_effect=[changes, before, after.replace("2.3.0", "2.3.1")]):
            self.assertTrue(demo_inputs_changed("base", "head"))

    def test_reserved_demo_decision_is_used_even_if_another_release_completes(self):
        prior = {**self.context, "notes": "Changes", "demo_changed": False, "previous_demo_tag": "v1.2.1"}
        release = {"tag_name": "v1.2.3", "body": state_body(prior)}
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            (root / "gradle").mkdir()
            (root / "gradle/libs.versions.toml").write_text('[versions]\nmobile = "1.2.3"\n')
            with patch("release_state.pages", side_effect=[[{"number": 42}], [release]]), \
                    patch("release_state.github", return_value={**self.pr, "number": 42}), \
                    patch("release_state.subprocess.run") as git, \
                    patch("release_state.demo_release_baseline") as baseline:
                git.return_value.returncode = 0
                self.assertEqual(release_context(self.repository, self.context["commit"], root), prior)
                baseline.assert_not_called()

    def test_android_version_code_is_monotonic_across_release_levels(self):
        versions = ("0.2.1", "0.2.999", "0.3.0", "0.999.999", "1.0.0", "2099.999.999")
        codes = [version_code(value) for value in versions]
        self.assertEqual(codes, sorted(set(codes)))
        self.assertLess(codes[-1], 2_100_000_000)
        for version in ("0.0.0", "0.1000.0", "0.0.1000", "2100.0.0"):
            with self.subTest(version=version), self.assertRaises(ValueError):
                version_code(version)

    def test_published_release_never_returns_to_draft(self):
        state = {**self.context, "central_phase": "published", "demo_complete": True}
        with patch("release_state.github") as api:
            save_state(self.repository, {"id": 17, "draft": False}, state)
        self.assertFalse(api.call_args.args[2]["draft"])

    def test_central_resume_polls_original_deployment_without_upload(self):
        deployment = "11111111-1111-4111-8111-111111111111"
        state = {**self.context, "central_phase": "deployed", "deployment": deployment}
        response = json.dumps({"deploymentId": deployment, "deploymentState": "PUBLISHED"})
        with patch("central_publish.ensure_release", return_value=({"id": 17}, state)), \
                patch("central_publish.portal", return_value=response) as portal, \
                patch("central_publish.save_state") as save:
            publish_central(self.repository, self.context, Path("absent-bundle.zip"))
        self.assertEqual(portal.call_count, 1)
        self.assertTrue(portal.call_args.args[0].startswith("/status?"))
        self.assertEqual(save.call_args.args[2]["central_phase"], "published")

    def test_published_central_retry_does_not_require_original_upload_archive(self):
        state = {**self.context, "central_phase": "published"}
        with patch("central_publish.ensure_release", return_value=({"id": 17}, state)), \
                patch("central_publish.portal") as portal:
            publish_central(self.repository, self.context, Path("absent-bundle.zip"))
            portal.assert_not_called()

    def test_central_unknown_upload_blocks_network_retry(self):
        state = {**self.context, "central_phase": "uploading"}
        with patch("central_publish.ensure_release", return_value=({"id": 17}, state)), \
                patch("central_publish.portal") as portal:
            with self.assertRaisesRegex(ValueError, "unknown"):
                publish_central(self.repository, self.context, Path("absent-bundle.zip"))
            portal.assert_not_called()

    def original_artifact(self):
        files = {"demo.apk": b"example APK", "demo-ios.zip": b"example framework"}
        manifest = {**self.context, "files": {name: hashlib.sha256(data).hexdigest()
                                             for name, data in files.items()}}
        files["release-manifest.json"] = json.dumps(manifest).encode()
        files["central.zip"] = b"example Central bundle"
        data = BytesIO()
        with ZipFile(data, "w") as archive:
            for name, content in files.items():
                archive.writestr(name, content)
        state = {**self.context, "central_phase": "deployed", "demo_complete": False,
                 "signed_artifact": {"id": 101, "run_id": 202, "manifest": manifest,
                                     "central_sha256": hashlib.sha256(files["central.zip"]).hexdigest()}}
        return files, manifest, state, data.getvalue()

    def test_first_signing_has_nothing_to_restore(self):
        with tempfile.TemporaryDirectory() as directory, \
                patch("restore_release.pages", return_value=[]), \
                patch("restore_release.subprocess.check_output") as download:
            self.assertFalse(restore(self.repository, self.context, Path(directory) / "output"))
            download.assert_not_called()

    def test_partial_release_restores_original_signed_bytes(self):
        files, _, state, archive = self.original_artifact()
        release = {"tag_name": "v1.2.3", "body": state_body(state)}
        with tempfile.TemporaryDirectory() as directory, \
                patch("restore_release.pages", return_value=[release]), \
                patch("restore_release.github", return_value={"expired": False, "workflow_run": {"id": 202}}), \
                patch("restore_release.subprocess.check_output", return_value=archive):
            output = Path(directory) / "output"
            self.assertTrue(restore(self.repository, self.context, output))
            self.assertEqual({path.name: path.read_bytes() for path in output.iterdir()}, files)

    def test_expired_or_foreign_artifact_never_silently_resigns(self):
        _, _, state, _ = self.original_artifact()
        release = {"tag_name": "v1.2.3", "body": state_body(state)}
        for artifact in ({"expired": True, "workflow_run": {"id": 202}},
                         {"expired": False, "workflow_run": {"id": 303}}):
            with self.subTest(artifact=artifact), tempfile.TemporaryDirectory() as directory, \
                    patch("restore_release.pages", return_value=[release]), \
                    patch("restore_release.github", return_value=artifact), \
                    patch("restore_release.subprocess.check_output") as download:
                with self.assertRaisesRegex(ValueError, "unavailable"):
                    restore(self.repository, self.context, Path(directory) / "output")
                download.assert_not_called()

    def test_changed_manifest_or_archive_is_rejected_on_restore(self):
        _, _, state, archive = self.original_artifact()
        state["signed_artifact"]["central_sha256"] = "0" * 64
        release = {"tag_name": "v1.2.3", "body": state_body(state)}
        with tempfile.TemporaryDirectory() as directory, \
                patch("restore_release.pages", return_value=[release]), \
                patch("restore_release.github", return_value={"expired": False, "workflow_run": {"id": 202}}), \
                patch("restore_release.subprocess.check_output", return_value=archive):
            with self.assertRaisesRegex(ValueError, "Central bundle checksum"):
                restore(self.repository, self.context, Path(directory) / "output")

    def test_artifact_path_traversal_is_rejected(self):
        _, _, state, _ = self.original_artifact()
        data = BytesIO()
        with ZipFile(data, "w") as archive:
            archive.writestr("../outside.txt", "example")
        release = {"tag_name": "v1.2.3", "body": state_body(state)}
        with tempfile.TemporaryDirectory() as directory, \
                patch("restore_release.pages", return_value=[release]), \
                patch("restore_release.github", return_value={"expired": False, "workflow_run": {"id": 202}}), \
                patch("restore_release.subprocess.check_output", return_value=data.getvalue()):
            with self.assertRaisesRegex(ValueError, "Unexpected signed artifact entry"):
                restore(self.repository, self.context, Path(directory) / "output")
            self.assertFalse((Path(directory) / "outside.txt").exists())

    def test_completed_release_restores_assets_without_actions_retention(self):
        files, manifest, state, _ = self.original_artifact()
        state.update(demo_complete=True, demo_manifest=manifest)
        release = {"tag_name": "v1.2.3", "body": state_body(state)}
        with tempfile.TemporaryDirectory() as directory:
            output = Path(directory) / "output"
            def download(*_args, **_kwargs):
                for name, content in files.items():
                    if name != "central.zip":
                        (output / name).write_bytes(content)
            with patch("restore_release.pages", return_value=[release]), \
                    patch("restore_release.subprocess.run", side_effect=download), \
                    patch("restore_release.github") as api:
                self.assertTrue(restore(self.repository, self.context, output))
                api.assert_not_called()
                self.assertFalse((output / "central.zip").exists())

    def test_tag_retry_does_not_write_or_move(self):
        for sha in ("a" * 40, "b" * 40):
            with self.subTest(sha=sha), patch("tag_release.github") as api:
                api.return_value = [{"ref": "refs/tags/v1.2.3", "object": {"type": "commit", "sha": sha}}]
                if sha == "a" * 40:
                    tag_release(self.repository, self.context)
                else:
                    with self.assertRaisesRegex(ValueError, "Refusing"):
                        tag_release(self.repository, self.context)
                self.assertEqual(api.call_count, 1)


if __name__ == "__main__":
    unittest.main()
