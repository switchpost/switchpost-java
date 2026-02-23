#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
REPO_ROOT="$(dirname "$SCRIPT_DIR")"
SIBLING_DIR="$REPO_ROOT/../switchpost-openapi"

if [ -f "$SIBLING_DIR/openapi.json" ]; then
  cp "$SIBLING_DIR/openapi.json" "$REPO_ROOT/openapi.json"
  echo "Copied openapi.json from sibling directory"
elif command -v gh &>/dev/null; then
  gh api repos/switchpost/switchpost-openapi/contents/openapi.json \
    --jq '.content' | base64 -d > "$REPO_ROOT/openapi.json"
  echo "Fetched openapi.json via gh CLI"
else
  echo "ERROR: Cannot find openapi.json. Place switchpost-openapi alongside this repo or install gh CLI." >&2
  exit 1
fi
