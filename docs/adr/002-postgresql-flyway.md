# ADR-002: PostgreSQL and Flyway

**Date:** 2026-07-23  
**Status:** Accepted

## Context

The API needs a reliable relational database with strong support for UUIDs, enum types, and transactional integrity. Schema evolution must be version-controlled and reproducible.

## Decision

- **PostgreSQL 16** as the only supported database — no H2 fallback in tests.
- **Flyway** for versioned, checksum-verified migrations.
- `spring.jpa.hibernate.ddl-auto=validate` in all non-dev profiles — the schema is never auto-generated.
- Test migrations run against a real PostgreSQL container via Testcontainers, eliminating dialect mismatches.

## Consequences

- Tests require Docker (Testcontainers spins up a container automatically).
- H2 in-memory tests are intentionally excluded; this catches real dialect issues.
- Migration files are the single source of truth for the schema.
