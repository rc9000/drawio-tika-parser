#!/usr/bin/env sh
set -eu

cd "$(dirname "$0")"

PORT="${PORT:-9998}"
BASE_URL="${BASE_URL:-http://127.0.0.1:${PORT}}"

for file in ./*.drawio; do
  printf '\n== %s ==\n' "$file"
  curl -sS -X PUT \
    -H 'Content-Type: application/vnd.jgraph.mxfile' \
    -H 'Accept: text/plain' \
    --data-binary "@${file}" \
    "${BASE_URL}/tika"
  printf '\n'
done
