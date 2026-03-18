set -euo pipefail

TIMEOUT=${1:-120}
INTERVAL=${2:-15}

echo "Waiting for Selenium to be ready (up to ${TIMEOUT} seconds)..."

elapsed=0

while [ $elapsed -lt $TIMEOUT ]; do
  if curl -s --fail http://selenium:4444/status | grep -q '"ready": true'; then
    echo "Selenium is ready!"
    exit 0
  fi

  echo "Selenium not ready yet... (${elapsed}s elapsed)"
  sleep $INTERVAL
  elapsed=$((elapsed + INTERVAL))
done

echo "ERROR: Timeout waiting for Selenium after ${TIMEOUT} seconds"
exit 1