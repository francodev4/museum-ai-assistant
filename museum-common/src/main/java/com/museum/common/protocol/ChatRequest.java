package com.museum.common.protocol;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.museum.common.model.ChatMessage;
import java.time.LocalDateTime;

/**
 * Requête de chat vers l'assistant virtuel
 */
public class ChatRequest extends ProtocolMessage {
    
    private final ChatMessage message;
    private final String currentArtworkId; // Contexte de l'œuvre actuellement consultée
    
    @JsonCreator
    public ChatRequest(
            @JsonProperty("messageId") String messageId,
            @JsonProperty("clientId") String clientId,
            @JsonProperty("timestamp") LocalDateTime timestamp,
            @JsonProperty("message") ChatMessage message,
            @JsonProperty("currentArtworkId") String currentArtworkId) {
        super(messageId, clientId, MessageType.CHAT_REQUEST, timestamp);
        this.message = message;
        this.currentArtworkId = currentArtworkId;
    }
    
    public ChatRequest(String clientId, ChatMessage message, String currentArtworkId) {
        super(clientId, MessageType.CHAT_REQUEST);
        this.message = message;
        this.currentArtworkId = currentArtworkId;
    }
    
    // Getters
    public ChatMessage getMessage() { return message; }
    public String getCurrentArtworkId() { return currentArtworkId; }
    
    @Override
    public String toString() {
        return String.format("ChatRequest{clientId='%s', message='%s', artworkContext='%s'}", 
                getClientId(), message.getContent(), currentArtworkId);
    }
}