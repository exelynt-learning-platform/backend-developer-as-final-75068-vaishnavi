package com.example.resourcebooking.dto.resource;

import jakarta.validation.constraints.Size;

public class ResourceUpdateRequest {

    @Size(min = 2, max = 100, message = "Resource name must be between 2 and 100 characters")
    private String name;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    private String type;

    private Boolean available;

    public ResourceUpdateRequest() {
    }

    public ResourceUpdateRequest(String name, String description, String type, Boolean available) {
        this.name = name;
        this.description = description;
        this.type = type;
        this.available = available;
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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Boolean getAvailable() {
        return available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }
}
