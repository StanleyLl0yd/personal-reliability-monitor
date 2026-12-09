# ADR-0006: Android application identity

Status: accepted by owner, 2026-12-09.

Decision: use the following values for Uptivue.

| Property | Approved value |
| --- | --- |
| Android applicationId | com.sl.uptivue |
| Application module namespace | com.sl.uptivue |

Preserve the application ID across official distribution channels and use the approved namespace root for internal packages and modules. Any change to the official identity or channel-specific application ID requires explicit owner approval. Verify build configuration and packaged application identity during release acceptance.

The signing scheme is separately approved in ADR-0007. Actual key verification, store registration/availability and publication authorization remain separate. No claim is made that the package ID has been registered or reserved in a store. This decision does not authorize implementation or release.
