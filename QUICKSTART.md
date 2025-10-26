# Быстрый старт - HPing3 Wrapper

## Быстрая сборка и запуск

### 1. Сборка проекта

```bash
# Linux
chmod +x build.sh
./build.sh
```

### 2. Запуск в интерактивном режиме

```bash
docker run -it --rm --privileged --network host hping3-wrapper:latest
```

### 3. Примеры команд

```bash
# TCP SYN scan порта 80
docker run -it --rm --privileged --network host hping3-wrapper:latest 192.168.1.1 syn -p 80 -c 5

# UDP scan DNS сервера
docker run -it --rm --privileged --network host hping3-wrapper:latest 8.8.8.8 udp -p 53 -c 3

# ICMP ping
docker run -it --rm --privileged --network host hping3-wrapper:latest 8.8.8.8 icmp -c 4

# TCP ACK scan
docker run -it --rm --privileged --network host hping3-wrapper:latest 192.168.1.1 ack -p 22 -c 3
```

### 4. Использование docker-compose

```bash
# Сканирование с параметрами
docker-compose run hping3-wrapper 192.168.1.1 syn -p 80 -c 5

# ICMP ping
docker-compose run hping3-wrapper 8.8.8.8 icmp -c 4
```

### 5. С конфигурационными файлами

```bash
# Запуск с монтированием папки config
docker run -it --rm --privileged --network host \
  -v $(pwd)/config:/app/config \
  hping3-wrapper:latest
```

## Важные замечания

1. **Привилегии**: Контейнер должен запускаться с флагом `--privileged` для доступа к сетевым интерфейсам
2. **Сеть**: Используйте `--network host` для прямого доступа к сети хоста
3. **Безопасность**: Приложение запускается от непривилегированного пользователя внутри контейнера

## Структура файлов

```
hping3-wrapper/
├── src/main/java/com/example/hping3/    # Исходный код Java
├── config/                              # Примеры конфигураций
├── Dockerfile                           # Docker образ
├── docker-compose.yml                   # Docker Compose
├── pom.xml                              # Maven конфигурация
├── build.sh                             # Скрипт сборки
└── README.md                            # Полная документация
```

## Поддержка

Для получения подробной информации см. файл `README.md`.
