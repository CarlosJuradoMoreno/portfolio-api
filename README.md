# portfolio-api

REST API for managing and publishing portfolio projects and technologies.

## Purpose

A production-grade API built to power a developer portfolio. It exposes a public read-only surface for portfolio visitors and a protected admin surface for content management.

## Stack & Key Decisions

| Technology | Role |
|------------|------|
| Java 21 | Language |
| Spring Boot 3.4 | Framework |
| PostgreSQL 16 | Database |
| Flyway | Schema migrations |
| Spring Security + JWT | Stateless authentication |
| MapStruct | Domain ↔ DTO mapping |
| springdoc-openapi | OpenAPI 3 / Swagger UI |
| Testcontainers | Integration tests with real PostgreSQL |
| ArchUnit | Enforce hexagonal architecture rules |
| Docker + Compose | Local development & deployment |
| GitHub Actions | CI |

**Architecture**: Hexagonal (ports & adapters) — domain has zero dependencies on Spring or JPA.  
**Auth**: Stateless JWT. A single admin user is configured via environment variables (bcrypt-hashed password). See [ADR-003](docs/adr/003-authentication-strategy.md).

## Run Locally

### Prerequisites
- Docker + Docker Compose

```bash
# Clone and start
git clone https://github.com/CarlosJuradoMoreno/portfolio-api.git
cd portfolio-api
docker compose up --build
```

The API starts at **http://localhost:8080**.

### Without Docker (requires Java 21 + PostgreSQL)

```bash
# Start PostgreSQL separately, then:
SPRING_PROFILES_ACTIVE=dev mvn spring-boot:run
```

## Environment Variables

Copy `.env.example` to `.env` and fill in real values before running in production.

| Variable | Description | Required |
|----------|-------------|----------|
| `DB_URL` | JDBC URL | Yes |
| `DB_USERNAME` | DB user | Yes |
| `DB_PASSWORD` | DB password | Yes |
| `JWT_SECRET` | HS256 key ≥ 32 chars | Yes |
| `JWT_EXPIRATION_MS` | Token TTL in ms (default: 3600000) | No |
| `ADMIN_USERNAME` | Admin login username | Yes |
| `ADMIN_PASSWORD_HASH` | BCrypt hash of admin password | Yes |
| `CORS_ALLOWED_ORIGINS` | Comma-separated allowed origins | Yes |
| `SPRING_PROFILES_ACTIVE` | `dev` / `prod` | Yes |

**Generate a password hash:**
```bash
htpasswd -nbBC 10 "" your_password | tr -d ':\n' | sed 's/$apr1/$2y/'
```

## Maven Commands

```bash
# Build
mvn clean package

# Run tests
mvn test

# Run with dev profile
SPRING_PROFILES_ACTIVE=dev mvn spring-boot:run

# Skip tests (not recommended)
mvn package -DskipTests
```

## Docker Commands

```bash
# Start all services
docker compose up -d

# View logs
docker compose logs -f api

# Stop
docker compose down

# Rebuild after code change
docker compose up --build api
```

## Authentication

Authenticate via `POST /api/v1/auth/login`, then include the returned token in subsequent requests:

```bash
# 1. Login
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin"}' | jq -r '.token')

# 2. Use the token
curl http://localhost:8080/api/v1/admin/projects \
  -H "Authorization: Bearer $TOKEN"
```

## Example Requests

```bash
# List published projects (public)
curl http://localhost:8080/api/v1/projects

# List with filters
curl "http://localhost:8080/api/v1/projects?featured=true&page=0&size=10&sort=displayOrder,asc"

# Get project by slug
curl http://localhost:8080/api/v1/projects/portfolio-api

# List technologies (public)
curl http://localhost:8080/api/v1/technologies

# Create a project (admin)
curl -X POST http://localhost:8080/api/v1/admin/projects \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "slug": "my-new-project",
    "name": "My New Project",
    "summary": "A short description",
    "status": "DRAFT",
    "displayOrder": 10,
    "featured": false,
    "technologyIds": []
  }'
```

## API Documentation

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs

To authenticate in Swagger UI: click **Authorize**, enter `Bearer <your-token>`.

## Health Check

```bash
curl http://localhost:8080/actuator/health
```

## Testing Strategy

| Layer | Tool | What is tested |
|-------|------|----------------|
| Domain | JUnit 5 + AssertJ | Business rules, model invariants |
| Application | JUnit 5 + Mockito | Use case logic, error paths |
| Web | MockMvc | HTTP status codes, request validation, auth |
| Persistence | Testcontainers + @DataJpaTest | Queries, migrations against real PostgreSQL |
| Architecture | ArchUnit | Hexagonal layer dependency rules |

## Architecture Diagram

### C4 Context
```mermaid
C4Context
  title Portfolio API — System Context
  Person(visitor, "Portfolio Visitor", "Reads published projects")
  Person(admin, "Admin", "Manages projects and technologies")
  System(api, "Portfolio API", "REST API — Java/Spring Boot")
  SystemDb(db, "PostgreSQL", "Stores projects and technologies")
  Rel(visitor, api, "GET /api/v1/projects, /technologies")
  Rel(admin, api, "POST/PUT/DELETE /api/v1/admin/**")
  Rel(api, db, "Reads/writes via JPA + Flyway")
```

### C4 Container
```mermaid
C4Container
  title Portfolio API — Container View
  Container(api, "portfolio-api", "Java 21 / Spring Boot 3", "Hexagonal REST API")
  ContainerDb(db, "PostgreSQL 16", "Relational DB", "Projects & technologies")
  Rel(api, db, "JDBC / JPA", "TCP 5432")
```

## ADRs

- [ADR-001 Hexagonal Architecture](docs/adr/001-hexagonal-architecture.md)
- [ADR-002 PostgreSQL and Flyway](docs/adr/002-postgresql-flyway.md)
- [ADR-003 Authentication Strategy](docs/adr/003-authentication-strategy.md)
- [ADR-004 Deployment Strategy](docs/adr/004-deployment-strategy.md)

## Limitations & Future Work

- Single admin user (no user management). A production multi-user admin would need a `users` table and registration flow.
- No refresh tokens — expired JWTs require re-login.
- Rate limiting on `/auth/login` is not yet implemented (recommended via API gateway or `bucket4j`).
- No media/image upload — `iconUrl` and image fields are plain strings.
- Search is basic filtering; full-text search (e.g. pg_trgm or Elasticsearch) would improve discoverability.
