#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
if [ ! -d ".venv" ]; then
  python3 -m venv .venv
fi
source .venv/bin/activate
pip install -q -r requirements.txt
export SKYPULSE_HOST="${SKYPULSE_HOST:-0.0.0.0}"
export SKYPULSE_PORT="${SKYPULSE_PORT:-8765}"
python3 server.py
