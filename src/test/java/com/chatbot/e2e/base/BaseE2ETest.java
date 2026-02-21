package com.chatbot.e2e.base;

import com.chatbot.config.TestConfig;
import io.github.bonigarcia.wdm.WebDriverManager;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;

/**
 * Базовый класс для E2E тестов с Selenium
 */
@Slf4j
@Tag("e2e")
public abstract class BaseE2ETest {
    
    protected WebDriver driver;
    protected TestConfig config;
    
    @BeforeEach
    public void setUp() {
        config = TestConfig.getInstance();
        log.info("Инициализация WebDriver для E2E теста");
        
        driver = createWebDriver();
        configureDriver();
        
        log.info("WebDriver успешно инициализирован");
    }
    
    @AfterEach
    public void tearDown() {
        if (driver != null) {
            log.info("Закрытие WebDriver");
            driver.quit();
        }
    }
    
    /**
     * Создать WebDriver в зависимости от конфигурации
     */
    private WebDriver createWebDriver() {
        String browserType = config.getBrowserType().toLowerCase();
        
        switch (browserType) {
            case "chrome":
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = new ChromeOptions();
                if (config.isHeadless()) {
                    chromeOptions.addArguments("--headless=new");
                }
                chromeOptions.addArguments("--no-sandbox");
                chromeOptions.addArguments("--disable-dev-shm-usage");
                chromeOptions.addArguments("--disable-gpu");
                chromeOptions.addArguments("--window-size=1920,1080");
                return new ChromeDriver(chromeOptions);
                
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                if (config.isHeadless()) {
                    firefoxOptions.addArguments("--headless");
                }
                return new FirefoxDriver(firefoxOptions);
                
            default:
                throw new IllegalArgumentException("Неподдерживаемый браузер: " + browserType);
        }
    }
    
    /**
     * Настроить таймауты и другие параметры WebDriver
     */
    private void configureDriver() {
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(config.getImplicitWait()));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(config.getPageLoadTimeout()));
        driver.manage().window().maximize();
    }
    
    /**
     * Открыть главную страницу приложения
     */
    protected void openMainPage() {
        driver.get(config.getWebBaseUrl());
        log.info("Открыта главная страница: {}", config.getWebBaseUrl());
    }
    
    /**
     * Открыть конкретный путь относительно базового URL
     */
    protected void openPage(String path) {
        String url = config.getWebBaseUrl() + path;
        driver.get(url);
        log.info("Открыта страница: {}", url);
    }
}
