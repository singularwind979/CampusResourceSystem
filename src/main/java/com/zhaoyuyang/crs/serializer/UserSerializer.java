package com.zhaoyuyang.crs.serializer;

import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.enums.UserRole;

import java.time.LocalDateTime;

/**
 * Static-inner-class singleton serializer for {@link User}.
 * Serializes User objects to pipe-delimited strings and vice versa.
 */
public class UserSerializer implements Serializer<User> {

    private static class Holder {
        private static final UserSerializer INSTANCE = new UserSerializer();
    }

    /**
     * Returns the singleton instance of {@code UserSerializer}.
     *
     * @return the singleton UserSerializer
     */
    public static UserSerializer getInstance() {
        return Holder.INSTANCE;
    }

    private UserSerializer() {
    }

    /**
     * Serializes a {@link User} to a pipe-delimited string.
     * Fields: userId|username|password|role|registerTime
     *
     * @param obj the user to serialize
     * @return the pipe-delimited string representation
     */
    @Override
    public String serialize(User obj) {
        return escape(String.valueOf(obj.getUserId())) + "|"
                + escape(obj.getUsername()) + "|"
                + escape(obj.getPassword()) + "|"
                + escape(obj.getRole().name()) + "|"
                + escape(obj.getRegisterTime().toString());
    }

    /**
     * Deserializes a pipe-delimited string into a {@link User}.
     *
     * @param line the pipe-delimited string to parse
     * @return the reconstructed user entity
     * @throws NumberFormatException if the userId field is not a valid integer
     */
    @Override
    public User deserialize(String line) {
        String[] parts = splitEscaped(line);
        int userId = Integer.parseInt(unescape(parts[0]));
        String username = unescape(parts[1]);
        String password = unescape(parts[2]);
        UserRole role = UserRole.valueOf(unescape(parts[3]).toUpperCase());
        LocalDateTime registerTime = LocalDateTime.parse(unescape(parts[4]));
        return new User(userId, username, password, role, registerTime);
    }
}