package com.museum.common.protocol;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.museum.common.model.ChatMessage;
import java.time.LocalDateTime;

/**
 * Réponse de chat de l'assistant virtuel
 */
public class ChatResponse extends ProtocolMessage {
    
    private final String requestId; // ID de la requête correspondante
    private final ChatMessage response;
    
    @JsonCreator
    public ChatResponse(
            @JsonProperty("messageId") String messageId,
            @JsonProperty("clientId") String clientId,
            @JsonProperty("timestamp") LocalDateTime timestamp,
            @JsonProperty("requestId") String requestId,
            @JsonProperty("response") ChatMessage response) {
        super(messageId, clientId, MessageType.CHAT_RESPONSE, timestamp);
        this.requestId = requestId;
        this.response = response;
    }
    
    public ChatResponse(String clientId, String requestId, ChatMessage response) {
        super(clientId, MessageType.CHAT_RESPONSE);
        this.requestId = requestId;
        this.response = response;
    }
    
    // Getters
    public String getRequestId() { return requestId; }
    public ChatMessage getResponse() { return response; }
    
    @Override
    public String toString() {
        return String.format("ChatResponse{requestId='%s', response='%s'}", 
                requestId, response.getContent());
    }
}