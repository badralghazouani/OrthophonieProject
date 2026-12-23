#!/usr/bin/env bash
#
# Seed demo catalog content into a running Orthophonie LMS (macOS / Linux).
# Logs in as the bootstrap admin, then creates + publishes one free course and
# one paid formation so the catalog is not empty. Safe to skip; idempotency is
# not guaranteed, so run once on a fresh database.
#
#   ./seed.sh                 # uses http://localhost:8080
#   API_URL=... ./seed.sh     # override the API base URL
#
set -euo pipefail

API="${API_URL:-http://localhost:8080}"
EMAIL="${ADMIN_EMAIL:-admin@ortho.local}"
PASSWORD="${ADMIN_PASSWORD:-ChangeMe123!}"

say()  { printf '\033[1;34m==>\033[0m %s\n' "$1"; }
fail() { printf '\033[1;31mError:\033[0m %s\n' "$1" >&2; exit 1; }

extract() { sed -E "s/.*\"$1\":\"([^\"]+)\".*/\1/"; }

say "Logging in as $EMAIL …"
TOKEN="$(curl -s -X POST "$API/api/auth/login" \
  -H 'Content-Type: application/json' \
  --data "{\"email\":\"$EMAIL\",\"password\":\"$PASSWORD\"}" | extract accessToken)"
[ -n "$TOKEN" ] && [ "$TOKEN" != "null" ] || fail "Login failed. Is the backend up at $API ?"
AUTH="Authorization: Bearer $TOKEN"
CT="Content-Type: application/json"

say "Creating a free PUBLIC course…"
CID="$(curl -s -X POST "$API/api/courses" -H "$AUTH" -H "$CT" --data '{
  "title":"Introduction à l’orthophonie",
  "slug":"intro-orthophonie",
  "description":"Les fondamentaux de la prise en charge orthophonique.",
  "accessType":"PUBLIC","price":0,"currency":"EUR"}' | extract id)"
[ -n "$CID" ] || fail "Could not create the course (slug may already exist)."
curl -s -o /dev/null -w "   publish course -> HTTP %{http_code}\n" \
  -X POST "$API/api/courses/$CID/publish?published=true" -H "$AUTH"

say "Creating a PAID formation…"
FID="$(curl -s -X POST "$API/api/formations" -H "$AUTH" -H "$CT" --data '{
  "title":"Formation certifiante : troubles du langage",
  "description":"Programme cohorte sur 8 semaines avec sessions encadrées.",
  "accessType":"PAID","basePrice":490,"currency":"EUR"}' | extract id)"
[ -n "$FID" ] || fail "Could not create the formation."
curl -s -o /dev/null -w "   publish formation -> HTTP %{http_code}\n" \
  -X POST "$API/api/formations/$FID/publish?published=true" -H "$AUTH"

say "Done. Reload http://localhost:4200 to see the catalog."
