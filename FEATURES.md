# Approved functional scope

All capabilities below are approved product requirements, not implemented or validated functionality. Feature admission requires the evidence and release gates in RELIABILITY_MATRIX.md, TESTING.md and RELEASE_CRITERIA.md. Android version, OEM, permissions, observation coverage and resource constraints apply.

## Functional subsystems

| ID | Subsystem | Required product functionality |
| --- | --- | --- |
| F01 | Reliability Dashboard | Contract outcomes, active incidents, recent checks, source availability, freshness and unknowns separately; no global health score |
| F02 | Reliability Contracts | Ready-made templates, visual editor, schedules, conditions, dependencies and grace periods |
| F03 | Digital Flight Recorder | Unified local timeline, filters, search, event details and bookmarks |
| F04 | Monitoring Integrity | Per-source permissions, availability, observation gaps, freshness, interruption and recovery |
| F05 | Notification Reliability | Observed notification posting, patterns, expected notification events and deviations; no message-content collection by default |
| F06 | Background Reliability | Own scheduled probes, execution lateness and observable system restrictions |
| F07 | Network Reliability | Connection state, DNS/TCP/TLS/HTTP checks, IPv4/IPv6, network transitions and selected endpoint availability |
| F08 | System Change Monitor | Observable OS, accessible package, network and power-context changes |
| F09 | Adaptive Analytics | Personal contextual baselines, robust statistics, anomalies and changes |
| F10 | Incident Management | Grouping, timeline, evidence-linked hypotheses, recommendations and recovery confirmation |
| F11 | Personal Regression Testing | Versioned before/after comparisons under comparable conditions, with confounders and coverage |
| F12 | Diagnostic Sessions | Time-bounded intensified monitoring and controlled checks, cancellation and explicit scope |
| F13 | Reliability Reports | Summaries, charts, history and JSON/CSV/HTML export within tier and privacy rules |
| F14 | Widgets & Notifications | Specific observed state, freshness, coverage and meaningful incident alerts |

All use the common evidence model, local timeline, contextual analysis and diagnostic semantics. Observation, interpretation, hypothesis and unknown must remain distinguishable.

## Reliability contracts

| Type | Example expectation |
| --- | --- |
| Periodic | Selected notification is observed every 12 hours |
| Deadline / one-off | Selected observable event occurs before 09:00 |
| Heartbeat | A configured observable source confirms activity periodically |
| Latency | Own network probe completes within 2 seconds |
| Availability | Selected home server is reachable via the intended path |
| Conditional | After joining home Wi-Fi, expect the configured NAS check to succeed |
| Dependent | Evaluate an endpoint expectation only when its required connection condition holds |
| State | A specific observable state satisfies a configured condition |
| Regression | Comparable measurements after a change do not materially deteriorate |

Templates must explain permissions, evidence source, trigger, schedule, tolerance and what the result actually means. Simple contracts are Free; complex compositions, advanced dependency graphs and dedicated regression workflows are Pro. A dependency that is unavailable or unobserved cannot be silently treated as satisfied. Evaluate only applicable conditions; distinguish unknown conditions from confirmed false conditions. An expected notification appearing late is late relative to the contract, not proven push-delivery latency. Never infer a third-party event occurred or failed solely from an unobserved interval.

## Free / Pro allocation

Both tiers share the same trustworthy observation and diagnostic foundation. Pro never changes the meaning or quality of underlying evidence.

| Feature | Free | Pro |
| --- | --- | --- |
| Core monitoring | Yes | Yes |
| Notification Reliability | Yes | Yes |
| Network Reliability | Yes | Yes |
| Background Reliability | Yes | Yes |
| System Change Monitor | Yes | Yes |
| Digital Flight Recorder | Yes | Yes |
| Monitoring Integrity | Yes | Yes |
| Basic reliability contracts | Yes | Yes |
| Basic personal baselines | Yes | Yes |
| Anomaly detection | Yes | Yes |
| Incident detection | Yes | Yes |
| Diagnostic explanations | Yes | Yes |
| Simple / Expert mode | Yes | Yes |
| Eco / Balanced / Enhanced | Yes | Yes |
| Basic diagnostic session | Yes | Yes |
| Basic widgets | Yes | Yes |
| JSON/CSV export | Yes | Yes |
| Access to and deletion of own data | Yes | Yes |
| Complex composite contracts | No | Yes |
| Advanced dependency graphs | No | Yes |
| Advanced analytics and statistics | No | Yes |
| In-depth incident investigation tools | No | Yes |
| Dedicated Personal Regression Testing | No | Yes |
| Extended history within quotas | No | Yes |
| Custom diagnostic scenarios | No | Yes |
| Advanced automation | No | Yes |
| Professional HTML reports | No | Yes |
| Additional widgets | No | Yes |

Basic manual troubleshooting and retesting remain Free. Pro regression testing adds structured comparable-run management and analysis, not exclusive access to recovery evidence. Expert mode and monitoring intensity are not entitlements. All tiers retain diagnostic explanations and evidence access, privacy, security, coverage transparency, basic export/deletion and safe resource management. Numerical limits, default retention sizing, prices and store payment availability remain to be determined using practical evidence. No arbitrary degradation or deletion to drive upgrades.

## Product boundaries

No antivirus, RAM cleaner, phone booster, ad blocker, general-purpose VPN, parental control, message interception, covert monitoring, automatic system-setting changes, remote device control or mandatory cloud/AI services. No root, accessibility-based monitoring, device owner/admin or privileged monitoring in the approved implementation. Optional advanced diagnostics (VPNService, ADB, Shizuku or independent observation) remain separate research, not commitments.

Notification observation proves only observed accessible posts, not all pushes or server send times. Background probes establish their own execution, not other apps' internal tasks or audible alarms. Package visibility is limited; never promise full inventory or updates. Network probes establish selected endpoint/path outcomes, not arbitrary app traffic. See RELIABILITY_MATRIX.md.

## Maturity

Users must be able to set up monitoring without specialist knowledge, configure an expectation, identify meaningful violations, distinguish evidence from unknowns, inspect preceding events, obtain grounded recommendations, confirm recovery or compare changes, retain/export history and control resources and data. Dedicated regression tooling is Pro; basic recovery verification is Free. See USER_SCENARIOS.md for acceptance scenarios. The approved scope is not a claim of market uniqueness or proven demand; its potential differentiation is the integrated expectation-driven workflow.
