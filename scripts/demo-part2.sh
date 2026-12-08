#!/usr/bin/env bash
# Nimbus demo. Start RabbitMQ, then the three IntelliJ run configurations, then this script.
set -euo pipefail
ORDER="${ORDER:-http://localhost:8081}"
DISPATCH="${DISPATCH:-http://localhost:8082}"
NOTIFY="${NOTIFY:-http://localhost:8083}"

echo "== place a weather-aware order (REST API we own) =="
curl -s -X POST "$ORDER/api/orders" \
  -H 'Content-Type: application/json' \
  -d '{"customerName":"Grace Hopper","restaurant":"Pho Bac","dropoffLatitude":47.6097,"dropoffLongitude":-122.3331,"itemCount":2,"priority":"WEATHER"}'
echo
sleep 2

echo "== dispatch assignments (Open-Meteo was called inside dispatch) =="
curl -s "$DISPATCH/api/assignments" | python3 -m json.tool
echo "== weather proxy stats =="
curl -s "$DISPATCH/api/weather/stats" | python3 -m json.tool
echo "== command history =="
curl -s "$DISPATCH/api/commands" | python3 -m json.tool

echo "== notifications =="
curl -s "$NOTIFY/api/notifications" | python3 -m json.tool
echo "== metrics =="
curl -s "$NOTIFY/api/notifications/metrics" | python3 -m json.tool

echo "== order status after the assignment message comes back =="
curl -s "$ORDER/api/orders" | python3 -m json.tool
