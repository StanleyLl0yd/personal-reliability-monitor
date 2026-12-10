# M1 independent security review remediation

Independent review: UPTIVUE-ISR-20261210-PR13-7481356, GitHub review 6276966013, exact base 879e75c69ef0c9713b5e98210cd648fd51ae5a96 and head 74813567eec9839ef65bd6dbada11b57b2e0266a. Decision CHANGES_REQUIRED. Six blockers, two pre-distribution findings. No merge or self-approval.

UV-ISR-003: replace unguarded shell ADB sequence with Python preflight and explicitly serial-targeted harness. Require GitHub-hosted Actions, exact emulator-5554, single connected emulator, qemu property, disposable key at CI-created RUNNER_TEMP/ci-only.p12, absence of production signing configuration and both APK signers verified against the actual disposable certificate before any device mutation. Negative mocked tests cover local/self-hosted, unexpected/physical serial, absent/official signing, either wrong signer, extra device and failed emulator property; prove no emulator factory or destructive operation after failed preflight. Actual CI verification and independent re-review pending. No new dependency or production signing change.

Other findings UV-ISR-001/002/004/005/006 remain blocking. UV-ISR-007/008 remain mandatory before distribution. Track remediation and request independent exact-head re-review after actual evidence.
