package com.zhaoyuyang.crs.dao;

import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.util.FileUtil;
import com.zhaoyuyang.crs.util.UserSerializer;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

/**
 * Data access layer for User entities, implemented as an enum singleton.
 * Implements {@link Dao} for PK-based CRUD, plus username-based convenience queries.
 * No business validation or custom exception throwing.
 */
public enum UserDao implements Dao<User> {
    /** The singleton instance of the UserDao. */
    INSTANCE;

    private static final Path PATH = Paths.get("data/user.txt");

    private static final List<User> users =
            FileUtil.loadAllData(PATH, UserSerializer.INSTANCE);

    /* ---- PK-CRUD (Dao<User>) ---- */

    @Override
    public List<User> findAll() {
        return users;
    }

    @Override
    public Optional<User> findById(int id) {
        return users.stream()
                .filter(u -> u.getUserId() == id)
                .findFirst();
    }

    @Override
    public boolean existsById(int id) {
        return findById(id).isPresent();
    }

    @Override
    public void add(User entity) {
        users.add(entity);
    }

    @Override
    public void removeById(int id) {
        users.removeIf(u -> u.getUserId() == id);
    }

    @Override
    public void saveAll() {
        FileUtil.saveAllData(PATH, users, UserSerializer.INSTANCE);
    }

    @Override
    public int getMaxId() {
        return users.stream()
                .mapToInt(User::getUserId)
                .max()
                .orElse(0);
    }

    /* ---- Convenience queries ---- */

    /**
     * Finds a user by username (natural key).
     * @param username the username to search for
     * @return Optional containing the matching User, or Optional.empty() if not found
     */
    public Optional<User> findByUsername(String username) {
        return users.stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst();
    }

    public boolean existsByUsername(String username) {
        return findByUsername(username).isPresent();
    }
}