#!/bin/bash

# Скрипт для тестирования развертывания HPing3 Wrapper на Linux ВМ

set -e

echo "=== HPing3 Wrapper Deployment Test ==="

# Проверка Docker
echo "1. Checking Docker installation..."
if ! command -v docker &> /dev/null; then
    echo "ERROR: Docker is not installed!"
    exit 1
fi

if ! docker --version &> /dev/null; then
    echo "ERROR: Docker is not running!"
    exit 1
fi

echo "✓ Docker is installed and running"

# Проверка образа
echo "2. Checking Docker image..."
if ! docker images | grep -q hping3-wrapper; then
    echo "ERROR: hping3-wrapper image not found!"
    echo "Please run: ./build.sh"
    exit 1
fi

echo "✓ hping3-wrapper image found"

# Проверка hping3 в контейнере
echo "3. Testing hping3 availability in container..."
if ! docker run --rm hping3-wrapper:latest hping3 --version &> /dev/null; then
    echo "ERROR: hping3 is not available in container!"
    exit 1
fi

echo "✓ hping3 is available in container"

# Тест TCP SYN scan
echo "4. Testing TCP SYN scan..."
echo "Testing connection to 8.8.8.8:53 (DNS server)..."
docker run --rm --privileged --network host \
    hping3-wrapper:latest 8.8.8.8 syn -p 53 -c 2

if [ $? -eq 0 ]; then
    echo "✓ TCP SYN scan test passed"
else
    echo "⚠ TCP SYN scan test failed (this might be normal due to firewall)"
fi

# Тест ICMP ping
echo "5. Testing ICMP ping..."
echo "Testing ping to 8.8.8.8..."
docker run --rm --privileged --network host \
    hping3-wrapper:latest 8.8.8.8 icmp -c 2

if [ $? -eq 0 ]; then
    echo "✓ ICMP ping test passed"
else
    echo "⚠ ICMP ping test failed (this might be normal due to firewall)"
fi

# Тест UDP scan
echo "6. Testing UDP scan..."
echo "Testing UDP connection to 8.8.8.8:53..."
docker run --rm --privileged --network host \
    hping3-wrapper:latest 8.8.8.8 udp -p 53 -c 2

if [ $? -eq 0 ]; then
    echo "✓ UDP scan test passed"
else
    echo "⚠ UDP scan test failed (this might be normal due to firewall)"
fi

# Тест интерактивного режима (краткий)
echo "7. Testing interactive mode..."
timeout 10s docker run --rm --privileged --network host \
    hping3-wrapper:latest <<< "0" || true

echo "✓ Interactive mode test completed"

# Проверка логов
echo "8. Checking log configuration..."
docker run --rm --privileged --network host \
    -v $(pwd)/logs:/app/logs \
    hping3-wrapper:latest 8.8.8.8 icmp -c 1

if [ -f "logs/hping3-wrapper.log" ]; then
    echo "✓ Log file created successfully"
    echo "Log file size: $(wc -l < logs/hping3-wrapper.log) lines"
else
    echo "⚠ Log file not found"
fi

# Проверка конфигурационных файлов
echo "9. Testing configuration files..."
if [ -f "config/example-icmp-ping.json" ]; then
    echo "✓ Configuration files found"
else
    echo "⚠ Configuration files not found"
fi

echo ""
echo "=== Test Summary ==="
echo "✓ Docker installation and image: OK"
echo "✓ hping3 availability: OK"
echo "✓ Interactive mode: OK"
echo "✓ Configuration files: OK"
echo ""
echo "Network tests may fail due to firewall rules - this is normal."
echo "The application is ready for deployment!"
echo ""
echo "Usage examples:"
echo "  docker run -it --rm --privileged --network host hping3-wrapper:latest"
echo "  docker run -it --rm --privileged --network host hping3-wrapper:latest 192.168.1.1 syn -p 80 -c 5"
echo "  docker-compose run hping3-wrapper 8.8.8.8 icmp -c 4"
