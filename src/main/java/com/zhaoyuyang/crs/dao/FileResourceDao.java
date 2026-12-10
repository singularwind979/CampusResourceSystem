package com.zhaoyuyang.crs.dao;

import com.zhaoyuyang.crs.entity.CampusResource;
import com.zhaoyuyang.crs.enums.ResourceStatus;
import com.zhaoyuyang.crs.serializer.CampusResourceSerializer;
import com.zhaoyuyang.crs.serializer.Serializer;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * File-backed implementation of {@link ResourceDao}, storing resources as
 * serialized lines in {@code data/resource.txt}. Implemented as a
 * static-inner-class singleton. No business validation or custom exception throwing.
 */
public class FileResourceDao extends AbstractFileDao<CampusResource> implements ResourceDao {

    private static class Holder {
        private static final FileResourceDao INSTANCE = new FileResourceDao();
    }

    /**
     * Returns the singleton instance of {@code FileResourceDao}.
     *
     * @return the singleton FileResourceDao
     */
    public static FileResourceDao getInstance() {
        return Holder.INSTANCE;
    }

    private static final Path PATH = Paths.get("data/resource.txt");

    private FileResourceDao() {
    }

    @Override
    protected Path path() {
        return PATH;
    }

    @Override
    protected Serializer<CampusResource> serializer() {
        return CampusResourceSerializer.getInstance();
    }

    @Override
    protected Integer idOf(CampusResource entity) {
        return entity.getId();
    }

    /* ---- Convenience queries ---- */

    @Override
    public List<CampusResource> findByStatus(ResourceStatus status) {
        synchronized (cache()) {
            return cache().stream()
                    .filter(r -> Objects.equals(r.getStatus(), status))
                    .sorted(Comparator.comparing(CampusResource::getId))
                    .collect(Collectors.toList());
        }
    }
}