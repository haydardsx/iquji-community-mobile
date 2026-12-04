"""使用短期 GitHub 凭据访问本仓 REST API，不输出凭据。"""
import json
import os
from urllib.error import HTTPError
from urllib.request import Request, urlopen


class GitHub:
    def __init__(self, token=None, repository=None):
        self.token = token or os.environ["GH_TOKEN"]
        self.repository = repository or os.environ["GITHUB_REPOSITORY"]

    def request(self, method, endpoint, data=None):
        if not endpoint.startswith("/") or endpoint.startswith("//"):
            raise ValueError("Use a GitHub API path")
        request = Request("https://api.github.com" + endpoint,
                          data=None if data is None else json.dumps(data).encode(), method=method,
                          headers={"Authorization": "Bearer " + self.token,
                                   "Accept": "application/vnd.github+json",
                                   "X-GitHub-Api-Version": "2022-11-28"})
        try:
            with urlopen(request, timeout=45) as response:
                raw = response.read()
                return json.loads(raw) if raw else None
        except HTTPError as error:
            raise RuntimeError(f"GitHub {method} {endpoint}: HTTP {error.code}") from None

    def repo(self, method, path, data=None):
        endpoint = f"/repos/{self.repository}" + (f"/{path}" if path else "")
        return self.request(method, endpoint, data)

    def pages(self, path):
        separator = "&" if "?" in path else "?"
        for page in range(1, 101):
            values = self.repo("GET", f"{path}{separator}per_page=100&page={page}")
            yield from values
            if len(values) < 100:
                return
        raise ValueError("API pagination limit exceeded")
