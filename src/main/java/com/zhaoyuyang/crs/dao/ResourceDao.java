package com.zhaoyuyang.crs.dao;

import com.zhaoyuyang.crs.entity.CampusResource;
import com.zhaoyuyang.crs.enums.ResourceStatus;
import com.zhaoyuyang.crs.serializer.CampusResourceSerializer;
import com.zhaoyuyang.crs.util.FileUtil;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Data access layer for CampusResource entities, implemented as a static-inner-class singleton.
 * Implements {@link Dao} for PK-based CRUD, plus status/name-based convenience queries.
 * No business validation or custom exception throwing.
 */
public class ResourceDao implements Dao<CampusResource> {

    private static class Holder {
        private static final ResourceDao INSTANCE = new ResourceDao();
    }

    /**
     * Returns the singleton instance of {@code ResourceDao}.
     *
     * @return the singleton ResourceDao
     */
    public static ResourceDao getInstance() {
        return Holder.INSTANCE;
    }

    private static final Path PATH = Paths.get("data/resource.txt");

    private final List<CampusResource> campusResources;

    private ResourceDao() {
        this.campusResources = FileUtil.loadAllData(PATH, CampusResourceSerializer.getInstance());
    }

    /* ---- PK-CRUD (Dao<CampusResource>) ---- */

    /**
     * Returns all campus resources currently in the system.
     *
     * @return a snapshot copy of all resources
     */
    @Override
    public List<CampusResource> findAll() {
        synchronized (campusResources) {
            return new ArrayList<>(campusResources);
        }
    }

    /**
     * Finds a resource by its unique id.
     *
     * @param id the primary key of the resource to find
     * @return an {@link Optional} containing the matching resource, or empty if not found
     */
    @Override
    public Optional<CampusResource> findById(int id) {
        synchronized (campusResources) {
            return campusResources.stream()
                    .filter(r -> Objects.equals(r.getId(), id))
                    .findFirst();
        }
    }

    /**
     * Checks whether a resource with the given id exists.
     *
     * @param id the primary key to check
     * @return {@code true} if a resource with that id exists
     */
    @Override
    public boolean existsById(int id) {
        return findById(id).isPresent();
    }

    /**
     * Adds a new resource to the in-memory list. Changes are persisted when {@link #saveAll()} is called.
     *
     * @param entity the resource to add
     */
    @Override
    public void add(CampusResource entity) {
        synchronized (campusResources) {
            campusResources.add(entity);
        }
    }

    /**
     * Removes the resource with the given id from the in-memory list. Changes are persisted when {@link #saveAll()} is called.
     *
     * @param id the primary key of the resource to remove
     */
    @Override
    public void removeById(int id) {
        synchronized (campusResources) {
            campusResources.removeIf(r -> r.getId() == id);
        }
    }

    /**
     * Persists the current in-memory resource list to the data file.
     */
    @Override
    public void saveAll() {
        synchronized (campusResources) {
            FileUtil.saveAllData(PATH, campusResources, CampusResourceSerializer.getInstance());
        }
    }

    /**
     * Returns the maximum resource id currently in use.
     *
     * @return the maximum resource id, or 0 if no resources exist
     */
    @Override
    public int getMaxId() {
        synchronized (campusResources) {
            return campusResources.stream()
                    .map(CampusResource::getId)
                    .max(Integer::compareTo)
                    .orElse(0);
        }
    }

    /* ---- Convenience queries ---- */

    /**
     * Returns all resources with the given status, sorted by id ascending.
     *
     * @param status the resource status to filter by
     * @return a sorted list of matching resources
     */
    public List<CampusResource> findByStatus(ResourceStatus status) {
        synchronized (campusResources) {
            return campusResources.stream()
                    .filter(r -> Objects.equals(r.getStatus(), status))
                    .sorted(Comparator.comparing(CampusResource::getId))
                    .collect(Collectors.toList());
        }
    }

}