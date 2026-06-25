# Orthophonie LMS — Frontend (Angular)

Angular 18 single-page app for the Orthophonie LMS, consuming the Spring Boot REST API.

## Scope (this slice)

- **Auth** — register & login forms; JWT is stored in `localStorage` and attached to every API
  call by a functional HTTP interceptor.
- **Route guard** — `my-enrollments` is protected; anonymous users are redirected to `/login`.
- **Catalog** — public listing of published Courses and Formations.
- **My enrollments** — the signed-in member's enrollments (status + payment info).

Auth state is held in an Angular **signal** (`AuthService.currentUser`), so the navbar reacts to
login/logout without manual subscriptions.

## Structure

```
src/app/
  core/        models, AuthService, CatalogService, auth interceptor + guard
  features/
    auth/      login, register
    catalog/   catalog list
    enrollments/ my-enrollments
  app.component.ts   root + navbar
  app.routes.ts      lazy-loaded standalone routes
  app.config.ts      router + HttpClient + interceptor providers
```

## Prerequisites

- Node.js 18.19+ / 20+ / 22 and npm
- The backend running on `http://localhost:8080` (see the root `README.md`)

## Run

```bash
npm install
npm start          # dev server on http://localhost:4200
```

The API base URL is configured in `src/environments/environment.ts` (`apiUrl`). The backend allows
the `http://localhost:4200` origin via CORS by default (`app.cors.allowed-origins`).

## Build

```bash
npm run build      # outputs to dist/ortho-frontend
```

## Try it

1. Start Postgres + backend, then `npm start`.
2. Open `http://localhost:4200`, register a member, and browse the catalog.
3. Sign in as the bootstrap admin (`admin@ortho.local` / `ChangeMe123!`) to see instructor/admin
   capabilities once the management screens are added in a later slice.
