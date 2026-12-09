# Persistent project checkpoint

2026-12-09 — M0 complete; M1 Engineering Foundation active. Owner explicitly authorized implementation of approved M1–M8 and autonomous protected integration and authorized release delivery. No gate waived.

## Verified baseline and proposed work

Repository StanleyLl0yd/uptivue; protected main at 879e75c69ef0c9713b5e98210cd648fd51ae5a96 before this change. No open PRs at baseline. Ruleset 29126977 active. Initial M1 implementation branch m1/engineering-foundation: Kotlin core, Android Compose/Hilt/Room shell, user-requested test-only evidence, bilingual UI, canonical icon derivative, release-only CI configuration. Second batch adds Proto DataStore appearance settings, retry states, release-config instrumentation smoke, preliminary dependency lock/checksum generation and security workflows. All pending actual verification. See docs/evidence/m1-bootstrap.md. This branch is not proof of a successful build, independent review, integration or device acceptance. Draft PR #13: https://github.com/StanleyLl0yd/uptivue/pull/13. Initial CI run 48388900603 failed before compilation due to unavailable package identifier platforms;android-37. Corrected to platforms;android-37.0; wrapper added with official checksums. Verify actual PR/head/checks before continuing.

## Approved constraints

Follow AGENTS.md, ROADMAP.md, DEVELOPMENT.md, ADR-0001 through ADR-0007 and all product/security policies. Application identity com.sl.uptivue; min 33, target/compile 37; JDK 21; numeric-only versions; release configuration only; permanent owner signing required for physical acceptance. Canonical U-Signal unchanged. No paid activation, new key, altered tiers or limits authorized. All diagnostic capability matrix rows remain unverified.

## Next actions and blockers

1. Verify CI, stable SDK installation, dependency resolution and actual release build. Wrapper checksum and corrected stable SDK installation succeeded in CI run 48389216645; build failed in root configuration resolving Kotlin JVM plugin marker 2.2.10. Explicit module resolution also failed in run 48389961195. Security run 48389961234: Gitleaks and dependency review passed, CodeQL failed. Pin stable Kotlin 2.4.20, use Maven Central first and preflight its POMs; CI run 48390757497 resolved Kotlin 2.4.20 and reached Hilt Java compilation, which failed on metadata 2.4 versus supported 2.3. Upgrade Hilt to stable 2.60.1 (upstream fixes #5177, #5190, #5203, #5204); rerun. Review and commit generated lockfiles, dependency verification metadata and Room schema; remove bootstrap write flags and enforce strict verification. Verify security scans and configure actual mandatory checks. Remediate failures. Do not claim CI success without run evidence.
2. Finish M1: validate the implemented Proto DataStore, schema snapshot/migration and failure tests, UI/accessibility/icon validation and release-config emulator checks. Record actual evidence. Independent security review and protected integration required; no self-approval.
3. Protected signing helper and mutually exclusive Gradle signing configuration proposed in PR #13; verify helper tests and independent review. Prepare protected main-only acceptance workflow and request owner provisioning only when needed. No production secrets available or requested in chat. Verify permanent certificate and actual release APK physical acceptance. CI-only packages cannot substitute.
4. Proceed with M2 network-first workflow and independent tasks while blockers remain. Maintain full audit, physical API matrix, resource and 30-day stability gates. Pricing, retention sizing, merchant eligibility and applicable legal terms remain pending and do not block bootstrap.

Use actual GitHub state; no routine handoff unless essential context is at risk.
