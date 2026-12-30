"""移动制品的公开回归样例。"""
from io import BytesIO
import json
from pathlib import Path
import plistlib
import tempfile
import unittest
from zipfile import ZipFile

from check_publication import UI_GROUP, check_archive, check_artifacts, check_demo_versions, check_logs, check_packaged_namespace


def package(entries):
    output = BytesIO()
    with ZipFile(output, "w") as archive:
        for name, data in entries.items():
            archive.writestr(name, data)
    return output.getvalue()


class PublicationTests(unittest.TestCase):
    def test_demo_versions_follow_the_catalog_and_share_a_build_number(self):
        with tempfile.TemporaryDirectory() as workspace:
            root = Path(workspace)
            catalog = root / "gradle/libs.versions.toml"
            apk = root / "demo/build/outputs/apk/release/output-metadata.json"
            plist = root / "demo/shared/build/bin/iosSimulatorArm64/releaseFramework/IqujiUiDemo.framework/Info.plist"
            for path in (catalog, apk, plist):
                path.parent.mkdir(parents=True)
            catalog.write_text('[versions]\nmobile = "1.2.3"\nios-minSdk = "16.0"\n')
            apk.write_text(json.dumps({"elements": [{"versionName": "1.2.3", "versionCode": 1002003}]}))
            valid = {"CFBundleShortVersionString": "1.2.3", "CFBundleVersion": "1002003", "MinimumOSVersion": "16.0"}
            plist.write_bytes(plistlib.dumps(valid))
            check_demo_versions(root)
            for key, value in (("CFBundleShortVersionString", "1.0"), ("CFBundleVersion", "1"), ("MinimumOSVersion", "15.0")):
                with self.subTest(field=key), self.assertRaisesRegex(ValueError, key):
                    plist.write_bytes(plistlib.dumps({**valid, key: value}))
                    check_demo_versions(root)
            plist.write_bytes(plistlib.dumps(valid))
            apk.write_text(json.dumps({"elements": [{"versionName": "1.0", "versionCode": 1002003}]}))
            with self.assertRaisesRegex(ValueError, "versionName"):
                check_demo_versions(root)

    def verify(self, entries):
        with ZipFile(BytesIO(package(entries))) as archive:
            check_archive(archive, "sample")

    def test_relative_compiler_paths(self):
        self.verify({"default/ir/strings.knt": b"src/commonMain/Example.kt"})

    def test_nested_build_path(self):
        path = b"/" + b"Users/" + b"example/Example.kt"
        with self.assertRaisesRegex(ValueError, "build path"):
            self.verify({"classes.jar": package({"Sample.class": path})})

    def test_fixtures_are_excluded(self):
        with self.assertRaisesRegex(ValueError, "unexpected archive entry"):
            self.verify({"commonTest/resources/example.txt": b"sample"})

    def test_published_source_package_matches_directory(self):
        source = "package com.iquji.mobile.community.component.example"
        entries = {"commonMain/com/iquji/mobile/old/Example.kt": source}
        with ZipFile(BytesIO(package(entries))) as archive:
            with self.assertRaisesRegex(ValueError, "directory differs"):
                check_packaged_namespace(archive, "example-sources.jar", UI_GROUP)

    def test_ui_sources_belong_to_the_component_group(self):
        entries = {"commonMain/com/iquji/mobile/community/component/ui/Example.kt":
                   "package com.iquji.mobile.community.component.ui"}
        with ZipFile(BytesIO(package(entries))) as archive:
            check_packaged_namespace(archive, "shape-1.0-sources.jar", UI_GROUP)
            with self.assertRaisesRegex(ValueError, "unexpected Kotlin package"):
                check_packaged_namespace(archive, "shape-1.0-sources.jar", "com.iquji.mobile.other")

    def test_compiled_class_package_is_checked_inside_aar(self):
        entries = {
            "AndroidManifest.xml": '<manifest package="com.iquji.mobile.community.component.shape"/>',
            "classes.jar": package({"old/Example.class": b"class"}),
        }
        with ZipFile(BytesIO(package(entries))) as archive:
            with self.assertRaisesRegex(ValueError, "unexpected JVM class"):
                check_packaged_namespace(archive, "shape.aar", UI_GROUP)

    def test_complete_mpl_license_replaces_obsolete_pair(self):
        with tempfile.TemporaryDirectory() as workspace:
            root = Path(workspace)
            jar = root.joinpath(*UI_GROUP.split("."), "shape", "1.0", "shape-1.0.jar")
            jar.parent.mkdir(parents=True)
            license_name = "META-INF/licenses/iquji-community-mobile/shape/LICENSE"
            license_text = (Path(__file__).resolve().parents[1] / "LICENSE").read_bytes()
            jar.write_bytes(package({license_name: license_text}))
            self.assertEqual(check_artifacts(root), 1)
            jar.write_bytes(package({"META-INF/NOTICE": b"sample"}))
            with self.assertRaisesRegex(ValueError, "missing project license"):
                check_artifacts(root)
            jar.write_bytes(package({license_name: b"Mozilla Public License Version 2.0\n"}))
            with self.assertRaisesRegex(ValueError, "complete MPL-2.0"):
                check_artifacts(root)
            jar.write_bytes(package({license_name: license_text,
                                    str(Path(license_name).with_name("COPYING")): b"obsolete"}))
            with self.assertRaisesRegex(ValueError, "obsolete project license"):
                check_artifacts(root)

    def test_sdk_log_requires_constant(self):
        with tempfile.TemporaryDirectory() as workspace:
            root = Path(workspace)
            source = root / "modules/Example.kt"
            source.parent.mkdir(parents=True)
            source.write_text('fun status() { println("Done") }')
            check_logs(root)
            source.write_text('fun status(value: String) { println(value) }')
            with self.assertRaisesRegex(ValueError, "constant message"):
                check_logs(root)
