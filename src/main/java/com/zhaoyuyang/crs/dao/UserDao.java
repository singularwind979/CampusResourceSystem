package com.zhaoyuyang.crs.dao;

import com.zhaoyuyang.crs.entity.User;

import java.util.Optional;

/**
 * Data access contract for {@link User} entities.
 * Extends the generic {@link Dao} with user-specific convenience queries.
 * Implementations are produced by {@link DaoFactory} according to the configured
 * storage type, so service layers depend only on this abstraction.
 */
public interface UserDao extends Dao<User> {

    /**
     * Assigns the next user id and adds the user in one atomic step, so concurrent
     * registrations never produce duplicate user ids.
     *
     * @param entity the user to add; its userId is overwritten with the generated id
     */
    void addWithNextId(User entity);

    /**
     * Looks up a user by their username.
     *
     * @param username the username to search for
     * @return an {@link Optional} containing the matching user, or empty if not found
     */
    Optional<User> findByUsername(String username);

    /**
     * Checks whether a user with the given username exists.
     *
     * @param username the username to check
     * @return {@code true} if a user with that username exists
     */
    boolean existsByUsername(String username);
}