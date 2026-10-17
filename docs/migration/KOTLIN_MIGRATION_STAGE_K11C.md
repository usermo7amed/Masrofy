# Kotlin Migration — Stage K11-C

## Scope

Secure, provider-agnostic OAuth/deep-link foundation.

### Implemented

- HTTPS-only browser launch for an authorization endpoint.
- Cryptographically random OAuth `state` generation (minimum 256 bits).
- Callback parser for `code`, `state`, `error`, and `error_description`.
- Mandatory state validation before accepting an authorization code.
- Callback activity with `noHistory=true`.
- No OAuth codes/tokens written to logs.
- No access token exchange inside the callback Activity.
- Callback contract is isolated from the UI and provider-specific account code.

### Intentionally NOT implemented

No provider/client ID/token endpoint was invented. The actual OAuth provider must supply:

- authorization endpoint
- token endpoint
- client ID
- exact redirect URI
- scopes
- PKCE policy

The one-time authorization code must be exchanged through a dedicated AuthRepository/backend using the original PKCE `code_verifier`. It must not be exchanged by the callback Activity.

### Deep-link security

The manifest currently uses a reserved placeholder host (`auth.example.invalid`) so this migration stage cannot accidentally claim a real domain. Before release, replace it with the real HTTPS App Link domain and add Android Digital Asset Links (`assetlinks.json`) on that domain.

### Validation

- State mismatch rejected.
- Missing state rejected.
- Missing code rejected.
- OAuth provider error rejected.
- No broad storage permission added.
- No token logging.
- Authorization endpoint requires HTTPS.
