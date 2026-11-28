#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
export DB_HOST="${DB_HOST:-127.0.0.1}"
export DB_PORT="${DB_PORT:-3306}"
export DB_NAME="${DB_NAME:-icpc_lab}"
export DB_USER="${DB_USER:-root}"
export DB_PASSWORD="${DB_PASSWORD:-xyw0509xyw}"
export SERVER_PORT="${SERVER_PORT:-8080}"
if [ ! -f target/icpc-lab.jar ]; then
  echo "[INFO] target/icpc-lab.jar not found, building..."
  mvn -DskipTests package
fi
echo "[INFO] Starting ICPC Lab on port $SERVER_PORT (MySQL $DB_HOST:$DB_PORT/$DB_NAME)"
exec java -jar target/icpc-lab.jar
