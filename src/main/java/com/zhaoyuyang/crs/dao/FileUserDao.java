package com.zhaoyuyang.crs.dao;

import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.serializer.Serializer;
import com.zhaoyuyang.crs.serializer.UserSerializer;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

/**
 * File-backed implementation of {@link UserDao}, storing users as serialized
 * lines in {@code data/user.txt}. Implemented as a static-inner-class singleton.
 * No business validation or custom exception throwing.
 */
public class FileUserDao extends AbstractFileDao<User> implements UserDao {

    private static class Holder {
        private static final FileUserDao INSTANCE = new FileUserDao();
    }

    /**
     * Returns the singleton instance of {@code FileUserDao}.
     *
     * @return the singleton FileUserDao
     */
    public static FileUserDao getInstance() {
        return Holder.INSTANCE;
    }

    private static final Path PATH = Paths.get("data/user.txt");

    private FileUserDao() {
    }

    @Override
    protected Path path() {
        return PATH;
    }

    @Override
    protected Serializer<User> serializer() {
        return UserSerializer.getInstance();
    }

    @Override
    protected Integer idOf(User entity) {
        return entity.getUserId();
    }

    @Override
    public void addWithNextId(User entity) {
        synchronized (cache()) {
            entity.setUserId(nextId());
            add(entity);
        }
    }

    /* ---- Convenience queries ---- */

    @Override
    public Optional<User> findByUsername(String username) {
        synchronized (cache()) {
            return cache().stream()
                    .filter(u -> u.getUsername().equals(username))
                    .findFirst();
        }
    }

    @Override
    public boolean existsByUsername(String username) {
        return findByUsername(username).isPresent();
    }
}