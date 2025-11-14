package com.museum.common.protocol;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

/**
 * Message de maintien de connexion
 */
public class HeartbeatMessage extends ProtocolMessage {
    
    private final long sequenceNumber;
    
    @JsonCreator
    public HeartbeatMessage(
            @JsonProperty("messageId") String messageId,
            @JsonProperty("clientId") String clientId,
            @JsonProperty("timestamp") LocalDateTime timestamp,
            @JsonProperty("sequenceNumber") long sequenceNumber) {
        super(messageId, clientId, MessageType.HEARTBEAT, timestamp);
        this.sequenceNumber = sequenceNumber;
    }
    
    public HeartbeatMessage(String clientId, long sequenceNumber) {
        super(clientId, MessageType.HEARTBEAT);
        this.sequenceNumber = sequenceNumber;
    }
    
    // Getter
    public long getSequenceNumber() { return sequenceNumber; }
    
    @Override
    public String toString() {
        return String.format("HeartbeatMessage{clientId='%s', sequence=%d}", 
                getClientId(), sequenceNumber);
    }
}

/**
 * Message d'erreur
 */
class ErrorMessage extends ProtocolMessage {
    
    private final String errorCode;
    private final String errorMessage;
    private final String details;
    
    @JsonCreator
    public ErrorMessage(
            @JsonProperty("messageId") String messageId,
            @JsonProperty("clientId") String clientId,
            @JsonProperty("timestamp") LocalDateTime timestamp,
            @JsonProperty("errorCode") String errorCode,
            @JsonProperty("errorMessage") String errorMessage,
            @JsonProperty("details") String details) {
        super(messageId, clientId, MessageType.ERROR, timestamp);
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.details = details;
    }
    
    public ErrorMessage(String clientId, String errorCode, String errorMessage, String details) {
        super(clientId, MessageType.ERROR);
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.details = details;
    }
    
    // Getters
    public String getErrorCode() { return errorCode; }
    public String getErrorMessage() { return errorMessage; }
    public String getDetails() { return details; }
    
    @Override
    public String toString() {
        return String.format("ErrorMessage{code='%s', message='%s'}", 
                errorCode, errorMessage);
    }
}