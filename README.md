# Kotlin Shop Backend

Простой учебный backend-сервис для задания по дисциплине **«Кроссплатформенная разработка на языке Kotlin»**.

## Что реализовано

- Ktor backend
- PostgreSQL + Exposed ORM
- Flyway миграции
- JWT авторизация
- Redis кэширование товаров
- RabbitMQ очередь событий заказов
- Worker внутри приложения
- Swagger / OpenAPI
- Unit + Integration + E2E тесты
- Docker + docker-compose
- GitHub Actions CI
- Подготовка к деплою в Render / Railway

## API

### Аутентификация
- `POST /auth/register`
- `POST /auth/login`

### Пользователь
- `GET /products`
- `GET /products/{id}`
- `POST /orders`
- `GET /orders`
- `DELETE /orders/{id}`

### Администратор
- `POST /products`
- `PUT /products/{id}`
- `DELETE /products/{id}`
- `GET /stats/orders`

## Быстрый запуск

```bash
docker compose up --build
```

После запуска:

- API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger`
- OpenAPI YAML: `http://localhost:8080/openapi`
- RabbitMQ UI: `http://localhost:15672`

## Демо-админ

Создаётся автоматически при старте:

- email: `admin@example.com`
- password: `admin123`

Также автоматически добавляется один тестовый товар.

## Примеры запросов

### Регистрация
```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"1234"}'
```

### Логин
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"1234"}'
```

### Получить товары
```bash
curl http://localhost:8080/products
```

### Создать товар от имени admin
```bash
curl -X POST http://localhost:8080/products \
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"name":"Phone","description":"Demo","price":500.00,"stock":5}'
```

### Создать заказ
```bash
curl -X POST http://localhost:8080/orders \
  -H "Authorization: Bearer YOUR_USER_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"items":[{"productId":"PRODUCT_UUID","quantity":1}]}'
```

## Переменные окружения

Смотри `.env.example`.

## Тесты

```bash
gradle test
```

## Структура проекта

```text
src/main/kotlin/com/example
  config/
  db/
  domain/
  dto/
  repository/
  routes/
  service/
  plugins/
  cache/
  queue/
  utils/
```

## Деплой

### Render
1. Залить проект в GitHub.
2. Создать новый Web Service.
3. Выбрать deploy через `Dockerfile`.
4. Добавить переменные окружения из `.env.example`.
5. Поднять отдельно PostgreSQL, Redis и RabbitMQ или подключить внешние managed-сервисы.

### Railway
1. Залить проект в GitHub.
2. Создать проект из репозитория.
3. Добавить PostgreSQL, Redis и RabbitMQ plugins/services.
4. Указать env-переменные.
5. Проверить URL после деплоя.

## Что можно написать в отчёте

- реализованы роли `USER` и `ADMIN`
- реализовано кэширование товаров через Redis с TTL
- реализована отправка событий заказов в RabbitMQ
- worker читает события и имитирует отправку email
- миграции выполняются через Flyway
- документация доступна через Swagger

