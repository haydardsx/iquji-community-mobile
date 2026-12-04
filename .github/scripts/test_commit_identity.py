"""验证专用 App 的 rebase 提交者例外不放宽项目作者要求。"""
from contextlib import redirect_stdout
from io import StringIO
import os
from pathlib import Path
import subprocess
import tempfile
import unittest

from conventions import GATE_COMMITTER, IDENTITY, commits
from public_tree import check_history


class CommitIdentityTests(unittest.TestCase):
    def test_exact_gate_committer_preserves_project_author(self):
        self.check_identity(IDENTITY, GATE_COMMITTER, True)

    def test_other_bots_or_mismatched_bot_email_are_rejected(self):
        for committer in (("example-bot[bot]", "123+example-bot[bot]" + "@users.noreply.github.com"),
                          (GATE_COMMITTER[0], "123+" + GATE_COMMITTER[1].split("+", 1)[1]),
                          ("example-bot[bot]", GATE_COMMITTER[1])):
            with self.subTest(committer=committer):
                self.check_identity(IDENTITY, committer, False)

    def test_gate_bot_cannot_replace_project_author(self):
        for committer in (IDENTITY, GATE_COMMITTER):
            with self.subTest(committer=committer):
                self.check_identity(GATE_COMMITTER, committer, False)

    def check_identity(self, author, committer, allowed):
        with tempfile.TemporaryDirectory() as directory:
            def git(*arguments, environment=None, data=None):
                return subprocess.check_output(["git", "-C", directory, *arguments], text=True,
                                               input=data, env=environment, stderr=subprocess.DEVNULL).strip()
            git("init", "-q")
            git("config", "user.name", IDENTITY[0])
            git("config", "user.email", IDENTITY[1])
            git("commit", "--allow-empty", "-qm", "chore(mobile): initialize the example")
            base = git("rev-parse", "HEAD")
            tree = git("rev-parse", "HEAD^{tree}")
            environment = {**os.environ, "GIT_AUTHOR_NAME": author[0], "GIT_AUTHOR_EMAIL": author[1],
                           "GIT_COMMITTER_NAME": committer[0], "GIT_COMMITTER_EMAIL": committer[1]}
            head = git("commit-tree", tree, "-p", base, environment=environment,
                       data="fix(mobile): preserve the project author during rebase\n")
            previous = Path.cwd()
            os.chdir(directory)
            try:
                for check in (lambda: commits(base, head), lambda: check_history(head)):
                    with redirect_stdout(StringIO()):
                        if allowed:
                            check()
                        else:
                            with self.assertRaises(ValueError):
                                check()
            finally:
                os.chdir(previous)
