# Release criteria

Public stable release requires evidence for all applicable gates, no unresolved blocking findings and owner-authorized publication.

| Gate | Required evidence |
| --- | --- |
| Functional | Approved user scenarios work end to end |
| Evidence | Each advertised capability validated against ground truth |
| Coverage | Missing data, limitations and unknowns reported accurately |
| Reliability | Failure/recovery, migration and stability tests |
| Security | No blocking vulnerabilities; independent security review where applicable |
| Privacy | Data minimization, consent, deletion, export and disclosure verification |
| Performance | Defined resource budgets measured on representative physical devices |
| Compatibility | Supported APIs, ARM64/x86-64 and 4 KB/16 KB evidence |
| Audit | Required repository-wide reviews and remediations completed |
| Distribution | Signed AAB/APK, mapping, SHA-256, SBOM, attestation and provenance |

PR checks: compilation, Android Lint, Detekt, ktlint, unit/property tests, dependency review, CodeQL Java/Kotlin, secret scanning, relevant instrumentation/UI/migration/performance tests. Configure required checks after actual successful workflows; do not claim checks already exist. Post-merge verification mandatory. Release build isolated from untrusted PRs; stable compatible toolchain and reproducible-build strategy, verify reproducibility rather than assume it. No preview SDK in production.

Full repository audit before first stable and major releases. Full security audit before first stable and material threat-model changes. Architecture review on major changes; dependency audit automated and before release; privacy audit before release and data model changes; performance audit before major releases; release audit every public release. Full audit means whole repository, not a diff. Independent security review cannot be replaced by self-review. Preserve all findings and evidence, close blockers before publication.

AAB primary, APK secondary; RuStore first, Google Play second, GitHub Releases additional. Single codebase; isolated adapters/flavors where needed. Huawei AppGallery and F-Droid conditional, not committed. Signing strategy and publication access pending. No release or version is presently authorized by this document.
