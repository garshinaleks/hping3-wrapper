# Перенос HPing3 Wrapper на Linux ВМ

## Подготовка файлов на Windows

Проект готов к переносу на Linux ВМ. Все необходимые файлы находятся в папке `hping3-wrapper/`.

## Способы переноса

### Вариант 1: Git репозиторий (рекомендуется)

```bash
# На Windows машине
git init
git add .
git commit -m "Initial commit: HPing3 Wrapper"
git remote add origin <your-repository-url>
git push -u origin main

# На Linux ВМ
git clone <your-repository-url>
cd hping3-wrapper
```

### Вариант 2: Архив

```bash
# На Windows машине создать архив
# Используйте 7-Zip, WinRAR или встроенный архиватор Windows
# Создайте архив hping3-wrapper.zip

# На Linux ВМ
wget <path-to-archive>  # или scp, rsync
unzip hping3-wrapper.zip
cd hping3-wrapper
```

### Вариант 3: SCP/SFTP

```bash
# На Windows машине (используя WSL, Git Bash или PowerShell)
scp -r hping3-wrapper/ user@linux-vm:/home/user/

# На Linux ВМ
cd /home/user/hping3-wrapper
```

### Вариант 4: USB/Сетевая папка

```bash
# Скопируйте папку hping3-wrapper на USB или в сетевую папку
# На Linux ВМ скопируйте из USB или сетевой папки
cp -r /media/usb/hping3-wrapper/ /home/user/
cd /home/user/hping3-wrapper
```

## Развертывание на Linux ВМ

### 1. Установка зависимостей

```bash
# Ubuntu/Debian
sudo apt-get update
sudo apt-get install -y docker.io docker-compose git

# CentOS/RHEL
sudo yum install -y docker docker-compose git

# Запуск Docker
sudo systemctl enable docker
sudo systemctl start docker
```

### 2. Сборка проекта

```bash
# Переход в директорию проекта
cd hping3-wrapper

# Установка прав на выполнение
chmod +x build.sh
chmod +x test-deployment.sh

# Сборка
./build.sh
```

### 3. Тестирование

```bash
# Запуск тестов
./test-deployment.sh
```

### 4. Использование

```bash
# Интерактивный режим
docker run -it --rm --privileged --network host hping3-wrapper:latest

# Командная строка
docker run -it --rm --privileged --network host \
  hping3-wrapper:latest 192.168.1.1 syn -p 80 -c 5

# Docker Compose
docker-compose run hping3-wrapper 8.8.8.8 icmp -c 4
```

## Структура файлов для переноса

```
hping3-wrapper/
├── src/main/java/com/example/hping3/    # Java исходный код
│   ├── HPing3Wrapper.java              # Основной класс
│   ├── HPing3Command.java              # Построение команд
│   ├── HPing3Executor.java             # Выполнение команд
│   └── HPing3Config.java               # Конфигурация
├── src/main/resources/
│   └── logback.xml                     # Настройки логирования
├── config/                             # Примеры конфигураций
│   ├── example-syn-scan.json
│   ├── example-udp-scan.json
│   └── example-icmp-ping.json
├── Dockerfile                          # Docker образ
├── docker-compose.yml                  # Docker Compose
├── pom.xml                             # Maven конфигурация
├── build.sh                            # Скрипт сборки
├── test-deployment.sh                  # Скрипт тестирования
├── README.md                           # Основная документация
├── QUICKSTART.md                       # Быстрый старт
├── DEPLOYMENT.md                       # Развертывание
└── TRANSFER_TO_LINUX.md               # Этот файл
```

## Проверка после переноса

### 1. Проверка файлов

```bash
# Проверка структуры
ls -la hping3-wrapper/
tree hping3-wrapper/  # если установлен tree

# Проверка прав доступа
ls -la build.sh test-deployment.sh
```

### 2. Проверка Docker

```bash
# Проверка установки Docker
docker --version
docker-compose --version

# Проверка статуса
sudo systemctl status docker
```

### 3. Проверка Java (для Maven)

```bash
# Проверка Java
java -version
mvn -version  # если Maven установлен
```

## Возможные проблемы и решения

### Проблема: Нет прав на выполнение

```bash
# Решение
chmod +x build.sh
chmod +x test-deployment.sh
```

### Проблема: Docker не запускается

```bash
# Решение
sudo systemctl start docker
sudo usermod -aG docker $USER
# Перелогиниться или выполнить: newgrp docker
```

### Проблема: Нет интернета для загрузки образов

```bash
# Решение: использовать локальную сборку
docker build -t hping3-wrapper:latest .
```

### Проблема: Ошибки при сборке Maven

```bash
# Решение: установить Maven
sudo apt-get install maven  # Ubuntu/Debian
sudo yum install maven      # CentOS/RHEL
```

## Автоматизация развертывания

### Скрипт автоматического развертывания

Создайте файл `auto-deploy.sh` на Linux ВМ:

```bash
#!/bin/bash
set -e

echo "=== Auto-deploying HPing3 Wrapper ==="

# Проверка Docker
if ! command -v docker &> /dev/null; then
    echo "Installing Docker..."
    sudo apt-get update
    sudo apt-get install -y docker.io docker-compose
    sudo systemctl enable docker
    sudo systemctl start docker
fi

# Сборка проекта
echo "Building project..."
chmod +x build.sh
./build.sh

# Тестирование
echo "Running tests..."
chmod +x test-deployment.sh
./test-deployment.sh

echo "=== Deployment completed successfully! ==="
```

## Контакты и поддержка

После успешного развертывания на Linux ВМ:

1. Проверьте работу с помощью `./test-deployment.sh`
2. Изучите примеры в `QUICKSTART.md`
3. Для подробной информации см. `README.md`
4. Для настройки продакшена см. `DEPLOYMENT.md`

Приложение готово к использованию в контейнере на Linux ВМ!
