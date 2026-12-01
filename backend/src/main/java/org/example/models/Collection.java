package org.example.models;

import java.time.LocalDateTime;

public class Collection {
    private int id;
    private String name;
    private String description;
    private String username;
    private boolean isPublic;
    private LocalDateTime createdAt;

    public Collection(int id, String name, String description,
                      String username, boolean isPublic, LocalDateTime createdAt) {
                        this.id = id;
                        this.name = name;
                        this.description = description;
                        this.username = username;
                        this.isPublic = isPublic;
                        this.createdAt = createdAt;
                      }
    public Collection() {}

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }

    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }

    public boolean isPublic() {
        return isPublic;
    }
    public void setPublic(boolean isPublic) {
        this.isPublic = isPublic;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
}
