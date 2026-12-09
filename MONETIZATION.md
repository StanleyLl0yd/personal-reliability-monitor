# Monetization

## Approved decision

Ethical Freemium + One-Time Pro Purchase + Store-Specific Billing Adapters + Local Entitlement Management + No Advertising + No Subscriptions + Zero Mandatory Infrastructure.

Uptivue Free must be a useful standalone product, not a crippled demo. Pro adds advanced diagnostic depth, convenience and automation for a single non-consumable purchase. No subscriptions, ads, advertising SDKs, tracking or mandatory Uptivue account/backend. No artificial battery, performance or reliability penalties for Free users.

Never paywall security fixes, privacy controls, truthful diagnostic results, visibility of observation gaps, basic access to/export/deletion of the user's own data, or safe resource management. Do not deliberately degrade existing observations or erase history to coerce a purchase. Basic export remains available; enhanced formatted reports may be a Pro convenience. A paid feature must add actual value rather than conceal uncertainty or make core functionality less reliable.

## Approved Free / Pro allocation

The complete qualitative allocation is authoritative in [FEATURES.md](FEATURES.md#free--pro-allocation). Free includes all core observation subsystems, basic contracts/baselines, anomaly and incident detection, diagnostic explanations, Simple and Expert modes, Eco/Balanced/Enhanced, basic sessions/widgets and JSON/CSV export plus data access/deletion. Pro adds complex composite contracts, advanced dependency graphs, analytics and investigation tools, dedicated Personal Regression Testing, extended history, configurable diagnostic scenarios, advanced automation, professional HTML reports and additional widgets.

Basic recovery verification remains Free. Do not equate Expert or Enhanced with Pro. All capabilities remain subject to Android constraints and validation; numerical limits, retention sizing and prices are not approved. Earlier illustrative prices were hypotheses only.

## Channels

- RuStore first: store-specific non-consumable purchase through its supported payment SDK, subject to verified account eligibility and applicable rules.
- Google Play second: store-specific non-consumable purchase through its supported billing API, subject to verified merchant eligibility and regional availability.
- GitHub Releases: official standalone Free build without payment SDKs or a mandatory store dependency.
- Separate commercial licensing may be considered on demand; no enterprise product or service commitment.

Use one codebase with isolated channel adapters. Purchases, restoration and refund handling must follow applicable store requirements. Store accounts or connectivity may be needed for purchase/restore, but normal Free operation must not require either. No guaranteed portability of purchases across stores.

## Entitlement design and acceptance

Keep a platform-neutral entitlement interface separate from diagnostic logic, with isolated store adapters. Verify purchase state and product identity using the supported store mechanism; grant Pro only on verified completed purchase, not pending or cancelled transactions. Persist minimum necessary local state using platform-supported secure storage where appropriate. Restore through the originating store. Support offline use after confirmation without a permanent network or mandatory proprietary licensing server. Define a documented revalidation policy that balances offline reliability and refunds/revocations; do not promise instantaneous offline knowledge of a refund. Store failures must not break Free, evidence collection, user data access or the safety boundary. No aggressive DRM, hidden network calls, invasive identifiers, or diagnostic-content transmission to billing providers. Treat purchase data as untrusted; do not present local entitlement storage as tamper-proof.

Client-only billing in a source-available app is not absolute anti-tamper protection. Do not introduce a mandatory backend to address that limitation. If current store requirements cannot be satisfied with this design, record the blocker and defer that channel's paid feature rather than silently weaken security or violate policy. Optional paid or external infrastructure requires a separate owner decision.

Before enabling payments, verify store policies and SDK compatibility, merchant access, regional availability, purchase/restore/acknowledgment requirements, pending/cancelled/duplicate purchases, refunds/revocations, offline operation, store-unavailable behavior, privacy disclosures and Free fallback. Verify licensing and signing separately. Pricing, numerical Free/Pro limits, store merchant status, user terms, tax and consumer-law handling remain pending. No billing SDK implementation, price or live transaction is authorized merely by this document.
