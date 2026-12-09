#!/usr/bin/env python3
"""Run an acceptance build with temporary, certificate-checked signing material."""
import base64
import binascii
import hashlib
import os
from pathlib import Path
import re
import subprocess
import sys
import tempfile

SECRET_NAMES = (
    "ANDROID_KEYSTORE_BASE64",
    "ANDROID_KEYSTORE_PASSWORD",
    "ANDROID_KEY_ALIAS",
    "ANDROID_KEY_PASSWORD",
)
FINGERPRINT_NAME = "ANDROID_APP_SIGNING_CERT_SHA256"


class SigningError(Exception):
    pass


def properties_value(value):
    encoded = value.encode("utf-16-be")
    escapes = {92: "\\\\", 10: "\\n", 13: "\\r", 9: "\\t", 32: "\\ "}
    return "".join(
        escapes.get(unit, chr(unit) if 33 <= unit < 127 else f"\\u{unit:04x}")
        for unit in (
            int.from_bytes(encoded[i:i + 2], "big") for i in range(0, len(encoded), 2)
        )
    )


def write_private(path, data):
    with path.open("xb") as stream:
        os.chmod(path, 0o600)
        stream.write(data)


def run_signed(command, environ):
    if not command:
        raise SigningError("A build command is required.")
    if environ.get("GITHUB_ACTIONS") == "true" and (
        environ.get("GITHUB_REF") != "refs/heads/main"
        or environ.get("GITHUB_EVENT_NAME") != "workflow_dispatch"
    ):
        raise SigningError("Production signing requires a manually dispatched main workflow.")
    if environ.get("UPTIVUE_CI_KEYSTORE") or environ.get("UPTIVUE_RELEASE_SIGNING_PROPERTIES"):
        raise SigningError("Conflicting signing configuration.")
    values = {name: environ.get(name, "") for name in SECRET_NAMES}
    if not all(values.values()):
        raise SigningError("Release signing inputs must be nonempty.")
    expected = environ.get(FINGERPRINT_NAME, "").replace(":", "").lower()
    if not re.fullmatch(r"[0-9a-f]{64}", expected):
        raise SigningError("A verified expected app-signing certificate SHA-256 is required.")
    try:
        payload = base64.b64decode(values["ANDROID_KEYSTORE_BASE64"], validate=True)
    except (ValueError, binascii.Error):
        raise SigningError("Invalid keystore encoding.") from None
    if not payload:
        raise SigningError("Empty release keystore.")
    clean_env = {key: value for key, value in environ.items() if key not in SECRET_NAMES}
    with tempfile.TemporaryDirectory(prefix="uptivue-signing-", dir=environ.get("RUNNER_TEMP")) as directory:
        root = Path(directory)
        keystore = root / "release.keystore"
        properties = root / "signing.properties"
        write_private(keystore, payload)
        certificate_env = dict(clean_env)
        certificate_env["UPTIVUE_KEYTOOL_STOREPASS"] = values["ANDROID_KEYSTORE_PASSWORD"]
        certificate = subprocess.run(
            [
                "keytool", "-exportcert", "-keystore", str(keystore),
                "-alias", values["ANDROID_KEY_ALIAS"],
                "-storepass:env", "UPTIVUE_KEYTOOL_STOREPASS",
            ],
            env=certificate_env,
            stdout=subprocess.PIPE,
            stderr=subprocess.DEVNULL,
            check=False,
        )
        if certificate.returncode or not certificate.stdout:
            raise SigningError("Cannot read the configured signing certificate.")
        if hashlib.sha256(certificate.stdout).hexdigest() != expected:
            raise SigningError("Signing certificate does not match the approved identity.")
        props = {
            "storeFile": str(keystore),
            "storePassword": values["ANDROID_KEYSTORE_PASSWORD"],
            "keyAlias": values["ANDROID_KEY_ALIAS"],
            "keyPassword": values["ANDROID_KEY_PASSWORD"],
        }
        write_private(
            properties,
            "".join(f"{key}={properties_value(value)}\n" for key, value in props.items()).encode("ascii"),
        )
        clean_env["UPTIVUE_RELEASE_SIGNING_PROPERTIES"] = str(properties)
        return subprocess.run(command, env=clean_env, check=False).returncode


def main():
    if len(sys.argv) < 3 or sys.argv[1] != "--":
        print("Usage: with_release_signing.py -- <build command>", file=sys.stderr)
        return 2
    try:
        return run_signed(sys.argv[2:], os.environ)
    except SigningError as error:
        print(str(error), file=sys.stderr)
        return 1
    except (OSError, ValueError):
        print("Signing preparation failed; inspect the protected configuration.", file=sys.stderr)
        return 1


if __name__ == "__main__":
    sys.exit(main())
