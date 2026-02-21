package com.chatbot.e2e;

import com.chatbot.e2e.base.BaseE2ETest;
import com.chatbot.e2e.pages.ChatPage;
import io.qameta.allure.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Пример E2E теста для чат-бота
 * Проверяет работу UI через Selenium
 */
@Epic("Chatbot")
@Feature("Chat UI")
class ChatbotE2ETest extends BaseE2ETest {
    
    @Test
    @DisplayName("Отправка сообщения в чат и получение ответа")
    @Description("Пользователь отправляет сообщение в чат и получает ответ от бота")
    @Severity(SeverityLevel.CRITICAL)
    void testSendMessageAndReceiveResponse() {
        // Arrange
        openMainPage();
        ChatPage chatPage = new ChatPage(driver);
        
        // Проверяем, что элементы чата доступны
        assertThat(chatPage.isInputFieldEnabled())
            .as("Поле ввода должно быть доступно")
            .isTrue();
        
        assertThat(chatPage.isSendButtonEnabled())
            .as("Кнопка отправки должна быть доступна")
            .isTrue();
        
        // Act - отправляем сообщение
        String userMessage = "Привет!";
        chatPage.sendMessage(userMessage);
        
        // Assert - проверяем, что сообщение отправлено
        String lastUserMessage = chatPage.getLastUserMessageText();
        assertThat(lastUserMessage)
            .as("Последнее сообщение пользователя должно содержать отправленный текст")
            .contains(userMessage);
        
        // Ждем ответ от бота
        chatPage.waitForBotResponse();
        
        // Проверяем, что бот ответил
        String botResponse = chatPage.getLastBotMessageText();
        assertThat(botResponse)
            .as("Ответ бота не должен быть пустым")
            .isNotEmpty();
    }
    
    @Test
    @DisplayName("Отправка нескольких сообщений в чат")
    @Description("Пользователь отправляет несколько сообщений подряд")
    @Severity(SeverityLevel.NORMAL)
    void testSendMultipleMessages() {
        // Arrange
        openMainPage();
        ChatPage chatPage = new ChatPage(driver);
        
        int initialMessageCount = chatPage.getMessagesCount();
        
        // Act - отправляем несколько сообщений
        String[] messages = {
            "Первое сообщение",
            "Второе сообщение",
            "Третье сообщение"
        };
        
        for (String message : messages) {
            chatPage.sendMessage(message);
            chatPage.waitForBotResponse();
        }
        
        // Assert - проверяем количество сообщений
        int finalMessageCount = chatPage.getMessagesCount();
        
        // Должно быть добавлено минимум 6 сообщений (3 от пользователя + 3 от бота)
        assertThat(finalMessageCount - initialMessageCount)
            .as("Количество новых сообщений должно быть не менее 6")
            .isGreaterThanOrEqualTo(6);
    }
    
    @Test
    @DisplayName("Проверка отображения истории чата")
    @Description("Проверяем, что все сообщения отображаются в чате")
    @Severity(SeverityLevel.NORMAL)
    void testChatHistoryDisplay() {
        // Arrange
        openMainPage();
        ChatPage chatPage = new ChatPage(driver);
        
        // Act - отправляем сообщение
        String testMessage = "Тестовое сообщение для истории";
        chatPage.sendMessage(testMessage);
        chatPage.waitForBotResponse();
        
        // Assert - проверяем, что сообщения видны
        int messagesCount = chatPage.getMessagesCount();
        assertThat(messagesCount)
            .as("В чате должно быть как минимум 2 сообщения")
            .isGreaterThanOrEqualTo(2);
        
        // Проверяем последнее сообщение пользователя
        String lastUserMessage = chatPage.getLastUserMessageText();
        assertThat(lastUserMessage)
            .contains(testMessage);
    }
    
    @Test
    @DisplayName("Проверка работы UI без взаимодействия")
    @Description("Проверяем, что страница чата загружается корректно")
    @Severity(SeverityLevel.MINOR)
    void testChatPageLoads() {
        // Act
        openMainPage();
        ChatPage chatPage = new ChatPage(driver);
        
        // Assert - проверяем базовые элементы
        assertThat(driver.getTitle())
            .as("Заголовок страницы должен быть не пустым")
            .isNotEmpty();
        
        assertThat(chatPage.isInputFieldEnabled())
            .as("Поле ввода должно быть доступно")
            .isTrue();
        
        assertThat(chatPage.isSendButtonEnabled())
            .as("Кнопка отправки должна быть доступна")
            .isTrue();
    }
}
