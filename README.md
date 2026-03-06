# Insurance Contract Processor

Insurance Contract Processor для оформления полисов ОСАГО

## 📖 Описание

**Insurance Contract Processor** — сервис оформления полисов ОСАГО через сторонние компании

## Архитектура

![img.png](img.png)


### Структура системы

## Технологический стек

### Backend
- **Java**: 21 (LTS)
- **Spring Boot**: 3.4.2
- **Spring Data JPA**: Repository layer

### База данных
- **PostgreSQL**: (основная БД)
- **Liquibase**: (миграции)

### Билд и зависимости
- **Gradle**
- **Lombok** 
- **MapStruct**

### Запуск инфраструктуры

```bash
docker compose up -d
```

Это запустит:
- PostgreSQL на порту `5433`

### Настройка переменных окружения (опционально)

Для локальной разработки значения по умолчанию уже настроены в `application-default.yml` (профиль default).

### Сборка проекта

```bash
mvn clean install
```

### Проверка работоспособности

Приложение запустится на `http://localhost:8081`

- **Health check**: http://localhost:8081/actuator/health
- **API документация**: http://localhost:8081/swagger-ui.html
- **Metrics**: http://localhost:8081/actuator/prometheus

---

## Конфигурация

### Профили Spring

Проект использует профили для различных окружений:

- **`default`** (по умолчанию) — локальная разработка
- **`build`** — production окружение

