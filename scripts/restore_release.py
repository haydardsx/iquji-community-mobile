"""复用首次签名的制品，避免重跑改变已有发行内容。"""
import argparse
import hashlib
from io import BytesIO
import json
import os
from pathlib import Path, PurePosixPath
import stat
import subprocess
from zipfile import ZipFile
from release_state import ensure_release, github, pages, read_state, save_state


def validate_manifest(directory, context, expected):
    manifest = json.loads((directory / "release-manifest.json").read_text())
    if manifest != expected or any(manifest.get(key) != value for key, value in context.items()):
        raise ValueError("Restored release manifest differs")
    for name, digest in manifest["files"].items():
        if Path(name).name != name or hashlib.sha256((directory / name).read_bytes()).hexdigest() != digest:
            raise ValueError("Restored release checksum differs")


def restore(repository, context, output):
    matches = [release for release in pages(f"repos/{repository}/releases")
               if release["tag_name"] == "v" + context["version"]]
    if not matches:
        return False
    release = matches[0]
    state = read_state(release.get("body") or "")
    if any(state.get(key) != value for key, value in context.items()):
        raise ValueError("Existing version belongs to another commit")
    if not state.get("signed_artifact") and not state.get("demo_complete"):
        return False
    output.mkdir(parents=True, exist_ok=True)
    if state.get("demo_complete"):
        if not context.get("demo_changed", True):
            (output / "release-manifest.json").write_text(json.dumps(state["demo_manifest"]))
            validate_manifest(output, context, state["demo_manifest"])
            return True
        subprocess.run(["gh", "release", "download", "v" + context["version"], "--repo", repository,
                        "--dir", str(output)], check=True)
        validate_manifest(output, context, state["demo_manifest"])
        return True
    record = state["signed_artifact"]
    artifact = github(f"repos/{repository}/actions/artifacts/{int(record['id'])}")
    if artifact["expired"] or artifact["workflow_run"]["id"] != record["run_id"]:
        raise ValueError("Original signed artifact is unavailable; restore the archived original before retrying")
    data = subprocess.check_output(["gh", "api", f"repos/{repository}/actions/artifacts/{int(record['id'])}/zip"])
    with ZipFile(BytesIO(data)) as archive:
        for entry in archive.infolist():
            path = PurePosixPath(entry.filename)
            kind = stat.S_IFMT(entry.external_attr >> 16)
            if len(path.parts) != 1 or path.is_absolute() or ".." in path.parts or kind not in (0, stat.S_IFREG):
                raise ValueError("Unexpected signed artifact entry")
            (output / path.name).write_bytes(archive.read(entry))
    validate_manifest(output, context, record["manifest"])
    if hashlib.sha256((output / "central.zip").read_bytes()).hexdigest() != record["central_sha256"]:
        raise ValueError("Original Central bundle checksum differs")
    return True


def record(repository, context, directory, artifact_id):
    release, state = ensure_release(repository, context)
    if state.get("signed_artifact") or state.get("demo_complete"):
        return
    manifest = json.loads((directory / "release-manifest.json").read_text())
    validate_manifest(directory, context, manifest)
    artifact = github(f"repos/{repository}/actions/artifacts/{int(artifact_id)}")
    run_id = artifact["workflow_run"]["id"]
    run = github(f"repos/{repository}/actions/runs/{run_id}")
    if run["head_branch"] != "main" or run["path"] != ".github/workflows/release.yml":
        raise ValueError("Signed artifact must come from the main release workflow")
    state["signed_artifact"] = {"id": int(artifact_id), "run_id": run_id, "manifest": manifest,
                                "central_sha256": hashlib.sha256((directory / "central.zip").read_bytes()).hexdigest()}
    save_state(repository, release, state)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("operation", choices=("restore", "record"))
    parser.add_argument("context", type=Path)
    parser.add_argument("directory", type=Path)
    parser.add_argument("--artifact-id")
    args = parser.parse_args()
    context = json.loads(args.context.read_text())
    if args.operation == "record":
        record(os.environ["GITHUB_REPOSITORY"], context, args.directory, args.artifact_id)
    else:
        restored = restore(os.environ["GITHUB_REPOSITORY"], context, args.directory)
        if file := os.environ.get("GITHUB_OUTPUT"):
            with open(file, "a") as output:
                output.write(f"restored={'true' if restored else 'false'}\n")
