"""检查移动库的运行日志、Maven 发布文件和双端示例制品。"""
import argparse
import hashlib
from io import BytesIO
import json
from pathlib import Path, PurePosixPath
import plistlib
import re
from xml.etree import ElementTree
from zipfile import ZipFile


HOME_PATH = re.compile(rb"(?:/(?:Users|home)/[^/\x00\s]+/|[A-Za-z]:\\Users\\[^\\\x00\s]+\\)")
SECRET = re.compile(rb"-----BEGIN (?:[A-Z0-9]+ )*PRIVATE KEY-----|\b(?:github_pat_[A-Za-z0-9_]{40,}|npm_[A-Za-z0-9]{36,})")
TEST_PATH = re.compile(r"(?:^|/)(?:[^/]*[Tt]est(?:s)?|fixtures|testdata|__snapshots__)(?:/|$)")
SDK_LOG = re.compile(r"\b(?:print(?:ln)?|printStackTrace|NSLog|Log\.[vdiewtf]|LogUtils\.\w+|Napier\.\w+)\s*[({]")
STATIC_MESSAGE = re.compile(r'\s*"[^"$\\\n]*"\s*[})]')
UI_GROUP = "com.iquji.mobile.community.component"
UI_MODULES = {"iquji-community-mobile-component", "shape", "blur", "glass", "theme", "core"}
PROJECT_LICENSE_PREFIX = "META-INF/licenses/iquji-community-mobile/"
# Mozilla 官方 MPL-2.0 正文摘要（仅规范行尾空白），阻止陈旧许可证混入正式制品。
PROJECT_LICENSE_SHA256 = "1f256ecad192880510e84ad60474eab7589218784b9a50bc7ceee34c2b91f1d5"


def check_namespaces(root):
    for name in (root / "gradle/public-modules.txt").read_text().splitlines():
        name = name.strip()
        if not name:
            continue
        module = root / "modules/ui" / ("widgets" if name == "iquji-community-mobile-component" else name)
        group = UI_GROUP
        namespace = re.search(r'\bnamespace\s*=\s*"([^"]+)"', (module / "build.gradle.kts").read_text())
        if not namespace or not namespace[1].startswith(group + "."):
            raise ValueError(f"{name}: unexpected Android namespace")
        for kotlin in (module / "src").glob("*/kotlin"):
            for source in kotlin.rglob("*.kt"):
                declare_package(source.read_text(), source.relative_to(kotlin), group)


def declare_package(source, relative_path, group):
    declaration = re.search(r"^package\s+([\w.]+)$", source, re.M)
    if not declaration or not declaration[1].startswith(group + "."):
        raise ValueError(f"{relative_path}: unexpected Kotlin package")
    if tuple(declaration[1].split(".")) != relative_path.parent.parts:
        raise ValueError(f"{relative_path}: directory differs from package")


def check_packaged_namespace(archive, artifact, group):
    root = group.replace(".", "/") + "/"
    if artifact.endswith("-sources.jar"):
        for name in archive.namelist():
            if name.endswith(".kt"):
                source = PurePosixPath(name)
                # KMP 源码包按 Gradle 源集分组。
                declare_package(archive.read(name).decode(), PurePosixPath(*source.parts[1:]), group)
    elif artifact.endswith(".aar"):
        manifest = ElementTree.fromstring(archive.read("AndroidManifest.xml"))
        if not manifest.get("package", "").startswith(group + "."):
            raise ValueError(f"{artifact}: unexpected Android manifest package")
        with ZipFile(BytesIO(archive.read("classes.jar"))) as classes:
            for name in classes.namelist():
                if name.endswith(".class") and not name.startswith(root):
                    raise ValueError(f"{artifact}: unexpected JVM class {name}")
    elif artifact.endswith(".klib") and "-cinterop-" not in artifact:
        packages = {n.split("/")[2][8:] for n in archive.namelist()
                    if n.startswith("default/linkdata/package_")}
        if not packages or any(not name.startswith(group + ".") for name in packages):
            raise ValueError(f"{artifact}: unexpected Kotlin/Native packages")


def check_archive(archive, label):
    for entry in archive.infolist():
        if entry.is_dir():
            continue
        name = entry.filename
        parts = PurePosixPath(name).parts
        if not parts or name.startswith("/") or ".." in parts or TEST_PATH.search(name):
            raise ValueError(f"{label}: unexpected archive entry")
        data = archive.read(entry)
        if HOME_PATH.search(name.encode()) or HOME_PATH.search(data) or SECRET.search(data):
            raise ValueError(f"{label}: build path or credential in archive")
        if name.endswith((".jar", ".aar", ".klib", ".zip")):
            with ZipFile(BytesIO(data)) as nested:
                check_archive(nested, label)


def check_artifacts(directory):
    packages = [p for p in directory.rglob("*") if p.suffix in {".aar", ".klib", ".jar"}]
    if not packages:
        raise ValueError("Maven repository contains no archives")
    for path in packages:
        if not any(path.name.startswith(f"{mod}-") for mod in UI_MODULES):
            raise ValueError(f"{path.name}: unexpected module archive")
        group = UI_GROUP
        if tuple(group.split(".")) != path.parent.parent.parent.relative_to(directory).parts:
            raise ValueError(f"{path.name}: unexpected Maven group directory")
        with ZipFile(path) as archive:
            check_archive(archive, path.name)
            check_packaged_namespace(archive, path.name, group)
            names = set(archive.namelist())
            project_licenses = [name for name in names
                                if name.startswith(PROJECT_LICENSE_PREFIX) and name.endswith("/LICENSE")]
            if not project_licenses:
                raise ValueError(f"{path.name}: missing project license")
            if any(hashlib.sha256(archive.read(name)).hexdigest() != PROJECT_LICENSE_SHA256
                   for name in project_licenses):
                raise ValueError(f"{path.name}: project license must contain the complete MPL-2.0 text")
            if any(name.startswith(PROJECT_LICENSE_PREFIX) and name.endswith("/COPYING") for name in names):
                raise ValueError(f"{path.name}: obsolete project license companion")
            if path.name.endswith("-javadoc.jar"):
                if not any(name.endswith((".md", ".mdx")) and "/" not in name and "zh/" + name in names for name in names):
                    raise ValueError(f"{path.name}: missing bilingual component documentation")
    return len(packages)


def check_logs(root):
    for path in (root / "modules").rglob("*.kt"):
        source = path.read_text()
        for call in SDK_LOG.finditer(source):
            if not STATIC_MESSAGE.match(source, call.end()):
                raise ValueError(f"{path.name}: SDK log requires a constant message")


def check_demo_versions(root):
    """在完整构建后检查实际产物，保留仅验证 Maven 仓库的独立入口。"""
    import tomllib

    catalog = tomllib.loads((root / "gradle/libs.versions.toml").read_text())["versions"]
    demo = root / "demo"
    android = json.loads((demo / "build/outputs/apk/release/output-metadata.json").read_text())["elements"]
    framework = demo / "shared/build/bin/iosSimulatorArm64/releaseFramework/IqujiUiDemo.framework"
    ios = plistlib.loads((framework / "Info.plist").read_bytes())
    if not android or any(apk["versionName"] != catalog["mobile"] for apk in android):
        raise ValueError("Android demo versionName differs from the version catalog")
    if ios["CFBundleShortVersionString"] != catalog["mobile"]:
        raise ValueError("iOS demo CFBundleShortVersionString differs from the version catalog")
    if any(str(apk["versionCode"]) != ios["CFBundleVersion"] for apk in android):
        raise ValueError("iOS demo CFBundleVersion differs from Android versionCode")
    if ios["MinimumOSVersion"] != catalog["ios-minSdk"]:
        raise ValueError("iOS demo MinimumOSVersion differs from the version catalog")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("directory", type=Path)
    parser.add_argument("--root", type=Path, default=Path.cwd(), help="Source tree to inspect")
    parser.add_argument("--check-demo", action="store_true", help="Verify Android and iOS demo release metadata")
    args = parser.parse_args()
    root = args.root.resolve()
    check_namespaces(root)
    check_logs(root)
    if args.check_demo:
        check_demo_versions(root)
    print(f"Verified {check_artifacts(args.directory)} archives.")
