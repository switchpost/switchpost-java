#!/usr/bin/env bash

# Copyright 2026 SwitchPost Authors
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#     http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
REPO_ROOT="$(dirname "$SCRIPT_DIR")"
SIBLING_DIR="$REPO_ROOT/../switchpost-spec"

if [ -f "$SIBLING_DIR/openapi.json" ]; then
  cp "$SIBLING_DIR/openapi.json" "$REPO_ROOT/openapi.json"
  echo "Copied openapi.json from sibling directory"
elif command -v gh &>/dev/null; then
  gh api repos/switchpost/switchpost-spec/contents/openapi.json \
    --jq '.content' | base64 -d > "$REPO_ROOT/openapi.json"
  echo "Fetched openapi.json via gh CLI"
else
  echo "ERROR: Cannot find openapi.json. Place switchpost-spec alongside this repo or install gh CLI." >&2
  exit 1
fi
