# Reliability capability matrix

All entries are intended capability classes, not implemented or validated features. Every claim must be tested against ground truth and scoped to supported observation conditions.

| Capability | Candidate evidence | Boundary | Status |
| --- | --- | --- | --- |
| Notification observation | Consented notification listener callbacks | Posted notifications observed by listener, not every push or app internal delivery | Unverified |
| Expected events | Contract windows and covered source events | Missing observation is not automatically failure | Unverified |
| Network state | Platform callbacks and capabilities | Device/network observations, not arbitrary app traffic | Unverified |
| DNS/TLS/HTTP checks | Own controlled probes | Only selected target/path and probe outcomes | Unverified |
| Scheduling reliability | Own scheduled probes and actual execution | Cannot prove third-party alarm playback | Unverified |
| Monitoring integrity | Source lifecycle, permission and continuity evidence | Unobservable intervals remain unknown | Unverified |
| Contextual anomalies | Comparable observations and adaptive baseline | Requires sufficient samples; no universal thresholds | Unverified |
| Incident correlation | Supporting/contradicting evidence | Hypotheses, not automatic causal attribution | Unverified |
| Regression comparison | Versioned comparable test runs | Confounders and coverage must be recorded | Unverified |

Extend this matrix with API/OEM requirements, consent, negative cases, ground truth, measured precision/recall, limitations and evidence links before advertising a capability.
