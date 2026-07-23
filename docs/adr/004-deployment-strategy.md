# ADR-004: Deployment Strategy

**Date:** 2026-07-23  
**Status:** Accepted

## Context

The API must be deployable on a cloud platform with minimal infrastructure overhead, reproducible builds, and a clear local development path.

## Decision

**Docker-based deployment:**

- Multi-stage `Dockerfile` — build stage uses Maven + JDK 21; runtime stage uses JRE-only Alpine image, minimising attack surface and image size.
- The container runs as a non-root user (`appuser`) to apply the principle of least privilege.
- `compose.yaml` orchestrates the API and PostgreSQL for local development.
- Environment variables externalise all secrets and environment-specific config (following 12-factor app principles).
- Graceful shutdown is enabled (`server.shutdown=graceful`) to allow in-flight requests to complete.
- Container health check uses `/actuator/health` so orchestrators can restart unhealthy instances.

**CI/CD:** GitHub Actions runs the full test suite (including Testcontainers) on every push to `main` / `develop` and on every pull request.

## Target platforms

The Docker image can be deployed to:
- **Fly.io** — `fly launch` with the provided `Dockerfile` + env vars.
- **Railway** — connect GitHub repo; set env vars in dashboard.
- **Render** — Docker service pointing to this repo.
- **Any VPS** — `docker compose -f compose.yaml up -d`.

## Consequences

- Developers need Docker installed to run integration tests (Testcontainers).
- Image builds are reproducible and environment-agnostic.
- Secrets are never baked into the image — they must be injected at runtime.
