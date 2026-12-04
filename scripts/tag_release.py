"""仅创建不存在的版本标签；已存在时必须绑定同一提交。"""
import json
import os
from pathlib import Path
import sys
from release_state import github


def tag_release(repository, context):
    tag = "v" + context["version"]
    existing = [ref for ref in github(f"repos/{repository}/git/matching-refs/tags/{tag}")
                if ref["ref"] == "refs/tags/" + tag]
    if existing:
        if existing[0]["object"]["type"] != "commit" or existing[0]["object"]["sha"] != context["commit"]:
            raise ValueError("Refusing to move an existing release tag")
        return
    github(f"repos/{repository}/git/refs", "POST", {"ref": "refs/tags/" + tag, "sha": context["commit"]})


if __name__ == "__main__":
    tag_release(os.environ["GITHUB_REPOSITORY"], json.loads(Path(sys.argv[1]).read_text()))
