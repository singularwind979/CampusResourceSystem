package com.zhaoyuyang.crs.dao;

import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.util.FileUtil;
import com.zhaoyuyang.crs.serializer.UserSerializer;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data access layer for User entities, implemented as a static-inner-class singleton.
 * Implements {@link Dao} for PK-based CRUD, plus username-based convenience queries.
 * No business validation or custom exception throwing.
 */
public class UserDao implements Dao<User> {

    private static class Holder {
        private static final UserDao INSTANCE = new UserDao();
    }

    /**
     * Returns the singleton instance of {@code UserDao}.
     *
     * @return the singleton UserDao
     */
    public static UserDao getInstance() {
        return Holder.INSTANCE;
    }

    private static final Path PATH = Paths.get("data/user.txt");

    private final List<User> users;

    private UserDao() {
        this.users = FileUtil.loadAllData(PATH, UserSerializer.getInstance());
    }

    /* ---- PK-CRUD (Dao<User>) ---- */

    /**
     * Returns all users currently in the system.
     *
     * @return a snapshot copy of all users
     */
    @Override
    public List<User> findAll() {
        synchronized (users) {
            return new ArrayList<>(users);
        }
    }

    /**
     * Finds a user by their unique user id.
     *
     * @param id the primary key of the user to find
     * @return an {@link Optional} containing the matching user, or empty if not found
     */
    @Override
    public Optional<User> findById(int id) {
        synchronized (users) {
            return users.stream()
                    .filter(u -> u.getUserId() == id)
                    .findFirst();
        }
    }

    /**
     * Checks whether a user with the given id exists.
     *
     * @param id the primary key to check
     * @return {@code true} if a user with that id exists
     */
    @Override
    public boolean existsById(int id) {
        return findById(id).isPresent();
    }

    /**
     * Adds a new user to the in-memory list. Changes are persisted when {@link #saveAll()} is called.
     *
     * @param entity the user to add
     */
    @Override
    public void add(User entity) {
        synchronized (users) {
            users.add(entity);
        }
    }

    /**
     * Removes the user with the given id from the in-memory list. Changes are persisted when {@link #saveAll()} is called.
     *
     * @param id the primary key of the user to remove
     */
    @Override
    public void removeById(int id) {
        synchronized (users) {
            users.removeIf(u -> u.getUserId() == id);
        }
    }

    /**
     * Persists the current in-memory user list to the data file.
     */
    @Override
    public void saveAll() {
        synchronized (users) {
            FileUtil.saveAllData(PATH, users, UserSerializer.getInstance());
        }
    }

    /**
     * Returns the maximum user id currently in use.
     *
     * @return the maximum user id, or 0 if no users exist
     */
    @Override
    public int getMaxId() {
        synchronized (users) {
            return users.stream()
                    .mapToInt(User::getUserId)
                    .max()
                    .orElse(0);
        }
    }

    /**
     * Assigns the next user id and adds the user in one atomic step, so concurrent
     * registrations never produce duplicate user ids.
     *
     * @param entity the user to add; its userId is overwritten with the generated id
     */
    public void addWithNextId(User entity) {
        synchronized (users) {
            entity.setUserId(getMaxId() + 1);
            users.add(entity);
        }
    }

    /* ---- Convenience queries ---- */

    /**
     * Looks up a user by their username.
     *
     * @param username the username to search for
     * @return an {@link Optional} containing the matching user, or empty if not found
     */
    public Optional<User> findByUsername(String username) {
        synchronized (users) {
            return users.stream()
                    .filter(u -> u.getUsername().equals(username))
                    .findFirst();
        }
    }

    /**
     * Checks whether a user with the given username exists.
     *
     * @param username the username to check
     * @return {@code true} if a user with that username exists
     */
    public boolean existsByUsername(String username) {
        return findByUsername(username).isPresent();
    }
}