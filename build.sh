#!/bin/bash

# Скрипт для сборки и запуска hping3-wrapper

set -e

echo "Building hping3-wrapper..."

# Сборка Maven проекта
mvn clean package

echo "Building Docker image..."

# Сборка Docker образа
docker build -t hping3-wrapper:latest .

echo "Build completed successfully!"

# Создаем необходимые директории
mkdir -p config logs

echo "Usage examples:"
echo "1. Interactive mode:"
echo "   docker run -it --rm --privileged --network host hping3-wrapper:latest"
echo ""
echo "2. Command line mode:"
echo "   docker run -it --rm --privileged --network host hping3-wrapper:latest 192.168.1.1 syn -p 80 -c 5"
echo ""
echo "3. Using docker-compose:"
echo "   docker-compose run hping3-wrapper 192.168.1.1 syn -p 80 -c 5"
echo ""
echo "4. With config file:"
echo "   docker run -it --rm --privileged --network host -v \$(pwd)/config:/app/config hping3-wrapper:latest"
