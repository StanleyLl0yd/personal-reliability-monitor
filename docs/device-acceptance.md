# Private physical-device acceptance

Do not use the CI-only APK, a debug APK, or an artifact from a public Actions run on the owner's device. The owner-controlled existing app-signing key must be verified before an actual release-signed build. This local procedure does not publish an artifact, upload a bundle to a store, or grant release approval.

Prerequisites: independent review and protected integration complete, actual main commit verified with required CI, JDK 21 (set JAVA_HOME to its actual installation, not the macOS java launcher), stable SDK 37.0/build-tools 37.0.0, local Python 3.11+ and the owner-selected existing keystore outside the checkout. Verify the public certificate fingerprint against the owner's trusted certificate/key inventory; do not copy any assumed fingerprint from another project. Never send keystore or passwords to chat or commit them. The tool is for a trusted macOS/Linux shell on a machine controlled by the owner.

Run on the verified clean main checkout, substituting the actual independently verified values:

```bash
python3 scripts/build_for_device_acceptance.py \
  --commit '<verified-full-main-sha>' \
  --certificate '<verified-public-certificate-sha256>' \
  --keystore '/private/path/to/existing-keystore' \
  --alias '<existing-key-alias>' \
  --output "$HOME/uptivue-acceptance-0.1.0"
```

Run from an interactive trusted terminal; passwords are requested without echo. The script confirms current remote main, clean checkout, wrapper checksum, toolchain, expected signing identity, numeric version, package ID and SDK bounds, APK/AAB signing, APK zip alignment and native ELF/ABI compatibility; writes AAB, APK, mapping and a hash/commit/certificate receipt to a new private local directory. It does not create a release. The AAB signed by the app-signing key is for acceptance evidence, not assumed to be the correct store-upload artifact. Store-upload certificate, SBOM, attestations, full audits and all applicable distribution gates remain separate. Verify output and retain it privately; Gradle's local ignored build outputs also contain signed packages, so keep the checkout private and remove those outputs after recording acceptance.

Install only the verified APK from that private directory on the intended device. Record the actual artifact hash, device model/ABI/API/page size, installation and launch, test-observation creation and history, process restart, history retention and deletion, appearance persistence, failures and limitations in the relevant evidence document. Do not treat this procedure or a completed build as proof of physical acceptance. Never report real user data, device identifiers or secrets.
