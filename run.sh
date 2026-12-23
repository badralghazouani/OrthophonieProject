#!/usr/bin/env bash
#
# One-command local start for the Orthophonie LMS (macOS / Linux).
#
#   ./run.sh         start PostgreSQL + backend + frontend
#   ./stop.sh        stop them again
#
# Opens:
#   Frontend  http://localhost:4200
#   API       http://localhost:8080   (Swagger at /swagger-ui.html)
#
set -euo pipefail

cd "$(dirname "$0")"
RUN_DIR=".run"
mkdir -p "$RUN_DIR"
BACKEND_LOG="$RUN_DIR/backend.log"
BACKEND_PID="$RUN_DIR/backend.pid"

say()  { printf '\033[1;34m==>\033[0m %s\n' "$1"; }
fail() { printf '\033[1;31mError:\033[0m %s\n' "$1" >&2; exit 1; }

# --- 1. Prerequisite checks --------------------------------------------------
command -v docker >/dev/null 2>&1 || fail "Docker is not installed. Install Docker Desktop and start it."
command -v java   >/dev/null 2>&1 || fail "Java is not installed. Install a JDK 17 or newer."
command -v node   >/dev/null 2>&1 || fail "Node.js is not installed. Install Node 18.19+/20+/22."
docker info >/dev/null 2>&1        || fail "Docker is installed but not running. Start Docker Desktop and retry."

JAVA_MAJOR="$(java -version 2>&1 | head -1 | sed -E 's/.*version "([0-9]+).*/\1/')"
if [ -n "${JAVA_MAJOR:-}" ] && [ "$JAVA_MAJOR" -lt 17 ] 2>/dev/null; then
  fail "Java 17+ is required (found $JAVA_MAJOR). Set JAVA_HOME to a JDK 17+."
fi

# --- 2. PostgreSQL -----------------------------------------------------------
say "Starting PostgreSQL (docker compose)…"
docker compose up -d

say "Waiting for PostgreSQL to be healthy…"
for i in $(seq 1 30); do
  status="$(docker inspect --format '{{.State.Health.Status}}' ortho-postgres 2>/dev/null || echo starting)"
  [ "$status" = "healthy" ] && break
  sleep 2
  [ "$i" -eq 30 ] && fail "PostgreSQL did not become healthy. Check: docker logs ortho-postgres"
done
say "PostgreSQL is healthy."

# --- 3. Backend --------------------------------------------------------------
if [ -f "$BACKEND_PID" ] && kill -0 "$(cat "$BACKEND_PID")" 2>/dev/null; then
  say "Backend already running (pid $(cat "$BACKEND_PID"))."
else
  say "Starting backend (Spring Boot) — first run downloads dependencies…"
  ./mvnw -q -DskipTests spring-boot:run > "$BACKEND_LOG" 2>&1 &
  echo $! > "$BACKEND_PID"
  for i in $(seq 1 120); do
    if grep -q "Started OrthoPlatformApplication" "$BACKEND_LOG" 2>/dev/null; then break; fi
    if ! kill -0 "$(cat "$BACKEND_PID")" 2>/dev/null; then
      tail -30 "$BACKEND_LOG"; fail "Backend exited during startup. See $BACKEND_LOG"
    fi
    sleep 2
    [ "$i" -eq 120 ] && fail "Backend did not start in time. See $BACKEND_LOG"
  done
  say "Backend is up on http://localhost:8080 (logs: $BACKEND_LOG)."
fi

# --- 4. Frontend (foreground) ------------------------------------------------
if [ ! -d frontend/node_modules ]; then
  say "Installing frontend dependencies (first run only)…"
  ( cd frontend && npm install )
fi

cat <<EOF

  ---------------------------------------------------------------
   Orthophonie LMS is starting.

     Frontend : http://localhost:4200
     API      : http://localhost:8080   (Swagger: /swagger-ui.html)

     Bootstrap admin login:
       email    : admin@ortho.local
       password : ChangeMe123!

   The catalog only shows PUBLISHED items. For demo content run
   ./seed.sh in another terminal once the app is up.

   Press Ctrl+C to stop the frontend; then run ./stop.sh to stop
   the backend and PostgreSQL.
  ---------------------------------------------------------------

EOF

say "Starting frontend (Angular dev server)…"
cd frontend && exec npm start
