package com.zhaoyuyang.crs.dao;

import com.zhaoyuyang.crs.entity.CampusResource;
import com.zhaoyuyang.crs.enums.ResourceStatus;

import java.util.List;

/**
 * Data access contract for {@link CampusResource} entities.
 * Extends the generic {@link Dao} with a status-based convenience query.
 * Implementations are produced by {@link DaoFactory} according to the configured
 * storage type, so service layers depend only on this abstraction.
 */
public interface ResourceDao extends Dao<CampusResource> {

    /**
     * Returns all resources with the given status, sorted by id ascending.
     *
     * @param status the resource status to filter by
     * @return a sorted list of matching resources
     */
    List<CampusResource> findByStatus(ResourceStatus status);
}