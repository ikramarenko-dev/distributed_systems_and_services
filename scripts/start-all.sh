#!/usr/bin/env bash

# Start all microservices in the correct order (Config Server -> Registry -> services -> Gateway)
# Usage: ./scripts/start-all.sh
# Requires: mvn on PATH, curl, bash
# Logs are written to ./logs/<module>.log

lsof -ti:8080 | xargs kill -9
#lsof -ti:8082 | xargs kill -9
#lsof -ti:8081 | xargs kill -9
#lsof -ti:8083 | xargs kill -9
#lsof -ti:8888 | xargs kill -9
#lsof -ti:8761 | xargs kill -9

set -euo pipefail
ROOT_DIR="$(cd "$(dirname "${0}")/.." && pwd)"
LOGDIR="$ROOT_DIR/logs"
mkdir -p "$LOGDIR"

MODULES=(
  config-server
  registry-service
  catalog-service
  inventory-service
  product-service
  gateway
)
PORTS=(
  8888
  8761
  8081
  8082
  8083
  8080
)

pids=()

start_and_wait() {
  local module="$1"
  local port=""
  local log="$LOGDIR/$module.log"

  # Find the port for the given module
  for i in "${!MODULES[@]}"; do
    if [ "${MODULES[$i]}" == "$module" ]; then
      port="${PORTS[$i]}"
      break
    fi
  done

  if [ -z "$port" ]; then
    echo "Error: Unknown module '$module' or port not defined."
    return 1
  fi

  echo "Starting $module (logs: $log)..."
  # start module with Maven in background
  (cd "$ROOT_DIR" && mvn -pl "$module" -DskipTests spring-boot:run) > "$log" 2>&1 &
  local pid=$!
  pids+=("$pid")
  echo "$module pid=$pid"

  # wait for health endpoint
  echo -n "Waiting for $module to be healthy on port $port"
  local tries=0
  local max_tries=60

  # CHANGED: Replaced bash/zsh-specific `((...))` loop with POSIX-compliant `[ ... ]`
  while [ "$tries" -lt "$max_tries" ]; do
    if curl -sSf "http://localhost:$port/actuator/health" >/dev/null 2>&1; then
      echo " — up"
      return 0
    fi
    sleep 1
    # $((...)) is POSIX-compliant for arithmetic, so this is fine
    tries=$((tries+1))
    echo -n "."
  done
  echo
  echo "Timeout waiting for $module (port $port). Check $log"
  return 1
}

cleanup() {
  echo "Stopping background processes..."
  # The "${pids[@]:-}" syntax works fine in bash
  for pid in "${pids[@]:-}"; do
    if kill -0 "$pid" 2>/dev/null; then
      kill "$pid" || true
    fi
  done
}
trap cleanup INT TERM

# Start in the required order
start_and_wait config-server || { echo "Failed to start config-server"; exit 1; }
start_and_wait registry-service || { echo "Failed to start registry-service"; exit 1; }
start_and_wait catalog-service || { echo "Failed to start catalog-service"; exit 1; }
start_and_wait inventory-service || { echo "Failed to start inventory-service"; exit 1; }
start_and_wait product-service || { echo "Failed to start product-service"; exit 1; }
start_and_wait gateway || { echo "Failed to start gateway"; exit 1; }

echo "✅ All services started. Logs: $LOGDIR"

echo "Tailing gateway logs. Press Ctrl-C to stop and kill all children."
# tail gateway logs to keep the script running and show useful output
tail -n +1 -f "$LOGDIR/gateway.log"

