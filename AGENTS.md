# Agent instructions

Read PRODUCT.md, ARCHITECTURE.md, SECURITY.md, PRIVACY.md, EVIDENCE_MODEL.md, RELIABILITY_MATRIX.md, PERFORMANCE.md, TESTING.md, RELEASE_CRITERIA.md, ROADMAP.md, BRAND.md, DESIGN.md, LICENSING.md, MONETIZATION.md and CHECKPOINT.md before work. Approved decisions in docs/adr are binding; pending proposals are not approvals.

Current scope: preserve the approved foundation while product definition continues. Do not start implementation or publish releases before the owner authorizes that stage. Do not decide pending brand production details, pricing, exact Free/Pro split, end-user and contribution terms, final scope or application identifier on the owner's behalf.

Prefer usable, secure, evidence-backed functionality, simple architecture and measured improvements over speculation. Reuse existing verified evidence; do not repeat unchanged work. Continue from the repository checkpoint across environments. Keep comments minimal, necessary and in English. Use focused changes, relevant tests and protected PR integration. Never bypass repository rules or fabricate approvals, results or device evidence.

Do not claim third-party internal behavior, causal relationships, coverage, precision or resource efficiency without supporting evidence. Unknown is not healthy. Preserve observation gaps, original evidence and privacy boundaries. Never weaken a security invariant for convenience. No root, accessibility-based monitoring, device owner/admin requirement, stealth, security bypass or mandatory cloud services.

A requested full audit or refactoring covers the entire repository unless explicitly narrowed by the owner. Record scope, findings, fixes and verification; complete repository-wide verification as required. Independent security review is required for security-affecting changes; self-review is not independent approval.

Maintain CHECKPOINT.md with verified state, active scope, blockers and next steps. Update persistent evidence when work changes it. Generate a compact context handoff only before essential context is at risk; do not restart completed work.

## Public README policy

Maintain two separate root README files: README.md (English, default) and README.ru.md (Russian). Both must have a prominent reciprocal language switch directly below the title, after the localized banner. Write each independently in natural, idiomatic language for its audience; never rely on literal translation or mechanically mirror sentence structure. Keep both factually consistent and update them together whenever product claims, status, installation, compatibility or licensing change.

Write for people first: clear, approachable, easy to scan, with restrained light humor where appropriate. Avoid technical-report prose, jargon overload, hype, repetitive claims and jokes at the expense of clarity or trust. Link detailed technical material rather than embedding it in the public introduction.

Use a concise, relevant set of badges in both versions, linked to real documentation or verified project resources. Distinguish planned targets from implemented capabilities; do not imply passing CI, available releases, verified support, an approved license or achieved metrics before evidence exists. Keep badges current and remove stale or misleading ones. Check both language switches, document links, factual parity and badge accuracy in README changes.

Place the approved localized banner as the very first content in each README, above the # Uptivue heading. Follow it with the title, reciprocal language switch, readable slogan and badges, in that order. Preserve the slogans: English “Reliability you can see.” and Russian “Надёжность без догадок.” Use repository-local assets/brand/banner.u-signal.en.svg and assets/brand/banner.u-signal.ru.svg respectively. Do not remove, move below the title, swap, rewrite or replace the banners or slogans without explicit owner approval. Maintain the approved brand and design system in BRAND.md, DESIGN.md and assets/brand/design-tokens.json; distinguish working assets from validated production assets.

The original U-Signal with the central rising peak and descending trough is the locked canonical brand mark (assets/brand/u-signal.svg; owner-confirmed 2026-12-09). The flattened-step variant is rejected. All brand assets, README banners and future Android icons must preserve the original U and signal geometry, relative proportions, stroke widths, rounded caps/joins and full-color palette. Uniform scaling/placement and required monochrome platform variants are allowed without redesign. Never simplify, smooth, redraw, reinterpret or otherwise change the mark without explicit owner approval; validate all derivatives against the canonical vector.

## Licensing and monetization policy

Preserve LICENSE verbatim, NOTICE, LICENSING.md and reserved brand rights. Describe the repository as source available, not open source. Respect third-party licenses and do not accept contributions requiring unresolved rights. Follow MONETIZATION.md: useful Free, one-time optional Pro, no ads, subscriptions, tracking, mandatory accounts or backend; never paywall integrity, privacy, security, coverage transparency or basic user-data rights. Isolate billing adapters and local entitlements from diagnostic logic. Do not decide prices, final feature tiers, commercial licensing terms or payment activation without authorization. Never weaken evidence or security guarantees to enforce payment.
