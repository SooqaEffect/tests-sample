package com.chatbot.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

/**
 * Клиент для работы с A2A (Agent to Agent) API
 * Синхронный клиент для отправки запросов к чат-боту
 */
@Slf4j
public class A2AClient {
    
    private final String baseUrl;
    private final ObjectMapper objectMapper;
    
    public A2AClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.objectMapper = new ObjectMapper();
        RestAssured.baseURI = baseUrl;
    }
    
    /**
     * Отправить сообщение чат-боту (A2A запрос)
     * @param endpoint путь к endpoint
     * @param payload тело запроса
     * @return ответ от сервера
     */
    public Response sendMessage(String endpoint, Object payload) {
        log.info("Отправка A2A запроса на: {}{}", baseUrl, endpoint);
        log.debug("Payload: {}", payload);
        
        Response response = getRequestSpec()
            .body(payload)
            .when()
            .post(endpoint);
        
        log.info("Получен ответ. Статус: {}", response.getStatusCode());
        log.debug("Response body: {}", response.getBody().asString());
        
        return response;
    }
    
    /**
     * Отправить GET запрос
     * @param endpoint путь к endpoint
     * @return ответ от сервера
     */
    public Response get(String endpoint) {
        log.info("Отправка GET запроса на: {}{}", baseUrl, endpoint);
        
        Response response = getRequestSpec()
            .when()
            .get(endpoint);
        
        log.info("Получен ответ. Статус: {}", response.getStatusCode());
        return response;
    }
    
    /**
     * Отправить GET запрос с параметрами
     * @param endpoint путь к endpoint
     * @param queryParams параметры запроса
     * @return ответ от сервера
     */
    public Response get(String endpoint, Map<String, ?> queryParams) {
        log.info("Отправка GET запроса на: {}{}", baseUrl, endpoint);
        log.debug("Query params: {}", queryParams);
        
        Response response = getRequestSpec()
            .queryParams(queryParams)
            .when()
            .get(endpoint);
        
        log.info("Получен ответ. Статус: {}", response.getStatusCode());
        return response;
    }
    
    /**
     * Отправить POST запрос
     * @param endpoint путь к endpoint
     * @param payload тело запроса
     * @return ответ от сервера
     */
    public Response post(String endpoint, Object payload) {
        return sendMessage(endpoint, payload);
    }
    
    /**
     * Отправить POST запрос с headers
     * @param endpoint путь к endpoint
     * @param payload тело запроса
     * @param headers заголовки
     * @return ответ от сервера
     */
    public Response post(String endpoint, Object payload, Map<String, String> headers) {
        log.info("Отправка POST запроса на: {}{}", baseUrl, endpoint);
        log.debug("Payload: {}", payload);
        log.debug("Headers: {}", headers);
        
        RequestSpecification spec = getRequestSpec();
        if (headers != null && !headers.isEmpty()) {
            spec.headers(headers);
        }
        
        Response response = spec
            .body(payload)
            .when()
            .post(endpoint);
        
        log.info("Получен ответ. Статус: {}", response.getStatusCode());
        return response;
    }
    
    /**
     * Отправить PUT запрос
     * @param endpoint путь к endpoint
     * @param payload тело запроса
     * @return ответ от сервера
     */
    public Response put(String endpoint, Object payload) {
        log.info("Отправка PUT запроса на: {}{}", baseUrl, endpoint);
        log.debug("Payload: {}", payload);
        
        Response response = getRequestSpec()
            .body(payload)
            .when()
            .put(endpoint);
        
        log.info("Получен ответ. Статус: {}", response.getStatusCode());
        return response;
    }
    
    /**
     * Отправить DELETE запрос
     * @param endpoint путь к endpoint
     * @return ответ от сервера
     */
    public Response delete(String endpoint) {
        log.info("Отправка DELETE запроса на: {}{}", baseUrl, endpoint);
        
        Response response = getRequestSpec()
            .when()
            .delete(endpoint);
        
        log.info("Получен ответ. Статус: {}", response.getStatusCode());
        return response;
    }
    
    /**
     * Получить базовую спецификацию запроса
     */
    private RequestSpecification getRequestSpec() {
        return RestAssured.given()
            .contentType(ContentType.JSON)
            .accept(ContentType.JSON)
            .log().all();
    }
}
