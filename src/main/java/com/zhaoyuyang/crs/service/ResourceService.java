package com.zhaoyuyang.crs.service;

import com.zhaoyuyang.crs.common.OperationLog;
import com.zhaoyuyang.crs.dao.DaoFactory;
import com.zhaoyuyang.crs.dao.ReserveRecordDao;
import com.zhaoyuyang.crs.dao.ResourceDao;
import com.zhaoyuyang.crs.entity.CampusResource;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.enums.ResourceStatus;
import com.zhaoyuyang.crs.exception.*;
import com.zhaoyuyang.crs.util.ValidationUtil;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Business service layer for campus resource operations.
 * Applies business validation and permission checks,
 * delegates persistence to {@link ResourceDao}.
 */
public class ResourceService {

    private static class Holder {
        private static final ResourceService INSTANCE = new ResourceService();
    }

    /**
     * Returns the singleton instance of {@code ResourceService}.
     *
     * @return the singleton ResourceService
     */
    public static ResourceService getInstance() {
        return Holder.INSTANCE;
    }

    private ResourceService() {
    }

    private final ResourceDao resourceDao = DaoFactory.getResourceDao();
    private final ReserveRecordDao reserveRecordDao = DaoFactory.getReserveRecordDao();

    /**
     * Validates whether a resource name is non-null and non-empty.
     *
     * @param name the resource name to validate
     * @return {@code true} if the name is valid
     */
    public static boolean isValidResourceName(String name) {
        return name != null && !name.isEmpty();
    }

    /**
     * Validates whether a resource location is non-null and non-empty.
     *
     * @param location the resource location to validate
     * @return {@code true} if the location is valid
     */
    public static boolean isValidResourceLocation(String location) {
        return location != null && !location.isEmpty();
    }

    /**
     * Validates whether a resource description is non-null and non-empty.
     *
     * @param description the resource description to validate
     * @return {@code true} if the description is valid
     */
    public static boolean isValidResourceDescription(String description) {
        return description != null && !description.isEmpty();
    }

    /**
     * Looks up a resource by its id.
     *
     * @param id the resource id to search for
     * @return the matching resource
     * @throws ResourceNotFoundException if no resource with that id exists
     */
    public CampusResource findResourceById(int id) {
        return resourceDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource id " + id + " not found"));
    }

    /**
     * Returns every resource in the system (admin-only).
     *
     * @param user the requesting admin
     * @return a sorted list of all resources
     * @throws PermissionDeniedException if the user is not an admin
     */
    public List<CampusResource> getAllResources(User user) {
        UserService.requireAdmin(user);
        return resourceDao.findAll().stream()
                .sorted(Comparator.comparing(CampusResource::getId))
                .collect(Collectors.toList());
    }

    /**
     * Returns all resources with the given status.
     *
     * @param status the status to filter by
     * @return a list of matching resources
     */
    public List<CampusResource> getAllResourcesByStatus(ResourceStatus status) {
        return resourceDao.findByStatus(status);
    }

    /**
     * Adds a new resource to the system (admin-only). The resource status
     * is automatically set to {@link ResourceStatus#AVAILABLE}.
     *
     * @param user        the requesting admin
     * @param newResource the resource to add
     * @throws PermissionDeniedException if the user is not an admin
     * @throws ParameterEmptyException    if any required field is blank or null
     * @throws ResourceAlreadyExistsException if a resource with the same id already exists
     */
    @OperationLog("Add campus resource")
    public void addResource(User user, CampusResource newResource) {
        ValidationUtil.requireNonNull(user, "User");
        ValidationUtil.requireNonNull(newResource, "Resource");
        ValidationUtil.requireNonNull(newResource.getType(), "Resource type");
        ValidationUtil.requireNonBlank(newResource.getName(), "Resource name");
        ValidationUtil.requireNonBlank(newResource.getLocation(), "Resource location");
        UserService.requireAdmin(user);
        if (resourceDao.existsById(newResource.getId())) {
            throw new ResourceAlreadyExistsException("Resource id " + newResource.getId() + " already exists");
        }
        newResource.setStatus(ResourceStatus.AVAILABLE);
        resourceDao.add(newResource);
        resourceDao.saveAll();
    }

    /**
     * Persists mutations to an existing resource (admin-only).
     * Callers mutate the resource object before invoking this method.
     *
     * @param user     the requesting admin
     * @param resource the modified resource (must already exist)
     * @throws PermissionDeniedException   if the user is not an admin
     * @throws ParameterEmptyException      if user or resource is null
     * @throws ResourceNotFoundException   if the resource does not exist
     */
    @OperationLog("Update campus resource")
    public void updateResource(User user, CampusResource resource) {
        ValidationUtil.requireNonNull(user, "User");
        ValidationUtil.requireNonNull(resource, "Resource");
        UserService.requireAdmin(user);
        findResourceById(resource.getId());
        resourceDao.saveAll();
    }

    /**
     * Deletes a resource by id (admin-only). Blocks deletion if the resource
     * has any {@link ResourceStatus#OCCUPIED} status or active PASS reservations.
     *
     * @param user the requesting admin
     * @param id   the resource id to delete
     * @throws PermissionDeniedException if the user is not an admin
     * @throws ResourceNotFoundException if the resource does not exist
     * @throws ResourceOccupiedException if the resource is occupied or has PASS reservations
     */
    @OperationLog("Delete campus resource")
    public void deleteResource(User user, int id) {
        ValidationUtil.requireNonNull(user, "User");
        UserService.requireAdmin(user);
        findResourceById(id);
        if (reserveRecordDao.hasPassReservation(id)) {
            throw new ResourceOccupiedException("Resource id " + id + " has active PASS reservations, cannot delete");
        }
        CampusResource resource = findResourceById(id);
        if (resource.getStatus() == ResourceStatus.OCCUPIED) {
            throw new ResourceOccupiedException("Resource id " + id + " is occupied");
        }
        resourceDao.removeById(id);
        resourceDao.saveAll();
    }

    /**
     * Marks a resource as {@link ResourceStatus#OCCUPIED}.
     * Called when a reservation is approved.
     *
     * @param resourceId the resource id to occupy
     * @throws ResourceNotFoundException if the resource does not exist
     * @throws ResourceOccupiedException if the resource is not currently AVAILABLE
     */
    public void occupy(int resourceId) {
        CampusResource resource = findResourceById(resourceId);
        if (resource.getStatus() != ResourceStatus.AVAILABLE) {
            throw new ResourceOccupiedException("Resource " + resourceId
                    + " is not AVAILABLE, cannot occupy (current: " + resource.getStatus() + ")");
        }
        resource.setStatus(ResourceStatus.OCCUPIED);
        resourceDao.saveAll();
    }

    /**
     * Marks a resource as {@link ResourceStatus#AVAILABLE}.
     * Called when a PASS reservation is canceled.
     *
     * @param resourceId the resource id to release
     * @throws ResourceNotFoundException if the resource does not exist
     * @throws InvalidStatusException  if the resource is not currently OCCUPIED
     */
    public void release(int resourceId) {
        CampusResource resource = findResourceById(resourceId);
        if (resource.getStatus() != ResourceStatus.OCCUPIED) {
            throw new InvalidStatusException("Resource " + resourceId
                    + " is not OCCUPIED, cannot release (current: " + resource.getStatus() + ")");
        }
        resource.setStatus(ResourceStatus.AVAILABLE);
        resourceDao.saveAll();
    }
}