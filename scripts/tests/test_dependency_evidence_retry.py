import sys
import unittest
from datetime import datetime, timezone
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from dependency_evidence import retry_after


class DependencyEvidenceRetryTest(unittest.TestCase):
    def test_numeric(self):
        for value, expected in (("0", 1), ("30", 30), ("120", 120), ("121", None), ("-1", None), ("", None), (None, None)):
            with self.subTest(value=value):
                self.assertEqual(expected, retry_after(value))

    def test_http_date(self):
        now = datetime(2026, 12, 10, 12, 0, tzinfo=timezone.utc)
        self.assertEqual(60, retry_after("Thu, 10 Dec 2026 12:01:00 GMT", now))
        self.assertIsNone(retry_after("Thu, 10 Dec 2026 12:03:00 GMT", now))
        self.assertIsNone(retry_after("Thu, 10 Dec 2026 11:59:00 GMT", now))
        self.assertIsNone(retry_after("invalid", now))
