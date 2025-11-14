package com.museum.common.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Modèle représentant une œuvre d'art dans le système
 */
public class Artwork {
    private final String id;
    private final String title;
    private final String artist;
    private final String description;
    private final String period;
    private final String style;
    private final String imageUrl;
    private final LocalDateTime createdDate;
    private final String location;
    
    @JsonCreator
    public Artwork(
            @JsonProperty("id") String id,
            @JsonProperty("title") String title,
            @JsonProperty("artist") String artist,
            @JsonProperty("description") String description,
            @JsonProperty("period") String period,
            @JsonProperty("style") String style,
            @JsonProperty("imageUrl") String imageUrl,
            @JsonProperty("createdDate") LocalDateTime createdDate,
            @JsonProperty("location") String location) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.description = description;
        this.period = period;
        this.style = style;
        this.imageUrl = imageUrl;
        this.createdDate = createdDate;
        this.location = location;
    }
    
    // Getters
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getArtist() { return artist; }
    public String getDescription() { return description; }
    public String getPeriod() { return period; }
    public String getStyle() { return style; }
    public String getImageUrl() { return imageUrl; }
    public LocalDateTime getCreatedDate() { return createdDate; }
    public String getLocation() { return location; }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Artwork artwork = (Artwork) o;
        return Objects.equals(id, artwork.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return String.format("Artwork{id='%s', title='%s', artist='%s'}", id, title, artist);
    }
}