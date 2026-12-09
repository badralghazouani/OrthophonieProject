# Orthophonie LMS Platform

A Learning Management System for **Orthophonie (speech therapy)** training, built with
Java 17 / Spring Boot 3.x. It supports a **hybrid content model**:

- **Courses** — fixed, Udemy-style static sequences of video modules and exercises.
- **Formations** — dynamic, cohort-based programs delivered through time-boxed **Sessions**
  with **drip** content (videos/exercises released over time).

Access is split between free/public content and paid/private content gated by **enrollment**.
Videos are never hosted by the backend: content stores only a provider *reference ID* and the
service layer issues short-lived **signed playback tokens** (no-download policy).

## Tech stack

| Concern        | Choice                                            |
|----------------|---------------------------------------------------|
| Language       | Java 17                                            |
| Framework      | Spring Boot 3.2                                    |
| Persistence    | PostgreSQL + Spring Data JPA/Hibernate            |
| Migrations     | Liquibase                                          |
| Security       | Spring Security + JWT (stateless)                  |
| Build          | Maven                                              |
| Docs           | springdoc-openapi (Swagger UI)                     |
| Payments       | Stripe (integration stubbed in this phase)        |
| Video          | `MediaService` abstraction + stub signer          |

## Architecture

Layered, feature-based packages under `com.ortho.platform`:

```
config/      Spring + security + properties beans
common/      BaseEntity, error handling, shared enums
security/    JWT issuing/validation, RBAC, content AccessEvaluator
user/        User & Role
auth/        register / login
course/      fixed Courses + their content
formation/   Formations, Sessions (drip)
content/     CourseContent (shared media unit) + signed playback
enrollment/  enrollment + ACID payment bootstrap
payment/     Payment record
media/        MediaService interface + StubMediaService
```

Every entity has an internal numeric `id` (never serialized) plus a public `UUID`.
The API exposes **DTOs only** — entities and internal IDs never cross the boundary.

## Running locally

```bash
# 1. Start PostgreSQL
docker compose up -d

# 2. Run the app (Liquibase applies the schema on startup)
./mvnw spring-boot:run

# Swagger UI: http://localhost:8080/swagger-ui.html
```

Configuration is environment-driven (see `application.yml`): `DB_URL`, `DB_USERNAME`,
`DB_PASSWORD`, `JWT_SECRET`, `JWT_EXPIRATION_MINUTES`, `MEDIA_SIGNING_SECRET`, etc.

A bootstrap admin is created on first start if no admin exists; configure with
`ADMIN_EMAIL` / `ADMIN_PASSWORD` (defaults `admin@ortho.local` / `ChangeMe123!`).

## Authentication

| Endpoint                          | Notes                                                        |
|-----------------------------------|--------------------------------------------------------------|
| `POST /api/auth/register`         | creates a MEMBER and returns a JWT                           |
| `POST /api/auth/login`            | returns a JWT                                                |
| `POST /api/auth/logout`           | revokes the bearer token sent with it (204, idempotent)      |
| `POST /api/auth/forgot-password`  | always 202; e-mails a single-use reset link if the account exists |
| `POST /api/auth/reset-password`   | `{token, newPassword}`; 400 if the link is invalid, used or expired |

JWTs stay stateless, with two server-side checks: each token has a `jti` that logout adds to a
`revoked_tokens` denylist (purged once the token would have expired), and a `tv` claim that must
match `users.token_version`, which a password reset bumps so every older token stops working.

Reset links point at `PASSWORD_RESET_URL` (default `http://localhost:4200/reset-password`) and
expire after `PASSWORD_RESET_TTL_MINUTES` (default 30). Only a SHA-256 hash of the token is
stored. **No mail provider is wired yet:** `LoggingPasswordResetNotifier` writes the link to the
application log; replace that bean with a real `PasswordResetNotifier` before production.

## Tests

```bash
./mvnw verify
```

Integration tests run against an in-memory H2 (PostgreSQL compatibility mode) with Liquibase,
so no external database is required.

## Build status / scope

This phase delivers: project bootstrap, JWT auth + RBAC, the full catalog
(Courses / Formations / Sessions / Content), and enrollment with ACID payment-record
creation. Stripe and the concrete video provider are abstracted behind interfaces and
completed in a later phase.
