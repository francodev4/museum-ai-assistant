package com.museum.client.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ChatSession {
    private int id;
    private String name;
    private LocalDateTime createdAt;
    private LocalDateTime lastActivity;
    
    public ChatSession() {}
    
    public ChatSession(int id, String name, LocalDateTime createdAt, LocalDateTime lastActivity) {
        this.id = id;
        this.name = name;
        this.createdAt = createdAt;
        this.lastActivity = lastActivity;
    }
    
    // Getters et setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getLastActivity() { return lastActivity; }
    public void setLastActivity(LocalDateTime lastActivity) { this.lastActivity = lastActivity; }
    
    @Override
    public String toString() {
        return name + " (" + lastActivity.format(DateTimeFormatter.ofPattern("dd/MM HH:mm")) + ")";
    }
}
