# Testing strategy

Evidence-Driven Testing, Ground-Truth Validation, Real-Device Verification, Fault-Injection Testing, Long-Running Stability Testing, Diagnostic Accuracy & Coverage Verification and Mandatory Release Acceptance Gates.

Use JUnit, Kotest Property, AndroidX/Compose tests, Room migration tests, Android benchmarks, static analysis and controlled end-to-end scenarios. Unit, property, integration, database, contract, instrumentation, UI, security, performance, energy, soak and regression tests. Verify critical invariants independently of code coverage.

Fault injection: process termination, force stop, reboot, Doze, App Standby, Battery Saver/extreme saver, permission revocation, network loss, DNS failure, Wi-Fi/cellular switching, active VPN, clock/time zone changes, queue overflow, disk full, DB corruption, app/OS update, thermal throttling, duplicate and out-of-order observations. Use controlled ground truth and known negative controls. Check recovery and honest coverage gaps. Unknown when evidence is unavailable is correct; falsely reporting healthy is critical.

Measure per capability precision, recall, false-positive/negative rates, detection/recovery latency, coverage, unknown rate, monitor availability and diagnostic accuracy, with denominators, ground truth and conditions. Establish capability-specific acceptance thresholds from evidence; no invented universal accuracy.

Initial branch coverage targets: contracts/evidence/security-critical >=95%; monitoring integrity/statistics/correlation/incidents >=90%; data >=85%; application >=80%; UI critical flows. These are engineering targets, not evidence of correctness. Soak intervals 1h, 24h, 72h, 7d, 30d; 30-day stability evidence required for first stable release, not every patch. Validate memory, storage, scheduled work, baseline behavior, coverage and false alarms.

Test all supported APIs on emulator and physical hardware; see COMPATIBILITY_MATRIX.md. Record commit/artifact, device/OS, scenario, configuration, expected and actual results, limitations, and reproducibility instructions under docs/evidence. No fabricated or inferred physical results. Reuse still-applicable evidence with explicit justification.
