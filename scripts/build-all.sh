#!/bin/bash
set -e
echo "=== Сборка сервера ==="
cd server && mvn clean package -DskipTests -q && cd ..
echo "=== Сборка клиента ==="
cd client && mvn clean package -DskipTests -q && cd ..
echo "Готово! Запустите ./scripts/start-server.sh и ./scripts/start-client.sh"
