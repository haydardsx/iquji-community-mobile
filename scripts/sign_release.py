"""在隔离作业中签名已经验证的 Maven 文件和 Android demo。"""
import argparse
import base64
import hashlib
import json
import os
from pathlib import Path
import subprocess
import tempfile
from zipfile import ZIP_DEFLATED, ZipFile, ZipInfo

from bundle_central import bundle, publication_files


def execute(command, **kwargs):
    result = subprocess.run(command, capture_output=True, **kwargs)
    if result.returncode:
        raise RuntimeError(f"Signing command failed: {Path(command[0]).name}")
    return result.stdout


def release_manifest(output, context):
    # demo 仍参与构建和签名验证；只有决策要求发布时才进入公开附件清单。
    names = (f"community-mobile-demo-{context['version']}.apk",
             f"community-mobile-demo-{context['version']}-ios-simulator-arm64.zip")
    files = {name: hashlib.sha256((output / name).read_bytes()).hexdigest()
             for name in names} if context.get("demo_required", True) else {}
    return {**context, "files": files}


def write_release_metadata(output, context):
    manifest = release_manifest(output, context)
    path = output / "release-manifest.json"
    path.write_text(json.dumps(manifest, indent=2) + "\n")
    checksums = {**manifest["files"], path.name: hashlib.sha256(path.read_bytes()).hexdigest()}
    (output / "SHA256SUMS").write_text("".join(f"{digest}  {name}\n" for name, digest in checksums.items()))


def sign(staging, output, context):
    version = context["version"]
    repository = staging / "maven-repository"
    files = publication_files(repository, version, signed=False)
    output.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(prefix="mobile-sign-") as temporary:
        private = Path(temporary)
        private.chmod(0o700)
        environment = {**os.environ, "GNUPGHOME": str(private / "gnupg")}
        Path(environment["GNUPGHOME"]).mkdir(mode=0o700)
        execute(["gpg", "--batch", "--import"], input=os.environ["SIGNING_KEY"].encode(), env=environment)
        identities = execute(["gpg", "--batch", "--with-colons", "--list-secret-keys"], env=environment).decode()
        uids = [line.split(":")[9] for line in identities.splitlines() if line.startswith("uid:")]
        if uids != ["IQuji Community <community@iqu.lol>"]:
            raise ValueError("Signing key must contain only the project identity")
        password = private / "passphrase"
        password.write_text(os.environ.get("SIGNING_PASSWORD", ""))
        password.chmod(0o600)
        for path in files:
            execute(["gpg", "--batch", "--yes", "--pinentry-mode", "loopback", "--passphrase-file", str(password),
                     "--armor", "--detach-sign", str(path)], env=environment)
            execute(["gpg", "--batch", "--verify", str(path) + ".asc", str(path)], env=environment)
        bundle(repository, version, output / "central.zip")
        keystore = private / "demo.jks"
        keystore.write_bytes(base64.b64decode(os.environ["ANDROID_KEYSTORE_BASE64"], validate=True))
        keystore.chmod(0o600)
        tools = Path(os.environ["ANDROID_HOME"]) / "build-tools" / os.environ.get("ANDROID_BUILD_TOOLS", "36.0.0")
        unsigned = staging / "demo-release-unsigned.apk"
        aligned = private / "aligned.apk"
        execute([str(tools / "zipalign"), "-p", "-f", "4", str(unsigned), str(aligned)])
        apk = output / f"community-mobile-demo-{version}.apk"
        execute([str(tools / "apksigner"), "sign", "--ks", str(keystore), "--ks-key-alias", os.environ["ANDROID_KEY_ALIAS"],
                 "--ks-pass", "env:ANDROID_KEYSTORE_PASSWORD", "--key-pass", "env:ANDROID_KEY_PASSWORD",
                 "--out", str(apk), str(aligned)])
        execute([str(tools / "apksigner"), "verify", "--verbose", str(apk)])
    framework = staging / "IqujiUiDemo.framework"
    archive = output / f"community-mobile-demo-{version}-ios-simulator-arm64.zip"
    with ZipFile(archive, "w", compression=ZIP_DEFLATED) as package:
        for path in sorted(framework.rglob("*")):
            if path.is_symlink():
                raise ValueError("Unexpected framework symbolic link")
            if path.is_file():
                info = ZipInfo("IqujiUiDemo.framework/" + path.relative_to(framework).as_posix(), (1980, 1, 1, 0, 0, 0))
                info.compress_type = ZIP_DEFLATED
                package.writestr(info, path.read_bytes())
        package.writestr(ZipInfo("README.txt", (1980, 1, 1, 0, 0, 0)), "iOS Simulator arm64 framework, iOS 16+. Add it to an iOS host project and present MainViewControllerKt.MainViewController(). This archive is not an installable iOS app.\n")
        for license_name in ("LICENSE",):
            package.writestr(ZipInfo(license_name, (1980, 1, 1, 0, 0, 0)), (staging / license_name).read_bytes())
    write_release_metadata(output, context)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("staging", type=Path)
    parser.add_argument("output", type=Path)
    parser.add_argument("context", type=Path)
    args = parser.parse_args()
    sign(args.staging, args.output, json.loads(args.context.read_text()))
