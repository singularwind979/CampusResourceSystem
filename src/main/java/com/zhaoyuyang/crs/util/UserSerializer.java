package com.zhaoyuyang.crs.util;

import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.entity.UserRole;

import java.time.LocalDateTime;

/**
 * UserSerializer enum singleton for serializing and deserializing User objects to strings.
 */
public enum UserSerializer implements Serializer<User> {
    /** The singleton instance of the UserSerializer.*/
    INSTANCE;

    /**
     * Serialize the User object to a string format.
     * @param obj the object to serialize
     * @return the serialized string representation of the object
     */
    @Override
    public String serialize(User obj) {
        return obj.getUserId() + "|"
                + obj.getUsername() + "|"
                + obj.getPassword() + "|"
                + obj.getRole().name() + "|"
                + obj.getRegisterTime().toString();
    }

    /**
     * Deserialize the string representation of the User object.
     * @param line the serialized string representation of the object
     * @return the deserialized User object
     */
    @Override
    public User deserialize(String line) {
        String[] parts = line.split("\\|");
        int userId = Integer.parseInt(parts[0]);
        String username = parts[1];
        String password = parts[2];
        UserRole role = UserRole.valueOf(parts[3].toUpperCase());
        LocalDateTime registerTime = LocalDateTime.parse(parts[4]);
        return new User(userId, username, password, role, registerTime);
    }
}