package com.zhaoyuyang.crs.dao;

import com.zhaoyuyang.crs.serializer.Serializer;
import com.zhaoyuyang.crs.util.FileUtil;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Base class for file-backed {@link Dao} implementations. Keeps an in-memory
 * cache loaded from a serialized file at construction and flushes it wholesale
 * on {@link #saveAll()}. Subclasses supply the file path, serializer and a
 * primary-key extractor; all PK-CRUD operations are provided here.
 *
 * @param <T> the entity type managed by this DAO
 */
public abstract class AbstractFileDao<T> implements Dao<T> {

    private final List<T> cache;

    protected AbstractFileDao() {
        this.cache = FileUtil.loadAllData(path(), serializer());
    }

    /* ---- Hooks supplied by subclasses ---- */

    protected abstract Path path();

    protected abstract Serializer<T> serializer();

    protected abstract Integer idOf(T entity);

    protected final List<T> cache() {
        return cache;
    }

    /* ---- PK-CRUD (Dao<T>) ---- */

    @Override
    public List<T> findAll() {
        synchronized (cache) {
            return new ArrayList<>(cache);
        }
    }

    @Override
    public Optional<T> findById(int id) {
        synchronized (cache) {
            return cache.stream()
                    .filter(e -> Objects.equals(idOf(e), id))
                    .findFirst();
        }
    }

    @Override
    public boolean existsById(int id) {
        return findById(id).isPresent();
    }

    @Override
    public void add(T entity) {
        synchronized (cache) {
            cache.add(entity);
        }
    }

    @Override
    public void removeById(int id) {
        synchronized (cache) {
            cache.removeIf(e -> Objects.equals(idOf(e), id));
        }
    }

    @Override
    public void saveAll() {
        synchronized (cache) {
            FileUtil.saveAllData(path(), cache, serializer());
        }
    }

    @Override
    public int getMaxId() {
        synchronized (cache) {
            return cache.stream()
                    .map(this::idOf)
                    .filter(Objects::nonNull)
                    .max(Integer::compareTo)
                    .orElse(0);
        }
    }

    /**
     * Computes the next primary key (max id + 1) under the cache monitor, so
     * concurrent callers never observe a duplicate id.
     *
     * @return the next available primary key
     */
    protected int nextId() {
        synchronized (cache) {
            return getMaxId() + 1;
        }
    }
}