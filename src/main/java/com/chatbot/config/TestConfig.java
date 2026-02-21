package com.chatbot.config;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Конфигурация для тестов
 * Читает настройки из файла test.properties
 */
@Slf4j
@Getter
public class TestConfig {
    
    private static TestConfig instance;
    private final Properties properties;
    
    // Database
    private final String dbUrl;
    private final String dbUser;
    private final String dbPassword;
    private final String dbDriver;
    
    // API
    private final String apiBaseUrl;
    private final String apiTimeout;
    
    // Web UI
    private final String webBaseUrl;
    private final String browserType;
    private final boolean headless;
    private final int implicitWait;
    private final int pageLoadTimeout;
    
    private TestConfig() {
        properties = new Properties();
        loadProperties();
        
        // Database
        dbUrl = getProperty("db.url", "jdbc:postgresql://localhost:5432/chatbot");
        dbUser = getProperty("db.user", "postgres");
        dbPassword = getProperty("db.password", "postgres");
        dbDriver = getProperty("db.driver", "org.postgresql.Driver");
        
        // API
        apiBaseUrl = getProperty("api.base.url", "http://localhost:8080");
        apiTimeout = getProperty("api.timeout", "5000");
        
        // Web UI
        webBaseUrl = getProperty("web.base.url", "http://localhost:3000");
        browserType = getProperty("browser.type", "chrome");
        headless = Boolean.parseBoolean(getProperty("browser.headless", "false"));
        implicitWait = Integer.parseInt(getProperty("browser.implicit.wait", "10"));
        pageLoadTimeout = Integer.parseInt(getProperty("browser.page.load.timeout", "30"));
    }
    
    public static TestConfig getInstance() {
        if (instance == null) {
            synchronized (TestConfig.class) {
                if (instance == null) {
                    instance = new TestConfig();
                }
            }
        }
        return instance;
    }
    
    private void loadProperties() {
        String env = System.getProperty("env", "test");
        String fileName = String.format("test-%s.properties", env);
        
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(fileName)) {
            if (input == null) {
                log.warn("Файл {} не найден, используем настройки по умолчанию", fileName);
                return;
            }
            properties.load(input);
            log.info("Загружена конфигурация из файла: {}", fileName);
        } catch (IOException e) {
            log.error("Ошибка загрузки конфигурации", e);
        }
    }
    
    public String getProperty(String key, String defaultValue) {
        String value = System.getProperty(key);
        if (value == null) {
            value = properties.getProperty(key, defaultValue);
        }
        return value;
    }
    
    public String getProperty(String key) {
        return getProperty(key, null);
    }
}
