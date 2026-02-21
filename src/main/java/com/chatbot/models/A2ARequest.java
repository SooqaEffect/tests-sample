package com.chatbot.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Модель A2A запроса к чат-боту
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class A2ARequest {
    
    @JsonProperty("message_id")
    private String messageId;
    
    @JsonProperty("user_id")
    private String userId;
    
    @JsonProperty("session_id")
    private String sessionId;
    
    @JsonProperty("text")
    private String text;
    
    @JsonProperty("timestamp")
    private Long timestamp;
    
    @JsonProperty("metadata")
    private Object metadata;
}
