package com.zhaoyuyang.crs.dao;

import java.util.List;
import java.util.Optional;

/**
 * Generic DAO contract for PK-based CRUD operations.
 * Every entity DAO provides these seven methods, plus entity-specific convenience queries.
 *
 * @param <T> entity type
 */
public interface Dao<T> {

    /**
     * Returns all entities.
     *
     * @return a list of all entities
     */
    List<T> findAll();

    /**
     * Finds an entity by its primary key.
     *
     * @param id the primary key of the entity to find
     * @return an optional containing the found entity, or empty if not found
     */
    Optional<T> findById(int id);

    /**
     * Checks whether an entity with the given primary key exists.
     *
     * @param id the primary key to check
     * @return {@code true} if the entity exists, {@code false} otherwise
     */
    boolean existsById(int id);

    /**
     * Adds a new entity.
     *
     * @param entity the new entity
     */
    void add(T entity);

    /**
     * Removes the entity with the given primary key.
     *
     * @param id the primary key of the entity to remove
     */
    void removeById(int id);

    /**
     * Persists all in-memory changes to storage.
     */
    void saveAll();

    /**
     * Returns the maximum primary key value, or 0 if empty.
     *
     * @return the maximum primary key value
     */
    int getMaxId();
}