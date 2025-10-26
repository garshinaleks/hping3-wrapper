# Используем Ubuntu как базовый образ
FROM ubuntu:22.04

# Устанавливаем переменные окружения
ENV DEBIAN_FRONTEND=noninteractive
ENV JAVA_HOME=/usr/lib/jvm/java-11-openjdk-amd64
ENV PATH=$JAVA_HOME/bin:$PATH

# Устанавливаем необходимые пакеты
RUN apt-get update && apt-get install -y \
    openjdk-11-jdk \
    hping3 \
    curl \
    wget \
    && rm -rf /var/lib/apt/lists/*

# Создаем рабочую директорию
WORKDIR /app

# Копируем JAR файл (будет создан при сборке)
COPY target/hping3-wrapper-1.0.0.jar app.jar

# Создаем пользователя для безопасности
RUN useradd -m -u 1000 hping3user && \
    chown -R hping3user:hping3user /app

# Переключаемся на непривилегированного пользователя
USER hping3user

# Устанавливаем точку входа
ENTRYPOINT ["java", "-jar", "app.jar"]

# По умолчанию запускаем в интерактивном режиме
CMD []
