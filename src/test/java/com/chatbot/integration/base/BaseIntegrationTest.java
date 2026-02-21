package com.chatbot.integration.base;

import com.chatbot.client.A2AClient;
import com.chatbot.config.TestConfig;
import com.chatbot.utils.DatabaseHelper;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;

/**
 * Базовый класс для интеграционных тестов
 * Предоставляет доступ к API клиенту и БД
 */
@Slf4j
@Tag("integration")
public abstract class BaseIntegrationTest {
    
    protected TestConfig config;
    protected A2AClient apiClient;
    protected DatabaseHelper dbHelper;
    
    @BeforeEach
    public void setUp() {
        config = TestConfig.getInstance();
        log.info("Инициализация интеграционного теста");
        
        // Инициализация API клиента
        apiClient = new A2AClient(config.getApiBaseUrl());
        log.info("API клиент инициализирован. Base URL: {}", config.getApiBaseUrl());
        
        // Инициализация DB Helper
        dbHelper = DatabaseHelper.getInstance();
        log.info("Database Helper инициализирован");
        
        // Дополнительная настройка перед тестом
        beforeTest();
    }
    
    @AfterEach
    public void tearDown() {
        log.info("Завершение интеграционного теста");
        
        // Очистка после теста
        afterTest();
        
        // Закрытие соединения с БД
        if (dbHelper != null) {
            dbHelper.closeConnection();
        }
    }
    
    /**
     * Хук для дополнительной настройки перед тестом
     * Переопределить в наследниках при необходимости
     */
    protected void beforeTest() {
        // Может быть переопределен в наследниках
    }
    
    /**
     * Хук для очистки после теста
     * Переопределить в наследниках при необходимости
     */
    protected void afterTest() {
        // Может быть переопределен в наследниках
    }
    
    /**
     * Очистить тестовые данные из таблицы
     */
    protected void cleanupTable(String tableName) {
        log.info("Очистка таблицы: {}", tableName);
        dbHelper.truncateTable(tableName);
    }
    
    /**
     * Очистить тестовые данные из таблицы с условием
     */
    protected void cleanupTable(String tableName, String whereClause, Object... params) {
        log.info("Очистка таблицы {} с условием: {}", tableName, whereClause);
        dbHelper.deleteFromTable(tableName, whereClause, params);
    }
}
