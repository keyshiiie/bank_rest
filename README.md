# Bank Cards REST API

REST API для управления банковскими картами с JWT-аутентификацией и ролевым доступом.

---

## Описание проекта

Backend-приложение для управления банковскими картами с возможностью:

- Создание и управление картами (администратор)
- Просмотр карт с пагинацией и фильтрацией
- Переводы между своими картами
- Аутентификация и авторизация через JWT
- Ролевая модель: ADMIN и USER

---

## Стек технологий

| Технология | Версия |
|-----------|--------|
| Java | 17+ |
| Spring Boot | 3.3.4 |
| Spring Security | 6.x |
| Spring Data JPA | 3.x |
| PostgreSQL | 17 |
| Liquibase | 4.x |
| Docker | latest |
| JWT | jjwt 0.12.6 |
| Swagger (OpenAPI) | springdoc-openapi 2.6.0 |
| Maven | 3.x |

---

## Требования для запуска

Перед запуском убедись, что у тебя установлено:

- [Java 17+](https://adoptium.net/)
- [Docker Desktop](https://www.docker.com/products/docker-desktop/)
- [IntelliJ IDEA](https://www.jetbrains.com/idea/) (или другая IDE)
- [Git](https://git-scm.com/)

---

## Пошаговая инструкция по запуску

### 1. Клонировать репозиторий

git clone https://github.com/ТВОЙ_НИК/bank_rest.git
cd bank_rest

### 2. Запустить Docker Compose

docker compose up -d postgres
docker ps

#### 3. Запустить приложение

Через IntelliJ IDEA:
Открой проект в IntelliJ
Найди класс BankcardsApplication (путь: src/main/java/com/example/bankcards/BankcardsApplication.java)
Нажми на зеленый треугольник рядом с main()

### 4. Проверить, что приложение запустилось

В логах должна быть строка:
Started BankcardsApplication in X seconds

Приложение доступно по адресу:
http://localhost:8080

### 5. Открыть Swagger UI

Документация API доступна по адресу:
http://localhost:8080/swagger-ui/index.html
Здесь можно посмотреть все эндпоинты и протестировать их.


