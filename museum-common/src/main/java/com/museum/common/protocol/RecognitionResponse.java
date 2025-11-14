package com.museum.common.protocol;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.museum.common.model.RecognitionResult;
import java.time.LocalDateTime;

/**
 * Réponse de reconnaissance d'œuvre d'art
 */
public class RecognitionResponse extends ProtocolMessage {
    
    private final String requestId; // ID de la requête correspondante
    private final RecognitionResult result;
    
    @JsonCreator
    public RecognitionResponse(
            @JsonProperty("messageId") String messageId,
            @JsonProperty("clientId") String clientId,
            @JsonProperty("timestamp") LocalDateTime timestamp,
            @JsonProperty("requestId") String requestId,
            @JsonProperty("result") RecognitionResult result) {
        super(messageId, clientId, MessageType.RECOGNITION_RESPONSE, timestamp);
        this.requestId = requestId;
        this.result = result;
    }
    
    public RecognitionResponse(String clientId, String requestId, RecognitionResult result) {
        super(clientId, MessageType.RECOGNITION_RESPONSE);
        this.requestId = requestId;
        this.result = result;
    }
    
    // Getters
    public String getRequestId() { return requestId; }
    public RecognitionResult getResult() { return result; }
    
    @Override
    public String toString() {
        return String.format("RecognitionResponse{requestId='%s', success=%s}", 
                requestId, result != null && result.isSuccess());
    }
}