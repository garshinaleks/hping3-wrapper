# Загрузка проекта на GitHub

## Инструкции по загрузке

### 1. Создание репозитория на GitHub

1. Перейдите на [GitHub.com](https://github.com)
2. Войдите в свой аккаунт
3. Нажмите кнопку "New" или "+" в правом верхнем углу
4. Выберите "New repository"

### 2. Настройка репозитория

**Repository name**: `hping3-wrapper`

**Description**: 
```
Java wrapper for hping3 network testing tool with Docker support, IP range generation, and network scanning capabilities
```

**Visibility**: 
- Public (рекомендуется для open source проекта)
- Private (если хотите ограничить доступ)

**Initialize repository**:
- ❌ НЕ добавляйте README.md (у нас уже есть)
- ❌ НЕ добавляйте .gitignore (у нас уже есть)
- ❌ НЕ добавляйте лицензию (у нас уже есть)

### 3. Подключение локального репозитория

После создания репозитория на GitHub, выполните следующие команды:

```bash
# Добавьте remote origin (замените YOUR_USERNAME на ваш GitHub username)
git remote add origin https://github.com/YOUR_USERNAME/hping3-wrapper.git

# Переименуйте ветку в main (современный стандарт)
git branch -M main

# Загрузите код на GitHub
git push -u origin main
```

### 4. Альтернативный способ (если у вас есть SSH ключи)

```bash
# Для SSH (если настроены SSH ключи)
git remote add origin git@github.com:YOUR_USERNAME/hping3-wrapper.git
git branch -M main
git push -u origin main
```

## Дополнительные настройки

### 1. Добавление описания и тегов

После загрузки на GitHub:

1. Перейдите в настройки репозитория (Settings)
2. Добавьте описание в разделе "About"
3. Добавьте теги: `java`, `hping3`, `network-testing`, `docker`, `network-scanning`, `ipv6`, `cidr`

### 2. Настройка GitHub Pages (опционально)

Если хотите создать документацию на GitHub Pages:

1. Перейдите в Settings → Pages
2. Выберите source: "Deploy from a branch"
3. Выберите branch: "main" и folder: "/ (root)"
4. Сохраните настройки

### 3. Создание Release

После загрузки создайте первый релиз:

1. Перейдите в раздел "Releases"
2. Нажмите "Create a new release"
3. Создайте тег: `v1.0.0`
4. Название релиза: `HPing3 Wrapper v1.0.0`
5. Описание:
```markdown
## Первый релиз HPing3 Wrapper

### Основные возможности:
- Java wrapper для hping3
- Поддержка Docker контейнеризации
- Генерация случайных source IP из диапазонов
- Сканирование сетей с CIDR поддержкой
- Поддержка IPv4 и IPv6
- Интерактивный и командный режимы
- JSON конфигурации

### Компоненты:
- HPing3Wrapper: Основной класс приложения
- HPing3Command: Построение команд
- HPing3Executor: Выполнение команд
- IPRangeGenerator: Генерация IP диапазонов
- TargetNetworkScanner: Сканирование сетей
- MultiTargetCommand: Множественные цели

### Документация:
- Полная документация в README.md
- Руководство по сканированию сетей
- Примеры использования
- Инструкции по развертыванию
```

## Проверка загрузки

После выполнения всех команд проверьте:

1. Репозиторий доступен по адресу: `https://github.com/YOUR_USERNAME/hping3-wrapper`
2. Все файлы загружены корректно
3. README.md отображается на главной странице
4. Структура проекта сохранена

## Команды для проверки

```bash
# Проверка статуса
git status

# Проверка remote
git remote -v

# Проверка веток
git branch -a

# Проверка последних коммитов
git log --oneline -5
```

## Troubleshooting

### Проблема: Authentication failed

**Решение**: 
1. Используйте Personal Access Token вместо пароля
2. Или настройте SSH ключи

### Проблема: Repository not found

**Решение**: 
1. Проверьте правильность URL
2. Убедитесь, что репозиторий создан на GitHub
3. Проверьте права доступа

### Проблема: Push rejected

**Решение**: 
1. Сначала выполните `git pull origin main`
2. Разрешите конфликты если есть
3. Затем `git push origin main`
