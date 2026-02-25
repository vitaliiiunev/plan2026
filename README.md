# Task Management API

REST API для управления задачами (Task).
Проект демонстрирует базовую backend-архитектуру на Spring Boot
с использованием JPA, MySQL, валидации и корректных HTTP-статусов.

---

## Описание проекта

Данное приложение представляет собой простой backend-сервис
для работы с задачами (Task).

Реализованы:
- CRUD операции (создание, чтение, обновление, удаление)
- Валидация входных данных
- Корректная обработка ошибок (400 / 404)
- Автоматическое управление датами создания и обновления сущностей

Проект создан в учебно-практических целях для закрепления:
- архитектуры REST API
- работы со Spring Boot
- понимания слоёв Controller / Service / Repository
- работы с JPA и базой данных

В дальнейшем проект может быть расширен
(например, подключением Telegram-бота в качестве клиента API).

---

## Технологии

- Java 17
- Spring Boot
- Spring Data JPA
- Spring Validation
- MySQL
- Maven
- Postman (для тестирования API)

---

## Установка и запуск проекта

### 1. База данных

Создайте базу данных MySQL:

```sql
CREATE DATABASE task_db;
```
### 2. Настройки приложения

В application.properties укажите:
````
spring.datasource.url=jdbc:mysql://localhost:3306/task_db
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
````
#### 3. Запуск приложения
mvn spring-boot:run

Приложение будет доступно по адресу:
http://localhost:8080

# Использование API
### Создание задачи

### POST /tasks
````
{
"title": "Test task",
"description": "Task description",
"status": "NEW"
}
````

- 201 Created — успешно

- 400 Bad Request — если title пустой

### Получить список задач
GET /tasks 
- 200 OK

### Получить задачу по id

GET /tasks/{id}

* 200 OK — если задача найдена

* 404 Not Found — если задача не существует

### Обновить задачу

PUT /tasks/{id}
````
{
"title": "Updated task",
"description": "Updated description",
"status": "DONE"
}
````


* 204 No Content — успешно


* 404 Not Found — если id не существует

* 400 Bad Request — если title пустой

### Удалить задачу

DELETE /tasks/{id}

* 204 No Content — успешно

* 404 Not Found — если id не существует

# SpringBootPlan (Plan 2026)

Backend + Telegram Bot + MySQL, упаковано в Docker Compose.

## Stack
- Java / Spring Boot
- MySQL
- Telegram Bot
- Docker / Docker Compose

## Requirements
- Docker Desktop (или Docker + Compose)

## Setup

### 1) Create .env
Create file `.env` in project root:

```env
BOT_TOKEN=your_telegram_bot_token
BOT_USERNAME=your_telegram_bot_username

✅ DONE когда: человек “с улицы” может запустить проект по README за 3–5 минут.

---

## 3) Мини-заметка про профили
Чтобы было красиво, можно добавить 2 строки в README:

- локально: используется `application.properties`
- в docker: активен профиль `docker` → `application-docker.properties`

(это уже есть в шаблоне по смыслу)

---

## 4) Health-check (опционально, но прям плюс в карму)
Если хочешь сделать “почти продакшн”, добавим Actuator:

### 4.1 Добавить зависимость в `pom.xml`
```xml
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>