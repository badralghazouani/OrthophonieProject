# Orthophonie LMS — Frontend (Angular)

Angular 18 single-page app for the Orthophonie LMS, consuming the Spring Boot REST API.

## Scope (this slice)

- **Auth** — register, login, logout, forgot / reset password. The JWT and its expiry are stored
  in `localStorage` and attached to calls to our API (never to other hosts) by a functional HTTP
  interceptor. A 401 on an authenticated call (expired or revoked token) clears the session and
  redirects to `/login?expired=1`. Logout clears the session at once and revokes the token on the
  backend (`POST /api/auth/logout`).
- **Password reset** — `/forgot-password` asks the backend to send a link; the link opens
  `/reset-password?token=…`, which sets the new password and signs the user out everywhere.
- **Route guards** — `authGuard` protects `my-enrollments`; `guestGuard` keeps signed-in users
  off login / register / forgot-password.
- **Catalog** — public listing of published Courses and Formations.
- **My enrollments** — the signed-in member's enrollments (status + payment info).

Auth state is held in an Angular **signal** (`AuthService.currentUser`), so the navbar reacts to
login/logout without manual subscriptions.

## Structure

```
src/app/
  core/        models, AuthService, CatalogService, auth interceptor + guard
  features/
    auth/      login, register, forgot-password, reset-password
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

## Tests

Unit tests use Karma + Jasmine:

```bash
npm test           # watch mode in Chrome
npm run test:ci    # single headless run (set CHROME_BIN if Chrome is not on the PATH)
```
