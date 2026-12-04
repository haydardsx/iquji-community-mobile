"""校验完整平台发布集合并生成带签名及摘要的 Central 上传包。"""
import argparse
import hashlib
from pathlib import Path
import re
from xml.etree import ElementTree
from zipfile import ZIP_DEFLATED, ZipFile, ZipInfo

GROUP = "com.iquji.mobile.community.component"
MODULES = {"iquji-community-mobile-component", "shape", "blur", "glass", "theme", "core"}
SUFFIXES = ("", "-android", "-iosarm64", "-iossimulatorarm64")
SOURCE = "https://github.com/haydardsx/iquji-community-mobile"
NS = {"p": "http://maven.apache.org/POM/4.0.0"}


def publication_files(repository, version, signed=True):
    if not re.fullmatch(r"(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)", version):
        raise ValueError("Expected a stable semantic version")
    expected = {module + suffix for module in MODULES for suffix in SUFFIXES}
    seen, files = set(), []
    for pom in repository.glob(f"**/{version}/*.pom"):
        model = ElementTree.parse(pom).getroot()
        value = lambda tag: model.findtext("p:" + tag, namespaces=NS)
        group, artifact, declared = (value(tag) for tag in ("groupId", "artifactId", "version"))
        if group != GROUP or artifact not in expected or declared != version or artifact in seen:
            raise ValueError("Unexpected or duplicate Maven coordinate")
        if pom.parent.relative_to(repository) != Path(*GROUP.split("."), artifact, version):
            raise ValueError("Maven directory differs from coordinate")
        if value("url") != SOURCE or value("scm/p:url") != SOURCE:
            raise ValueError("POM must refer to the public source repository")
        if (value("licenses/p:license/p:name") != "MPL-2.0" or
                value("licenses/p:license/p:url") != "https://www.mozilla.org/MPL/2.0/"):
            raise ValueError("Project POM must declare MPL-2.0 and its official URL")
        if value("developers/p:developer/p:email") != "community@iqu.lol":
            raise ValueError("Unexpected package contact")
        stem = f"{artifact}-{version}"
        binary = ".aar" if artifact.endswith("-android") else ".klib" if artifact.endswith(("-iosarm64", "-iossimulatorarm64")) else ".jar"
        for ending in (".pom", ".module", "-sources.jar", "-javadoc.jar", binary):
            if not (pom.parent / (stem + ending)).is_file():
                raise ValueError(f"Missing {ending} for {artifact}")
        seen.add(artifact)
        for path in sorted(pom.parent.iterdir()):
            if path.suffix in {".asc", ".sha1", ".sha256", ".sha512", ".md5"}:
                continue
            metadata = path.name in {stem + "-kotlin-tooling-metadata.json", stem + "-kotlin_resources.kotlin_resources.zip"}
            if not path.is_file() or not path.name.startswith(stem) or (path.suffix not in {".pom", ".module", ".jar", ".aar", ".klib"} and not metadata):
                raise ValueError("Unexpected publication file")
            files.append(path)
            if signed:
                signature = path.with_name(path.name + ".asc")
                if not signature.is_file():
                    raise ValueError("Missing PGP signature")
                files.append(signature)
    if seen != expected:
        raise ValueError(f"Missing platform publications: {sorted(expected - seen)}")
    return files


def bundle(repository, version, output):
    files = publication_files(repository, version)
    with ZipFile(output, "w", compression=ZIP_DEFLATED) as archive:
        for path in sorted(files):
            name, content = path.relative_to(repository).as_posix(), path.read_bytes()
            # 固定 ZIP 元数据，避免把本机构建时间写入上传包。
            info = ZipInfo(name, (1980, 1, 1, 0, 0, 0))
            info.compress_type = ZIP_DEFLATED
            archive.writestr(info, content)
            for algorithm in ("md5", "sha1", "sha256", "sha512"):
                checksum = ZipInfo(name + "." + algorithm, (1980, 1, 1, 0, 0, 0))
                checksum.compress_type = ZIP_DEFLATED
                archive.writestr(checksum, hashlib.new(algorithm, content).hexdigest())


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("repository", type=Path)
    parser.add_argument("version")
    parser.add_argument("output", type=Path)
    args = parser.parse_args()
    bundle(args.repository, args.version, args.output)
