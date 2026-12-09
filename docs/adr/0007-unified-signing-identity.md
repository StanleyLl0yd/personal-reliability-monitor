# ADR-0007: Unified Signing Identity

Status: accepted by owner, 2026-12-09 (signing strategy only).

Use one owner-controlled app-signing identity for official Uptivue installations across RuStore, Google Play and standalone GitHub Releases. The owner reports having an existing release signing key used for RuStore releases and intended for Google Play. Reuse that key subject to verifying its suitability; do not generate or replace a main release key without owner authorization. No existing key material, parameters, fingerprints or store configuration have been inspected.

Distinguish the app-signing key (signs installed APKs) from store upload keys (authenticate uploaded bundles). Configure Play App Signing with the owner's existing app-signing identity and separate upload key where required; follow actual RuStore AAB signing requirements. Verify the same installed APK signing certificate or approved compatible signing lineage across channels, application ID, supported update paths and versionCode. No promise of cross-store purchase portability. Verify key algorithm, validity, store eligibility and certificate fingerprints before publication. Shared signing keys across projects increase compromise impact; do not assume project-specific isolation.

Ordinary development/debug builds use the automatically managed Android debug key. No manual debug-key provisioning or access to production signing secrets is needed. A debug-signed APK cannot normally update a release-signed APK with the same application ID, or vice versa. Use a dedicated test device/profile or an appropriately isolated development variant when needed; never silently change the official application ID. Verify actual release-signed candidates separately before publication.

Preserve existing SECURITY.md requirements: isolated release signing, protected secrets, encrypted backups, least privilege, no private keys/passwords in Git, logs or chat, public certificate fingerprint verification. Any actual security-affecting implementation/configuration requires independent security review. No new key, secret, signing workflow or store change authorized by this document.

Official references for practical verification:
- https://developer.android.com/studio/publish/app-signing
- https://www.rustore.ru/help/developers/publishing-and-verifying-apps/app-publication/new-version-app/upload-aab

Planning approval only. Implementation and publication still require explicit authorization.
