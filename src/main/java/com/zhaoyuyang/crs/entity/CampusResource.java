package com.zhaoyuyang.crs.entity;

import com.zhaoyuyang.crs.enums.ResourceStatus;
import com.zhaoyuyang.crs.enums.ResourceType;

/**
 * CampusResource entity.
 * Represents a campus resource in the system.
 * Each resource has a unique identifier, name, type, status, location, and description.
 */
public class CampusResource {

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
     *
     * @param id          the unique identifier of the resource
     * @param name        the name of the resource
     * @param type        the type of the resource
     * @param status      the status of the resource
     * @param location    the location of the resource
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

    /**
     * Returns the unique identifier of this resource.
     *
     * @return the resource id
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the unique identifier of this resource.
     *
     * @param id the new resource id
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Returns the name of this resource.
     *
     * @return the resource name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of this resource.
     *
     * @param name the new resource name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the type of this resource.
     *
     * @return the resource type
     */
    public ResourceType getType() {
        return type;
    }

    /**
     * Sets the type of this resource.
     *
     * @param type the new resource type
     */
    public void setType(ResourceType type) {
        this.type = type;
    }

    /**
     * Returns the status of this resource.
     *
     * @return the resource status
     */
    public ResourceStatus getStatus() {
        return status;
    }

    /**
     * Sets the status of this resource.
     *
     * @param status the new resource status
     */
    public void setStatus(ResourceStatus status) {
        this.status = status;
    }

    /**
     * Returns the location of this resource.
     *
     * @return the location
     */
    public String getLocation() {
        return location;
    }

    /**
     * Sets the location of this resource.
     *
     * @param location the new location
     */
    public void setLocation(String location) {
        this.location = location;
    }

    /**
     * Returns the description of this resource.
     *
     * @return the description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the description of this resource.
     *
     * @param description the new description
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Return a string representation of the resource.
     *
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