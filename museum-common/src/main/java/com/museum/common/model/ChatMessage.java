package com.museum.common.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Modèle représentant un message de chat
 */
public class ChatMessage {
    
    public enum MessageType {
        USER_MESSAGE,
        BOT_RESPONSE,
        SYSTEM_INFO,
        ARTWORK_CONTEXT
    }
    
    private final String id;
    private final String clientId;
    private final MessageType type;
    private final String content;
    private final LocalDateTime timestamp;
    private final String artworkContext; // ID de l'œuvre en contexte
    
    @JsonCreator
    public ChatMessage(
            @JsonProperty("id") String id,
            @JsonProperty("clientId") String clientId,
            @JsonProperty("type") MessageType type,
            @JsonProperty("content") String content,
            @JsonProperty("timestamp") LocalDateTime timestamp,
            @JsonProperty("artworkContext") String artworkContext) {
        this.id = id;
        this.clientId = clientId;
        this.type = type;
        this.content = content;
        this.timestamp = timestamp;
        this.artworkContext = artworkContext;
    }
    
    // Constructeur simplifié pour les messages utilisateur
    public static ChatMessage userMessage(String clientId, String content, String artworkContext) {
        return new ChatMessage(
            java.util.UUID.randomUUID().toString(),
            clientId,
            MessageType.USER_MESSAGE,
            content,
            LocalDateTime.now(),
            artworkContext
        );
    }
    
    // Constructeur pour les réponses du bot
    public static ChatMessage botResponse(String clientId, String content, String artworkContext) {
        return new ChatMessage(
            java.util.UUID.randomUUID().toString(),
            clientId,
            MessageType.BOT_RESPONSE,
            content,
            LocalDateTime.now(),
            artworkContext
        );
    }
    
    // Getters
    public String getId() { return id; }
    public String getClientId() { return clientId; }
    public MessageType getType() { return type; }
    public String getContent() { return content; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getArtworkContext() { return artworkContext; }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ChatMessage that = (ChatMessage) o;
        return Objects.equals(id, that.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return String.format("ChatMessage{type=%s, content='%s', timestamp=%s}", 
                type, content, timestamp);
    }
}