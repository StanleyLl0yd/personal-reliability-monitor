# Persistent project checkpoint

2026-12-09 — M0 complete; M1 Engineering Foundation active. Owner authorized M1–M8 implementation and autonomous protected integration/authorized release delivery. No gate waived.

## Repository and verified evidence

Protected main: 879e75c69ef0c9713b5e98210cd648fd51ae5a96 (M0). Active draft [PR #13](https://github.com/StanleyLl0yd/uptivue/pull/13), branch m1/engineering-foundation. Verify actual head and checks first. Ruleset 29126977 active; independent review and required CI configuration pending. No merges or published releases.

M1 code: Kotlin core and Android Compose/Hilt/Room shell, Proto DataStore appearance preferences, bilingual UI, canonical U-Signal derivative, bounded user-requested storage tests, release-only CI, Gradle Wrapper, independent signing helper. Current stable toolchain baseline: SDK 37.0 stable, AGP 9.1.1, Gradle 9.3.1, Kotlin 2.4.20, Hilt 2.60.1, KSP 2.3.6, JDK 21. No preview SDK or debug app packages. Version 0.1.0, namespace/applicationId com.sl.uptivue, min 33/target 37.

[Android run 48393505215](https://github.com/StanleyLl0yd/uptivue/actions/runs/48393505215), commit 758b26a9549bd224057405a7bdda9e093c280a7d: full Gradle build step succeeded (core/release JVM tests, lint, release APK/AAB, release instrumentation APK). APK v2 signature, package identity/version/SDK, zip alignment and jarsigner AAB verification passed. Package ABI gate failed on transitive armeabi-v7a libandroidx.graphics.path.so; emulator skipped. [Security run 48393505082](https://github.com/StanleyLl0yd/uptivue/actions/runs/48393505082) passed all three jobs at the same commit.

Current corrective batch: limit packaged native libraries to arm64-v8a/x86_64; commit generated lockfiles, 960 SHA-256 entries for 566 components, Room v1 schema from the successful build step; strict verification and locking without automatic metadata rewriting; per-entry AAB signer check and APK expected fingerprint check. Baseline is proposed trust-on-first-use, structurally checked but not independently audited against upstream. Strict Android run 48395276365 at e7cdd5b passed tooling tests, Gradle release build and unchanged metadata/schema; package verification stopped at legacy apksigner label mismatch (actual V2 Signer format). Security run 48395276443 passed. Updated parser accepts both actual and legacy formats, rejects unexpected signer count/digest. Fresh CI and actual package ABI/ELF and emulator checks pending. Local tooling 17/17 tests passed on JDK 21/Python, including signed/mismatched/tampered/unsigned bundle fixtures; see docs/evidence/m1-bootstrap.md.

## Independent M2 preparation

Branch m2/availability-contract at 274971d140b0822e92fee4237a69c01c69d14a71 includes deterministic own availability evaluation and incident/path replay, fourteen local case groups passed (Kotlin 1.9.0/JDK 21 exact source/test blobs), endpoint validation, bounded cancellable OkHttp HTTPS HEAD transport and proposed local TLS tests. Transport not yet compiled or invoked in the app; no Internet permission added; official Gradle/JUnit and Android controlled ground truth pending. See docs/evidence/m2-availability.md in that branch. Port focused M2-specific changes to accepted M1 base; do not merge stale stacked M1 history. Review OkHttp advisory and new dependency metadata before integration.

## Next actions and blockers

1. Inspect latest Android/security CI for current PR head. Remediate strict metadata/locks and ABI/package checks; complete API 33 release-config emulator smoke, schema/failure/UX/brand tests; keep actual test scope, no fabricated evidence. Add actual mandatory checks via repo administration after green workflows. Independent security review and protected PR-only squash integration/post-merge verification mandatory; no self-approval.
2. Signing helper validates public fingerprint before isolated build; seven local helper unit tests and real disposable keytool fixture passed. Prepare protected main-only acceptance workflow using ADR-0007; verify protected environment and owner-provisioned existing permanent key, do not request secret values in chat. Actual official certificate, signed APK, physical acceptance remain pending. No CI-only package for owner.
3. Proceed M2 network-first: passive default-network context, encrypted/purpose-limited endpoint config, durable typed evidence, honest unknown/coverage, contract and incident/recovery UI; controlled endpoint tests. M1 active; M2 preparation not completion. Start applicable stability/performance evidence early. All RELIABILITY_MATRIX capability rows remain unverified.
4. Preserve full repository/security audits, physical API matrix, 16 KB including AAB-derived APKs, 30-day first-stable soak, Free/Pro boundaries, licensing, resource budgets and all other policies. Pricing, retention sizing, merchant eligibility and user terms remain pending. No actual payment activation or public release until authorized and accepted.

Use actual GitHub state and existing evidence. No routine context handoff unless essential context is at risk.
