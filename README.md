# Chatbot Autotests Framework

Каркас для автоматизированного тестирования чат-бота с поддержкой A2A (Agent to Agent) контракта.

## Структура проекта

```
chatbot-autotests/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/chatbot/
│   │           ├── client/           # API клиенты
│   │           │   └── A2AClient.java
│   │           ├── config/           # Конфигурация
│   │           │   └── TestConfig.java
│   │           ├── models/           # Модели данных
│   │           │   ├── A2ARequest.java
│   │           │   └── A2AResponse.java
│   │           └── utils/            # Утилиты
│   │               └── DatabaseHelper.java
│   └── test/
│       ├── java/
│       │   └── com/chatbot/
│       │       ├── e2e/              # E2E тесты (Selenium)
│       │       │   ├── base/
│       │       │   │   └── BaseE2ETest.java
│       │       │   ├── pages/
│       │       │   │   └── ChatPage.java
│       │       │   └── ChatbotE2ETest.java
│       │       └── integration/      # Интеграционные тесты
│       │           ├── assertions/
│       │           │   ├── ApiAssertions.java
│       │           │   └── DatabaseAssertions.java
│       │           ├── base/
│       │           │   └── BaseIntegrationTest.java
│       │           └── ChatbotIntegrationTest.java
│       └── resources/
│           ├── test-test.properties  # Конфигурация для локальной среды
│           ├── test-dev.properties   # Конфигурация для dev среды
│           ├── test-prod.properties  # Конфигурация для prod среды
│           └── logback-test.xml      # Конфигурация логирования
└── pom.xml
```

## Технологии

- **Java 17**
- **JUnit 5** - фреймворк для тестирования
- **Selenium WebDriver** - для E2E тестов
- **REST Assured** - для тестирования API
- **PostgreSQL/MySQL** - драйверы для работы с БД
- **Lombok** - для уменьшения boilerplate кода
- **AssertJ** - для удобных проверок
- **Allure** - для генерации отчетов
- **Logback** - для логирования

## Настройка

### Конфигурация

Настройки хранятся в файлах `test-{env}.properties` в директории `src/test/resources/`.

Для выбора окружения используйте системное свойство:
```bash
-Denv=test  # по умолчанию
-Denv=dev
-Denv=prod
```

Доступные параметры конфигурации:
- **База данных**: `db.url`, `db.user`, `db.password`, `db.driver`
- **API**: `api.base.url`, `api.timeout`
- **Web UI**: `web.base.url`, `browser.type`, `browser.headless`

## Запуск тестов

### Все тесты
```bash
mvn clean test -Pall
```

### Только интеграционные тесты
```bash
mvn clean test -Pintegration
```

### Только E2E тесты
```bash
mvn clean test -Pe2e
```

### С выбором окружения
```bash
mvn clean test -Pintegration -Denv=dev
```

### Генерация Allure отчета
```bash
mvn allure:serve
```

## Использование

### DatabaseHelper

Класс для работы с базой данных:

```java
// Получение экземпляра
DatabaseHelper dbHelper = DatabaseHelper.getInstance();

// Выполнение SELECT запроса
List<Map<String, Object>> results = dbHelper.executeQuery(
    "SELECT * FROM messages WHERE user_id = ?", 
    "user123"
);

// Получение одной записи
Map<String, Object> message = dbHelper.getRowFromTable(
    "messages", 
    "message_id = ?", 
    messageId
);

// Получение значения конкретного поля
Object status = dbHelper.getColumnValue(
    "messages", 
    "status", 
    "message_id = ?", 
    messageId
);

// Проверка существования записи
boolean exists = dbHelper.recordExists(
    "messages", 
    "user_id = ?", 
    "user123"
);

// Вставка данных
Map<String, Object> data = new HashMap<>();
data.put("message_id", UUID.randomUUID().toString());
data.put("user_id", "user123");
data.put("text", "Hello");
dbHelper.insertIntoTable("messages", data);

// Обновление данных
Map<String, Object> updateData = new HashMap<>();
updateData.put("status", "processed");
dbHelper.updateTable("messages", updateData, "message_id = ?", messageId);

// Удаление данных
dbHelper.deleteFromTable("messages", "user_id = ?", "user123");

// Закрытие соединения
dbHelper.closeConnection();
```

### A2AClient

Клиент для работы с A2A API:

```java
// Создание клиента
A2AClient client = new A2AClient("http://localhost:8080");

// Отправка POST запроса
A2ARequest request = A2ARequest.builder()
    .messageId(UUID.randomUUID().toString())
    .userId("user123")
    .text("Привет!")
    .timestamp(System.currentTimeMillis())
    .build();

Response response = client.post("/api/v1/messages", request);

// Проверка ответа
assertThat(response.getStatusCode()).isEqualTo(200);
```

### Интеграционные тесты

Наследуйтесь от `BaseIntegrationTest`:

```java
@Tag("integration")
class MyIntegrationTest extends BaseIntegrationTest {
    
    @Test
    void testSomething() {
        // apiClient и dbHelper доступны из базового класса
        Response response = apiClient.post("/api/endpoint", payload);
        
        // Проверка API
        ApiAssertions.assertStatusCode(response, 200);
        
        // Проверка БД
        Map<String, Object> record = dbHelper.getRowFromTable("table", "id = ?", id);
        DatabaseAssertions.assertFieldValue(record, "field", "value");
    }
    
    @Override
    protected void afterTest() {
        // Очистка после теста
        cleanupTable("messages", "user_id = ?", "test-user");
    }
}
```

### E2E тесты

Наследуйтесь от `BaseE2ETest`:

```java
@Tag("e2e")
class MyE2ETest extends BaseE2ETest {
    
    @Test
    void testUI() {
        // driver доступен из базового класса
        openMainPage();
        
        ChatPage chatPage = new ChatPage(driver);
        chatPage.sendMessage("Привет!");
        chatPage.waitForBotResponse();
        
        String response = chatPage.getLastBotMessageText();
        assertThat(response).isNotEmpty();
    }
}
```

## Дополнительные утилиты

### ApiAssertions

Удобные проверки для API ответов:
- `assertStatusCode()` - проверка статус кода
- `assertResponseFieldValue()` - проверка значения поля
- `assertResponseTime()` - проверка времени ответа
- `assertSuccessfulResponse()` - проверка успешного ответа (2xx)

### DatabaseAssertions

Удобные проверки для данных из БД:
- `assertRecordExists()` - проверка существования записи
- `assertFieldValue()` - проверка значения поля
- `assertFieldNotNull()` - проверка, что поле не null
- `assertRecordCount()` - проверка количества записей

## Логи

Логи сохраняются в директории `logs/`:
- `test-execution.log` - текущий лог
- `test-execution-{date}.log` - архивные логи

## Примеры тестов

В проекте есть примеры тестов:
- `ChatbotIntegrationTest.java` - примеры интеграционных тестов
- `ChatbotE2ETest.java` - примеры E2E тестов

## Разработка

### Добавление нового интеграционного теста

1. Создайте класс в пакете `com.chatbot.integration`
2. Наследуйтесь от `BaseIntegrationTest`
3. Добавьте аннотацию `@Tag("integration")`
4. Используйте `apiClient` и `dbHelper`

### Добавление нового E2E теста

1. Создайте класс в пакете `com.chatbot.e2e`
2. Наследуйтесь от `BaseE2ETest`
3. Добавьте аннотацию `@Tag("e2e")`
4. Используйте `driver` для работы с браузером

### Добавление новой Page Object

1. Создайте класс в пакете `com.chatbot.e2e.pages`
2. Добавьте локаторы и методы для взаимодействия с элементами
3. Используйте `WebDriverWait` для ожидания элементов

## Лицензия

Proprietary
