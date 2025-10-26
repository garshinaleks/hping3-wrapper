# Возможности работы с диапазонами IP адресов

## Обзор

HPing3 Wrapper теперь поддерживает генерацию случайных source IP адресов из указанных CIDR диапазонов. Это позволяет:

- Сканировать с различных source IP адресов
- Имитировать трафик с разных источников
- Тестировать балансировщики нагрузки
- Проводить распределенные атаки (для тестирования безопасности)

## Поддерживаемые форматы

### IPv4 диапазоны

```
192.168.0.0/24     # 254 хоста (192.168.0.1 - 192.168.0.254)
10.0.0.0/16        # 65534 хоста (10.0.0.1 - 10.0.255.254)
172.16.0.0/12      # 1048574 хоста (172.16.0.1 - 172.31.255.254)
203.0.113.0/24     # 254 хоста (203.0.113.1 - 203.0.113.254)
```

### IPv6 диапазоны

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
# Выберите пункт 7: "Scan with random source IP range"
# Введите параметры:
# - Target: 192.168.1.100
# - Protocol: tcp
# - Port: 80
# - Count: 10
# - Source IP range: 192.168.0.0/24
```

### 2. Через конфигурационные файлы

```json
{
  "target": "192.168.1.1",
  "protocol": "tcp",
  "port": 80,
  "count": 10,
  "sourceIpRange": "192.168.0.0/24",
  "randomizeSource": true,
  "verbose": true,
  "syn": true
}
```

### 3. Программно

```java
HPing3Command command = new HPing3Command("192.168.1.1")
    .protocol("tcp")
    .port(80)
    .count(10)
    .sourceIpRange("192.168.0.0/24")
    .randomizeSource(true)
    .verbose()
    .syn();
```

## Примеры конфигураций

### Малый диапазон (254 хоста)

```json
{
  "target": "192.168.1.100",
  "protocol": "tcp",
  "port": 80,
  "count": 5,
  "sourceIpRange": "192.168.0.0/24",
  "randomizeSource": true,
  "verbose": true,
  "syn": true,
  "description": "Small range scan - 254 possible source IPs"
}
```

### Средний диапазон (65534 хоста)

```json
{
  "target": "192.168.1.100",
  "protocol": "tcp",
  "port": 22,
  "count": 20,
  "sourceIpRange": "10.0.0.0/16",
  "randomizeSource": true,
  "verbose": true,
  "ack": true,
  "description": "Medium range scan - 65534 possible source IPs"
}
```

### Большой диапазон (1M+ хостов)

```json
{
  "target": "192.168.1.100",
  "protocol": "tcp",
  "port": 443,
  "count": 50,
  "sourceIpRange": "172.16.0.0/12",
  "randomizeSource": true,
  "verbose": true,
  "syn": true,
  "description": "Large range scan - 1M+ possible source IPs"
}
```

### IPv6 диапазон

```json
{
  "target": "2001:db8::1",
  "protocol": "tcp",
  "port": 80,
  "count": 10,
  "sourceIpRange": "2001:db8:1::/64",
  "randomizeSource": true,
  "verbose": true,
  "syn": true,
  "description": "IPv6 range scan - 2^64 possible source IPs"
}
```

## Технические детали

### Алгоритм генерации

1. **Парсинг CIDR**: Разбор сетевого адреса и маски
2. **Вычисление хостов**: Определение количества доступных хостов
3. **Генерация случайного числа**: Создание случайного индекса хоста
4. **Построение IP**: Создание IP адреса из сетевой части и случайного хоста
5. **Валидация**: Проверка корректности сгенерированного адреса

### Ограничения

- **Network и Broadcast адреса**: Исключаются из генерации
- **IPv4**: Поддержка /0 - /32 масок
- **IPv6**: Поддержка /0 - /128 масок
- **Производительность**: Генерация происходит при каждом вызове команды

### Безопасность

- **Валидация входных данных**: Проверка корректности CIDR нотации
- **Обработка ошибок**: Graceful fallback при ошибках генерации
- **Логирование**: Запись всех операций генерации в логи

## Мониторинг и отладка

### Просмотр информации о диапазоне

```java
String rangeInfo = IPRangeGenerator.getRangeInfo("192.168.0.0/24");
// Вывод: "IPv4 range: 8 host bits, 254 possible hosts"
```

### Валидация диапазона

```java
boolean isValid = IPRangeGenerator.isValidCIDR("192.168.0.0/24");
// Возвращает true для корректных диапазонов
```

### Тестирование генерации

```java
IPRangeGenerator.IPGenerationResult result = 
    IPRangeGenerator.generateRandomIP("192.168.0.0/24");
System.out.println("Generated IP: " + result.getIpAddress());
System.out.println("Is IPv6: " + result.isIPv6());
System.out.println("Original range: " + result.getOriginalRange());
```

## Примеры использования

### 1. Тестирование балансировщика нагрузки

```bash
# Сканирование с множественными source IP
docker run -it --rm --privileged --network host \
  -v $(pwd)/config:/app/config \
  hping3-wrapper:latest
# Выберите config/example-ipv4-range-scan.json
```

### 2. Имитация распределенного трафика

```bash
# Сканирование с большим диапазоном source IP
docker run -it --rm --privileged --network host \
  -v $(pwd)/config:/app/config \
  hping3-wrapper:latest
# Выберите config/example-large-range-scan.json
```

### 3. Тестирование IPv6 сети

```bash
# Сканирование с IPv6 source адресами
docker run -it --rm --privileged --network host \
  -v $(pwd)/config:/app/config \
  hping3-wrapper:latest
# Выберите config/example-ipv6-range-scan.json
```

## Лучшие практики

### 1. Выбор размера диапазона

- **Малые диапазоны (/24)**: Для тестирования конкретных подсетей
- **Средние диапазоны (/16)**: Для имитации корпоративных сетей
- **Большие диапазоны (/12, /8)**: Для тестирования DDoS защиты

### 2. Количество пакетов

- **Мало пакетов (1-10)**: Для быстрого тестирования
- **Среднее количество (10-100)**: Для детального анализа
- **Много пакетов (100+)**: Для нагрузочного тестирования

### 3. Интервалы

- **Быстрые интервалы (0.1-1 сек)**: Для агрессивного сканирования
- **Средние интервалы (1-5 сек)**: Для стандартного тестирования
- **Медленные интервалы (5+ сек)**: Для скрытного сканирования

## Устранение неполадок

### Проблема: Неверный формат CIDR

```
Error: Invalid CIDR format: 192.168.0.0/33
```

**Решение**: Проверьте корректность CIDR нотации:
- IPv4: /0 - /32
- IPv6: /0 - /128

### Проблема: Нет доступных хостов

```
Error: No valid hosts in range: 192.168.1.0/31
```

**Решение**: Используйте диапазон с достаточным количеством хостов (минимум /30 для IPv4)

### Проблема: Ошибка генерации IP

```
Error: Failed to generate random IP from range
```

**Решение**: Проверьте корректность диапазона и доступность системных ресурсов

## Производительность

### Время генерации

- **IPv4**: ~1-5 мс на генерацию
- **IPv6**: ~5-20 мс на генерацию
- **Большие диапазоны**: Время не зависит от размера диапазона

### Память

- **IPv4**: ~1-2 KB на операцию
- **IPv6**: ~2-4 KB на операцию
- **Кэширование**: Не используется (каждый раз новая генерация)

### Сеть

- **Влияние на трафик**: Минимальное (только source IP меняется)
- **Совместимость**: Полная совместимость с hping3
