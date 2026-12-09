# Reliability capability matrix

Approved capability classes, not implemented or validated features. Every claim must be tested against ground truth and scoped to supported observation conditions. All rows are unverified. Permissions and API/OEM availability must be checked at runtime and in the compatibility matrix.

| Capability / feature | Candidate evidence | Boundary | Status |
| --- | --- | --- | --- |
| Dashboard (F01) | Derived contract outcomes, source state and incident evidence | No global health score; stale/unknown separate | Unverified |
| Expected events and contracts (F02) | Contract windows, conditions and covered source events | Non-observation is not proof of underlying failure; unknown conditions and gaps explicit | Unverified |
| Flight recorder (F03) | Typed durable local observations, provenance and time | Retained observations only; no fabricated history | Unverified |
| Monitoring integrity (F04) | Source lifecycle, permission, freshness and continuity evidence | Unobservable intervals remain unknown; force-stop gaps reconstructed only after resumption | Unverified |
| Notification observation (F05) | Consented notification listener callbacks | Accessible posted notifications, not every push, server timestamp or app internal delivery | Unverified |
| Scheduling reliability (F06) | Own scheduled probes and actual execution | OS scheduling is not exact by default; cannot prove third-party background execution or alarm playback | Unverified |
| Network state (F07) | Platform callbacks and capabilities | Device/network observations, not arbitrary app traffic | Unverified |
| DNS/TCP/TLS/HTTP and IP-family checks (F07) | Own controlled probes with target, path and outcome | Selected target/path only; unavailable or unsupported stages explicit | Unverified |
| System changes (F08) | Accessible OS/package/network/power observations | Limited package visibility, no complete inventory promise | Unverified |
| Contextual anomalies (F09) | Comparable observations and adaptive baseline | Requires sufficient samples; no universal thresholds | Unverified |
| Incident correlation (F10) | Supporting/contradicting evidence, chronology, controlled retests | Hypotheses, not automatic causal attribution | Unverified |
| Regression comparison (F11, Pro) | Versioned comparable test runs | Confounders and coverage recorded; basic recovery checks remain Free | Unverified |
| Diagnostic sessions (F12) | Explicitly bounded own checks, source lifecycle and resource state | No bypass of OS restrictions; cancellation and gaps explicit | Unverified |
| Reports and exports (F13) | Retained evidence, versioned derived summaries and user consent | No unsupported completeness; redact/minimize sensitive fields; basic export Free | Unverified |
| Widgets and alerts (F14) | Specific outcome, freshness, coverage and notification delivery capability | No guarantee of continuous monitoring or alert presentation | Unverified |

For each implemented row record actual API/OEM requirements, consent, negative cases, ground truth, measured precision/recall where meaningful, limitations and evidence links. Include detection latency, observation gaps, recovery and false-positive/negative behavior as applicable. Never mark validated without appropriate evidence. See FEATURES.md, USER_SCENARIOS.md, EVIDENCE_MODEL.md and TESTING.md.
