package com.zhaoyuyang.crs.serializer;

/**
 * Serializer interface for serializing and deserializing strings.
 *
 * @param <T> the type of the object to serialized and deserialized
 */
public interface Serializer<T> {
    /**
     * Serialize the object to a string format.
     *
     * @param obj the object to serialize
     * @return the serialized string representation of the object
     */
    String serialize(T obj);

    /**
     * Deserialize the string format to the object.
     *
     * @param line the serialized string representation of the object
     * @return the deserialized object
     */
    T deserialize(String line);
}