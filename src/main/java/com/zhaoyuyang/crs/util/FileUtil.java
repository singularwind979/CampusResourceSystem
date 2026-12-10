package com.zhaoyuyang.crs.util;

import com.zhaoyuyang.crs.serializer.Serializer;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/**
 * FileUtil class provides utility methods for file operations.
 * It handles file I/O operations, such as reading and writing files.
 */
public final class FileUtil {
    /**
     * Private constructor to prevent instantiation.
     */
    private FileUtil() {
    }

    /**
     * Ensures the file exists.
     * If the file does not exist, it is created.
     *
     * @param filePath the path to the file to ensure
     */
    private static void ensureFileExists(Path filePath) {
        if (!Files.exists(filePath)) {
            try {
                Files.createDirectories(filePath.getParent());
                Files.createFile(filePath);
            } catch (IOException e) {
                System.err.println("Failed to create file: " + e.getMessage());
            }
        }
    }

    /**
     * Loads all the data from the file.
     *
     * @param filePath the path to the file to load from
     * @param serializer the serializer to use for deserialization
     * @return a list of T objects
     */
    public static <T> List<T> loadAllData(Path filePath, Serializer<T> serializer) {
        ensureFileExists(filePath);

        List<T> list = new ArrayList<>();

        // try-with-resources to ensure file is closed after reading
        try (BufferedReader reader = Files.newBufferedReader(filePath,
                StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    list.add(serializer.deserialize(line));
                } catch (Exception e) {
                    System.err.println("Skipped malformed data line: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to load data: " + e.getMessage());
        }

        return list;
    }

    /**
     * Saves all the data to the file.
     *
     * @param filePath the path to the file to save to
     * @param data the list of T objects to save
     * @param serializer the serializer to use for serialization
     */
    public static <T> void saveAllData(Path filePath, List<T> data, Serializer<T> serializer) {
        ensureFileExists(filePath);

        // try-with-resources to ensure file is closed after writing
        try (BufferedWriter writer = Files.newBufferedWriter(filePath,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING)) {
            for (T item : data) {
                writer.write(serializer.serialize(item));
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Failed to save data: " + e.getMessage());
        }
    }

    /**
     * Appends a single line to the end of the file without truncating existing content.
     * Used for append-only logs.
     *
     * @param filePath the path to the file to append to
     * @param line     the line content to write (a newline is appended automatically)
     */
    public static void appendLine(Path filePath, String line) {
        ensureFileExists(filePath);

        // try-with-resources to ensure file is closed after writing
        try (BufferedWriter writer = Files.newBufferedWriter(filePath,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Failed to append line: " + e.getMessage());
        }
    }
}