"""验证草稿标签丢失时复用唯一原始状态，阻止重复发行和重复上传。"""
import copy
import json
from pathlib import Path
import unittest
from unittest.mock import patch

from central_publish import publish
from release_state import ensure_release, matching_releases, recovery_snapshot, save_state, state_body
from restore_release import snapshot_state


class DraftRecoveryTests(unittest.TestCase):
    def setUp(self):
        self.repository = "example/mobile"
        self.context = {"version": "1.2.3", "commit": "a" * 40, "pull_request": 42,
                        "version_code": 1002003, "demo_required": True}
        self.deployment = "11111111-1111-4111-8111-111111111111"
        self.state = {**self.context, "central_phase": "deployed", "deployment": self.deployment,
                      "demo_complete": False, "signed_artifact": {"id": 101}}
        self.release = {"id": 17, "tag_name": "untagged-example", "name": "v1.2.3",
                        "target_commitish": self.context["commit"], "draft": True,
                        "body": state_body(self.state)}

    def api(self, route, method, data):
        self.assertEqual((route, method), (f"repos/{self.repository}/releases/17", "PATCH"))
        # 模拟补丁省略 tag_name 时，GitHub 把草稿变为 untagged 的实际行为。
        self.release.update(data)
        self.release["tag_name"] = data.get("tag_name", "untagged-example")
        return copy.deepcopy(self.release)

    def test_saving_state_keeps_stable_tag_source_name_and_draft(self):
        for complete in (False, True):
            with self.subTest(complete=complete), patch("release_state.github", side_effect=self.api) as api:
                saved = save_state(self.repository, self.release, self.state, complete=complete)
            data = api.call_args.args[2]
            self.assertEqual(data["tag_name"], "v1.2.3")
            self.assertEqual(data["target_commitish"], self.context["commit"])
            self.assertEqual(data["name"], "v1.2.3")
            self.assertEqual(saved["draft"], not complete)

    def test_recovering_untagged_draft_never_creates_a_second_release(self):
        with patch("release_state.pages", return_value=[self.release]), \
                patch("release_state.github", side_effect=self.api) as api:
            release, state = ensure_release(self.repository, self.context)
        self.assertEqual(release["id"], 17)
        self.assertEqual(release["tag_name"], "v1.2.3")
        self.assertEqual(state, self.state)
        self.assertEqual(api.call_count, 1)

    def test_central_retry_reuses_original_deployment_after_untagged_recovery(self):
        response = json.dumps({"deploymentId": self.deployment, "deploymentState": "PUBLISHED"})
        with patch("release_state.pages", return_value=[self.release]), \
                patch("release_state.github", side_effect=self.api), \
                patch("central_publish.portal", return_value=response) as portal:
            publish(self.repository, self.context, Path("missing-bundle.zip"))
        self.assertEqual(portal.call_count, 1)
        self.assertEqual(portal.call_args.args, ("/status?id=" + self.deployment,))

    def test_unknown_upload_is_not_repeated_after_untagged_recovery(self):
        self.state["central_phase"] = "uploading"
        self.release["body"] = state_body(self.state)
        with patch("release_state.pages", return_value=[self.release]), \
                patch("release_state.github", side_effect=self.api), patch("central_publish.portal") as portal:
            with self.assertRaisesRegex(ValueError, "unknown"):
                publish(self.repository, self.context, Path("missing-bundle.zip"))
        portal.assert_not_called()

    def test_duplicate_tagged_or_untagged_reservations_fail_before_writes(self):
        for other_tag in ("v1.2.3", "untagged-another"):
            duplicate = {**self.release, "id": 18, "tag_name": other_tag}
            with self.subTest(tag=other_tag), patch("release_state.pages", return_value=[self.release, duplicate]), \
                    patch("release_state.github") as api, patch("central_publish.portal") as portal:
                with self.assertRaisesRegex(ValueError, "Duplicate release reservations"):
                    publish(self.repository, self.context, Path("missing-bundle.zip"))
            api.assert_not_called()
            portal.assert_not_called()

    def test_conflicting_context_or_name_never_recovers_another_release(self):
        changed = {**self.state, "commit": "b" * 40}
        variants = ({**self.release, "body": state_body(changed)},
                    {**self.release, "name": "v1.2.4"},
                    {**self.release, "body": state_body({**self.state, "version": "1.2.4"})},
                    {**self.release, "body": "Unrelated release"},
                    {**self.release, "draft": False})
        for release in variants:
            with self.subTest(release=release), patch("release_state.pages", return_value=[release]), \
                    patch("release_state.github") as api:
                with self.assertRaises(ValueError):
                    ensure_release(self.repository, self.context)
            api.assert_not_called()

    def test_untagged_snapshot_uses_verified_stable_identity_without_writes(self):
        with patch("release_state.pages", return_value=[self.release]), patch("release_state.github") as api:
            snapshot = recovery_snapshot(self.repository, self.context)
        self.assertEqual(snapshot["release"]["tag_name"], "v1.2.3")
        self.assertEqual(snapshot_state(snapshot, self.repository, self.context), self.state)
        api.assert_not_called()

    def test_bad_save_response_is_rejected(self):
        with patch("release_state.github", return_value=self.release):
            with self.assertRaisesRegex(ValueError, "exact release identity"):
                save_state(self.repository, self.release, self.state)

    def test_unrelated_untagged_drafts_are_not_adopted(self):
        other = {**self.release, "name": "v9.9.9", "body": state_body({**self.state, "version": "9.9.9"})}
        self.assertEqual(matching_releases([other], "1.2.3"), [])


if __name__ == "__main__":
    unittest.main()
