#!/usr/bin/env bash
# Stop the containers (keeps images and the Maven cache).
cd "$(dirname "$0")"
export COMPOSE_PROJECT_NAME=appointment-cloud
docker compose down
echo "Stopped. Images and the maven-cache volume are kept."
