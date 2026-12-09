# M1 bootstrap evidence

2026-12-09 — initial implementation proposed; no Android build, installation, test result or diagnostic capability is yet verified.

Baseline main: 879e75c69ef0c9713b5e98210cd648fd51ae5a96. Repository tree was documentation and branding only. Owner authorized M1–M8 implementation.

Selected baseline: API 37, AGP 9.1.1, Gradle 9.3.1, built-in Kotlin 2.2.10, JDK 21 (JVM 17 bytecode), Hilt 2.59.2 and KSP 2.3.6. Compatibility references: https://developer.android.com/build/releases/agp-9-1-0-release-notes and https://developer.android.com/build/migrate-to-built-in-kotlin. SDK package resolution and dependency compatibility require actual CI verification. No preview fallback.

Initial application scope: five navigation destinations, temporary theme selection, bilingual strings, exact canonical icon paths, bounded user-requested storage tests, typed provenance and point-only coverage. No permissions or network access. The 100-row test-only cap is an engineering safety bound for synthetic records, not an approved product retention or Free/Pro limit. No real monitoring claims.

Remaining M1: successful stable SDK resolution and build; Gradle wrapper and verified dependency metadata/locking; security scans and mandatory checks; independent review; Room schema snapshot and migration/failure/device tests; persistent Proto DataStore settings; production asset/accessibility checks; protected integration and post-merge verification; actual release signing setup and physical acceptance. No CI-only package is an owner-device artifact. Do not mark the milestone complete from a successful build alone.

## First CI attempt

[Run 48388900603](https://github.com/StanleyLl0yd/uptivue/actions/runs/48388900603), head 3885eceef6369395987368cb277621b0091cea95, failed before compilation: stable-channel SDK manager could not find `platforms;android-37`. Checkout, JDK 21, Android tools and Gradle setup succeeded; build/tests/package checks were skipped. Correct package identifier to `platforms;android-37.0` and retry without SDK downgrade or preview.

Gradle 9.3.1 wrapper files obtained from upstream gradle/gradle v9.3.1. Official distribution and wrapper JAR checksums from https://gradle.org/release-checksums/ are pinned and CI validates the JAR before execution. Wrapper execution is not yet verified.

## Second M1 batch

Run 48389216645, head 3150dd7b99a564e7bb414106d87d951e29f929bc: wrapper SHA-256, stable `platforms;android-37.0` installation and disposable CI key setup succeeded; build status was in progress at last inspection. Do not infer compilation success.

Added persistent Proto DataStore appearance preferences with explicit corruption/unavailable handling; serializer tests; release instrumentation smoke for test recording, process restart, history deletion and unknown coverage; dependency review, CodeQL, Gitleaks and Dependabot configuration; package native ABI/ELF alignment checks. Protobuf Gradle plugin 0.10.1 supports AGP 9 per upstream release notes. The new workflows and tests are unverified until actual runs finish. Bootstrap lock/checksum generation produces review candidates only; remove write flags and enforce committed metadata after review. No production signing secret or physical evidence.

Run 48389216645 concluded failure at root Gradle configuration: Kotlin JVM plugin marker `org.jetbrains.kotlin.jvm:org.jetbrains.kotlin.jvm.gradle.plugin:2.2.10` did not resolve from configured repositories. No compilation or tests ran. Keep the approved stable toolchain; map Kotlin plugin IDs explicitly to their published implementation modules and retry. Compile SDK uses AGP's release(37) DSL, matching the installed 37.0 SDK.

## Third CI attempt and corrective change

Run 48389961195 failed resolving the explicit Kotlin Gradle plugin module 2.2.10 before compilation. This is a runner dependency-resolution failure, not proof the published version does not exist. Security run 48389961234: Gitleaks and dependency review succeeded; CodeQL failed. Upgrade the independently selected Kotlin plugin to stable 2.4.20, compatible with the selected Gradle and AGP versions per https://kotlinlang.org/docs/gradle-configure-project.html. Prioritize Maven Central and check both Kotlin plugin POMs before build. Actual successful resolution remains to be demonstrated; no preview fallback, no SDK downgrade.

## Fourth build attempt

[Run 48390757497](https://github.com/StanleyLl0yd/uptivue/actions/runs/48390757497) at 9390137e4e6726106eebd0e106ce542ffb0ec601 resolved Kotlin 2.4.20 and progressed to :app:hiltJavaCompileRelease, which failed because Hilt 2.59.2 supports metadata up to 2.3.0. Hilt 2.60 adds support for Kotlin 2.4 metadata; 2.60.1 fixes subsequent regressions. Pin 2.60.1 (https://github.com/google/dagger/releases/tag/dagger-2.60.1). Successful complete build and tests still pending.

## Protected signing preparation

Added a local/CI runner helper implementing ADR-0007 with a temporary private directory, Java-properties escaping, certificate SHA-256 verification before build, removal of signing inputs from child environment, mutually exclusive CI and permanent signing modes, and cleanup when the build returns or fails. This is preparation only: no permanent key material, protected environment configuration, actual signature, owner-device build, or publication verified. Mock-based tests are included, and require execution. Production signing workflow activation remains blocked on independent review, verified main, protected environment and actual owner-provisioned signing identity.

## Fifth build attempt

[Run 48391639550](https://github.com/StanleyLl0yd/uptivue/actions/runs/48391639550) on d21ae98a91e05efb307bcce166db4e0b655c1410 confirmed :core:test, :app:testReleaseUnitTest, :app:lintRelease, :app:assembleRelease and :app:bundleRelease completed with Hilt 2.60.1. R8 failed for the AndroidTest package only, missing com.google.errorprone.annotations.CanIgnoreReturnValue and MustBeClosed. Add explicit test-only error_prone_annotations:2.36.0, no dontwarn or production shrinker changes. Package inspection and emulator acceptance were skipped, so no complete CI result. Previous [Security run 48390757505](https://github.com/StanleyLl0yd/uptivue/actions/runs/48390757505) passed at 9390137; fresh review required after code changes.

Signing helper verification: Python unittest suite 7/7 passed in local Linux Python environment; actual git blob hashes of tested source and test match 4398b86cf4e6cf78901c88fa4cf5b494df50a5da and 8e03ca4279e69953712641fea33a2e3c38512a53. Separate JDK 21 keytool fixture test generated a disposable one-day PKCS12 test key, verified expected public fingerprint, rejected mismatch without invoking build, confirmed cleanup and secret removal from child environment. No Android app package or owner key used. Include tests in normal CI. Official signing helper is only for isolated protected main acceptance workflows with no Gradle daemon/configuration/build caches and guaranteed runner cleanup; branch guard is defense in depth, not a substitute for protected environment and independent review.

## Sixth build attempt

[Run 48392592490](https://github.com/StanleyLl0yd/uptivue/actions/runs/48392592490) at b4e3f0d3ba226925f858d4cd101f38ad3ba5acb6 resolved the missing Error Prone annotation types but R8 reported a missing javax.lang.model.element.Modifier in IncompatibleModifiers.value. Upstream documents CLASS retention (https://errorprone.info/api/latest/com/google/errorprone/annotations/IncompatibleModifiers.html) and this Android compiler-metadata issue (https://github.com/google/error-prone/issues/2122). Add a single exact test-only dontwarn for this compiler enum via testProguardFiles; no production R8 rule, no broad warning suppression, no debug package. Confirm test APK execution and production APK checks. Security run 48391639618 passed on d21ae98a91e05efb307bcce166db4e0b655c1410.
