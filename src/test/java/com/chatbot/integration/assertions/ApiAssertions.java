package com.chatbot.integration.assertions;

import io.restassured.response.Response;
import lombok.extern.slf4j.Slf4j;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Утилита для удобных проверок API ответов
 */
@Slf4j
public class ApiAssertions {
    
    /**
     * Проверить статус код ответа
     */
    public static void assertStatusCode(Response response, int expectedStatusCode) {
        assertThat(response.getStatusCode())
            .as("HTTP статус код должен быть %d", expectedStatusCode)
            .isEqualTo(expectedStatusCode);
    }
    
    /**
     * Проверить, что ответ содержит поле
     */
    public static void assertResponseHasField(Response response, String fieldPath) {
        assertThat(response.jsonPath().get(fieldPath))
            .as("Ответ должен содержать поле '%s'", fieldPath)
            .isNotNull();
    }
    
    /**
     * Проверить значение поля в ответе
     */
    public static void assertResponseFieldValue(Response response, String fieldPath, Object expectedValue) {
        Object actualValue = response.jsonPath().get(fieldPath);
        assertThat(actualValue)
            .as("Значение поля '%s' должно быть '%s'", fieldPath, expectedValue)
            .isEqualTo(expectedValue);
    }
    
    /**
     * Проверить, что поле в ответе содержит текст
     */
    public static void assertResponseFieldContains(Response response, String fieldPath, String substring) {
        String actualValue = response.jsonPath().getString(fieldPath);
        assertThat(actualValue)
            .as("Поле '%s' не должно быть null", fieldPath)
            .isNotNull()
            .as("Поле '%s' должно содержать '%s'", fieldPath, substring)
            .contains(substring);
    }
    
    /**
     * Проверить content type ответа
     */
    public static void assertContentType(Response response, String expectedContentType) {
        String actualContentType = response.getContentType();
        assertThat(actualContentType)
            .as("Content-Type должен содержать '%s'", expectedContentType)
            .contains(expectedContentType);
    }
    
    /**
     * Проверить время ответа
     */
    public static void assertResponseTime(Response response, long maxTimeInMillis) {
        long responseTime = response.getTime();
        assertThat(responseTime)
            .as("Время ответа должно быть меньше %d мс", maxTimeInMillis)
            .isLessThan(maxTimeInMillis);
    }
    
    /**
     * Проверить, что ответ успешный (2xx)
     */
    public static void assertSuccessfulResponse(Response response) {
        int statusCode = response.getStatusCode();
        assertThat(statusCode)
            .as("Статус код должен быть в диапазоне 200-299")
            .isBetween(200, 299);
    }
}
