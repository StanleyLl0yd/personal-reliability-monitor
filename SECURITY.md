# Security

Security by design, least privilege and explicit trust boundaries. Treat all input as untrusted, including platform callbacks, notifications, imported diagnostics, network responses and optional adapters. Strict validation, size bounds, minimal exported IPC, safe TLS verification, standard cryptographic APIs and Android Keystore for keys. No secret or sensitive diagnostic content in logs. No root, accessibility monitoring, device administrator/owner requirement, TLS interception, security bypass or automatic modification of security settings. Optional advanced sources must undergo separate threat-model, policy and benefit review.

Threat model must cover hostile inputs/imports, local access, malicious apps, permission revocation, tampered evidence, dependency compromise, CI and release keys, resource exhaustion and data leakage. Document residual limitations; do not promise tamper-proof evidence on a compromised device.

## Supply chain

GitHub Actions on hosted Linux; protected main, PR-only squash integration, no bypass. Read-only default workflow token; per-job least privilege; pin actions to full commit SHA. No secrets in untrusted PRs or fork workflows; avoid pull_request_target unless strictly justified and isolated. Verify dependencies, restrict repositories, avoid unverified external scripts, minimize third-party actions. Dependabot, dependency review, CodeQL Java/Kotlin, secret scanning and mandatory CI gates; configure actual gates once workflows are working. Independent security review for security-affecting changes. No self-approval substituted for independent review.

Release signing isolated from PR workflows; persistent release key, separate upload key where Play App Signing applies, protected secrets and backups, never commit keystore/passwords. Verify signatures and document certificate fingerprint. Determine cross-channel signing before publication. SBOM, SHA-256, artifact attestations and build provenance required for releases; do not publish secrets or sensitive build evidence.

Full repository-wide security audit before first stable release and significant threat-model changes; privacy/dependency/release audits as defined in RELEASE_CRITERIA.md. No release with unresolved blocking findings.

## Reporting

Use a private vulnerability reporting channel when configured. Until then, do not disclose exploitable details in public issues. Private reporting contact/process still needs owner configuration; no invented address or response SLA.
