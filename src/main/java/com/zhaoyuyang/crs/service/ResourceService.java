package com.zhaoyuyang.crs.service;

import com.zhaoyuyang.crs.dao.DaoFactory;
import com.zhaoyuyang.crs.dao.ReserveDao;
import com.zhaoyuyang.crs.dao.ResourceDao;
import com.zhaoyuyang.crs.entity.CampusResource;
import com.zhaoyuyang.crs.entity.ResourceStatus;
import com.zhaoyuyang.crs.entity.Result;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.exception.*;
import com.zhaoyuyang.crs.util.ValidationUtil;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Business service layer for campus resource operations.
 * Applies business validation and permission checks, delegates persistence
 * to the resource DAO, and returns unified {@link Result} outcomes.
 * Implemented as an enum singleton to guarantee global uniqueness.
 */
public enum ResourceService {

    /** The singleton instance of the ResourceService. */
    INSTANCE;

    private final ResourceDao resourceDao = DaoFactory.getResourceDao();
    private final ReserveDao reserveDao = DaoFactory.getReserveRecordDao();

    public static boolean isValidResourceName(String name) {
        return name != null && !name.isEmpty();
    }

    public static boolean isValidResourceLocation(String location) {
        return location != null && !location.isEmpty();
    }

    public static boolean isValidResourceDescription(String description) {
        return description != null && !description.isEmpty();
    }

    public int getMaxId() {
        return resourceDao.getMaxId();
    }

    /**
     * Looks up a resource by id.
     * @param id the resource id to search for
     * @return Result containing the CampusResource, or Result.fail if not found
     */
    public Result<CampusResource> findResourceById(int id) {
        return resourceDao.findById(id)
                .map(Result::success)
                .orElseGet(() -> Result.fail("Resource id " + id + " not found"));
    }

    /**
     * Returns a defensive copy of every resource (admin-only).
     * @param user the requesting user
     * @return Result containing the list of all resources
     * @throws PermissionDeniedException if the user is not an admin
     */
    public Result<List<CampusResource>> getAllResources(User user) {
        UserService.requireAdmin(user);
        return Result.success(resourceDao.findAll().stream()
                .sorted(Comparator.comparing(CampusResource::getId))
                .collect(Collectors.toList()));
    }

    /**
     * Returns all resources matching the given status.
     * Students use this to see only AVAILABLE resources.
     * @param status the status to filter by
     * @return Result containing a list of matching resources
     */
    public Result<List<CampusResource>> getAllResourcesByStatus(ResourceStatus status) {
        return Result.success(resourceDao.findByStatus(status));
    }

    /**
     * Adds a new resource and persists the updated list to disk.
     * @param user       the requesting user (must be admin)
     * @param newResource the resource to add (id, name, type, location must be set)
     * @return Result indicating success
     * @throws PermissionDeniedException    if the user is not an admin
     * @throws ParameterEmptyException      if user or newResource is null, or required fields are null/blank
     * @throws ResourceAlreadyExistsException if a resource with the same id already exists
     */
    public Result<Void> addResource(User user, CampusResource newResource) {
        ValidationUtil.requireNonNull(user, "User");
        ValidationUtil.requireNonNull(newResource, "Resource");
        ValidationUtil.requireNonNull(newResource.getType(), "Resource type");
        ValidationUtil.requireNonBlank(newResource.getName(), "Resource name");
        ValidationUtil.requireNonBlank(newResource.getLocation(), "Resource location");
        UserService.requireAdmin(user);
        requireResourceNotExists(newResource.getId());
        newResource.setStatus(ResourceStatus.AVAILABLE);
        resourceDao.add(newResource);
        resourceDao.saveAll();
        return Result.success("Resource added successfully");
    }

    /**
     * Validates and persists a resource that was mutated by the caller.
     * @param user     the requesting user (must be admin)
     * @param resource the mutated resource (must exist in the list)
     * @return Result indicating success
     * @throws PermissionDeniedException if the user is not an admin
     * @throws ParameterEmptyException   if user or resource is null
     * @throws ResourceNotFoundException if no resource with the given id exists
     */
    public Result<Void> updateResource(User user, CampusResource resource) {
        ValidationUtil.requireNonNull(user, "User");
        ValidationUtil.requireNonNull(resource, "Resource");
        UserService.requireAdmin(user);
        requireResourceExists(resource.getId());
        resourceDao.saveAll();
        return Result.success("Resource updated successfully");
    }

    /**
     * Removes a resource by id and persists the updated list to disk.
     * @param user the requesting user (must be admin)
     * @param id   the id of the resource to delete
     * @return Result indicating success
     * @throws PermissionDeniedException if the user is not an admin
     * @throws ParameterEmptyException   if user is null
     * @throws ResourceNotFoundException if no resource with the given id exists
     */
    public Result<Void> deleteResource(User user, int id) {
        ValidationUtil.requireNonNull(user, "User");
        UserService.requireAdmin(user);
        requireResourceExists(id);
        requireNoPassReservation(id);
        requireResourceNotOccupied(id);
        resourceDao.removeById(id);
        resourceDao.saveAll();
        return Result.success("Resource deleted successfully");
    }

    private void requireResourceExists(int id) {
        if (!resourceDao.existsById(id)) {
            throw new ResourceNotFoundException("Resource id " + id + " not found");
        }
    }

    private void requireResourceNotExists(int id) {
        if (resourceDao.existsById(id)) {
            throw new ResourceAlreadyExistsException("Resource id " + id + " already exists");
        }
    }

    private void requireResourceNotOccupied(int id) {
        resourceDao.findById(id).ifPresent(r -> {
            if (r.getStatus() == ResourceStatus.OCCUPIED) {
                throw new ResourceOccupiedException("Resource id " + id + " is occupied");
            }
        });
    }

    private void requireNoPassReservation(int id) {
        if (reserveDao.hasPassReservation(id)) {
            throw new ResourceOccupiedException("Resource id " + id + " has active PASS reservations, cannot delete");
        }
    }

    /**
     * Searches resources whose name contains the given keyword (case-insensitive),
     * sorted by id ascending.
     * @param keyword the search keyword
     * @return Result containing the matched resources
     */
    public Result<List<CampusResource>> searchResourcesByName(String keyword) {
        return Result.success(resourceDao.findByNameContaining(keyword));
    }

    /**
     * Searches available resources whose name contains the given keyword (case-insensitive),
     * sorted by id ascending. Applies combined filtering on both status and name.
     * @param keyword the search keyword
     * @return Result containing the matched available resources
     */
    public Result<List<CampusResource>> searchAvailableResourcesByName(String keyword) {
        return Result.success(resourceDao.findByStatusAndNameContaining(ResourceStatus.AVAILABLE, keyword));
    }

    /**
     * Occupies the given resource (AVAILABLE -> OCCUPIED).
     * Intended to be called from {@code ReserveService} after admin approval.
     *
     * @param resourceId id of the resource to occupy
     * @throws ResourceOccupiedException if the resource does not exist or is not AVAILABLE
     */
    public void occupy(int resourceId) {
        Result<CampusResource> res = findResourceById(resourceId);
        if (!res.isSuccess()) {
            throw new ResourceOccupiedException(res.getMessage());
        }
        CampusResource resource = res.getData();
        if (resource.getStatus() != ResourceStatus.AVAILABLE) {
            throw new ResourceOccupiedException("Resource " + resourceId
                    + " is not AVAILABLE, cannot occupy (current: " + resource.getStatus() + ")");
        }
        resource.setStatus(ResourceStatus.OCCUPIED);
        resourceDao.saveAll();
    }

    /**
     * Releases the given resource (OCCUPIED -> AVAILABLE).
     * Intended to be called from {@code ReserveService} when a PASS reservation is cancelled.
     *
     * @param resourceId id of the resource to release
     * @throws InvalidStatusException if the resource does not exist or is not OCCUPIED
     */
    public void release(int resourceId) {
        Result<CampusResource> res = findResourceById(resourceId);
        if (!res.isSuccess()) {
            throw new InvalidStatusException(res.getMessage());
        }
        CampusResource resource = res.getData();
        if (resource.getStatus() != ResourceStatus.OCCUPIED) {
            throw new InvalidStatusException("Resource " + resourceId
                    + " is not OCCUPIED, cannot release (current: " + resource.getStatus() + ")");
        }
        resource.setStatus(ResourceStatus.AVAILABLE);
        resourceDao.saveAll();
    }

    /**
     * Persists the current list of resources to disk.
     * Exposed for cross-service resource state changes that bypass occupy/release.
     */
    public void persistResources() {
        resourceDao.saveAll();
    }
}