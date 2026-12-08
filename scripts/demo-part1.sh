#!/usr/bin/env bash
# Shelfwise demo against a running monolith (IntelliJ: run LibraryApplication).
set -euo pipefail
BASE="${1:-http://localhost:8080}"

echo "== catalog =="
curl -s "$BASE/api/books" | python3 -m json.tool

echo "== policies (Factory Method + Strategy) =="
curl -s "$BASE/api/policies" | python3 -m json.tool

echo "== Ada (faculty) checks out Design Patterns =="
curl -s -X POST "$BASE/api/circulation/checkout" \
  -H 'Content-Type: application/json' \
  -d '{"patronId":"patron-ada","copyId":"copy-gof-1"}'
echo

echo "== Grace places a hold =="
curl -s -X POST "$BASE/api/circulation/holds" \
  -H 'Content-Type: application/json' \
  -d '{"patronId":"patron-grace","bookId":"book-gof"}'
echo

echo "== Ada returns it; copy should go ON_HOLD for Grace =="
curl -s -X POST "$BASE/api/circulation/return" \
  -H 'Content-Type: application/json' \
  -d '{"copyId":"copy-gof-1"}'
echo

echo "== Grace claims the hold =="
curl -s -X POST "$BASE/api/circulation/checkout" \
  -H 'Content-Type: application/json' \
  -d '{"patronId":"patron-grace","copyId":"copy-gof-1"}'
echo

echo "== Alan (guest) checks out Dune =="
curl -s -X POST "$BASE/api/circulation/checkout" \
  -H 'Content-Type: application/json' \
  -d '{"patronId":"patron-alan","copyId":"copy-dune-1"}'
echo

echo "== Alan is blocked from a second loan =="
curl -s -X POST "$BASE/api/circulation/checkout" \
  -H 'Content-Type: application/json' \
  -d '{"patronId":"patron-alan","copyId":"copy-clean-1"}'
echo

echo "== Move the desk clock forward 10 days =="
curl -s -X POST "$BASE/api/admin/clock/advance?days=10"
echo

echo "== Overdue report (Template Method) =="
curl -s "$BASE/api/reports/overdue"
echo

echo "== Alan returns Dune and is fined =="
curl -s -X POST "$BASE/api/circulation/return" \
  -H 'Content-Type: application/json' \
  -d '{"copyId":"copy-dune-1"}'
echo

echo "== Alan pays the fine, then can borrow again =="
curl -s -X POST "$BASE/api/patrons/patron-alan/payments" \
  -H 'Content-Type: application/json' \
  -d '{"amountCents":400}'
echo
curl -s -X POST "$BASE/api/circulation/checkout" \
  -H 'Content-Type: application/json' \
  -d '{"patronId":"patron-alan","copyId":"copy-clean-1"}'
echo

echo "== Audit log and patron notices (two Observers) =="
curl -s "$BASE/api/audit" | python3 -m json.tool
echo
curl -s "$BASE/api/notices" | python3 -m json.tool

echo "== Command history =="
curl -s "$BASE/api/admin/commands" | python3 -m json.tool
