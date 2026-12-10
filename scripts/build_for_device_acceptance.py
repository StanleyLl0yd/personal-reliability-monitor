#!/usr/bin/env python3
"""Build a privately retained, permanently signed acceptance package from verified main."""
import argparse
import base64
import getpass
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
import tempfile

from verify_apk_signer import verify as verify_apk_signer
from verify_native_alignment import verify as verify_native
from with_release_signing import run_signed, SigningError, SECRET_NAMES, FINGERPRINT_NAME

ROOT = Path(__file__).resolve().parents[1]
ORIGINS = {
    "https://github.com/StanleyLl0yd/uptivue.git",
    "https://github.com/StanleyLl0yd/uptivue",
    "git@github.com:StanleyLl0yd/uptivue.git",
    "ssh://git@github.com/StanleyLl0yd/uptivue.git",
}
WRAPPER_SHA = "b3a875ddc1f044746e1b1a55f645584505f4a10438c1afea9f15e92a7c42ec13"


def require(condition, message):
    if not condition:
        raise ValueError(message)


def command(*args, env=None, capture=True):
    return subprocess.run(
        args, cwd=ROOT, env=env, check=True, text=True,
        stdout=subprocess.PIPE if capture else None,
        stderr=subprocess.STDOUT if capture else None,
    ).stdout


def git(*args):
    return command("git", *args).strip()


def verify_checkout(expected):
    require(re.fullmatch(r"[a-f0-9]{40}", expected), "Expected a full verified commit SHA")
    require(git("branch", "--show-current") == "main", "Use the protected main branch")
    require(git("rev-parse", "HEAD") == expected, "Unexpected local commit")
    require(not git("status", "--porcelain", "--untracked-files=all"), "Working tree is not clean")
    require(git("remote", "get-url", "origin") in ORIGINS, "Unexpected origin")
    command("git", "fetch", "--no-tags", "origin", "refs/heads/main")
    require(git("rev-parse", "FETCH_HEAD") == expected, "Remote main differs from verified commit")


def inspect_badging(report):
    identity = re.search(
        r"^package: name='com\.sl\.uptivue' versionCode='([1-9][0-9]*)' versionName='((?:0|[1-9][0-9]*)\.(?:0|[1-9][0-9]*)\.(?:0|[1-9][0-9]*))'",
        report, re.MULTILINE,
    )
    require(identity is not None, "Unexpected application identity or version")
    require("sdkVersion:'33'" in report.splitlines(), "Unexpected minSdk")
    require("targetSdkVersion:'37'" in report.splitlines(), "Unexpected targetSdk")
    require("application-debuggable" not in report, "Debuggable package refused")
    return int(identity.group(1)), identity.group(2)


def sha256(path):
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def build(args):
    require(os.environ.get("GITHUB_ACTIONS") != "true", "Local acceptance only; no public workflow artifact")
    require(not any(os.environ.get(key) for key in (*SECRET_NAMES, "UPTIVUE_CI_KEYSTORE", "UPTIVUE_RELEASE_SIGNING_PROPERTIES")),
            "Remove inherited signing configuration before local acceptance")
    fingerprint = args.certificate.replace(":", "").lower()
    require(re.fullmatch(r"[0-9a-f]{64}", fingerprint), "Expected verified certificate SHA-256")
    output = args.output.resolve()
    require(not output.exists() and not output.is_relative_to(ROOT), "Use a new private output directory outside the repository")
    key_path = args.keystore.resolve()
    require(key_path.is_file() and not key_path.is_relative_to(ROOT), "Use the existing key outside the repository")
    verify_checkout(args.commit)
    require(sha256(ROOT / "gradle/wrapper/gradle-wrapper.jar") == WRAPPER_SHA, "Gradle wrapper checksum mismatch")
    java_home_value = os.environ.get("JAVA_HOME")
    require(java_home_value, "Set JAVA_HOME to the actual JDK 21 installation")
    java_home = Path(java_home_value).resolve()
    java = str(java_home / "bin/java")
    require(Path(java).is_file() and (java_home / "bin/keytool").is_file(), "JDK 21 required")
    version = command(java, "-XshowSettings:properties", "-version")
    require(re.search(r"^\s*java\.specification\.version = 21\s*$", version, re.MULTILINE), "JDK 21 required")
    sdk = Path(os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT") or "")
    require(sdk.is_absolute() and (sdk / "platforms/android-37.0/android.jar").is_file(), "Stable Android SDK 37.0 required")
    tools = sdk / "build-tools/37.0.0"
    for tool in ("apksigner", "aapt", "zipalign"):
        require((tools / tool).is_file(), "Android build-tools 37.0.0 required")

    require(sys.stdin.isatty(), "An interactive trusted terminal is required for password entry")
    env = dict(os.environ)
    env["JAVA_HOME"] = str(java_home)
    env["PATH"] = str(java_home / "bin") + os.pathsep + env.get("PATH", "")
    env.update({
        "ANDROID_KEYSTORE_BASE64": base64.b64encode(key_path.read_bytes()).decode("ascii"),
        "ANDROID_KEYSTORE_PASSWORD": getpass.getpass("Keystore password: "),
        "ANDROID_KEY_ALIAS": args.alias,
        "ANDROID_KEY_PASSWORD": getpass.getpass("Key password: "),
        FINGERPRINT_NAME: fingerprint,
    })
    with tempfile.TemporaryDirectory(prefix="uptivue-acceptance-") as directory:
        private = Path(directory)
        env["RUNNER_TEMP"] = directory
        env["GRADLE_USER_HOME"] = str(private / "gradle")
        try:
            status = run_signed([
                str(ROOT / "gradlew"), "--no-daemon", "--no-build-cache",
                "--no-configuration-cache", "--dependency-verification=strict",
                "--project-cache-dir", str(private / "project-cache"),
                "clean", ":app:bundleRelease", ":app:assembleRelease",
            ], env)
        finally:
            for name in SECRET_NAMES:
                env.pop(name, None)
        require(status == 0, "Signed acceptance build failed")

    apk = ROOT / "app/build/outputs/apk/release/app-release.apk"
    aab = ROOT / "app/build/outputs/bundle/release/app-release.aab"
    mapping = ROOT / "app/build/outputs/mapping/release/mapping.txt"
    require(all(p.is_file() and p.stat().st_size for p in (apk, aab, mapping)), "Missing release artifacts")
    report = command(str(tools / "apksigner"), "verify", "--verbose", "--print-certs", str(apk))
    verify_apk_signer(report, fingerprint)
    command(str(tools / "zipalign"), "-c", "-P", "16", "4", str(apk))
    code, version_name = inspect_badging(command(str(tools / "aapt"), "dump", "badging", str(apk)))
    command(java, str(ROOT / "scripts/VerifyBundle.java"), str(aab), fingerprint)
    verify_native(apk)
    verify_native(aab)
    require(not git("status", "--porcelain", "--untracked-files=all"), "Tracked build baseline changed; refuse delivery")

    output.mkdir(mode=0o700, parents=False)
    artifacts = {}
    for source, name in ((aab, f"uptivue-{version_name}.aab"), (apk, f"uptivue-{version_name}.apk"), (mapping, "mapping.txt")):
        target = output / name
        shutil.copyfile(source, target)
        target.chmod(0o600)
        artifacts[name] = sha256(target)
    manifest = {
        "commit": args.commit, "applicationId": "com.sl.uptivue",
        "versionCode": code, "versionName": version_name,
        "certificateSha256": fingerprint, "artifacts": artifacts,
        "purpose": "private physical acceptance, not publication or store-upload authorization",
    }
    receipt = output / "acceptance.json"
    receipt.write_text(json.dumps(manifest, indent=2) + "\n", encoding="utf-8")
    receipt.chmod(0o600)
    print("Verified local acceptance artifacts:", output)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--commit", required=True, help="Independently reviewed and verified protected main SHA")
    parser.add_argument("--certificate", required=True, help="Independently verified app-signing certificate SHA-256")
    parser.add_argument("--keystore", required=True, type=Path)
    parser.add_argument("--alias", required=True)
    parser.add_argument("--output", required=True, type=Path, help="New private local directory outside repository")
    args = parser.parse_args()
    try:
        os.chdir(ROOT)
        os.umask(0o077)
        build(args)
        return 0
    except (ValueError, SigningError) as error:
        print(str(error), file=sys.stderr)
        return 1
    except (OSError, subprocess.SubprocessError):
        print("Acceptance build or verification failed; no publication authorized.", file=sys.stderr)
        return 1


if __name__ == "__main__":
    sys.exit(main())
