package com.museum.client.model;

import java.time.LocalDateTime;

public class ChatMessage {
    private int id;
    private int sessionId;
    private String content;
    private boolean isFromUser;
    private LocalDateTime timestamp;
    
    public ChatMessage() {}
    
    public ChatMessage(int id, int sessionId, String content, boolean isFromUser, LocalDateTime timestamp) {
        this.id = id;
        this.sessionId = sessionId;
        this.content = content;
        this.isFromUser = isFromUser;
        this.timestamp = timestamp;
    }
    
    // Getters et setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getSessionId() { return sessionId; }
    public void setSessionId(int sessionId) { this.sessionId = sessionId; }
    
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    
    public boolean isFromUser() { return isFromUser; }
    public void setFromUser(boolean fromUser) { isFromUser = fromUser; }
    
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
