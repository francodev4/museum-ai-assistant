package com.museum.common.protocol;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Message de base pour la communication client-serveur
 */
@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "messageType"
)
@JsonSubTypes({
    @JsonSubTypes.Type(value = RecognitionRequest.class, name = "RECOGNITION_REQUEST"),
    @JsonSubTypes.Type(value = RecognitionResponse.class, name = "RECOGNITION_RESPONSE"),
    @JsonSubTypes.Type(value = ChatRequest.class, name = "CHAT_REQUEST"),
    @JsonSubTypes.Type(value = ChatResponse.class, name = "CHAT_RESPONSE"),
    @JsonSubTypes.Type(value = HeartbeatMessage.class, name = "HEARTBEAT"),
    @JsonSubTypes.Type(value = ErrorMessage.class, name = "ERROR")
})
public abstract class ProtocolMessage {
    
    public enum MessageType {
        RECOGNITION_REQUEST,
        RECOGNITION_RESPONSE,
        CHAT_REQUEST,
        CHAT_RESPONSE,
        HEARTBEAT,
        ERROR
    }
    
    private final String messageId;
    private final String clientId;
    private final MessageType messageType;
    private final LocalDateTime timestamp;
    
    @JsonCreator
    protected ProtocolMessage(
            @JsonProperty("messageId") String messageId,
            @JsonProperty("clientId") String clientId,
            @JsonProperty("messageType") MessageType messageType,
            @JsonProperty("timestamp") LocalDateTime timestamp) {
        this.messageId = messageId;
        this.clientId = clientId;
        this.messageType = messageType;
        this.timestamp = timestamp;
    }
    
    protected ProtocolMessage(String clientId, MessageType messageType) {
        this(
            java.util.UUID.randomUUID().toString(),
            clientId,
            messageType,
            LocalDateTime.now()
        );
    }
    
    // Getters
    public String getMessageId() { return messageId; }
    public String getClientId() { return clientId; }
    public MessageType getMessageType() { return messageType; }
    public LocalDateTime getTimestamp() { return timestamp; }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProtocolMessage that = (ProtocolMessage) o;
        return Objects.equals(messageId, that.messageId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(messageId);
    }
}