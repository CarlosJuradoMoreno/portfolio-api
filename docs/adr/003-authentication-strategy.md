# ADR-003: Authentication Strategy

**Date:** 2026-07-23  
**Status:** Accepted

## Context

The API needs to protect admin endpoints while remaining stateless and easy to consume from a portfolio front-end or HTTP client.

## Decision

**Stateless JWT authentication** (HS256):

1. `POST /api/v1/auth/login` authenticates with username/password and returns a signed JWT.
2. All `/api/v1/admin/**` endpoints require a valid `Authorization: Bearer <token>` header.
3. The admin credentials (username + bcrypt-hashed password) are supplied via environment variables — never hardcoded in source or configuration files committed to Git.
4. Token expiry is configurable via `JWT_EXPIRATION_MS` (default 1 hour).

**Rationale over alternatives:**

| Option | Why rejected |
|--------|-------------|
| HTTP Basic Auth | Sends credentials on every request; not production-safe without TLS + credential rotation |
| OAuth2/OIDC | Appropriate for multi-user or third-party delegation; too complex for a single admin use case |
| API key | Less standard; harder to set expiry and rotate without infrastructure support |
| Session cookies | Requires server-side state; incompatible with stateless/containerised deployment |

## Security measures for public production

- Run behind HTTPS only; never expose the API on plain HTTP in production.
- Rotate `JWT_SECRET` regularly.
- Add rate limiting on `/auth/login` (e.g., via API gateway or `bucket4j`).
- Use short-lived tokens + refresh token rotation for longer-lived admin sessions.
- Consider IP allowlisting for the admin surface if the admin client has a fixed IP.
