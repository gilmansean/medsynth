#!/usr/bin/env sh
set -eu

cleanup() {
  docker compose down --volumes
}
trap cleanup EXIT

docker compose config --quiet
docker compose up --detach --build --wait backend frontend
docker compose run --rm seed
curl --fail --silent http://localhost:8080/v1/stats/summary
curl --fail --silent http://localhost:5173/health

echo
echo "MedSynth container smoke test passed."
