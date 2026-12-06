#!/usr/bin/env bash
# One command to start the whole N4 Clinic stack.
# Usage (Git Bash):  bash run-all.sh
#
# If an offline/ folder exists next to this script, the Docker images, the Maven
# cache and the npm packages are restored from it first, so nothing is downloaded.
set -uo pipefail
cd "$(dirname "$0")"

# Keep the Docker volume name the same on every laptop, whatever the folder is called.
export COMPOSE_PROJECT_NAME=appointment-cloud
mkdir -p logs

BACKEND=appointment-backend
FRONTEND=appointment-frontend
OFFLINE_DIR="$(pwd -W 2>/dev/null || pwd)/offline"
MAVEN_IMAGE=maven:3.9.6-eclipse-temurin-17

say() { printf '\n==> %s\n' "$*"; }
fail() { printf '\n[FAILED] %s\n' "$*"; exit 1; }

# 0. Restore the offline bundle when it is present.
if [ -f "$OFFLINE_DIR/n4-images.tar" ]; then
  if ! docker image inspect nacos/nacos-server:v2.3.2 >/dev/null 2>&1; then
    say "Loading Docker images (one time, ~2.5 GB)"
    docker load -i "$OFFLINE_DIR/n4-images.tar" || fail "docker load failed"
  fi
fi

if [ -f "$OFFLINE_DIR/maven-cache.tgz" ]; then
  if ! docker run --rm -v appointment-cloud_maven-cache:/data "$MAVEN_IMAGE" \
        sh -c "test -d /data/repository" >/dev/null 2>&1; then
    say "Restoring the Maven cache (one time, ~130 MB)"
    docker run --rm \
      -v appointment-cloud_maven-cache:/data \
      -v "$OFFLINE_DIR:/backup" \
      "$MAVEN_IMAGE" sh -c "tar -xzf /backup/maven-cache.tgz -C /data" \
      || fail "Maven cache restore failed"
  fi
fi

# 1. Nacos, Redis, Sentinel and the two dev shells.
say "Starting containers"
docker compose up -d || fail "docker compose up failed"

# 1b. Restore npm packages if the offline bundle has them and the folders are empty.
for pair in "front-end|front-node-modules.tgz" "admin-portal|admin-node-modules.tgz" "doctor-portal|doctor-node-modules.tgz"; do
  folder=${pair%%|*}
  tarball=${pair##*|}
  if [ -f "$OFFLINE_DIR/$tarball" ] && [ ! -d "$folder/node_modules" ]; then
    say "Restoring node_modules for $folder"
    docker exec "$FRONTEND" sh -c "tar -xzf /workspace/offline/$tarball -C /workspace/$folder" || true
  fi
done

# 2. Nacos takes 20-40s on a cold start. Starting services before it is ready is
#    the most common reason they "randomly fail".
say "Waiting for Nacos on localhost:8848"
ready=0
for i in $(seq 1 60); do
  if curl -fsS -o /dev/null http://localhost:8848/nacos/ 2>/dev/null; then ready=1; break; fi
  sleep 2
done
[ "$ready" = "1" ] || fail "Nacos did not answer in 120s. Check: docker logs appointment-nacos"

# 3. appointment-common must be in the container's ~/.m2 before -pl runs.
say "Building modules once (tests skipped)"
docker exec "$BACKEND" sh -c "cd /workspace && mvn -q -DskipTests install" || fail "Maven build failed"

# 4. Read only the simple secrets from .env. TIDB_URL is skipped on purpose:
#    it contains '&', which would break shell sourcing.
ENVARGS=""
if [ -f .env ]; then
  for key in TIDB_PASSWORD DEEPSEEK_API_KEY JWT_SECRET; do
    val=$(grep -E "^${key}=" .env | head -1 | cut -d= -f2- | tr -d '\r')
    [ -n "${val:-}" ] && ENVARGS="$ENVARGS -e ${key}=${val}"
  done
fi

start_backend() { # label module extra-args logfile
  say "Starting $1"
  docker exec -d $ENVARGS "$BACKEND" sh -c \
    "cd /workspace && mvn -pl $2 spring-boot:run $3 > /workspace/logs/$4 2>&1"
}

start_frontend() { # label folder logfile
  say "Starting $1"
  docker exec -d "$FRONTEND" sh -c \
    "cd /workspace/$2 && { [ -d node_modules ] || npm install; } && npm run dev > /workspace/logs/$3 2>&1"
}

start_backend "patient :8071"     service-patient     ""                                                  patient.log
start_backend "patient :8072"     service-patient     "-Dspring-boot.run.arguments=--server.port=8072"    patient2.log
start_backend "schedule :8081"    service-schedule    ""                                                  schedule.log
start_backend "appointment :8091" service-appointment ""                                                  appointment.log
start_backend "pharmacy :8092"    service-pharmacy    ""                                                  pharmacy.log
start_backend "gateway :7000"     api-gateway         ""                                                  gateway.log

start_frontend "patient portal :5173" front-end    frontend.log
start_frontend "admin portal :5174"   admin-portal admin-portal.log
start_frontend "doctor portal :5175"  doctor-portal doctor-portal.log

# 5. Prove it actually came up instead of trusting a detached exec.
say "Waiting for the gateway"
up=0
for i in $(seq 1 60); do
  code=$(curl -s -o /dev/null -w '%{http_code}' http://localhost:7000/schedule/findAll 2>/dev/null || true)
  if [ "$code" = "200" ]; then up=1; break; fi
  sleep 3
done

if [ "$up" != "1" ]; then
  say "Gateway is not healthy. Last lines of each log:"
  for f in logs/patient.log logs/schedule.log logs/appointment.log logs/pharmacy.log logs/gateway.log; do
    echo "--- $f"; tail -n 15 "$f" 2>/dev/null
  done
  fail "Startup failed"
fi

say "Warming up services"
TOKEN=$(curl -s -X POST http://localhost:7000/patient/login -H 'Content-Type: application/json' \
  -d '{"username":"Denji","password":"Denji#1769"}' | sed -n 's/.*"token":"\([^"]*\)".*/\1/p')
if [ -n "$TOKEN" ]; then
  curl -s -o /dev/null -H "Authorization: Bearer $TOKEN" http://localhost:7000/appointment/findAll
  curl -s -o /dev/null -H "Authorization: Bearer $TOKEN" http://localhost:7000/pharmacy/medicines
  curl -s -o /dev/null -H "Authorization: Bearer $TOKEN" http://localhost:7000/pharmacy/orders
fi

say "READY"
echo "    Patient portal : http://localhost:5173   (Denji / Denji#1769)"
echo "    Admin portal   : http://localhost:5174"
echo "    Doctor portal  : http://localhost:5175"
echo "    Gateway        : http://localhost:7000"
echo "    Logs           : tail -f logs/patient.log logs/schedule.log logs/appointment.log logs/pharmacy.log logs/gateway.log"
echo "    Stop           : bash stop-all.sh"
