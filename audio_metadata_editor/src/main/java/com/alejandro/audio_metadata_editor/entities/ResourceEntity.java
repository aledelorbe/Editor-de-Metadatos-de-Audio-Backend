package com.alejandro.audio_metadata_editor.entities;


import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;


// To specific the name of the collection in mongoDb
@Document(collection = "resource_entity")
public class ResourceEntity {

    // Mapping of class attributes with collection fields in mongoDb

    @Id
    private String id;

    private String name;

    @Field(name = "created_at")
    private LocalDateTime createdAt;

    public ResourceEntity() {
    }

    public ResourceEntity(String id, String name, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

}
