# Быстрая загрузка на GitHub

## Шаги для загрузки проекта

### 1. Создайте репозиторий на GitHub
- Перейдите на [github.com](https://github.com)
- Нажмите "New repository"
- Название: `hping3-wrapper`
- Описание: `Java wrapper for hping3 network testing tool with Docker support`
- Сделайте Public
- НЕ добавляйте README, .gitignore или лицензию (у нас уже есть)

### 2. Выполните команды (замените YOUR_USERNAME на ваш GitHub username):

```bash
# Добавьте remote origin
git remote add origin https://github.com/YOUR_USERNAME/hping3-wrapper.git

# Переименуйте ветку в main
git branch -M main

# Загрузите код
git push -u origin main
```

### 3. Проверьте результат
- Откройте `https://github.com/YOUR_USERNAME/hping3-wrapper`
- Убедитесь, что все файлы загружены
- README.md должен отображаться на главной странице

## Готово! 🎉

Ваш проект HPing3 Wrapper теперь доступен на GitHub!

### Что дальше:
1. Добавьте теги в настройках репозитория: `java`, `hping3`, `network-testing`, `docker`
2. Создайте первый релиз v1.0.0
3. Настройте GitHub Pages для документации (опционально)
4. Добавьте Issues и Pull Request шаблоны (опционально)

## Структура проекта на GitHub:
```
hping3-wrapper/
├── src/main/java/com/example/hping3/    # Java исходный код
├── config/                              # Примеры конфигураций
├── Dockerfile                           # Docker образ
├── docker-compose.yml                   # Docker Compose
├── pom.xml                              # Maven конфигурация
├── build.sh                             # Скрипт сборки
├── README.md                            # Основная документация
├── LICENSE                              # MIT лицензия
└── ... (другие файлы документации)
```

## Полезные ссылки:
- [Подробные инструкции](GITHUB_UPLOAD.md)
- [Документация проекта](README.md)
- [Примеры использования](EXAMPLES.md)
- [Руководство по сканированию сетей](NETWORK_SCANNING.md)
