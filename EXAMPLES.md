# Примеры использования HPing3 Wrapper

## Базовые примеры

### 1. TCP SYN scan

```bash
# Простое сканирование порта 80
docker run -it --rm --privileged --network host \
  hping3-wrapper:latest 192.168.1.1 syn -p 80 -c 5

# Сканирование нескольких портов
docker run -it --rm --privileged --network host \
  hping3-wrapper:latest 192.168.1.1 syn -p 22 -c 3
```

### 2. UDP scan

```bash
# Сканирование DNS сервера
docker run -it --rm --privileged --network host \
  hping3-wrapper:latest 8.8.8.8 udp -p 53 -c 3

# Сканирование NTP сервера
docker run -it --rm --privileged --network host \
  hping3-wrapper:latest pool.ntp.org udp -p 123 -c 2
```

### 3. ICMP ping

```bash
# Обычный ping
docker run -it --rm --privileged --network host \
  hping3-wrapper:latest 8.8.8.8 icmp -c 4

# Ping с интервалом
docker run -it --rm --privileged --network host \
  hping3-wrapper:latest 192.168.1.1 icmp -c 10 -i 2
```

## Примеры с диапазонами IP адресов

### 1. Сканирование с random source IP (IPv4)

```bash
# Интерактивный режим
docker run -it --rm --privileged --network host hping3-wrapper:latest
# Выберите пункт 7: "Scan with random source IP range"
# Введите:
# - Target: 192.168.1.100
# - Protocol: tcp
# - Port: 80
# - Count: 10
# - Source IP range: 192.168.0.0/24
```

### 2. Конфигурационные файлы с диапазонами

```bash
# IPv4 диапазон
docker run -it --rm --privileged --network host \
  -v $(pwd)/config:/app/config \
  hping3-wrapper:latest
# Выберите пункт 6 и укажите: config/example-ipv4-range-scan.json

# IPv6 диапазон
docker run -it --rm --privileged --network host \
  -v $(pwd)/config:/app/config \
  hping3-wrapper:latest
# Выберите пункт 6 и укажите: config/example-ipv6-range-scan.json
```

### 3. Большие диапазоны

```bash
# Сканирование с большим диапазоном (1M+ адресов)
docker run -it --rm --privileged --network host \
  -v $(pwd)/config:/app/config \
  hping3-wrapper:latest
# Выберите пункт 6 и укажите: config/example-large-range-scan.json
```

## Примеры конфигурационных файлов

### example-ipv4-range-scan.json
```json
{
  "target": "192.168.1.1",
  "protocol": "tcp",
  "port": 80,
  "count": 10,
  "interval": 1,
  "sourceIpRange": "192.168.0.0/24",
  "randomizeSource": true,
  "verbose": true,
  "syn": true,
  "description": "TCP SYN scan with random source IPs from 192.168.0.0/24 range"
}
```

### example-ipv6-range-scan.json
```json
{
  "target": "2001:db8::1",
  "protocol": "tcp",
  "port": 80,
  "count": 5,
  "interval": 2,
  "sourceIpRange": "2001:db8:1::/64",
  "randomizeSource": true,
  "verbose": true,
  "syn": true,
  "description": "TCP SYN scan with random IPv6 source addresses from 2001:db8:1::/64 range"
}
```

### example-mixed-ip-scan.json
```json
{
  "target": "8.8.8.8",
  "protocol": "udp",
  "port": 53,
  "count": 3,
  "interval": 1,
  "sourceIpRange": "10.0.0.0/16",
  "randomizeSource": true,
  "sourcePort": 12345,
  "verbose": true,
  "description": "UDP scan with random source IPs from 10.0.0.0/16 range and fixed source port"
}
```

## Docker Compose примеры

### 1. Базовое использование

```yaml
# docker-compose.yml
version: '3.8'
services:
  hping3-wrapper:
    build: .
    container_name: hping3-wrapper
    network_mode: host
    privileged: true
    volumes:
      - ./config:/app/config:ro
      - ./logs:/app/logs
```

```bash
# Запуск через docker-compose
docker-compose run hping3-wrapper 192.168.1.1 syn -p 80 -c 5
```

### 2. С конфигурационными файлами

```bash
# Запуск с монтированием конфигураций
docker-compose run hping3-wrapper
# Выберите пункт 6 и укажите путь к конфигурационному файлу
```

## Автоматизация

### 1. Скрипт для массового сканирования

```bash
#!/bin/bash
# mass-scan.sh

TARGETS=("192.168.1.1" "192.168.1.100" "192.168.1.200")
PORTS=(80 443 22 53)
SOURCE_RANGE="192.168.0.0/24"

for target in "${TARGETS[@]}"; do
    for port in "${PORTS[@]}"; do
        echo "Scanning $target:$port with random source IPs from $SOURCE_RANGE"
        docker run --rm --privileged --network host \
            -v $(pwd)/config:/app/config \
            hping3-wrapper:latest $target syn -p $port -c 3
        sleep 2
    done
done
```

### 2. Cron задача

```bash
# Добавить в crontab
crontab -e

# Сканирование каждые 5 минут
*/5 * * * * /path/to/mass-scan.sh >> /var/log/hping3-mass-scan.log 2>&1
```

## Продвинутые примеры

### 1. Сканирование с разными протоколами

```bash
# TCP ACK scan
docker run -it --rm --privileged --network host \
  hping3-wrapper:latest 192.168.1.1 ack -p 80 -c 5

# TCP FIN scan
docker run -it --rm --privileged --network host \
  hping3-wrapper:latest 192.168.1.1 fin -p 80 -c 3
```

### 2. Сканирование с TTL и TOS

```bash
# Сканирование с TTL=64
docker run -it --rm --privileged --network host \
  hping3-wrapper:latest 192.168.1.1 syn -p 80 -c 5 -t 64

# Сканирование с TOS=0x10
docker run -it --rm --privileged --network host \
  hping3-wrapper:latest 192.168.1.1 syn -p 80 -c 5 -T 0x10
```

### 3. Сканирование с фиксированным source IP

```bash
# Сканирование с конкретным source IP
docker run -it --rm --privileged --network host \
  hping3-wrapper:latest 192.168.1.1 syn -p 80 -c 5 -a 192.168.0.100
```

## Отладка и мониторинг

### 1. Просмотр логов

```bash
# Просмотр логов контейнера
docker logs <container_id>

# Просмотр логов приложения
tail -f logs/hping3-wrapper.log
```

### 2. Мониторинг ресурсов

```bash
# Мониторинг использования ресурсов
docker stats hping3-wrapper

# Мониторинг сети
netstat -tulpn | grep hping3
```

### 3. Тестирование диапазонов

```bash
# Тестирование генерации IP адресов
docker run -it --rm hping3-wrapper:latest
# В интерактивном режиме выберите пункт 7 и протестируйте различные диапазоны:
# - 192.168.0.0/24 (254 хоста)
# - 10.0.0.0/16 (65534 хоста)
# - 172.16.0.0/12 (1048574 хоста)
# - 2001:db8::/64 (IPv6)
```

## Безопасность

### 1. Ограничение ресурсов

```bash
# Запуск с ограничениями
docker run -it --rm --privileged --network host \
  --memory=512m --cpus=1 \
  hping3-wrapper:latest 192.168.1.1 syn -p 80 -c 5
```

### 2. Изоляция сети

```bash
# Запуск в изолированной сети
docker network create hping3-net
docker run -it --rm --privileged \
  --network hping3-net \
  hping3-wrapper:latest 192.168.1.1 syn -p 80 -c 5
```

## Устранение неполадок

### 1. Проверка доступности hping3

```bash
# Проверка в контейнере
docker run --rm hping3-wrapper:latest hping3 --version
```

### 2. Проверка сетевых интерфейсов

```bash
# Проверка интерфейсов
docker run --rm --privileged --network host \
  hping3-wrapper:latest ip addr show
```

### 3. Тестирование подключения

```bash
# Тест базового подключения
docker run --rm --privileged --network host \
  hping3-wrapper:latest 8.8.8.8 icmp -c 1
```
