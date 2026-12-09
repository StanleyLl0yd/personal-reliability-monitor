# Architecture

## Approved stack

- Kotlin-first, native-ready, evidence-driven optimization. Pure Kotlin/JVM analytical core independent of Android Framework. No own JNI/NDK/FFI initially; Rust only for a measured need, no duplicate implementation.
- Jetpack Compose and custom Material 3 design system; Pragmatic Modular Clean Architecture, MVVM, UDF, immutable UI state and single source of truth per domain. Event-driven, avoid premature modularization.
- Hilt + KSP, constructor injection; no service locator or KAPT. Coroutines + Flow + Structured Concurrency; StateFlow for state, SharedFlow for ephemeral signals, bounded channels and durable persistence for significant events. No GlobalScope or RxJava. Backpressure, fault isolation, incremental batches and explicit loss reporting.
- Room/SQLite, Proto DataStore, Android Keystore, append-only evidence store, tiered retention and data minimization. WAL, indexes and non-destructive migrations where appropriate. Raw evidence immutable within retention, derived results recomputable, user deletion takes precedence. No requirement for full event sourcing.
- OkHttp + Android Framework Networking; passive-first, adaptive active probes, IPv4/IPv6, GMS independence, zero mandatory infrastructure. Use ConnectivityManager, NetworkCapabilities, LinkProperties, DnsResolver, Socket/SSLSocket and OkHttp EventListener where supported. Explicit target selection, bounded requests, metered awareness, normal TLS validation; no automatic VPN bypass, hidden traffic, mandatory DNS, Firebase or paid API.

## Monitoring

Adaptive Hybrid Monitoring, Event-Driven First, Adaptive Scheduling, Self-Monitoring, Coverage Transparency, Graceful Degradation. Capability-based monitoring; standard platform APIs first, progressive consent. Passive callbacks/listeners/receivers; WorkManager for deferrable work; own AlarmManager probes only where justified and available; temporary correctly typed foreground services for legitimate time-bounded diagnostics. Optional independent observation is future research, not a promise. No permanent foreground service, persistent wakelock, fake service type or Doze bypass. Eco, Balanced (default), Enhanced and time-limited Diagnostic Sessions. Revoked permissions reduce coverage explicitly.

Notification access, usage access and exact alarms are distinct optional capabilities subject to consent and platform policy. No root, accessibility service or device administration requirement. Optional VPNService, ADB or Shizuku diagnostics are research only, subject to security, policy and demonstrated usefulness; not approved product functionality.

## Analytical pipeline

Typed observations and coverage -> rule/expectation evaluation -> incremental statistics and contextual anomaly detection -> correlation and regression analysis -> incidents and explainable findings. Declarative contracts with finite state machines and deterministic evaluation. Version rules, algorithms and context; handle duplicates, out-of-order events, missing data, clock changes and reboot epochs. Replay retained evidence for reproducibility.

Use robust statistics (median, MAD, percentiles, EWMA, rolling windows, online statistics), change-point or time-series analysis only for demonstrated tasks. Require minimum samples, context comparability and baseline protection during incidents. Debounce, hysteresis, grace periods, corroboration, deduplication and recovery confirmation. Correlation is not causation. No mandatory ML, LLM or cloud dependency; introduce ML only with demonstrated benefit. See EVIDENCE_MODEL.md.

## Build

Approved Android application identity: `applicationId = "com.sl.uptivue"` and application module `namespace = "com.sl.uptivue"`. Official distribution variants preserve the same application ID; internal package/module namespaces remain rooted in com.sl.uptivue. See ADR-0006. Unified Signing Identity is approved (ADR-0007); use the owner's existing release key after verification. Use release configuration for installable application packages; no debug build delivery or use. CI-only release packages may use a temporary isolated signing key when required; physical acceptance uses only the actual permanently signed release artifact. See ADR-0007. Channel-specific upload-key setup and release signing verification remain pending.

minSdk 33, targetSdk 37, compileSdk 37; stable compatible toolchain only. JDK 21 LTS build environment; choose compatible JVM bytecode/desugaring separately. Gradle Kotlin DSL, wrapper, version catalog, Compose BOM, dependency locking and verification, R8, resource shrinking, baseline profiles. Fixed stable dependencies, no dynamic versions or SNAPSHOT, minimal repositories. Build/configuration cache where compatible. AAB primary, APK secondary; ARM64 mandatory, x86-64 supported, no dedicated 32-bit native support; managed DEX need not be artificially ABI-restricted. Verify 4 KB/16 KB compatibility including all transitive native libraries. Exact tool versions and SDK availability must be verified before bootstrap; no preview production toolchain.

## Billing and entitlements

Approved Store-Specific Billing Adapters + Local Entitlement Management. Keep billing contracts platform-neutral and isolated from the analytical core, with channel-specific adapters for RuStore and Google Play and a standalone Free build without billing SDKs. Validate completed purchase state and product identity, support restoration, acknowledgement as required, pending/cancelled transactions, refund/revocation reconciliation and offline use after confirmation. Use minimal locally stored entitlement state; treat external and local purchase data as untrusted and do not claim client-only tamper resistance. Do not require a separate account, permanent online validation or mandatory backend. Billing failure must not stop Free monitoring, evidence integrity, user data access or safety functions. Verify actual store requirements and compatibility before implementation; see MONETIZATION.md.

## Product subsystem integration

Implement the approved scope in FEATURES.md using one evidence pipeline and shared timeline, not independent duplicated monitors. Contract evaluation supports periodic, deadline/one-off, heartbeat, latency, availability, conditional, dependent, state and regression expectations. Dependency conditions must distinguish true, false and unknown; avoid cycles or ambiguous evaluation and preserve coverage. Basic checks, incident explanations and recovery are Free; advanced composition, dependency graphs, structured regression and additional tools are entitlement-controlled without altering evidence collection, interpretation or user-data rights. Follow USER_SCENARIOS.md and RELIABILITY_MATRIX.md; choose module boundaries pragmatically during implementation, not one module per feature by default.
