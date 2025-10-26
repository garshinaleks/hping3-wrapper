# HPing3 Wrapper - Сводка проекта

## Описание

Java приложение-обертка для инструмента сетевого тестирования hping3, предназначенное для запуска в Docker контейнере на Linux ВМ.

## Основные возможности

✅ **Интерактивный режим** - Удобное меню для выбора типа сканирования  
✅ **Режим командной строки** - Выполнение команд через параметры  
✅ **Конфигурационные файлы** - Загрузка настроек из JSON  
✅ **Контейнеризация** - Готовый Docker образ  
✅ **Логирование** - Подробные логи выполнения  
✅ **Безопасность** - Запуск от непривилегированного пользователя  
✅ **Диапазоны IP адресов** - Генерация случайных source IP из CIDR диапазонов  
✅ **Поддержка IPv6** - Полная поддержка IPv6 сетей и диапазонов  
✅ **Рандомизация source IP** - Автоматическая генерация случайных адресов  
✅ **Сканирование сетей** - Автоматический перебор всех адресов из целевых сетей

## Поддерживаемые типы сканирования

- **TCP SYN scan** - Сканирование TCP портов с SYN флагом
- **TCP ACK scan** - Сканирование TCP портов с ACK флагом  
- **UDP scan** - Сканирование UDP портов
- **ICMP ping** - Проверка доступности хоста
- **Custom commands** - Пользовательские команды
- **Random source IP scan** - Сканирование со случайными source IP из диапазонов
- **Network scan** - Сканирование всех адресов из целевой сети

## Структура проекта

```
hping3-wrapper/
├── src/main/java/com/example/hping3/    # Java исходный код
│   ├── HPing3Wrapper.java              # Основной класс
│   ├── HPing3Command.java              # Построение команд
│   ├── HPing3Executor.java             # Выполнение команд
│   ├── HPing3Config.java               # Конфигурация
│   ├── IPRangeGenerator.java           # Генерация IP диапазонов
│   ├── TargetNetworkScanner.java       # Сканирование сетей
│   └── MultiTargetCommand.java         # Множественные цели
├── config/                              # Примеры конфигураций
├── Dockerfile                           # Docker образ
├── docker-compose.yml                   # Docker Compose
├── pom.xml                              # Maven конфигурация
├── build.sh                             # Скрипт сборки
├── test-deployment.sh                   # Скрипт тестирования
├── README.md                            # Полная документация
├── QUICKSTART.md                        # Быстрый старт
├── DEPLOYMENT.md                        # Развертывание
├── TRANSFER_TO_LINUX.md                # Перенос с Windows
├── PROJECT_SUMMARY.md                   # Сводка проекта
├── EXAMPLES.md                          # Подробные примеры
├── IP_RANGE_FEATURES.md                # Документация по диапазонам
└── NETWORK_SCANNING.md                 # Документация по сканированию сетей
```

## Быстрый старт

### На Linux ВМ:

```bash
# 1. Перенос файлов (см. TRANSFER_TO_LINUX.md)
# 2. Установка Docker
sudo apt-get install docker.io docker-compose

# 3. Сборка
chmod +x build.sh
./build.sh

# 4. Тестирование
chmod +x test-deployment.sh
./test-deployment.sh

# 5. Использование
docker run -it --rm --privileged --network host hping3-wrapper:latest
```

## Примеры использования

```bash
# TCP SYN scan
docker run -it --rm --privileged --network host \
  hping3-wrapper:latest 192.168.1.1 syn -p 80 -c 5

# UDP scan
docker run -it --rm --privileged --network host \
  hping3-wrapper:latest 8.8.8.8 udp -p 53 -c 3

# ICMP ping
docker run -it --rm --privileged --network host \
  hping3-wrapper:latest 8.8.8.8 icmp -c 4

# Сканирование с random source IP (интерактивный режим, пункт 7)
docker run -it --rm --privileged --network host hping3-wrapper:latest

# Сканирование сети (интерактивный режим, пункт 8)
docker run -it --rm --privileged --network host hping3-wrapper:latest

# Docker Compose
docker-compose run hping3-wrapper 192.168.1.1 syn -p 80 -c 5
```

## Технические детали

- **Язык**: Java 11
- **Фреймворки**: Maven, SLF4J, Logback, Jackson
- **Контейнер**: Ubuntu 22.04 + OpenJDK 11 + hping3
- **Сеть**: --privileged --network host
- **Безопасность**: Непривилегированный пользователь в контейнере

## Документация

- `README.md` - Полная документация
- `QUICKSTART.md` - Быстрый старт
- `DEPLOYMENT.md` - Развертывание на Linux ВМ
- `TRANSFER_TO_LINUX.md` - Перенос с Windows на Linux

## Статус проекта

✅ **Готов к развертыванию**  
✅ **Протестирован**  
✅ **Документирован**  
✅ **Контейнеризован**  

Проект полностью готов для переноса на Linux ВМ и запуска в контейнере.
