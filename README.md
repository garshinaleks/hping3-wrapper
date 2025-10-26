# HPing3 Wrapper

Java приложение-обертка для инструмента сетевого тестирования hping3, предназначенное для запуска в Docker контейнере.

## Описание

HPing3 Wrapper предоставляет удобный интерфейс для выполнения команд hping3 с различными параметрами. Приложение поддерживает как интерактивный режим работы, так и режим командной строки, а также загрузку конфигураций из JSON файлов.

## Возможности

- **Интерактивный режим**: Удобное меню для выбора типа сканирования
- **Режим командной строки**: Выполнение команд через параметры запуска
- **Конфигурационные файлы**: Загрузка настроек из JSON файлов
- **Контейнеризация**: Готовый Docker образ для развертывания
- **Логирование**: Подробные логи выполнения команд
- **Безопасность**: Запуск от непривилегированного пользователя
- **Диапазоны IP адресов**: Генерация случайных source IP из CIDR диапазонов
- **Поддержка IPv6**: Полная поддержка IPv6 сетей и диапазонов
- **Сканирование сетей**: Автоматический перебор всех адресов из целевых сетей

## Поддерживаемые типы сканирования

1. **TCP SYN scan** - Сканирование TCP портов с SYN флагом
2. **TCP ACK scan** - Сканирование TCP портов с ACK флагом
3. **UDP scan** - Сканирование UDP портов
4. **ICMP ping** - Проверка доступности хоста через ICMP
5. **Custom commands** - Пользовательские команды
6. **Random source IP scan** - Сканирование со случайными source IP из диапазонов
7. **Network scan** - Сканирование всех адресов из целевой сети

## Требования

- Java 11 или выше
- Docker
- hping3 (устанавливается автоматически в контейнере)

## Установка и сборка

### Сборка проекта

```bash
# Linux
./build.sh
```

### Ручная сборка

```bash
# Сборка Maven проекта
mvn clean package

# Сборка Docker образа
docker build -t hping3-wrapper:latest .
```

## Использование

### 1. Интерактивный режим

```bash
docker run -it --rm --privileged --network host hping3-wrapper:latest
```

### 2. Режим командной строки

```bash
# TCP SYN scan
docker run -it --rm --privileged --network host hping3-wrapper:latest 192.168.1.1 syn -p 80 -c 5

# UDP scan
docker run -it --rm --privileged --network host hping3-wrapper:latest 8.8.8.8 udp -p 53 -c 3

# ICMP ping
docker run -it --rm --privileged --network host hping3-wrapper:latest 8.8.8.8 icmp -c 4
```

### 3. Использование docker-compose

```bash
# Сканирование с параметрами
docker-compose run hping3-wrapper 192.168.1.1 syn -p 80 -c 5

# ICMP ping
docker-compose run hping3-wrapper 8.8.8.8 icmp -c 4
```

### 4. С конфигурационными файлами

```bash
# Монтирование папки с конфигурациями
docker run -it --rm --privileged --network host \
  -v $(pwd)/config:/app/config \
  hping3-wrapper:latest
```

## Конфигурационные файлы

Приложение поддерживает загрузку конфигураций из JSON файлов. Примеры конфигураций находятся в папке `config/`:

### Пример TCP SYN scan

```json
{
  "target": "192.168.1.1",
  "protocol": "tcp",
  "port": 80,
  "count": 5,
  "interval": 1,
  "verbose": true,
  "syn": true,
  "description": "TCP SYN scan example"
}
```

### Пример UDP scan

```json
{
  "target": "8.8.8.8",
  "protocol": "udp",
  "port": 53,
  "count": 3,
  "interval": 2,
  "verbose": true,
  "description": "UDP scan example for DNS server"
}
```

### Пример ICMP ping

```json
{
  "target": "8.8.8.8",
  "protocol": "icmp",
  "count": 4,
  "interval": 1,
  "verbose": true,
  "description": "ICMP ping example"
}
```

### Пример с диапазоном IPv4

```json
{
  "target": "192.168.1.1",
  "protocol": "tcp",
  "port": 80,
  "count": 10,
  "sourceIpRange": "192.168.0.0/24",
  "randomizeSource": true,
  "verbose": true,
  "syn": true,
  "description": "TCP SYN scan with random source IPs from 192.168.0.0/24"
}
```

### Пример с диапазоном IPv6

```json
{
  "target": "2001:db8::1",
  "protocol": "tcp",
  "port": 80,
  "count": 5,
  "sourceIpRange": "2001:db8:1::/64",
  "randomizeSource": true,
  "verbose": true,
  "syn": true,
  "description": "TCP SYN scan with random IPv6 source addresses"
}
```

### Пример сканирования сети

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

### Пример комбинированного сканирования

```json
{
  "targetNetwork": "172.16.0.0/24",
  "protocol": "tcp",
  "port": 80,
  "count": 2,
  "interval": 1,
  "maxTargets": 25,
  "sourceIpRange": "192.168.0.0/24",
  "randomizeSource": true,
  "verbose": true,
  "syn": true,
  "description": "Combined scan: TCP SYN scan with random source IPs"
}
```

## Параметры командной строки

### Основные параметры

- `target` - IP адрес или доменное имя цели
- `command_type` - Тип команды (syn, ack, udp, icmp, custom)

### Дополнительные опции

- `-p <port>` - Порт для сканирования
- `-c <count>` - Количество пакетов
- `-i <interval>` - Интервал между пакетами (секунды)
- `-d <size>` - Размер пакета (байты)

## Структура проекта

```
hping3-wrapper/
├── src/main/java/com/example/hping3/
│   ├── HPing3Wrapper.java      # Основной класс приложения
│   ├── HPing3Command.java      # Класс для построения команд
│   ├── HPing3Executor.java     # Класс для выполнения команд
│   └── HPing3Config.java       # Класс конфигурации
├── src/main/resources/
│   └── logback.xml             # Конфигурация логирования
├── config/                     # Примеры конфигурационных файлов
├── Dockerfile                  # Docker образ
├── docker-compose.yml          # Docker Compose конфигурация
├── pom.xml                     # Maven конфигурация
├── build.sh                    # Скрипт сборки
└── README.md                   # Документация
```

## Логирование

Приложение ведет подробные логи в файл `logs/hping3-wrapper.log` с ротацией по дням и размеру файла.

## Безопасность

- Контейнер запускается от непривилегированного пользователя
- Используется `--privileged` флаг для доступа к сетевым интерфейсам
- Режим `--network host` для прямого доступа к сети

## Примеры использования

### Сканирование веб-сервера

```bash
docker run -it --rm --privileged --network host \
  hping3-wrapper:latest 192.168.1.100 syn -p 80 -c 10
```

### Проверка DNS сервера

```bash
docker run -it --rm --privileged --network host \
  hping3-wrapper:latest 8.8.8.8 udp -p 53 -c 5
```

### ICMP ping до шлюза

```bash
docker run -it --rm --privileged --network host \
  hping3-wrapper:latest 192.168.1.1 icmp -c 4 -i 1
```

### Сканирование со случайными source IP

```bash
# Сканирование с random source IP из диапазона 192.168.0.0/24
docker run -it --rm --privileged --network host \
  hping3-wrapper:latest 192.168.1.100 syn -p 80 -c 10
# (используйте интерактивный режим, пункт 7 для ввода диапазона)

# Или через конфигурационный файл
docker run -it --rm --privileged --network host \
  -v $(pwd)/config:/app/config \
  hping3-wrapper:latest
# Выберите пункт 6 и укажите config/example-ipv4-range-scan.json
```

### Сканирование целевых сетей

```bash
# Сканирование сети через интерактивный режим
docker run -it --rm --privileged --network host hping3-wrapper:latest
# Выберите пункт 8: "Scan target network (all hosts)"
# Введите сеть: 192.168.0.0/24
# Укажите протокол, порт и количество пакетов

# Или через конфигурационный файл
docker run -it --rm --privileged --network host \
  -v $(pwd)/config:/app/config \
  hping3-wrapper:latest
# Выберите пункт 6 и укажите config/example-network-scan-ipv4.json
```

## Устранение неполадок

### hping3 не найден

Убедитесь, что hping3 установлен в контейнере. В Dockerfile он устанавливается автоматически.

### Нет доступа к сети

Убедитесь, что контейнер запущен с флагами `--privileged` и `--network host`.

### Ошибки разрешений

Приложение запускается от пользователя `hping3user` (UID 1000). Убедитесь, что у пользователя есть необходимые разрешения.

## Лицензия

MIT License

## Автор

HPing3 Wrapper - Java wrapper for hping3 network testing tool
