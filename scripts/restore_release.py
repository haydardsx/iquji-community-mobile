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
from release_state import context_matches, ensure_release, github, pages, read_state, recovery_run, save_state


def validate_manifest(directory, context, expected):
    manifest = json.loads((directory / "release-manifest.json").read_text())
    if manifest != expected or not context_matches(manifest, context):
        raise ValueError("Restored release manifest differs")
    for name, digest in manifest["files"].items():
        if Path(name).name != name or hashlib.sha256((directory / name).read_bytes()).hexdigest() != digest:
            raise ValueError("Restored release checksum differs")


def snapshot_state(snapshot, repository, context):
    if (not isinstance(snapshot, dict) or snapshot.get("repository") != repository
            or snapshot.get("context") != context or "release" not in snapshot):
        raise ValueError("Release recovery snapshot has a different context")
    for field, current in recovery_run().items():
        if current is not None and snapshot.get(field) != current:
            raise ValueError("Release recovery snapshot is stale; rerun all jobs to refresh the context")
    release = snapshot["release"]
    if release is None:
        return None
    if (not isinstance(release, dict) or release.get("tag_name") != "v" + context["version"]
            or not isinstance(release.get("state"), dict)
            or not context_matches(release["state"], context)):
        raise ValueError("Release recovery snapshot has a different version or source commit")
    return release["state"]


def restore(repository, context, output, release_snapshot=None):
    if release_snapshot is not None:
        state = snapshot_state(release_snapshot, repository, context)
        if state is None:
            return False
    else:
        matches = [release for release in pages(f"repos/{repository}/releases")
                   if release["tag_name"] == "v" + context["version"]]
        if not matches:
            return False
        if len(matches) > 1:
            raise ValueError("Duplicate release tag")
        state = read_state(matches[0].get("body") or "")
    if not context_matches(state, context):
        raise ValueError("Existing version belongs to another commit")
    complete = state.get("release_complete") or state.get("demo_complete")
    if not state.get("signed_artifact") and not complete:
        return False
    output.mkdir(parents=True, exist_ok=True)
    if complete:
        subprocess.run(["gh", "release", "download", "v" + context["version"], "--repo", repository,
                        "--dir", str(output)], check=True)
        validate_manifest(output, context, state.get("release_manifest") or state["demo_manifest"])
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
    if state.get("signed_artifact") or state.get("release_complete") or state.get("demo_complete"):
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
    parser.add_argument("--release-snapshot", type=Path)
    args = parser.parse_args()
    context = json.loads(args.context.read_text())
    if args.operation == "record":
        record(os.environ["GITHUB_REPOSITORY"], context, args.directory, args.artifact_id)
    else:
        snapshot = None
        if args.release_snapshot:
            snapshot = json.loads(args.release_snapshot.read_text())
            if not isinstance(snapshot, dict):
                raise ValueError("Expected a release recovery snapshot object")
        restored = restore(os.environ["GITHUB_REPOSITORY"], context, args.directory, snapshot)
        if file := os.environ.get("GITHUB_OUTPUT"):
            with open(file, "a") as output:
                output.write(f"restored={'true' if restored else 'false'}\n")
