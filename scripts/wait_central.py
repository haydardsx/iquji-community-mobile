"""等待全部平台坐标可从 Maven Central 独立读取。"""
import sys
import time
from urllib.error import HTTPError
from urllib.request import Request, urlopen
from bundle_central import GROUP, MODULES, SUFFIXES


def wait(version):
    pending = {f"{module}{suffix}" for module in MODULES for suffix in SUFFIXES}
    for _ in range(60):
        for artifact in tuple(pending):
            url = f"https://repo.maven.apache.org/maven2/{GROUP.replace('.', '/')}/{artifact}/{version}/{artifact}-{version}.pom"
            try:
                with urlopen(Request(url, method="HEAD"), timeout=20) as response:
                    if response.status == 200:
                        pending.remove(artifact)
            except HTTPError as error:
                if error.code != 404:
                    raise
        if not pending:
            return
        time.sleep(20)
    raise RuntimeError("Central propagation is incomplete; rerun the independent consumer check")


if __name__ == "__main__":
    wait(sys.argv[1])
