package com.zhaoyuyang.crs.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Loads {@code application.properties} once at class-load time and exposes raw
 * property lookups. A missing file or read error falls back to empty defaults
 * so callers never crash on configuration problems.
 */
public final class ConfigUtil {

    public static final String CONFIG_PATH = "application.properties";

    public static final String STORAGE_TYPE_KEY = "storageType";
    public static final String VIEW_TYPE_KEY = "viewType";
    public static final String DB_URL_KEY = "db.url";
    public static final String DB_USERNAME_KEY = "db.username";
    public static final String DB_PASSWORD_KEY = "db.password";

    private static final Properties PROPERTIES = load();

    private ConfigUtil() {
    }

    private static Properties load() {
        Properties props = new Properties();
        Path path = Paths.get(CONFIG_PATH);
        if (!Files.exists(path)) {
            System.err.println("Failed to load " + CONFIG_PATH + ": file not found; using empty defaults");
            return props;
        }
        try (InputStream in = Files.newInputStream(path)) {
            props.load(in);
        } catch (IOException e) {
            System.err.println("Failed to load " + CONFIG_PATH + ": " + e.getMessage()
                    + "; using empty defaults");
        }
        return props;
    }

    /**
     * Reads a raw configuration property by key, or {@code null} if absent.
     *
     * @param key the property key
     * @return the property value, or {@code null}
     */
    public static String getProperty(String key) {
        return PROPERTIES.getProperty(key);
    }

    /**
     * Reads a configuration property by key, returning the supplied default when
     * the key is absent.
     *
     * @param key          the property key
     * @param defaultValue the value to return when the key is absent
     * @return the property value, or {@code defaultValue}
     */
    public static String getProperty(String key, String defaultValue) {
        return PROPERTIES.getProperty(key, defaultValue);
    }
}