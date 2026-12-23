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

Requires **Docker Desktop** (running), **JDK 17+**, **Node.js 18.19+/20+/22**, and **git**.

### One command (macOS / Linux)

```bash
./run.sh        # starts PostgreSQL + backend + frontend
```

Then open **http://localhost:4200** in your browser and sign in as the bootstrap admin
(`admin@ortho.local` / `ChangeMe123!`). `run.sh` checks prerequisites, brings up PostgreSQL,
launches the backend in the background (logs in `.run/backend.log`), installs frontend
dependencies on first run, and then runs the Angular dev server in the foreground.

```bash
./seed.sh       # (optional) add demo content: one free course + one paid formation
./stop.sh       # stop backend + PostgreSQL (data preserved; use --wipe to reset the DB)
```

| What | URL |
|------|-----|
| Frontend (Angular) | http://localhost:4200 |
| API (Spring Boot)  | http://localhost:8080 |
| Swagger UI         | http://localhost:8080/swagger-ui.html |

> The catalog only lists **published** items, so a fresh database looks empty until you publish a
> course/formation — run `./seed.sh`, or do it via Swagger / the API as the admin.

### Manual (two terminals)

```bash
docker compose up -d                          # PostgreSQL
./mvnw spring-boot:run                         # terminal 1 — backend (Liquibase applies the schema)
cd frontend && npm install && npm start        # terminal 2 — frontend
```

Configuration is environment-driven (see `application.yml`): `DB_URL`, `DB_USERNAME`,
`DB_PASSWORD`, `JWT_SECRET`, `JWT_EXPIRATION_MINUTES`, `MEDIA_SIGNING_SECRET`,
`CORS_ALLOWED_ORIGINS`, etc.

A bootstrap admin is created on first start if no admin exists; configure with
`ADMIN_EMAIL` / `ADMIN_PASSWORD` (defaults `admin@ortho.local` / `ChangeMe123!`).

### Troubleshooting

- **`Docker is installed but not running`** — start Docker Desktop and retry.
- **Port already in use** (`5432`, `8080`, or `4200`) — stop whatever holds it, or change the port
  (`SERVER_PORT` for the API, `docker-compose.yml` for Postgres, `npm start -- --port <n>` for the UI).
- **Wrong Java** — `run.sh` requires JDK 17+; point `JAVA_HOME` at a 17+ JDK.
- **Catalog is empty** — expected on a fresh DB; run `./seed.sh` or publish an item.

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
