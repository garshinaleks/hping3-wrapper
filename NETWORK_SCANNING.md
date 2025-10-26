# Сканирование сетей - HPing3 Wrapper

## Обзор

HPing3 Wrapper поддерживает автоматическое сканирование целых сетей с перебором всех адресов из указанного CIDR диапазона. Это позволяет:

- Сканировать все хосты в подсети
- Тестировать сетевую инфраструктуру
- Проводить инвентаризацию активных устройств
- Анализировать доступность сервисов в сети

## Поддерживаемые форматы

### IPv4 сети

```
192.168.0.0/24     # 254 хоста (192.168.0.1 - 192.168.0.254)
10.0.0.0/16        # 65534 хоста (10.0.0.1 - 10.0.255.254)
172.16.0.0/12      # 1048574 хоста (172.16.0.1 - 172.31.255.254)
203.0.113.0/24     # 254 хоста (203.0.113.1 - 203.0.113.254)
```

### IPv6 сети

```
2001:db8::/64      # 2^64 хостов
2001:db8:1::/64    # 2^64 хостов
2001:db8:1:1::/80  # 2^48 хостов
2001:db8:1:1:1::/96 # 2^32 хостов
```

## Использование

### 1. Через интерактивный режим

```bash
docker run -it --rm --privileged --network host hping3-wrapper:latest
# Выберите пункт 8: "Scan target network (all hosts)"
# Введите параметры:
# - Target network: 192.168.0.0/24
# - Protocol: tcp
# - Port: 80
# - Count per target: 1
# - Max targets: 10
```

### 2. Через конфигурационные файлы

```json
{
  "targetNetwork": "192.168.0.0/24",
  "protocol": "tcp",
  "port": 80,
  "count": 1,
  "interval": 1,
  "maxTargets": 10,
  "verbose": true,
  "syn": true,
  "description": "TCP SYN scan of first 10 hosts in 192.168.0.0/24 network"
}
```

### 3. Программно

```java
HPing3Command baseCommand = new HPing3Command("dummy")
    .protocol("tcp")
    .port(80)
    .count(1)
    .verbose()
    .syn();

MultiTargetCommand multiCommand = new MultiTargetCommand(baseCommand, "192.168.0.0/24", 10);
List<HPing3Command> commands = multiCommand.buildCommands();
```

## Примеры конфигураций

### Малые сети (/24)

```json
{
  "targetNetwork": "192.168.0.0/24",
  "protocol": "tcp",
  "port": 80,
  "count": 1,
  "maxTargets": 10,
  "verbose": true,
  "syn": true,
  "description": "Small network scan - 10 hosts from /24"
}
```

### Средние сети (/16)

```json
{
  "targetNetwork": "10.0.0.0/16",
  "protocol": "tcp",
  "port": 22,
  "count": 1,
  "maxTargets": 50,
  "verbose": true,
  "ack": true,
  "description": "Medium network scan - 50 hosts from /16"
}
```

### Большие сети (/12, /8)

```json
{
  "targetNetwork": "172.16.0.0/12",
  "protocol": "tcp",
  "port": 443,
  "count": 1,
  "maxTargets": 100,
  "verbose": true,
  "syn": true,
  "description": "Large network scan - 100 hosts from /12"
}
```

### IPv6 сети

```json
{
  "targetNetwork": "2001:db8:1::/64",
  "protocol": "tcp",
  "port": 80,
  "count": 1,
  "maxTargets": 5,
  "verbose": true,
  "syn": true,
  "description": "IPv6 network scan - 5 hosts from /64"
}
```

### UDP сканирование

```json
{
  "targetNetwork": "192.168.1.0/24",
  "protocol": "udp",
  "port": 53,
  "count": 1,
  "maxTargets": 20,
  "verbose": true,
  "description": "UDP DNS scan - 20 hosts from /24"
}
```

### ICMP ping

```json
{
  "targetNetwork": "192.168.0.0/24",
  "protocol": "icmp",
  "count": 1,
  "maxTargets": 15,
  "verbose": true,
  "description": "ICMP ping scan - 15 hosts from /24"
}
```

### Комбинированное сканирование

```json
{
  "targetNetwork": "172.16.0.0/24",
  "protocol": "tcp",
  "port": 80,
  "count": 2,
  "maxTargets": 25,
  "sourceIpRange": "192.168.0.0/24",
  "randomizeSource": true,
  "verbose": true,
  "syn": true,
  "description": "Combined scan: network scan with random source IPs"
}
```

## Технические детали

### Алгоритм сканирования

1. **Парсинг CIDR**: Разбор сетевого адреса и маски
2. **Генерация целей**: Создание списка всех возможных IP адресов
3. **Ограничение**: Применение maxTargets для ограничения количества целей
4. **Создание команд**: Генерация отдельных команд для каждой цели
5. **Выполнение**: Последовательное выполнение всех команд

### Ограничения безопасности

- **Максимум целей**: Ограничение в 10000 адресов для предотвращения перегрузки
- **Подтверждение**: Запрос подтверждения перед началом сканирования
- **Интервалы**: Пауза между командами для снижения нагрузки
- **Логирование**: Подробные логи всех операций

### Производительность

- **Время генерации**: ~1-5 мс на цель
- **Память**: ~1-2 KB на цель
- **Сеть**: Зависит от количества целей и интервалов

## Мониторинг и отчеты

### Статистика сканирования

```
Network scan completed!
Total targets: 10
Successful: 7
Failed: 3
Total time: 15420ms
Average time per target: 1542ms
```

### Логирование

```
[1/10] Scanning 192.168.0.1... ✓ (1205ms)
[2/10] Scanning 192.168.0.2... ✗ (1205ms) - Exit code: 1
[3/10] Scanning 192.168.0.3... ✓ (1205ms)
...
```

## Примеры использования

### 1. Инвентаризация сети

```bash
# Сканирование всех хостов в подсети
docker run -it --rm --privileged --network host \
  -v $(pwd)/config:/app/config \
  hping3-wrapper:latest
# Выберите config/example-network-scan-ipv4.json
```

### 2. Тестирование веб-серверов

```bash
# Сканирование порта 80 во всей подсети
docker run -it --rm --privileged --network host \
  -v $(pwd)/config:/app/config \
  hping3-wrapper:latest
# Выберите config/example-network-scan-ipv4.json
```

### 3. Проверка SSH серверов

```bash
# Сканирование порта 22
docker run -it --rm --privileged --network host \
  -v $(pwd)/config:/app/config \
  hping3-wrapper:latest
# Выберите config/example-network-scan-large.json
```

### 4. DNS серверы

```bash
# Сканирование UDP порта 53
docker run -it --rm --privileged --network host \
  -v $(pwd)/config:/app/config \
  hping3-wrapper:latest
# Выберите config/example-network-scan-udp.json
```

### 5. IPv6 сети

```bash
# Сканирование IPv6 сети
docker run -it --rm --privileged --network host \
  -v $(pwd)/config:/app/config \
  hping3-wrapper:latest
# Выберите config/example-network-scan-ipv6.json
```

## Автоматизация

### Скрипт для регулярного сканирования

```bash
#!/bin/bash
# network-scan.sh

NETWORKS=("192.168.0.0/24" "192.168.1.0/24" "10.0.0.0/16")
PORTS=(80 443 22 53)

for network in "${NETWORKS[@]}"; do
    for port in "${PORTS[@]}"; do
        echo "Scanning $network:$port"
        docker run --rm --privileged --network host \
            -v $(pwd)/config:/app/config \
            hping3-wrapper:latest
        # Выберите соответствующий конфигурационный файл
        sleep 5
    done
done
```

### Cron задача

```bash
# Добавить в crontab
crontab -e

# Сканирование каждые 30 минут
*/30 * * * * /path/to/network-scan.sh >> /var/log/network-scan.log 2>&1
```

## Лучшие практики

### 1. Выбор размера сети

- **Малые сети (/24)**: Для детального сканирования
- **Средние сети (/16)**: Для корпоративных сетей
- **Большие сети (/12, /8)**: Для крупных инфраструктур

### 2. Ограничение целей

- **Малые ограничения (10-50)**: Для быстрого тестирования
- **Средние ограничения (50-200)**: Для стандартного сканирования
- **Большие ограничения (200+)**: Для полного сканирования

### 3. Интервалы

- **Быстрые интервалы (0.1-0.5 сек)**: Для агрессивного сканирования
- **Средние интервалы (0.5-2 сек)**: Для стандартного сканирования
- **Медленные интервалы (2+ сек)**: Для скрытного сканирования

### 4. Протоколы

- **TCP SYN**: Для проверки открытых портов
- **TCP ACK**: Для проверки фильтрации
- **UDP**: Для UDP сервисов
- **ICMP**: Для проверки доступности

## Устранение неполадок

### Проблема: Слишком много целей

```
Error: Too many targets in network
```

**Решение**: Используйте параметр `maxTargets` для ограничения

### Проблема: Медленное сканирование

```
Scanning takes too long
```

**Решение**: Уменьшите `interval` или `maxTargets`

### Проблема: Ошибки сети

```
Network errors during scan
```

**Решение**: Проверьте сетевые настройки и доступность

### Проблема: Неверный CIDR

```
Invalid CIDR format
```

**Решение**: Проверьте корректность CIDR нотации

## Безопасность

### 1. Авторизация

- Убедитесь, что у вас есть разрешение на сканирование
- Соблюдайте политики безопасности организации
- Уведомите администраторов сети

### 2. Ограничения

- Используйте разумные интервалы
- Ограничивайте количество целей
- Избегайте сканирования в часы пик

### 3. Мониторинг

- Отслеживайте сетевой трафик
- Анализируйте логи сканирования
- Реагируйте на аномалии

## Производительность

### Оптимизация

- **Параллельное выполнение**: Можно добавить в будущих версиях
- **Кэширование**: Кэширование результатов сканирования
- **Фильтрация**: Пропуск недоступных адресов

### Мониторинг ресурсов

```bash
# Мониторинг использования ресурсов
docker stats hping3-wrapper

# Мониторинг сети
netstat -tulpn | grep hping3
```

## Интеграция

### С внешними системами

- **SIEM**: Интеграция с системами мониторинга
- **CMDB**: Обновление базы данных конфигураций
- **Ticketing**: Создание заявок на недоступные сервисы

### API

- **REST API**: Для интеграции с другими системами
- **Webhook**: Уведомления о результатах сканирования
- **Database**: Сохранение результатов в базу данных
