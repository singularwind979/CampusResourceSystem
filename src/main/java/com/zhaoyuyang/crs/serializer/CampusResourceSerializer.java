package com.zhaoyuyang.crs.serializer;

import com.zhaoyuyang.crs.entity.CampusResource;
import com.zhaoyuyang.crs.enums.ResourceStatus;
import com.zhaoyuyang.crs.enums.ResourceType;

/**
 * Static-inner-class singleton serializer for {@link CampusResource}.
 * Serializes resource objects to pipe-delimited strings and vice versa.
 */
public class CampusResourceSerializer implements Serializer<CampusResource> {

    private static class Holder {
        private static final CampusResourceSerializer INSTANCE = new CampusResourceSerializer();
    }

    /**
     * Returns the singleton instance of {@code CampusResourceSerializer}.
     *
     * @return the singleton CampusResourceSerializer
     */
    public static CampusResourceSerializer getInstance() {
        return Holder.INSTANCE;
    }

    private CampusResourceSerializer() {
    }

    /**
     * Serializes a {@link CampusResource} to a pipe-delimited string.
     * Fields: id|name|type|status|location|description
     *
     * @param obj the resource to serialize
     * @return the pipe-delimited string representation
     */
    @Override
    public String serialize(CampusResource obj) {
        return escape(String.valueOf(obj.getId())) + "|"
                + escape(obj.getName()) + "|"
                + escape(obj.getType().name()) + "|"
                + escape(obj.getStatus().name()) + "|"
                + escape(obj.getLocation()) + "|"
                + escape(obj.getDescription());
    }

    /**
     * Deserializes a pipe-delimited string into a {@link CampusResource}.
     *
     * @param line the pipe-delimited string to parse (must contain 6 fields)
     * @return the reconstructed resource entity
     * @throws IllegalArgumentException if the line does not contain 6 fields or fields are malformed
     */
    @Override
    public CampusResource deserialize(String line) {
        String[] parts = splitEscaped(line);
        if (parts.length < 6) {
            throw new IllegalArgumentException("Malformed data line: expected 6 fields, got " + parts.length);
        }
        int id = Integer.parseInt(unescape(parts[0]));
        String name = unescape(parts[1]);
        ResourceType type = ResourceType.valueOf(unescape(parts[2]).toUpperCase());
        ResourceStatus status = ResourceStatus.valueOf(unescape(parts[3]).toUpperCase());
        String location = unescape(parts[4]);
        String description = unescape(parts[5]);
        return new CampusResource(id, name, type, status, location, description);
    }
}