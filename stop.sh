#!/usr/bin/env bash
#
# Stop the Orthophonie LMS started by ./run.sh (macOS / Linux).
#
#   ./stop.sh        stop backend + PostgreSQL (keeps DB data)
#   ./stop.sh --wipe stop and delete the PostgreSQL volume (fresh DB next time)
#
set -euo pipefail

cd "$(dirname "$0")"
RUN_DIR=".run"
BACKEND_PID="$RUN_DIR/backend.pid"

say() { printf '\033[1;34m==>\033[0m %s\n' "$1"; }

# --- Backend -----------------------------------------------------------------
if [ -f "$BACKEND_PID" ]; then
  pid="$(cat "$BACKEND_PID")"
  if kill -0 "$pid" 2>/dev/null; then
    say "Stopping backend (pid $pid)…"
    # Kill the Maven process group so the spawned JVM goes with it.
    kill "$pid" 2>/dev/null || true
    pkill -P "$pid" 2>/dev/null || true
    sleep 1
  fi
  rm -f "$BACKEND_PID"
else
  say "No tracked backend process (.run/backend.pid absent)."
fi

# --- PostgreSQL --------------------------------------------------------------
if [ "${1:-}" = "--wipe" ]; then
  say "Stopping PostgreSQL and deleting its data volume…"
  docker compose down -v
else
  say "Stopping PostgreSQL (data volume preserved)…"
  docker compose down
fi

say "Stopped."
