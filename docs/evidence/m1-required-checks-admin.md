# Required CI contexts — owner/admin operation

UV-ISR-001 remains open. Actual ruleset 29126977 is active with no bypass, default main conditions, squash-only PR, resolved threads, stale review dismissal and no required status checks. Exact contexts from GitHub Actions app 15368: release-checks, blackbox, codeql, gitleaks, dependency-review, detekt, ktlint, plus the new isolated-signing context once confirmed. GitHub API requires Administration write permission for update (https://docs.github.com/en/rest/repos/rules?apiVersion=2026-03-10). Connector does not expose a ruleset writer.

After all eight checks pass on the actual latest head, the owner/admin can inspect the additive plan with authenticated GitHub CLI:

```bash
python3 scripts/configure_required_checks.py --pr 13 --head '<actual-full-successful-head>'
```

Only after reviewing the plan, run the same command with `--apply`. The script requires repository admin, exact same-repository open PR and base/main match, actual completed successful contexts from GitHub Actions integration 15368, active expected ruleset/no bypass and preserved baseline rules. It refuses to overwrite a different existing required status rule, re-reads state before PUT and verifies stored and effective rules afterwards. Do not concurrently edit rulesets; the REST update is not a transactional compare-and-swap. No merge, approval, status fabrication or signing. This establishes only CI enforcement, not the independent AI review decision/enforcement process required by ADR-0008. Obtain attributable independent APPROVED on the actual head, document owner verification and integration authority under ADR-0008; do not misrepresent the shared owner-account review as a distinct GitHub approval. Additional owner/independent reviewer approval requirements remain intact.

Prepared code and unit fixtures, not applied; actual admin invocation and readback/effective enforcement verification required. No branch protection weakened.
