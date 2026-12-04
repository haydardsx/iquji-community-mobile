"""核对不可改指标签与已有附件，按 demo 决策完成同一修订的发行。"""
import argparse
import hashlib
import json
import os
from pathlib import Path
import subprocess
import tempfile

from release_state import context_matches, ensure_release, github, save_state


def publish(repository, context, directory):
    tag = "v" + context["version"]
    ref = github(f"repos/{repository}/git/ref/tags/{tag}")
    if ref["object"]["type"] != "commit" or ref["object"]["sha"] != context["commit"]:
        raise ValueError("Release tag does not identify the approved commit")
    release, state = ensure_release(repository, context)
    if state["central_phase"] != "published":
        raise ValueError("Maven Central publication must finish before the demo release")
    manifest = json.loads((directory / "release-manifest.json").read_text())
    if not context_matches(manifest, context):
        raise ValueError("Demo manifest has a different source revision")
    demo_required = context.get("demo_required", True)
    if not demo_required and manifest["files"]:
        raise ValueError("A release without demo changes must not publish demo assets")
    previous_manifest = state.get("release_manifest") or state.get("demo_manifest")
    if previous_manifest and previous_manifest != manifest:
        raise ValueError("A previous run already reserved different demo artifacts")
    state["release_manifest"] = manifest
    if demo_required:
        state["demo_manifest"] = manifest
    save_state(repository, release, state)
    assets = {asset["name"]: asset for asset in release.get("assets", [])}
    for name in [*manifest["files"], "release-manifest.json", "SHA256SUMS"]:
        path = directory / name
        if path.name != name or not path.is_file():
            raise ValueError("Invalid release asset")
        digest = hashlib.sha256(path.read_bytes()).hexdigest()
        if name in manifest["files"] and manifest["files"][name] != digest:
            raise ValueError("Demo checksum mismatch")
        if name in assets:
            with tempfile.TemporaryDirectory() as temporary:
                result = subprocess.run(["gh", "release", "download", tag, "--repo", repository,
                                         "--pattern", name, "--dir", temporary], capture_output=True)
                existing = Path(temporary) / name
                if result.returncode or not existing.is_file() or hashlib.sha256(existing.read_bytes()).hexdigest() != digest:
                    raise ValueError("Existing release asset differs; refusing overwrite")
        else:
            subprocess.run(["gh", "release", "upload", tag, str(path), "--repo", repository], check=True)
    state["demo_complete"] = demo_required
    state["release_complete"] = True
    save_state(repository, release, state, complete=True)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("context", type=Path)
    parser.add_argument("directory", type=Path)
    args = parser.parse_args()
    publish(os.environ["GITHUB_REPOSITORY"], json.loads(args.context.read_text()), args.directory)
