#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
if [[ -f .env ]]; then
  set -a
  # shellcheck disable=SC1091
  source .env
  set +a
fi

CHAT_MODEL="${OLLAMA_CHAT_MODEL:-qwen2.5:1.5b}"
EMBED_MODEL="${OLLAMA_EMBEDDING_MODEL:-nomic-embed-text}"

if docker compose ps --services --status running | grep -qx ollama; then
  docker compose exec ollama ollama pull "$CHAT_MODEL"
  docker compose exec ollama ollama pull "$EMBED_MODEL"
else
  echo "The Ollama service is not running. Start it with: docker compose up -d ollama"
  exit 1
fi
