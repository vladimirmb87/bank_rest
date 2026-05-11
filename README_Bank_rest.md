# Система управления банковскими картами

Backend-приложение на Java (Spring Boot) для управления банковскими картами с поддержкой аутентификации, авторизации и безопасной обработки данных.

## Описание

Система предоставляет RESTful API для:
- Создания и управления банковскими картами
- Просмотра карт с пагинацией и фильтрацией
- Переводов денежных средств между своими картами
- Управления пользователями с ролевой моделью доступа

## Атрибуты карты

- **Номер карты** — зашифрован (AES/GCM), отображается в маске: `**** **** **** 1234`
- **Владелец** — имя держателя карты
- **Срок действия** — дата истечения (формат MM/YY)
- **Статус** — `ACTIVE`, `BLOCKED`, `EXPIRED`
- **Баланс** — текущий баланс карты

## Безопасность

### Аутентификация и авторизация
- **Spring Security + JWT** для аутентификации
- **Роли**: `ADMIN` и `USER`
- **JWT токен** выдается при логине/регистрации, срок действия 24 часа

### Шифрование данных
- Номера карт шифруются алгоритмом **AES/GCM/NoPadding**
- Ключ шифрования генерируется из секретного ключа приложения
- Маскирование номеров карт: `**** **** **** 1234`

### Ролевой доступ

**Администратор (ADMIN):**
- Создаёт, блокирует, активирует, удаляет любые карты
- Управляет пользователями (CRUD)
- Видит все карты в системе
- Создает новых администраторов

**Пользователь (USER):**
- Просматривает свои карты (поиск + пагинация)
- Запрашивает блокировку своих карт
- Делает переводы между своими картами
- Смотрит баланс своих карт

## Технологии

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Security** — аутентификация и авторизация
- **Spring Data JPA** — работа с базой данных
- **PostgreSQL** — СУБД
- **Liquibase** — управление миграциями базы данных
- **JWT (jjwt 0.12.3)** — токены аутентификации
- **Swagger/OpenAPI (springdoc-openapi)** — документация API
- **Docker Compose** — развёртывание dev-среды
- **Lombok** — сокращение кода
- **MapStruct** — маппинг DTO

## Установка и запуск

### Требования
- Java 17+
- Maven 3.8+
- Docker и Docker Compose

### 1. Запуск PostgreSQL через Docker Compose

```bash
docker-compose up -d
```

База данных будет доступна на `localhost:5432`:
- База: `bankcards`
- Пользователь: `bankcards`
- Пароль: `bankcards`

### 2. Сборка проекта

```bash
mvn clean install
```

### 3. Запуск приложения

```bash
mvn spring-boot:run
```

Приложение будет доступно на `http://localhost:8080`

### 4. Доступ к Swagger UI

Откройте в браузере: `http://localhost:8080/swagger-ui.html`


## Примеры запросов

### Регистрация пользователя

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "password": "securePassword123",
    "email": "john@example.com",
    "firstName": "John",
    "lastName": "Doe"
  }'
```

### Логин

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "password": "securePassword123"
  }'
```

### Создание карты (с JWT токеном)

```bash
curl -X POST http://localhost:8080/api/cards \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "cardNumber": "4111111111111111",
    "cardHolderName": "John Doe",
    "expirationDate": "12/25"
  }'
```

### Перевод между картами

```bash
curl -X POST http://localhost:8080/api/transfers \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "sourceCardId": 1,
    "targetCardId": 2,
    "amount": 100.00
  }'
```

## Тестирование

Запуск тестов:

```bash
mvn test
```

## База данных

### Миграции

Liquibase миграции находятся в `src/main/resources/db/migration/`:

- `001-create-users-table.yaml` — создание таблицы users
- `002-create-cards-table.yaml` — создание таблицы cards

### Схема базы данных

**Таблица users:**
- `id` — первичный ключ
- `username` — уникальное имя пользователя
- `password` — хеш пароля (BCrypt)
- `email` — уникальный email
- `first_name`, `last_name` — имя и фамилия
- `role` — роль (USER/ADMIN)
- `active` — статус активности
- `created_at`, `updated_at` — временные метки

**Таблица cards:**
- `id` — первичный ключ
- `encrypted_card_number` — зашифрованный номер карты
- `masked_card_number` — маскированный номер карты
- `card_holder_name` — имя держателя
- `expiration_date` — срок действия
- `status` — статус карты
- `balance` — баланс
- `user_id` — внешний ключ на users
- `created_at`, `updated_at` — временные метки

## Конфигурация

Основные параметры в `application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/bankcards
    username: bankcards
    password: bankcards

jwt:
  secret: my-256-bit-secret-key-for-jwt-signing-and-validation-must-be-at-least-32-characters-long
  expiration: 86400000  # 24 часа в миллисекундах

server:
  port: 8080
```

