package com.museum.common.protocol;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

/**
 * Requête de reconnaissance d'œuvre d'art
 */
public class RecognitionRequest extends ProtocolMessage {
    
    private final String imageBase64;
    private final String imageFormat; // jpg, png, etc.
    private final int imageWidth;
    private final int imageHeight;
    
    @JsonCreator
    public RecognitionRequest(
            @JsonProperty("messageId") String messageId,
            @JsonProperty("clientId") String clientId,
            @JsonProperty("timestamp") LocalDateTime timestamp,
            @JsonProperty("imageBase64") String imageBase64,
            @JsonProperty("imageFormat") String imageFormat,
            @JsonProperty("imageWidth") int imageWidth,
            @JsonProperty("imageHeight") int imageHeight) {
        super(messageId, clientId, MessageType.RECOGNITION_REQUEST, timestamp);
        this.imageBase64 = imageBase64;
        this.imageFormat = imageFormat;
        this.imageWidth = imageWidth;
        this.imageHeight = imageHeight;
    }
    
    public RecognitionRequest(String clientId, String imageBase64, String imageFormat, 
            int imageWidth, int imageHeight) {
        super(clientId, MessageType.RECOGNITION_REQUEST);
        this.imageBase64 = imageBase64;
        this.imageFormat = imageFormat;
        this.imageWidth = imageWidth;
        this.imageHeight = imageHeight;
    }
    
    // Getters
    public String getImageBase64() { return imageBase64; }
    public String getImageFormat() { return imageFormat; }
    public int getImageWidth() { return imageWidth; }
    public int getImageHeight() { return imageHeight; }
    
    @Override
    public String toString() {
        return String.format("RecognitionRequest{clientId='%s', imageFormat='%s', size=%dx%d}", 
                getClientId(), imageFormat, imageWidth, imageHeight);
    }
}