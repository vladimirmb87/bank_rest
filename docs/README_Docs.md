# Документация

##  API Эндпоинты

### Аутентификация (`/api/auth`)

| Метод | Эндпоинт | Описание |
|-------|----------|----------|
| POST | `/api/auth/login` | Логин пользователя |
| POST | `/api/auth/register` | Регистрация нового пользователя |

### Пользователи (`/api/users`)

| Метод | Эндпоинт | Описание | Роль |
|-------|----------|----------|------|
| GET | `/api/users/me` | Текущий пользователь | USER, ADMIN |
| GET | `/api/users/{id}` | Получить пользователя по ID | ADMIN |
| GET | `/api/users` | Все пользователи (пагинация) | ADMIN |
| PUT | `/api/users/{id}` | Обновить пользователя | ADMIN |
| DELETE | `/api/users/{id}` | Удалить пользователя | ADMIN |
| POST | `/api/users/admin` | Создать администратора | ADMIN |

### Карты (`/api/cards`)

| Метод | Эндпоинт | Описание | Роль |
|-------|----------|----------|------|
| POST | `/api/cards` | Создать карту | USER, ADMIN |
| GET | `/api/cards/my` | Мои карты | USER, ADMIN |
| GET | `/api/cards/my/paged` | Мои карты (пагинация) | USER, ADMIN |
| GET | `/api/cards/{id}` | Карта по ID | USER, ADMIN |
| GET | `/api/cards` | Все карты | ADMIN |
| GET | `/api/cards/paged` | Все карты (пагинация) | ADMIN |
| GET | `/api/cards/{id}/balance` | Баланс карты | USER, ADMIN |
| PUT | `/api/cards/{id}/status` | Обновить статус | USER, ADMIN |
| POST | `/api/cards/{id}/block` | Заблокировать карту | USER, ADMIN |
| POST | `/api/cards/{id}/activate` | Активировать карту | ADMIN |
| DELETE | `/api/cards/{id}` | Удалить карту | ADMIN |

### Переводы (`/api/transfers`)

| Метод | Эндпоинт | Описание | Роль |
|-------|----------|----------|------|
| POST | `/api/transfers` | Перевод между своими картами | USER, ADMIN |