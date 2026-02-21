package com.chatbot.integration;

import com.chatbot.integration.assertions.ApiAssertions;
import com.chatbot.integration.assertions.DatabaseAssertions;
import com.chatbot.integration.base.BaseIntegrationTest;
import com.chatbot.models.A2ARequest;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Пример интеграционного теста для чат-бота
 * Проверяет взаимодействие между API и БД
 */
@Epic("Chatbot")
@Feature("A2A Integration")
class ChatbotIntegrationTest extends BaseIntegrationTest {
    
    @Test
    @DisplayName("Отправка сообщения через A2A API и проверка записи в БД")
    @Description("Тест проверяет, что сообщение отправленное через API сохраняется в БД")
    @Severity(SeverityLevel.CRITICAL)
    void testSendMessageAndCheckDatabase() {
        // Arrange - подготовка данных
        String messageId = UUID.randomUUID().toString();
        String userId = "test-user-123";
        String sessionId = UUID.randomUUID().toString();
        String messageText = "Привет, как дела?";
        
        A2ARequest request = A2ARequest.builder()
            .messageId(messageId)
            .userId(userId)
            .sessionId(sessionId)
            .text(messageText)
            .timestamp(System.currentTimeMillis())
            .build();
        
        // Act - выполнение действия
        Response response = apiClient.post("/api/v1/messages", request);
        
        // Assert - проверка результата API
        ApiAssertions.assertStatusCode(response, 200);
        ApiAssertions.assertSuccessfulResponse(response);
        ApiAssertions.assertResponseHasField(response, "message_id");
        ApiAssertions.assertResponseFieldValue(response, "status", "success");
        
        // Assert - проверка записи в БД
        Map<String, Object> messageInDb = dbHelper.getRowFromTable(
            "messages", 
            "message_id = ?", 
            messageId
        );
        
        DatabaseAssertions.assertFieldValue(messageInDb, "message_id", messageId);
        DatabaseAssertions.assertFieldValue(messageInDb, "user_id", userId);
        DatabaseAssertions.assertFieldValue(messageInDb, "session_id", sessionId);
        DatabaseAssertions.assertFieldContains(messageInDb, "text", messageText);
        DatabaseAssertions.assertFieldNotNull(messageInDb, "created_at");
    }
    
    @Test
    @DisplayName("Проверка получения истории сообщений из БД")
    @Description("Тест проверяет, что можно получить историю сообщений пользователя")
    @Severity(SeverityLevel.NORMAL)
    void testGetMessageHistoryFromDatabase() {
        // Arrange - подготовка тестовых данных в БД
        String userId = "test-user-456";
        String sessionId = UUID.randomUUID().toString();
        
        // Вставляем несколько сообщений
        for (int i = 1; i <= 3; i++) {
            Map<String, Object> message = new HashMap<>();
            message.put("message_id", UUID.randomUUID().toString());
            message.put("user_id", userId);
            message.put("session_id", sessionId);
            message.put("text", "Тестовое сообщение " + i);
            message.put("created_at", System.currentTimeMillis());
            
            dbHelper.insertIntoTable("messages", message);
        }
        
        // Act - получение данных из БД
        List<Map<String, Object>> messages = dbHelper.executeQuery(
            "SELECT * FROM messages WHERE user_id = ? ORDER BY created_at DESC",
            userId
        );
        
        // Assert - проверка результатов
        DatabaseAssertions.assertRecordCountGreaterThan(messages, 2);
        DatabaseAssertions.assertAllRecordsHaveFieldValue(messages, "user_id", userId);
        
        // Проверяем, что первое сообщение содержит ожидаемый текст
        assertThat(messages.get(0).get("text").toString())
            .contains("Тестовое сообщение");
    }
    
    @Test
    @DisplayName("Проверка обновления статуса сообщения")
    @Description("Тест проверяет, что статус сообщения можно обновить")
    @Severity(SeverityLevel.NORMAL)
    void testUpdateMessageStatus() {
        // Arrange - создаем сообщение
        String messageId = UUID.randomUUID().toString();
        Map<String, Object> message = new HashMap<>();
        message.put("message_id", messageId);
        message.put("user_id", "test-user-789");
        message.put("session_id", UUID.randomUUID().toString());
        message.put("text", "Тестовое сообщение");
        message.put("status", "pending");
        message.put("created_at", System.currentTimeMillis());
        
        dbHelper.insertIntoTable("messages", message);
        
        // Act - обновляем статус
        Map<String, Object> updateData = new HashMap<>();
        updateData.put("status", "processed");
        updateData.put("updated_at", System.currentTimeMillis());
        
        int updatedRows = dbHelper.updateTable(
            "messages",
            updateData,
            "message_id = ?",
            messageId
        );
        
        // Assert - проверяем обновление
        assertThat(updatedRows).isEqualTo(1);
        
        Map<String, Object> updatedMessage = dbHelper.getRowFromTable(
            "messages",
            "message_id = ?",
            messageId
        );
        
        DatabaseAssertions.assertFieldValue(updatedMessage, "status", "processed");
        DatabaseAssertions.assertFieldNotNull(updatedMessage, "updated_at");
    }
    
    @Test
    @DisplayName("Проверка удаления старых сообщений")
    @Description("Тест проверяет, что можно удалить старые сообщения из БД")
    @Severity(SeverityLevel.MINOR)
    void testDeleteOldMessages() {
        // Arrange - создаем тестовые данные
        String userId = "test-user-old";
        long oldTimestamp = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000); // 30 дней назад
        
        Map<String, Object> oldMessage = new HashMap<>();
        oldMessage.put("message_id", UUID.randomUUID().toString());
        oldMessage.put("user_id", userId);
        oldMessage.put("session_id", UUID.randomUUID().toString());
        oldMessage.put("text", "Старое сообщение");
        oldMessage.put("created_at", oldTimestamp);
        
        dbHelper.insertIntoTable("messages", oldMessage);
        
        // Act - удаляем старые сообщения
        long cutoffTime = System.currentTimeMillis() - (7L * 24 * 60 * 60 * 1000); // 7 дней назад
        int deletedRows = dbHelper.deleteFromTable(
            "messages",
            "created_at < ?",
            cutoffTime
        );
        
        // Assert
        assertThat(deletedRows).isGreaterThan(0);
        
        // Проверяем, что сообщение действительно удалено
        boolean messageExists = dbHelper.recordExists(
            "messages",
            "user_id = ? AND created_at < ?",
            userId,
            cutoffTime
        );
        
        assertThat(messageExists).isFalse();
    }
    
    @Override
    protected void afterTest() {
        // Очистка тестовых данных после каждого теста
        cleanupTable("messages", "user_id LIKE 'test-user-%'");
    }
}
