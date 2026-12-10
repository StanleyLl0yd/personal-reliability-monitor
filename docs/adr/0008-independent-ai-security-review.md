# ADR-0008: Independent AI Security Review

Status: accepted by owner, 2026-12-10.

## Decision

Adopt Independent AI Security Review as the default independent review model for Uptivue. An actual separate AI reviewer may satisfy the mandatory independent security review gate for security-affecting changes. An external paid human reviewer is not a routine milestone prerequisite. A human security specialist remains an eligible independent reviewer. AI review provides independent scrutiny, not a guarantee of security, professional certification or regulatory compliance.

## Independence and scope

The implementation agent must not act as the independent reviewer or manufacture a review, approval, status check or reviewer identity. Use a separate agent execution or fresh review-only session that did not implement the changes, with independently recovered repository state and no implementation-session reasoning or requested favorable conclusion. A role change, self-critique, duplicated report or additional pass in the same implementation context is not independent review. The reviewer may use the repository's documented evidence as input but must check material claims against the actual code and available evidence. It must not implement or approve its own fixes. No new paid service, external disclosure of secrets, or production credential access is authorized by this decision.

For ordinary security-affecting changes, review the complete proposed change and relevant surrounding components, trust boundaries, threat model, dependencies, data flows, tests and build/release configuration. Include signing, CI permissions, provenance, Android permissions and exported components, data handling, failure behavior, diagnostic integrity and resource abuse where relevant. Escalate scope when evidence requires it. Mandatory full repository and full security audits remain repository-wide, including the first stable release, material threat-model changes and any explicitly requested full audit; never substitute a diff review for a full audit.

## Execution and evidence

1. The implementation agent prepares the PR, exact base and head commit SHAs, scope, known risks, test and CI evidence, and applicable policies.
2. The independent reviewer obtains the actual repository and PR state, reads the applicable requirements and examines the code, configuration, dependencies and tests independently. It reports severity, file/line or other precise evidence, impact, remediation, verification and limitations. Missing necessary evidence is a blocker, not a pass.
3. Record an attributable review report linked from the PR and CHECKPOINT.md with the review execution/session identifier or other verifiable provenance, reviewed base/head, scope, findings, actual checks and decision: APPROVED, CHANGES_REQUIRED, or BLOCKED. Do not expose sensitive details in public issues; use the private reporting procedure in SECURITY.md. If safe private reporting is unavailable, record a redacted blocker and retain sensitive details in an appropriately restricted channel.
4. The implementation agent remediates findings. The independent reviewer checks the actual revised head, validates remediation, accounts for all subsequent changes and gives a new attributable decision. Never silently carry approval across changed security-relevant content or unreviewed changes. Approval is valid only for the exact reviewed head; a reviewer may explicitly revalidate an unchanged reviewed tree or a non-security-only change rather than repeating an unchanged full review.
5. Before merging, require the independent APPROVED decision for the actual head, closed blocking findings, all applicable mandatory CI checks, repository protections, and any separate required human/owner approval. Use protected squash integration and post-merge verification. A GitHub approval submitted by the implementation identity is not evidence of independence. Do not fabricate GitHub status checks or alter rules to bypass a required approval. If the review provider or evidence is unavailable, leave the security-affecting change unmerged and continue unblocked work.

## Reviewer brief

For a separate review-only agent, provide the repository name, PR number, exact expected base/head and this ADR. Request an independent security review, not implementation. Recover and verify the actual state, inspect the required scope, verify evidence and report findings with precise references, severity, impact, recommended remediation and verification. Include coverage and limits, an explicit APPROVED / CHANGES_REQUIRED / BLOCKED decision for the reviewed head, and attributable provenance. Do not modify the source, merge, publish, request secrets or claim checks not performed. For full audits, inspect the whole repository and explicitly account for coverage.

## Consequences

The independent review gate is retained and its acceptable reviewer type is clarified. Automated checks remain mandatory and complementary. Preserve all approved product, signing, privacy, security, physical-device, performance, full audit, 30-day soak, distribution and release authorization requirements. No milestone or release is approved by adoption of this ADR. No claim of independent review until an actual separate review and attributable evidence exist.
