package com.museum.common.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Résultat de la reconnaissance d'œuvre d'art
 */
public class RecognitionResult {
    
    public enum ConfidenceLevel {
        LOW(0.0, 0.3),
        MEDIUM(0.3, 0.7),
        HIGH(0.7, 1.0);
        
        private final double min;
        private final double max;
        
        ConfidenceLevel(double min, double max) {
            this.min = min;
            this.max = max;
        }
        
        public static ConfidenceLevel fromScore(double score) {
            if (score >= HIGH.min) return HIGH;
            if (score >= MEDIUM.min) return MEDIUM;
            return LOW;
        }
    }
    
    private final String requestId;
    private final boolean success;
    private final Artwork recognizedArtwork;
    private final double confidenceScore;
    private final ConfidenceLevel confidenceLevel;
    private final List<Artwork> alternativeSuggestions;
    private final String errorMessage;
    private final LocalDateTime processedAt;
    private final long processingTimeMs;
    
    @JsonCreator
    public RecognitionResult(
            @JsonProperty("requestId") String requestId,
            @JsonProperty("success") boolean success,
            @JsonProperty("recognizedArtwork") Artwork recognizedArtwork,
            @JsonProperty("confidenceScore") double confidenceScore,
            @JsonProperty("confidenceLevel") ConfidenceLevel confidenceLevel,
            @JsonProperty("alternativeSuggestions") List<Artwork> alternativeSuggestions,
            @JsonProperty("errorMessage") String errorMessage,
            @JsonProperty("processedAt") LocalDateTime processedAt,
            @JsonProperty("processingTimeMs") long processingTimeMs) {
        this.requestId = requestId;
        this.success = success;
        this.recognizedArtwork = recognizedArtwork;
        this.confidenceScore = confidenceScore;
        this.confidenceLevel = confidenceLevel;
        this.alternativeSuggestions = alternativeSuggestions;
        this.errorMessage = errorMessage;
        this.processedAt = processedAt;
        this.processingTimeMs = processingTimeMs;
    }
    
    // Constructeur pour un résultat réussi
    public static RecognitionResult success(String requestId, Artwork artwork, 
            double confidence, List<Artwork> alternatives, long processingTime) {
        return new RecognitionResult(
            requestId,
            true,
            artwork,
            confidence,
            ConfidenceLevel.fromScore(confidence),
            alternatives,
            null,
            LocalDateTime.now(),
            processingTime
        );
    }
    
    // Constructeur pour un échec
    public static RecognitionResult failure(String requestId, String errorMessage, long processingTime) {
        return new RecognitionResult(
            requestId,
            false,
            null,
            0.0,
            ConfidenceLevel.LOW,
            List.of(),
            errorMessage,
            LocalDateTime.now(),
            processingTime
        );
    }
    
    // Getters
    public String getRequestId() { return requestId; }
    public boolean isSuccess() { return success; }
    public Artwork getRecognizedArtwork() { return recognizedArtwork; }
    public double getConfidenceScore() { return confidenceScore; }
    public ConfidenceLevel getConfidenceLevel() { return confidenceLevel; }
    public List<Artwork> getAlternativeSuggestions() { return alternativeSuggestions; }
    public String getErrorMessage() { return errorMessage; }
    public LocalDateTime getProcessedAt() { return processedAt; }
    public long getProcessingTimeMs() { return processingTimeMs; }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RecognitionResult that = (RecognitionResult) o;
        return Objects.equals(requestId, that.requestId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(requestId);
    }
    
    @Override
    public String toString() {
        return String.format("RecognitionResult{success=%s, confidence=%.2f, artwork=%s}", 
                success, confidenceScore, recognizedArtwork);
    }
}