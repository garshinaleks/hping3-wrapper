# Развертывание HPing3 Wrapper на Linux ВМ

## Подготовка ВМ

### 1. Установка Docker

```bash
# Ubuntu/Debian
sudo apt-get update
sudo apt-get install -y docker.io docker-compose
sudo systemctl enable docker
sudo systemctl start docker

# CentOS/RHEL
sudo yum install -y docker docker-compose
sudo systemctl enable docker
sudo systemctl start docker

# Добавление пользователя в группу docker (опционально)
sudo usermod -aG docker $USER
```

### 2. Клонирование проекта

```bash
git clone <repository-url> hping3-wrapper
cd hping3-wrapper
```

### 3. Сборка и запуск

```bash
# Сборка проекта
chmod +x build.sh
./build.sh

# Проверка образа
docker images | grep hping3-wrapper
```

## Варианты развертывания

### Вариант 1: Прямой запуск Docker

```bash
# Интерактивный режим
docker run -it --rm --privileged --network host hping3-wrapper:latest

# Командная строка
docker run -it --rm --privileged --network host \
  hping3-wrapper:latest 192.168.1.1 syn -p 80 -c 5
```

### Вариант 2: Docker Compose

```bash
# Сканирование с параметрами
docker-compose run hping3-wrapper 192.168.1.1 syn -p 80 -c 5

# ICMP ping
docker-compose run hping3-wrapper 8.8.8.8 icmp -c 4
```

### Вариант 3: Системный сервис

Создайте файл `/etc/systemd/system/hping3-wrapper.service`:

```ini
[Unit]
Description=HPing3 Wrapper Service
After=docker.service
Requires=docker.service

[Service]
Type=oneshot
RemainAfterExit=yes
WorkingDirectory=/path/to/hping3-wrapper
ExecStart=/usr/bin/docker run --rm --privileged --network host hping3-wrapper:latest
ExecStop=/usr/bin/docker stop hping3-wrapper
TimeoutStartSec=0

[Install]
WantedBy=multi-user.target
```

Активация сервиса:

```bash
sudo systemctl daemon-reload
sudo systemctl enable hping3-wrapper.service
sudo systemctl start hping3-wrapper.service
```

## Автоматизация

### Скрипт для автоматического сканирования

Создайте файл `scan-script.sh`:

```bash
#!/bin/bash

# Конфигурация
TARGETS=("192.168.1.1" "192.168.1.100" "8.8.8.8")
PORTS=(80 443 22 53)

# Функция сканирования
scan_target() {
    local target=$1
    local port=$2
    
    echo "Scanning $target:$port"
    docker run --rm --privileged --network host \
        hping3-wrapper:latest $target syn -p $port -c 3
}

# Основной цикл
for target in "${TARGETS[@]}"; do
    for port in "${PORTS[@]}"; do
        scan_target $target $port
        sleep 2
    done
done
```

### Cron задача для регулярного сканирования

```bash
# Добавьте в crontab
crontab -e

# Сканирование каждые 5 минут
*/5 * * * * /path/to/hping3-wrapper/scan-script.sh >> /var/log/hping3-scan.log 2>&1
```

## Мониторинг и логирование

### Настройка логирования

```bash
# Создание директории для логов
sudo mkdir -p /var/log/hping3-wrapper
sudo chown $USER:$USER /var/log/hping3-wrapper

# Монтирование логов в контейнер
docker run -it --rm --privileged --network host \
  -v /var/log/hping3-wrapper:/app/logs \
  hping3-wrapper:latest
```

### Мониторинг ресурсов

```bash
# Мониторинг использования ресурсов контейнера
docker stats hping3-wrapper

# Просмотр логов
docker logs hping3-wrapper
```

## Безопасность

### Настройка файрвола

```bash
# UFW (Ubuntu)
sudo ufw allow from 192.168.1.0/24 to any port 22
sudo ufw enable

# iptables
sudo iptables -A INPUT -s 192.168.1.0/24 -j ACCEPT
sudo iptables -A INPUT -j DROP
```

### Ограничение ресурсов

```bash
# Запуск с ограничениями ресурсов
docker run -it --rm --privileged --network host \
  --memory=512m --cpus=1 \
  hping3-wrapper:latest
```

## Устранение неполадок

### Проверка Docker

```bash
# Статус Docker
sudo systemctl status docker

# Проверка образов
docker images

# Проверка контейнеров
docker ps -a
```

### Проверка сети

```bash
# Проверка сетевых интерфейсов
ip addr show

# Проверка маршрутизации
ip route show

# Тест подключения
ping -c 3 8.8.8.8
```

### Логи приложения

```bash
# Просмотр логов контейнера
docker logs <container_id>

# Просмотр системных логов
sudo journalctl -u docker.service
```

## Производительность

### Оптимизация для высоконагруженных систем

```bash
# Увеличение лимитов файловых дескрипторов
echo "* soft nofile 65536" | sudo tee -a /etc/security/limits.conf
echo "* hard nofile 65536" | sudo tee -a /etc/security/limits.conf

# Оптимизация сетевых параметров
echo "net.core.rmem_max = 16777216" | sudo tee -a /etc/sysctl.conf
echo "net.core.wmem_max = 16777216" | sudo tee -a /etc/sysctl.conf
sudo sysctl -p
```

## Резервное копирование

### Создание бэкапа конфигураций

```bash
#!/bin/bash
# backup-config.sh

BACKUP_DIR="/backup/hping3-wrapper/$(date +%Y%m%d)"
mkdir -p $BACKUP_DIR

# Копирование конфигураций
cp -r config/ $BACKUP_DIR/
cp docker-compose.yml $BACKUP_DIR/
cp Dockerfile $BACKUP_DIR/

# Архивирование
tar -czf $BACKUP_DIR.tar.gz $BACKUP_DIR
rm -rf $BACKUP_DIR

echo "Backup created: $BACKUP_DIR.tar.gz"
```

### Восстановление из бэкапа

```bash
# Восстановление конфигураций
tar -xzf backup-20231201.tar.gz
cp -r backup-20231201/config/ ./
cp backup-20231201/docker-compose.yml ./
```
