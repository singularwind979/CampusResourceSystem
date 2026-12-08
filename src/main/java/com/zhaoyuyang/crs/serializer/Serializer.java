package com.zhaoyuyang.crs.serializer;

import java.util.ArrayList;
import java.util.List;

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

    /**
     * Escapes special characters in a field value so it can be safely embedded
     * in a pipe-delimited line. Escapes backslash, pipe, newline and carriage return.
     *
     * @param s the raw field value
     * @return the escaped value; empty string when {@code s} is null
     */
    default String escape(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '\\':
                    sb.append("\\\\");
                    break;
                case '|':
                    sb.append("\\|");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                default:
                    sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * Reverses {@link #escape(String)}, restoring the original field value.
     * Idempotent on plain text with no backslash, so legacy data files written
     * without escaping can still be read.
     *
     * @param s the escaped value
     * @return the original value; empty string when {@code s} is null
     */
    default String unescape(String s) {
        if (s == null) {
            return "";
        }
        if (s.indexOf('\\') < 0) {
            return s;
        }
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char next = s.charAt(i + 1);
                switch (next) {
                    case '\\':
                        sb.append('\\');
                        i++;
                        break;
                    case '|':
                        sb.append('|');
                        i++;
                        break;
                    case 'n':
                        sb.append('\n');
                        i++;
                        break;
                    case 'r':
                        sb.append('\r');
                        i++;
                        break;
                    default:
                        sb.append(c);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * Splits a pipe-delimited line only on unescaped pipe characters, preserving
     * trailing empty fields (equivalent to {@code split("\\|", -1)}).
     *
     * @param line the line to split
     * @return the array of escaped field values (caller must {@link #unescape(String)} each)
     */
    default String[] splitEscaped(String line) {
        if (line == null) {
            return new String[0];
        }
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\\' && i + 1 < line.length()) {
                current.append(c).append(line.charAt(i + 1));
                i++;
            } else if (c == '|') {
                parts.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        parts.add(current.toString());
        return parts.toArray(new String[0]);
    }
}