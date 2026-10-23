package com.zhaoyuyang.crs.entity;

/**
 * CampusResource entity.
 * Represents a campus resource in the system.
 * Each resource has a unique identifier, name, type, status, location, and description.
 */
public class CampusResource {
    /**
     * Fields of the campus resource.
     */
    private int id;
    private String name;
    private ResourceType type;
    private ResourceStatus status;
    private String location;
    private String description;

    /**
     * Default constructor with no parameters.
     */
    public CampusResource() {
    }

    /**
     * Constructor with parameters.
     * @param id the unique identifier of the resource
     * @param name the name of the resource
     * @param type the type of the resource
     * @param status the status of the resource
     * @param location the location of the resource
     * @param description the description of the resource
     */
    public CampusResource(int id, String name, ResourceType type, ResourceStatus status, String location, String description) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.status = status;
        this.location = location;
        this.description = description;
    }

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

    public ResourceType getType() {
        return type;
    }

    public void setType(ResourceType type) {
        this.type = type;
    }

    public ResourceStatus getStatus() {
        return status;
    }

    public void setStatus(ResourceStatus status) {
        this.status = status;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Return a string representation of the resource.
     * @return a string representation of the resource
     */
    @Override
    public String toString() {
        return "CampusResource{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", type=" + type +
                ", status=" + status +
                ", location='" + location + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}