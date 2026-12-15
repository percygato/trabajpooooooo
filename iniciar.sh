#!/usr/bin/env bash
# Levanta backend (8080) y frontend (5173). Ctrl+C detiene ambos.
set -euo pipefail
cd "$(dirname "$0")"
[ -f .env ] || { echo "Primero ejecuta: bash configurar.sh"; exit 1; }
[ -d frontend/node_modules ] || (cd frontend && npm install)
(cd backend && mvn -q spring-boot:run) &
BACK=$!
trap 'kill $BACK 2>/dev/null || true' EXIT
echo "Esperando al backend..."
until curl -s -o /dev/null http://localhost:8080/api/public/programas; do
  kill -0 $BACK 2>/dev/null || { echo "El backend no arrancó; revisa el error de arriba."; exit 1; }
  sleep 3
done
cd frontend && npm run dev
