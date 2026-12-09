# Persistent project checkpoint

2026-12-09 — M0 Product Definition (active).

## Repository and verified state

StanleyLl0yd/uptivue (ID 1490265088), public, default protected main. Latest verified pre-release-only-decision main: 6bd9b46708461cc9bf5c01464be9a6b6f6cc0590 (PR #11 merged; unified signing approved). Verify current HEAD, PRs and capabilities before continuing. Ruleset 29126977 active: protected main, no bypass, PR-only squash, deletion/non-fast-forward/linear-history protection, review thread resolution, stale review dismissal. Zero normal approvals and extra approval for unattributed changes; this does not replace independent security review. Required CI checks not yet configured.

Documentation only; no application source, build, CI workflow, physical tests, validated diagnostics, release or billing integration. All capability rows unverified.

## Approved decisions

- Engineering foundation, Android 13+ (min 33, target/compile 37 stable only), Kotlin-first, Compose/Material 3, evidence model, local-first monitoring, privacy/security, resource budgets, testing and distribution: ADR-0001 and referenced policies.
- Uptivue name, approved visual identity, locked original U-Signal (peak/trough) and localized README banners above titles: ADR-0002, BRAND.md, DESIGN.md. Do not change canonical geometry. Production icon/wordmark/assets still need implementation and validation.
- Source Available, PolyForm Noncommercial 1.0.0, reserved brand rights, ethical Free/one-time Pro with store-specific adapters/local entitlement, no ads/tracking/subscriptions/mandatory backend: ADR-0003, LICENSING.md, MONETIZATION.md.
- Complete functional scope and qualitative Free/Pro allocation: ADR-0004, FEATURES.md (14 subsystems, nine contract types, 18 shared Free + 10 Pro capabilities), USER_SCENARIOS.md (16 journeys), RELIABILITY_MATRIX.md.
- Product-First, Expectation-Driven, Evidence-Based, Resource-Efficient, Security-by-Design, Autonomous, Release-Oriented Development. M0–M8 delivery roadmap, milestone acceptance, numeric-only MAJOR.MINOR.PATCH versions (M1–M7: 0.1.0–0.7.0; M8: 1.0.0; no prefixes/suffixes), autonomous execution and cross-environment continuity: ROADMAP.md, DEVELOPMENT.md, ADR-0005. Planning only; implementation/publication not yet authorized.

## Active blockers and next actions

1. Application ID and namespace com.sl.uptivue (ADR-0006) and Unified Signing Identity using the owner's existing release key (ADR-0007) are approved. No keys generated or provided, no secrets/store configuration changed; actual certificate and cross-channel compatibility remain unverified. Owner clarified release-only delivery: no debug application packages; owner installs only permanently release-signed APKs. Password Generator signing workflow is a reference (ADR-0007), not copied credentials or certificate assumptions. Obtain explicit owner authorization to start implementation; protected signing provisioning is required before first owner-device installation, not before independent bootstrap tasks.
2. After authorization, M1: verify stable SDK/toolchain, establish installable app and CI, evidence store and design foundation; configure mandatory checks after actual successful workflows. Do not assume tool or device access.
3. Follow M2 network-first end-to-end workflow, then M3–M8. Start physical and long-running evidence as early as applicable. Preserve mandatory 30-day first-stable soak, all supported API physical/emulator coverage, independent security review and full repository/security audits.
4. Pending but not blocking bootstrap: numerical limits/retention sizing, prices, merchant eligibility, user terms, external contribution arrangements, final positioning as needed. Resolve before applicable activation/release; do not invent decisions or claim approval. Domain/trademark availability not fully verified.

Use current GitHub state and evidence, not obsolete chat history. Continue independent work when blocked after authorization; no routine handoff unless essential context is at risk.
