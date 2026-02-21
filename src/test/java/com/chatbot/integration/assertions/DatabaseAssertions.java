package com.chatbot.integration.assertions;

import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Утилита для удобных проверок данных в БД
 */
@Slf4j
public class DatabaseAssertions {
    
    /**
     * Проверить, что запись существует в таблице
     */
    public static void assertRecordExists(List<Map<String, Object>> results) {
        assertThat(results)
            .as("Запись должна существовать в БД")
            .isNotEmpty();
    }
    
    /**
     * Проверить, что запись НЕ существует в таблице
     */
    public static void assertRecordNotExists(List<Map<String, Object>> results) {
        assertThat(results)
            .as("Запись НЕ должна существовать в БД")
            .isEmpty();
    }
    
    /**
     * Проверить значение поля в записи
     */
    public static void assertFieldValue(Map<String, Object> record, String fieldName, Object expectedValue) {
        assertThat(record)
            .as("Запись не должна быть null")
            .isNotNull();
        
        assertThat(record.get(fieldName))
            .as("Значение поля '%s' должно быть '%s'", fieldName, expectedValue)
            .isEqualTo(expectedValue);
    }
    
    /**
     * Проверить, что поле содержит значение
     */
    public static void assertFieldContains(Map<String, Object> record, String fieldName, String substring) {
        assertThat(record)
            .as("Запись не должна быть null")
            .isNotNull();
        
        Object value = record.get(fieldName);
        assertThat(value)
            .as("Поле '%s' не должно быть null", fieldName)
            .isNotNull();
        
        assertThat(value.toString())
            .as("Значение поля '%s' должно содержать '%s'", fieldName, substring)
            .contains(substring);
    }
    
    /**
     * Проверить количество записей
     */
    public static void assertRecordCount(List<Map<String, Object>> results, int expectedCount) {
        assertThat(results)
            .as("Количество записей должно быть %d", expectedCount)
            .hasSize(expectedCount);
    }
    
    /**
     * Проверить, что количество записей больше указанного
     */
    public static void assertRecordCountGreaterThan(List<Map<String, Object>> results, int minCount) {
        assertThat(results)
            .as("Количество записей должно быть больше %d", minCount)
            .hasSizeGreaterThan(minCount);
    }
    
    /**
     * Проверить, что поле не null
     */
    public static void assertFieldNotNull(Map<String, Object> record, String fieldName) {
        assertThat(record)
            .as("Запись не должна быть null")
            .isNotNull();
        
        assertThat(record.get(fieldName))
            .as("Поле '%s' не должно быть null", fieldName)
            .isNotNull();
    }
    
    /**
     * Проверить, что поле null
     */
    public static void assertFieldNull(Map<String, Object> record, String fieldName) {
        assertThat(record)
            .as("Запись не должна быть null")
            .isNotNull();
        
        assertThat(record.get(fieldName))
            .as("Поле '%s' должно быть null", fieldName)
            .isNull();
    }
    
    /**
     * Проверить, что все записи содержат определенное значение поля
     */
    public static void assertAllRecordsHaveFieldValue(List<Map<String, Object>> results, 
                                                      String fieldName, 
                                                      Object expectedValue) {
        assertThat(results)
            .as("Список записей не должен быть пустым")
            .isNotEmpty();
        
        for (Map<String, Object> record : results) {
            assertFieldValue(record, fieldName, expectedValue);
        }
    }
}
