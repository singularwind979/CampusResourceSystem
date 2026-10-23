package com.zhaoyuyang.crs.util;

import com.zhaoyuyang.crs.entity.CampusResource;
import com.zhaoyuyang.crs.entity.ResourceStatus;
import com.zhaoyuyang.crs.entity.ResourceType;

/**
 * The serializer for CampusResource objects.
 */
public enum CampusResourceSerializer implements Serializer<CampusResource> {
    /** The singleton instance of the serializer. */
    INSTANCE;

    /**
     * Serialize the object to a string format.
     * @param obj the object to serialize
     * @return the serialized string representation of the object
     */
    @Override
    public String serialize(CampusResource obj) {
        return obj.getId() + "|"
                + obj.getName() + "|"
                + obj.getType().name() + "|"
                + obj.getStatus().name() + "|"
                + obj.getLocation() + "|"
                + obj.getDescription();
    }

    /**
     * Deserialize the string format to the object.
     * @param line the serialized string representation of the object
     * @return the deserialized object
     */
    @Override
    public CampusResource deserialize(String line) {
        String[] parts = line.split("\\|");
        if (parts.length < 6) {
            throw new IllegalArgumentException("Malformed data line: expected 6 fields, got " + parts.length);
        }
        int id = Integer.parseInt(parts[0]);
        String name = parts[1];
        ResourceType type = ResourceType.valueOf(parts[2].toUpperCase());
        ResourceStatus status = ResourceStatus.valueOf(parts[3].toUpperCase());
        String location = parts[4];
        String description = parts[5];
        return new CampusResource(id, name, type, status, location, description);
    }
}