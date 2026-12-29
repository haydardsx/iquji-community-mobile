"""验证严格大于阈值才提示，且保留聚合良好的源码。"""
import contextlib
import io
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch

from source_review import guidance, review


class SourceReviewTests(unittest.TestCase):
    def test_boundary_and_nonblocking_reviews(self):
        self.assertIsNone(guidance(600))
        self.assertIn("Assess", guidance(601))
        self.assertEqual(guidance(601), guidance(800))
        self.assertIn("coupling", guidance(801))
        self.assertEqual(guidance(801), guidance(1000))
        self.assertIn("Review structure", guidance(1001))
        with tempfile.TemporaryDirectory() as directory, contextlib.chdir(directory):
            Path("example.py").write_bytes(b"# x\r\n" * 1000 + b"# last")
            output = io.StringIO()
            with patch("source_review.subprocess.check_output", return_value=b"example.py\0"), \
                    contextlib.redirect_stdout(output):
                self.assertIsNone(review("HEAD"))
            self.assertIn("1001 lines", output.getvalue())
            self.assertIn("Review structure", output.getvalue())
