"""验证 Central 平台集合、公开坐标、签名及归档摘要。"""
import hashlib
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch
from zipfile import ZipFile

from bundle_central import GROUP, MODULES, SOURCE, SUFFIXES, bundle, publication_files

VERSION = "1.2.3"


def fixture(repository):
    for module in MODULES:
        for suffix in SUFFIXES:
            artifact = module + suffix
            directory = repository.joinpath(*GROUP.split("."), artifact, VERSION)
            directory.mkdir(parents=True)
            stem = artifact + "-" + VERSION
            pom = f'''<project xmlns="http://maven.apache.org/POM/4.0.0">
<modelVersion>4.0.0</modelVersion><groupId>{GROUP}</groupId><artifactId>{artifact}</artifactId>
<version>{VERSION}</version><url>{SOURCE}</url><scm><url>{SOURCE}</url></scm>
<licenses><license><name>MPL-2.0</name><url>https://www.mozilla.org/MPL/2.0/</url></license></licenses>
<developers><developer><email>community@iqu.lol</email></developer></developers></project>'''
            (directory / (stem + ".pom")).write_text(pom)
            binary = ".aar" if suffix == "-android" else ".klib" if suffix.startswith("-ios") else ".jar"
            for ending in (".module", "-sources.jar", "-javadoc.jar", binary):
                (directory / (stem + ending)).write_bytes(b"public-fixture")
            for path in list(directory.iterdir()):
                path.with_name(path.name + ".asc").write_bytes(b"fixture-signature")


class CentralBundleTests(unittest.TestCase):
    def setUp(self):
        self.temporary = tempfile.TemporaryDirectory()
        self.addCleanup(self.temporary.cleanup)
        self.repository = Path(self.temporary.name) / "repository"
        fixture(self.repository)

    def test_all_24_coordinates_are_required_and_signed(self):
        files = publication_files(self.repository, VERSION)
        self.assertEqual(len([path for path in files if path.suffix == ".pom"]), 24)
        self.assertEqual(len([path for path in files if path.suffix == ".asc"]), 120)
        pom = next(self.repository.glob("**/*-iossimulatorarm64-1.2.3.pom"))
        pom.unlink()
        with self.assertRaisesRegex(ValueError, "Missing platform publications"):
            publication_files(self.repository, VERSION)

    def test_wrong_group_is_rejected(self):
        pom = next(self.repository.glob("**/*.pom"))
        pom.write_text(pom.read_text().replace(f"<groupId>{GROUP}</groupId>",
                                             "<groupId>org.example.unrelated</groupId>"))
        with self.assertRaisesRegex(ValueError, "coordinate"):
            publication_files(self.repository, VERSION)

    def test_missing_signature_is_rejected_but_unsigned_staging_is_allowed(self):
        next(self.repository.glob("**/*.aar.asc")).unlink()
        with self.assertRaisesRegex(ValueError, "signature"):
            publication_files(self.repository, VERSION)
        self.assertEqual(len(publication_files(self.repository, VERSION, signed=False)), 120)

    def test_metadata_and_variant_files_are_required(self):
        source = next(self.repository.glob("**/*-sources.jar"))
        source.unlink()
        with self.assertRaisesRegex(ValueError, "sources"):
            publication_files(self.repository, VERSION)

    def test_private_source_metadata_is_rejected(self):
        pom = next(self.repository.glob("**/*.pom"))
        pom.write_text(pom.read_text().replace(SOURCE, "https://example.org/unrelated"))
        with self.assertRaisesRegex(ValueError, "public source"):
            publication_files(self.repository, VERSION)

    def test_project_license_metadata_must_match_mpl(self):
        pom = next(self.repository.glob("**/*.pom"))
        original = pom.read_text()
        for old, replacement in (("MPL-2.0", "Apache-2.0"),
                                 ("https://www.mozilla.org/MPL/2.0/", "https://example.org/license")):
            with self.subTest(field=old):
                pom.write_text(original.replace(old, replacement))
                with self.assertRaisesRegex(ValueError, "declare MPL-2.0"):
                    publication_files(self.repository, VERSION)
        pom.write_text(original)

    def test_archive_checksums_match_every_publication_and_signature(self):
        target = Path(self.temporary.name) / "bundle.zip"
        bundle(self.repository, VERSION, target)
        with ZipFile(target) as archive:
            names = set(archive.namelist())
            payloads = [name for name in names if not name.endswith((".md5", ".sha1", ".sha256", ".sha512"))]
            self.assertEqual(len(payloads), 240)
            for name in payloads:
                self.assertFalse(name.startswith("/"))
                for algorithm in ("md5", "sha1", "sha256", "sha512"):
                    self.assertEqual(archive.read(name + "." + algorithm).decode(),
                                     hashlib.new(algorithm, archive.read(name)).hexdigest())

    def test_archive_metadata_does_not_depend_on_build_time(self):
        first = Path(self.temporary.name) / "first.zip"
        second = Path(self.temporary.name) / "second.zip"
        for target, clock in ((first, (2026, 1, 1, 0, 0, 0, 0, 1, 0)),
                              (second, (2026, 2, 1, 0, 0, 0, 0, 1, 0))):
            with patch("zipfile.time.localtime", return_value=clock):
                bundle(self.repository, VERSION, target)
        self.assertEqual(hashlib.sha256(first.read_bytes()).hexdigest(),
                         hashlib.sha256(second.read_bytes()).hexdigest())


if __name__ == "__main__":
    unittest.main()
