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

    /** Returns all entities. */
    List<T> findAll();

    /** Finds an entity by its primary key. */
    Optional<T> findById(int id);

    /** Checks whether an entity with the given primary key exists. */
    boolean existsById(int id);

    /** Adds a new entity. */
    void add(T entity);

    /** Removes the entity with the given primary key. */
    void removeById(int id);

    /** Persists all in-memory changes to storage. */
    void saveAll();

    /** Returns the maximum primary key value, or 0 if empty. */
    int getMaxId();
}