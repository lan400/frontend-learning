#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="/home/exercises/exercises"
FRONTEND_DIR="$ROOT_DIR/frontend"
BACKEND_DIR="$ROOT_DIR/backend"
PUBLIC_DIR="/var/www/mistdawn1008.com/current"

install -d "$PUBLIC_DIR"

cd "$FRONTEND_DIR"
npm run build
rm -rf "$PUBLIC_DIR"/*
cp -a dist/. "$PUBLIC_DIR"/

cd "$BACKEND_DIR"
mvn -q -DskipTests package

if systemctl list-unit-files | grep -q '^xiaoshen-backend.service'; then
  if systemctl is-active --quiet xiaoshen-backend; then
    systemctl restart xiaoshen-backend
  else
    echo "xiaoshen-backend.service is installed but not running yet."
    echo "Start it after stopping the old manual java process on port 8080."
  fi
else
  echo "xiaoshen-backend.service is not installed yet."
  echo "Install deploy/systemd/xiaoshen-backend.service first."
fi
