"""上传 Central 包；未知上传结果必须核对，禁止盲目重复发布。"""
import argparse
import base64
import hashlib
import json
import os
from pathlib import Path
import subprocess
import time
from urllib.parse import urlencode
import uuid

from release_state import ensure_release, save_state

PORTAL = "https://central.sonatype.com/api/v1/publisher"


def portal(endpoint, *arguments):
    auth = base64.b64encode((os.environ["CENTRAL_USERNAME"] + ":" + os.environ["CENTRAL_PASSWORD"]).encode()).decode()
    # 授权头经标准输入传递，不能出现在命令行或失败日志中。
    result = subprocess.run(["curl", "--silent", "--show-error", "--max-time", "300", "--config", "-",
                             "--write-out", "\n%{http_code}", "-X", "POST", *arguments, PORTAL + endpoint],
                            input=f'header = "Authorization: Bearer {auth}"\n', text=True, capture_output=True)
    if result.returncode:
        raise RuntimeError("Central request failed; upload outcome may be unknown")
    body, _, status = result.stdout.rpartition("\n")
    if not status.startswith("2"):
        raise RuntimeError(f"Central returned HTTP {status}; inspect Portal before retrying an upload")
    return body.strip()


def next_action(state, sha):
    if state["commit"] != sha:
        raise ValueError("Release source cannot change")
    phase = state["central_phase"]
    if phase == "uploading":
        raise ValueError("Upload outcome is unknown; reconcile the named deployment in Central Portal")
    if phase not in {"ready", "deployed", "published"}:
        raise ValueError("Invalid Central release phase")
    return phase


def publish(repository, context, archive):
    release, state = ensure_release(repository, context)
    phase = next_action(state, context["commit"])
    if phase == "published":
        return
    if phase == "ready":
        state.update(central_phase="uploading", bundle_sha256=hashlib.sha256(archive.read_bytes()).hexdigest())
        save_state(repository, release, state)
        name = f"community-mobile-{context['version']}-{context['commit']}"
        query = urlencode({"name": name, "publishingType": "AUTOMATIC"})
        deployed = portal("/upload?" + query, "-F", f"bundle=@{archive};type=application/zip")
        state.update(central_phase="deployed", deployment=str(uuid.UUID(deployed)))
        save_state(repository, release, state)
    deployment = str(uuid.UUID(state["deployment"]))
    for _ in range(120):
        response = json.loads(portal("/status?" + urlencode({"id": deployment})))
        if response.get("deploymentId") != deployment:
            raise ValueError("Central returned an unexpected deployment")
        status = response["deploymentState"]
        if status == "PUBLISHED":
            state["central_phase"] = "published"
            save_state(repository, release, state)
            return
        if status == "FAILED":
            raise ValueError("Central validation failed; inspect the deployment report")
        if status not in {"PENDING", "VALIDATING", "VALIDATED", "PUBLISHING"}:
            raise ValueError("Unknown Central deployment state")
        time.sleep(20)
    raise RuntimeError("Central is still processing; rerun this release to resume polling")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("context", type=Path)
    parser.add_argument("archive", type=Path)
    args = parser.parse_args()
    publish(os.environ["GITHUB_REPOSITORY"], json.loads(args.context.read_text()), args.archive)
