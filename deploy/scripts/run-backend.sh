#!/usr/bin/env bash
set -euo pipefail

cd /home/exercises/exercises/backend
exec java -jar target/xiaoshen-site-1.0.0.jar
