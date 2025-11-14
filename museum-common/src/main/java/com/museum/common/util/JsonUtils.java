package com.museum.common.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.museum.common.protocol.ProtocolMessage;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Utilitaires pour la sérialisation/désérialisation JSON
 */
public class JsonUtils {
    
    private static final ObjectMapper OBJECT_MAPPER = createObjectMapper();
    
    private static ObjectMapper createObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }
    
    public static ObjectMapper getObjectMapper() {
        return OBJECT_MAPPER;
    }
    
    /**
     * Sérialise un objet en JSON
     */
    public static String toJson(Object obj) {
        try {
            return OBJECT_MAPPER.writeValueAsString(obj);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la sérialisation JSON", e);
        }
    }
    
    /**
     * Désérialise un JSON en objet
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        try {
            return OBJECT_MAPPER.readValue(json, clazz);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la désérialisation JSON: " + json, e);
        }
    }
    
    /**
     * Sérialise un message de protocole en ByteBuffer pour NIO
     */
    public static ByteBuffer serializeMessage(ProtocolMessage message) {
        try {
            String json = toJson(message);
            byte[] jsonBytes = json.getBytes(StandardCharsets.UTF_8);
            
            // Format: [4 bytes length][json data]
            ByteBuffer buffer = ByteBuffer.allocate(4 + jsonBytes.length);
            buffer.putInt(jsonBytes.length);
            buffer.put(jsonBytes);
            buffer.flip();
            
            return buffer;
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la sérialisation du message", e);
        }
    }
    
    /**
     * Désérialise un message de protocole depuis des bytes
     */
    public static ProtocolMessage deserializeMessage(byte[] data) {
        try {
            String json = new String(data, StandardCharsets.UTF_8);
            return fromJson(json, ProtocolMessage.class);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la désérialisation du message", e);
        }
    }
}