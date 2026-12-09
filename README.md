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

### Prerequisites

| Tool    | Version                          | Used for                      |
|---------|----------------------------------|-------------------------------|
| JDK     | 17 or newer (21 works)           | backend                       |
| Node.js | 18.19+, 20 or 22 (with npm)      | frontend                      |
| Docker  | optional                         | PostgreSQL (option A below)   |

Maven does not need to be installed: use the wrapper (`./mvnw` on macOS/Linux,
`mvnw.cmd` on Windows), which downloads Maven 3.9 on first run.

### 1. Backend (Spring Boot, port 8080)

**Option A: PostgreSQL in Docker (same database as production)**

```bash
docker compose up -d            # PostgreSQL 16 on localhost:5432 (db/user/password: orthophonie/ortho/ortho)
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

**Option B: no Docker, embedded H2 database (profile `local`)**

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
# Windows PowerShell: .\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

Data is kept in `./data/` (git-ignored); delete that folder to start from an empty database.

In both cases Liquibase creates the schema on startup. Check that it is up:

- Health: http://localhost:8080/actuator/health → `{"status":"UP"}`
- Swagger UI: http://localhost:8080/swagger-ui.html

A bootstrap admin is created on first start if no admin exists; configure with
`ADMIN_EMAIL` / `ADMIN_PASSWORD` (defaults `admin@ortho.local` / `ChangeMe123!`).

### 2. Frontend (Angular, port 4200)

In a second terminal:

```bash
cd frontend
npm ci          # first time only (installs the exact versions from package-lock.json)
npm start       # http://localhost:4200
```

The frontend calls the API at `http://localhost:8080` (`frontend/src/environments/environment.ts`),
and the backend allows CORS from `http://localhost:4200` by default.

### Configuration

Configuration is environment-driven (see `application.yml`): `DB_URL`, `DB_USERNAME`,
`DB_PASSWORD`, `JWT_SECRET`, `JWT_EXPIRATION_MINUTES`, `MEDIA_SIGNING_SECRET`,
`CORS_ALLOWED_ORIGINS` (comma-separated), `SERVER_PORT`, etc. The defaults are for local
development only: override the secrets in every real environment.

### Troubleshooting

- **`Connection to localhost:5432 refused`**: PostgreSQL is not running. Start it with
  `docker compose up -d`, or use the `local` profile (option B).
- **Port 8080 or 4200 already in use**: set `SERVER_PORT=8081` for the backend (and update
  `apiUrl` in `environment.ts`), or run `npm start -- --port 4300` for the frontend (and add
  that origin to `CORS_ALLOWED_ORIGINS`).
- **`npm ci` complains the lock file is out of sync**: run `npm install` once in `frontend/`.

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
