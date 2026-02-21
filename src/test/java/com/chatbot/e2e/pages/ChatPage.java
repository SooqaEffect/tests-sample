package com.chatbot.e2e.pages;

import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object для страницы чата
 */
@Slf4j
public class ChatPage {
    
    private final WebDriver driver;
    private final WebDriverWait wait;
    
    // Локаторы
    private final By messageInputField = By.id("message-input");
    private final By sendButton = By.id("send-button");
    private final By chatMessages = By.className("chat-message");
    private final By lastMessage = By.cssSelector(".chat-message:last-child");
    private final By lastUserMessage = By.cssSelector(".chat-message.user:last-child");
    private final By lastBotMessage = By.cssSelector(".chat-message.bot:last-child");
    
    public ChatPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }
    
    /**
     * Отправить сообщение в чат
     */
    public void sendMessage(String message) {
        log.info("Отправка сообщения: {}", message);
        
        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(messageInputField));
        input.clear();
        input.sendKeys(message);
        
        WebElement button = driver.findElement(sendButton);
        button.click();
        
        log.info("Сообщение отправлено");
    }
    
    /**
     * Получить текст последнего сообщения
     */
    public String getLastMessageText() {
        WebElement message = wait.until(ExpectedConditions.presenceOfElementLocated(lastMessage));
        String text = message.getText();
        log.debug("Текст последнего сообщения: {}", text);
        return text;
    }
    
    /**
     * Получить текст последнего сообщения от пользователя
     */
    public String getLastUserMessageText() {
        WebElement message = wait.until(ExpectedConditions.presenceOfElementLocated(lastUserMessage));
        String text = message.getText();
        log.debug("Текст последнего сообщения пользователя: {}", text);
        return text;
    }
    
    /**
     * Получить текст последнего сообщения от бота
     */
    public String getLastBotMessageText() {
        WebElement message = wait.until(ExpectedConditions.presenceOfElementLocated(lastBotMessage));
        String text = message.getText();
        log.debug("Текст последнего сообщения бота: {}", text);
        return text;
    }
    
    /**
     * Дождаться появления ответа от бота
     */
    public void waitForBotResponse() {
        log.info("Ожидание ответа от бота");
        wait.until(ExpectedConditions.presenceOfElementLocated(lastBotMessage));
        log.info("Ответ от бота получен");
    }
    
    /**
     * Получить количество сообщений в чате
     */
    public int getMessagesCount() {
        return driver.findElements(chatMessages).size();
    }
    
    /**
     * Проверить, что поле ввода доступно
     */
    public boolean isInputFieldEnabled() {
        return driver.findElement(messageInputField).isEnabled();
    }
    
    /**
     * Проверить, что кнопка отправки доступна
     */
    public boolean isSendButtonEnabled() {
        return driver.findElement(sendButton).isEnabled();
    }
}
