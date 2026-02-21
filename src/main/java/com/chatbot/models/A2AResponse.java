package com.chatbot.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Модель A2A ответа от чат-бота
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class A2AResponse {
    
    @JsonProperty("message_id")
    private String messageId;
    
    @JsonProperty("response_text")
    private String responseText;
    
    @JsonProperty("status")
    private String status;
    
    @JsonProperty("timestamp")
    private Long timestamp;
    
    @JsonProperty("metadata")
    private Object metadata;
}
