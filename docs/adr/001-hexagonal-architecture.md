# ADR-001: Hexagonal Architecture

**Date:** 2026-07-23  
**Status:** Accepted

## Context

The API needs to be maintainable, testable, and decoupled from framework details so the domain logic can evolve independently of Spring, JPA, or HTTP concerns.

## Decision

Apply Hexagonal Architecture (Ports & Adapters):

- **Domain** — pure Java, no framework annotations, contains business rules.
- **Application** — defines use cases as input ports and external dependencies as output ports.
- **Infrastructure** — adapts external systems (PostgreSQL, HTTP) to the ports defined in the application layer.

## Consequences

- Domain and use cases can be unit-tested with zero Spring context.
- Swapping persistence or transport layers does not affect business logic.
- Slightly more boilerplate (ports, adapters, mappers) compared to a layered architecture — justified by the long-term maintainability gain.
- ArchUnit enforces the dependency rules automatically on every build.
