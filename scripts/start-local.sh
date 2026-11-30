#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

echo "Starting PostgreSQL and Ollama..."
docker compose up -d postgres ollama

echo "Pulling local chat and embedding models..."
./scripts/pull-models.sh

echo "Starting PrepPilot API and web app..."
docker compose up -d --build api web

echo "PrepPilot is starting. Open http://localhost:5173"
echo "API: http://localhost:8080/actuator/health"
