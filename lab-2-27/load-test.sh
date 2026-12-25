#!/usr/bin/env bash
set -euo pipefail
stock=${STOCK:-10}
requests=${REQUESTS:-50}
urls=(${BOOK_URLS:-http://localhost:8081 http://localhost:8083 http://localhost:8084})
(( stock > 0 && requests >= stock && ${#urls[@]} > 0 )) || { echo "Invalid parameters" >&2; exit 1; }
book=$(curl -fsS -X POST "${urls[0]}/api/books" -H 'Content-Type: application/json' \
  -d "{\"title\":\"Load test $RANDOM-$RANDOM\",\"stock\":$stock}")
id=$(printf '%s' "$book" | python3 -c 'import json,sys; print(json.load(sys.stdin)["id"])')
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
borrow() {
  local index=$1
  local url=${urls[$((index % ${#urls[@]}))]}
  curl -sS -o /dev/null -w '%{http_code}' -X POST "$url/api/books/$id/borrow" > "$tmp/$index"
}
export -f borrow
export id tmp
# Pass the selected URLs to each worker shell.
export BOOK_URLS="${urls[*]}"
seq 0 $((requests - 1)) | xargs -P 50 -I '{}' bash -c '
  read -r -a urls <<< "$BOOK_URLS"
  borrow "$1"
' _ '{}'
success=$(grep -l '^200$' "$tmp"/* | wc -l | tr -d ' ')
conflicts=$(grep -l '^409$' "$tmp"/* | wc -l | tr -d ' ' || true)
remaining=$(curl -fsS "${urls[0]}/api/books" | python3 -c \
  'import json,sys; print(next(b["stock"] for b in json.load(sys.stdin) if b["id"] == int(sys.argv[1])))' "$id")
echo "Book $id: 200=$success, 409=$conflicts, stock=$remaining"
(( success == stock && conflicts == requests - stock && remaining == 0 ))
