# M1 bootstrap evidence

2026-12-09 — initial implementation proposed; no Android build, installation, test result or diagnostic capability is yet verified.

Baseline main: 879e75c69ef0c9713b5e98210cd648fd51ae5a96. Repository tree was documentation and branding only. Owner authorized M1–M8 implementation.

Selected baseline: API 37, AGP 9.1.1, Gradle 9.3.1, built-in Kotlin 2.2.10, JDK 21 (JVM 17 bytecode), Hilt 2.59.2 and KSP 2.3.6. Compatibility references: https://developer.android.com/build/releases/agp-9-1-0-release-notes and https://developer.android.com/build/migrate-to-built-in-kotlin. SDK package resolution and dependency compatibility require actual CI verification. No preview fallback.

Initial application scope: five navigation destinations, temporary theme selection, bilingual strings, exact canonical icon paths, bounded user-requested storage tests, typed provenance and point-only coverage. No permissions or network access. The 100-row test-only cap is an engineering safety bound for synthetic records, not an approved product retention or Free/Pro limit. No real monitoring claims.

Remaining M1: successful stable SDK resolution and build; Gradle wrapper and verified dependency metadata/locking; security scans and mandatory checks; independent review; Room schema snapshot and migration/failure/device tests; persistent Proto DataStore settings; production asset/accessibility checks; protected integration and post-merge verification; actual release signing setup and physical acceptance. No CI-only package is an owner-device artifact. Do not mark the milestone complete from a successful build alone.

## First CI attempt

[Run 48388900603](https://github.com/StanleyLl0yd/uptivue/actions/runs/48388900603), head 3885eceef6369395987368cb277621b0091cea95, failed before compilation: stable-channel SDK manager could not find `platforms;android-37`. Checkout, JDK 21, Android tools and Gradle setup succeeded; build/tests/package checks were skipped. Correct package identifier to `platforms;android-37.0` and retry without SDK downgrade or preview.

Gradle 9.3.1 wrapper files obtained from upstream gradle/gradle v9.3.1. Official distribution and wrapper JAR checksums from https://gradle.org/release-checksums/ are pinned and CI validates the JAR before execution. Wrapper execution is not yet verified.
