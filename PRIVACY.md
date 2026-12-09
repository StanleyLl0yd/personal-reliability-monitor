# Privacy foundation

Local-first processing, data minimization, progressive consent, user-controlled diagnostics and retention. No mandatory cloud, registration or GMS dependency. No TLS interception, payload retention or collection of private notification contents by default. Access to notification metadata and other sensitive observations must be purpose-limited and explicitly disclosed. Do not collect data merely because permission allows it.

Store data in private app storage; protect sensitive fields using standard cryptography and Android Keystore; assess full database encryption based on the threat model. Exclude diagnostic databases from cloud backup. Keep keys out of logs and exports. User deletion takes precedence over append-only semantics and removes relevant derived data. Design retention, export and deletion with clear user controls.

Proposed initial retention defaults (subject to empirical sizing and final UX): raw evidence 30 days; aggregates/incidents/changes 365 days; baselines/contracts until user deletion. Enforce quotas and rotation. Protected, opt-in export; proposed formats JSON, CSV and HTML. Validate imports and bound their resource usage. Exports must disclose included data and avoid sensitive content by default.

No mandatory network requests for operation. Active probes need transparent targets, frequency and network-cost policy. Optional external services or privileged adapters need separate approval and privacy review. A formal user-facing privacy notice and store disclosures are required before publication; this document is engineering policy, not a published legal notice.

## Monetization privacy

No advertising, ad SDKs, tracking, mandatory Uptivue account or backend. Optional store billing is isolated from diagnostic data and limited to the information needed for purchase, entitlement, restoration and applicable store requirements. Never transmit diagnostic evidence, notification content or unrelated identifiers to payment providers. Purchase and restoration may require the originating store account and connectivity; Free operation does not. Disclose store-dependent processing and retention before enabling purchases. User-data access, basic export/deletion and privacy controls are not paywalled.
