import base64
import hashlib
from pathlib import Path
import stat
import tempfile
import unittest
from unittest.mock import patch
import subprocess

from scripts.with_release_signing import (
    SECRET_NAMES, SigningError, properties_value, run_signed,
)


class ReleaseSigningTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.cert = b"fixture-certificate"
        self.env = {
            "RUNNER_TEMP": self.temp.name,
            "ANDROID_KEYSTORE_BASE64": base64.b64encode(b"fixture-key").decode("ascii"),
            "ANDROID_KEYSTORE_PASSWORD": "fake-store-password",
            "ANDROID_KEY_ALIAS": "fixture",
            "ANDROID_KEY_PASSWORD": "fake-key-password",
            "ANDROID_APP_SIGNING_CERT_SHA256": hashlib.sha256(self.cert).hexdigest(),
        }

    def assert_clean(self):
        self.assertEqual(list(Path(self.temp.name).iterdir()), [])

    def test_java_properties_escaping(self):
        self.assertEqual(properties_value("a b\\\n\t\r😀"), r"a\ b\\\n\t\r\ud83d\ude00")

    def test_missing_and_invalid_inputs_fail_closed(self):
        for name in SECRET_NAMES:
            with self.subTest(name=name), self.assertRaises(SigningError):
                run_signed(["build"], {**self.env, name: ""})
        with self.assertRaises(SigningError):
            run_signed(["build"], {**self.env, "ANDROID_KEYSTORE_BASE64": "!!!"})
        with self.assertRaises(SigningError):
            run_signed(["build"], {**self.env, "ANDROID_APP_SIGNING_CERT_SHA256": "unknown"})
        self.assert_clean()

    def test_pr_or_automatic_signing_refused(self):
        for ref, event in (("refs/pull/13/merge", "pull_request"), ("refs/heads/main", "push")):
            with self.assertRaises(SigningError):
                run_signed(["build"], {
                    **self.env, "GITHUB_ACTIONS": "true", "GITHUB_REF": ref,
                    "GITHUB_EVENT_NAME": event,
                })
        self.assert_clean()

    def test_ci_and_production_signing_mutually_exclusive(self):
        with self.assertRaises(SigningError):
            run_signed(["build"], {**self.env, "UPTIVUE_CI_KEYSTORE": "/fixture"})
        self.assert_clean()

    def test_mismatch_refuses_build_and_cleans_up(self):
        with patch("scripts.with_release_signing.subprocess.run") as execute:
            execute.return_value = subprocess.CompletedProcess([], 0, stdout=b"wrong")
            with self.assertRaises(SigningError):
                run_signed(["build"], self.env)
            self.assertEqual(execute.call_count, 1)
        self.assert_clean()

    def test_certificate_failure_refuses_build(self):
        with patch("scripts.with_release_signing.subprocess.run") as execute:
            execute.return_value = subprocess.CompletedProcess([], 1, stdout=b"")
            with self.assertRaises(SigningError):
                run_signed(["build"], self.env)
            self.assertEqual(execute.call_count, 1)
        self.assert_clean()

    def test_success_and_failed_build_both_remove_material(self):
        for result in (0, 7):
            def execute(args, **kwargs):
                child_env = kwargs["env"]
                self.assertTrue(all(name not in child_env for name in SECRET_NAMES))
                if args[0] == "keytool":
                    self.assertIn("UPTIVUE_KEYTOOL_STOREPASS", child_env)
                    self.assertNotIn(self.env["ANDROID_KEYSTORE_PASSWORD"], args)
                    return subprocess.CompletedProcess(args, 0, stdout=self.cert)
                self.assertNotIn("UPTIVUE_KEYTOOL_STOREPASS", child_env)
                props = Path(child_env["UPTIVUE_RELEASE_SIGNING_PROPERTIES"])
                self.assertEqual(stat.S_IMODE(props.stat().st_mode), 0o600)
                self.assertEqual(stat.S_IMODE(props.parent.stat().st_mode), 0o700)
                self.assertEqual(stat.S_IMODE((props.parent / "release.keystore").stat().st_mode), 0o600)
                self.assertIn("keyAlias=fixture", props.read_text())
                return subprocess.CompletedProcess(args, result)
            with patch("scripts.with_release_signing.subprocess.run", side_effect=execute):
                self.assertEqual(run_signed(["build"], self.env), result)
            self.assert_clean()


if __name__ == "__main__":
    unittest.main()
