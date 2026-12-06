# Система управління автосервісом (Car Service Management System)

Серверний застосунок для управління автосервісом, розроблений на базі **Java** та **Spring Boot**. Проєкт реалізує RESTful API, централізовану обробку помилок за стандартом RFC 9457 (`ProblemDetail`), міграції бази даних через Flyway та багаторівневу систему тестування.

---

## 🛠 Технологічний стек
* **Java:** JDK 17+ / 21
* **Framework:** Spring Boot (Web MVC, Validation, Data JPA)
* **Браузер БД / СУБД:** PostgreSQL (в реальному середовищі та через Testcontainers)
* **Міграції:** Flyway
* **Збірка:** Apache Maven
* **Тестування:** JUnit 5, Mockito, Testcontainers, RestAssured

---

## 📂 Структура пакетів та рівнів тестування
Застосунок дотримується принципів чистої архітектури та чіткого розподілу за пакетами:
* `org.example.controller` — REST контролери (`ClientController`, `CarController`, `MechanicController`, `RepairOrderController`).
* `org.example.domain` — Доменна модель (сутності та бізнес-правила).
* `org.example.service` — Сервісний шар із бізнес-логікою.
* `org.example.repository` — JPA-репозиторії для роботи з PostgreSQL.
* `org.example.dto` — об’єкти передачі даних (Java `record`) та мапери.
* `org.example.exception` — Глобальний обробник помилок (`@RestControllerAdvice`).

### Рівні тестів:
1. **Unit-тести** — перевірка ізольованих компонентів та валідації (`@ParameterizedTest`).
2. **Інтеграційні тести** (`org.example.integration`) — взаємодія з реальною PostgreSQL у Docker за допомогою **Testcontainers** і міграцій **Flyway**.
3. **Наскрізні E2E-тести** (`org.example.e2e`) — перевірка повного життєвого циклу через HTTP-запити (`RestAssured`) на випадковому порті (`RANDOM_PORT`).

---

## 🚀 Інструкція з запуску

### 1. Передумови
Перед запуском переконайся, що на твоєму комп'ютері встановлено:
* **Java JDK** (версії 17 або вище)
* **Apache Maven**
* **Docker** (обов'язково для роботи інтеграційних тестів через Testcontainers)

### 2. Клонування та збірка проєкту
Відкрийте термінал у корені проєкту та виконайте збірку за допомогою Maven:
```bash
mvn clean install