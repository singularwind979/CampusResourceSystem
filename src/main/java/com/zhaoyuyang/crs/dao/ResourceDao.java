package com.zhaoyuyang.crs.dao;

import com.zhaoyuyang.crs.entity.CampusResource;
import com.zhaoyuyang.crs.entity.ResourceStatus;
import com.zhaoyuyang.crs.util.CampusResourceSerializer;
import com.zhaoyuyang.crs.util.FileUtil;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Data access layer for CampusResource entities, implemented as an enum singleton.
 * Implements {@link Dao} for PK-based CRUD, plus status/name-based convenience queries.
 * No business validation or custom exception throwing.
 */
public enum ResourceDao implements Dao<CampusResource> {
    /** The singleton instance of the ResourceDao. */
    INSTANCE;

    private static final Path PATH = Paths.get("data/resource.txt");

    private static final List<CampusResource> campusResources =
            FileUtil.loadAllData(PATH, CampusResourceSerializer.INSTANCE);

    /* ---- PK-CRUD (Dao<CampusResource>) ---- */

    @Override
    public List<CampusResource> findAll() {
        return campusResources;
    }

    @Override
    public Optional<CampusResource> findById(int id) {
        return campusResources.stream()
                .filter(r -> Objects.equals(r.getId(), id))
                .findFirst();
    }

    @Override
    public boolean existsById(int id) {
        return findById(id).isPresent();
    }

    @Override
    public void add(CampusResource entity) {
        campusResources.add(entity);
    }

    @Override
    public void removeById(int id) {
        campusResources.removeIf(r -> r.getId() == id);
    }

    @Override
    public void saveAll() {
        FileUtil.saveAllData(PATH, campusResources, CampusResourceSerializer.INSTANCE);
    }

    @Override
    public int getMaxId() {
        return campusResources.stream()
                .map(CampusResource::getId)
                .max(Integer::compareTo)
                .orElse(0);
    }

    /* ---- Convenience queries ---- */

    public List<CampusResource> findByStatus(ResourceStatus status) {
        return campusResources.stream()
                .filter(r -> Objects.equals(r.getStatus(), status))
                .sorted(Comparator.comparing(CampusResource::getId))
                .collect(Collectors.toList());
    }

    public List<CampusResource> findByNameContaining(String keyword) {
        return campusResources.stream()
                .filter(r -> r.getName().toLowerCase().contains(keyword.toLowerCase()))
                .sorted(Comparator.comparing(CampusResource::getId))
                .collect(Collectors.toList());
    }

    public List<CampusResource> findByStatusAndNameContaining(ResourceStatus status, String keyword) {
        return campusResources.stream()
                .filter(r -> r.getStatus() == status
                        && r.getName().toLowerCase().contains(keyword.toLowerCase()))
                .sorted(Comparator.comparing(CampusResource::getId))
                .collect(Collectors.toList());
    }
}