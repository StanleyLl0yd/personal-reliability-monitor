# User scenarios and product acceptance

Approved user journeys; not test results. Each scenario must be traceable to FEATURES.md and the reliability matrix. Implement positive, negative, missing-coverage and recovery cases with controlled ground truth as appropriate. Record commit, conditions, device, actual result and limitations under docs/evidence.

| ID | User journey | Acceptance |
| --- | --- | --- |
| U01 | First launch and onboarding | Explain value, optional capabilities, data use and intensity in plain language; start useful Free monitoring without mandatory account, billing, GMS or cloud; denied permissions leave available functions usable |
| U02 | Configure an expected notification | Select a permitted source, template, observation window and tolerance; preview meaning and coverage; observed on-time, late, not observed with adequate coverage and unknown are distinct; no claimed server-send timestamp |
| U03 | Check background reliability | Schedule own control work, inspect actual execution and lateness under power constraints; identify unavailable coverage and avoid claims about other apps or audible alarms |
| U04 | Diagnose network problems | Select an explicit endpoint; inspect connection, DNS, TCP, TLS and HTTP outcomes as applicable; distinguish failed stage, unsupported checks and unknown; compare IPv4/IPv6 where meaningful; no VPN bypass |
| U05 | Inspect an incident | Navigate from dashboard to evidence, preceding events, supported hypotheses, contradictory observations and actionable recommendations; deduplicate related violations; no automatic causal claim |
| U06 | Check monitoring integrity | Revoke permission, stop process or simulate missing collection; indicate stale/unknown affected intervals after observation resumes; restore available monitoring without inventing backfill |
| U07 | Investigate a change | View accessible OS/package/power/network events, compare with incident timing, preserve package visibility limits and distinguish chronology from causality |
| U08 | Understand an anomaly | Inspect contextual baseline, sample sufficiency and deviation; do not warn on unsupported comparisons or learn a persistent failure as normal; provide an explanation in both UI modes |
| U09 | Verify a fix | Repeat a basic check or observe expected event recovery in Free; record comparable context and actual evidence; Pro adds structured versioned regression runs and comparisons, not exclusive truth |
| U10 | Run diagnostics | Start a clearly bounded basic session, display progress and scope, permit cancellation, adapt to battery/thermal limits and record coverage changes; Pro can configure advanced scenarios |
| U11 | Review history and own data | Search/filter/bookmark timeline and inspect sources; export JSON/CSV and delete selected or applicable data without Pro; respect retention, derived deletion and sensitive-field policy; Pro adds formatted HTML reports and extended retention |
| U12 | Manage monitoring preferences | Independently switch Simple/Expert and Eco/Balanced/Enhanced; see consequences for coverage, permissions and resource use; no paid gating of these controls |
| U13 | Use widgets and alerts | See specific observed state, freshness and gaps; receive meaningful deduplicated alerts; handle revoked notification permissions; no device-wide health guarantee |
| U14 | Use advanced Pro tools | Configure composite/dependent contracts and advanced graphs, analytics, investigations, regression comparisons, automation, reports and widgets; preserve the same evidence semantics and safety limits as Free |
| U15 | Purchase or restore Pro | Store-specific completed purchase unlocks applicable tools; pending/cancelled or unavailable billing leaves Free intact; offline use after confirmation and refund reconciliation as documented; no mandatory backend or tracking |
| U16 | Daily use and long-running recovery | Operate through reboot, time changes, network transitions, OS restrictions and updates; show gaps accurately, keep history bounded and meet measured resource budgets |

Navigation: Overview, Contracts, Incidents, History, Diagnostics; settings accessible separately. Simple mode presents explanations and templates; Expert mode presents detailed evidence, statistics and parameters available in the user's tier. Neither mode implicitly changes permissions or intensity. Illustrative UI examples are not accepted screenshots or verified capabilities.

Release acceptance requires end-to-end execution of the scenarios applicable to the release, linked ground-truth evidence, physical testing, audits and all existing gates. A paid-channel blocker does not justify degrading Free or bypassing release requirements.
