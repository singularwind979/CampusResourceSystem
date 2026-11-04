package com.zhaoyuyang.crs.manager;

import com.zhaoyuyang.crs.entity.CampusResource;
import com.zhaoyuyang.crs.entity.ResourceStatus;
import com.zhaoyuyang.crs.entity.Result;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.exception.*;
import com.zhaoyuyang.crs.util.CampusResourceSerializer;
import com.zhaoyuyang.crs.util.FileUtil;
import com.zhaoyuyang.crs.util.ValidationUtil;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public final class ResourceManager {

    private ResourceManager() {
    }

    private static final Path RESOURCE_PATH = Paths.get("data/resource.txt");

    private static final List<CampusResource> campusResources = FileUtil.loadAllData(RESOURCE_PATH, CampusResourceSerializer.INSTANCE);

    public static boolean isValidResourceName(String name) {
        return name != null && !name.isEmpty();
    }

    public static boolean isValidResourceLocation(String location) {
        return location != null && !location.isEmpty();
    }

    public static boolean isValidResourceDescription(String description) {
        return description != null && !description.isEmpty();
    }

    public static int getMaxId() {
        return campusResources.stream()
                .map(CampusResource::getId)
                .max(Integer::compareTo)
                .orElse(0);
    }

    /**
     * Looks up a resource by id.
     * @param id the resource id to search for
     * @return Result containing the CampusResource, or Result.fail if not found
     */
public static Result<CampusResource> findResourceById(int id) {
        return campusResources.stream()
                .filter(r -> Objects.equals(r.getId(), id))
                .findFirst()
                .map(Result::success)
                .orElseGet(() -> Result.fail("Resource id " + id + " not found"));
    }

    /**
     * Returns a defensive copy of every resource (admin-only).
     * @param user the requesting user
     * @return Result containing the list of all resources
     * @throws PermissionDeniedException if the user is not an admin
     */
    public static Result<List<CampusResource>> getAllResources(User user) {
        requireAdmin(user);
        return Result.success(campusResources.stream()
                .sorted(Comparator.comparing(CampusResource::getId))
                .collect(Collectors.toList()));
    }

    /**
     * Returns all resources matching the given status.
     * Students use this to see only AVAILABLE resources.
     * @param status the status to filter by
     * @return Result containing a list of matching resources
     */
    public static Result<List<CampusResource>> getAllResourcesByStatus(ResourceStatus status) {
        return Result.success(campusResources.stream()
                .filter(r -> Objects.equals(r.getStatus(), status))
                .sorted(Comparator.comparing(CampusResource::getId))
                .collect(Collectors.toList()));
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
    public static Result<Void> addResource(User user, CampusResource newResource) {
        requireNonNull(user, "User");
        requireNonNull(newResource, "Resource");
        requireNonNull(newResource.getType(), "Resource type");
        requireNonBlank(newResource.getName(), "Resource name");
        requireNonBlank(newResource.getLocation(), "Resource location");
        requireAdmin(user);
        requireResourceNotExists(newResource.getId());
        newResource.setStatus(ResourceStatus.AVAILABLE);
        campusResources.add(newResource);
        persistResource();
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
    public static Result<Void> updateResource(User user, CampusResource resource) {
        requireNonNull(user, "User");
        requireNonNull(resource, "Resource");
        requireAdmin(user);
        requireResourceExists(resource.getId());
        persistResource();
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
    public static Result<Void> deleteResource(User user, int id) {
        requireNonNull(user, "User");
        requireAdmin(user);
        requireResourceExists(id);
        requireNoPassReservation(id);
        requireResourceNotOccupied(id);
        campusResources.removeIf(r -> r.getId() == id);
        persistResource();
        return Result.success("Resource deleted successfully");
    }

    private static void requireAdmin(User user) {
        if (!UserManager.isAdmin(user)) {
            throw new PermissionDeniedException("Only admins can perform this operation");
        }
    }

    private static void requireResourceExists(int id) {
        if (findResourceById(id).isFail()) {
            throw new ResourceNotFoundException("Resource id " + id + " not found");
        }
    }

    private static void requireResourceNotExists(int id) {
        if (findResourceById(id).isSuccess()) {
            throw new ResourceAlreadyExistsException("Resource id " + id + " already exists");
        }
    }

    private static void requireResourceNotOccupied(int id) {
        if (findResourceById(id).getData().getStatus() == ResourceStatus.OCCUPIED) {
            throw new ResourceOccupiedException("Resource id " + id + " is occupied");
        }
    }

    private static void requireNoPassReservation(int id) {
        if (ReserveManager.hasPassReservation(id)) {
            throw new ResourceOccupiedException("Resource id " + id + " has active PASS reservations, cannot delete");
        }
    }

    private static void requireNonNull(Object obj, String fieldName) {
        ValidationUtil.requireNonNull(obj, fieldName);
    }

    private static void requireNonBlank(String value, String fieldName) {
        ValidationUtil.requireNonBlank(value, fieldName);
    }

/**
     * Searches resources whose name contains the given keyword (case-insensitive),
     * sorted by id ascending.
     * @param keyword the search keyword
     * @return Result containing the matched resources
     */
    public static Result<List<CampusResource>> searchResourcesByName(String keyword) {
        return Result.success(campusResources.stream()
                .filter(r -> r.getName().toLowerCase().contains(keyword.toLowerCase()))
                .sorted(Comparator.comparing(CampusResource::getId))
                .collect(Collectors.toList()));
    }

    /**
     * Searches available resources whose name contains the given keyword (case-insensitive),
     * sorted by id ascending. Applies combined filtering on both status and name.
     * @param keyword the search keyword
     * @return Result containing the matched available resources
     */
    public static Result<List<CampusResource>> searchAvailableResourcesByName(String keyword) {
        return Result.success(campusResources.stream()
                .filter(r -> r.getStatus() == ResourceStatus.AVAILABLE
                        && r.getName().toLowerCase().contains(keyword.toLowerCase()))
                .sorted(Comparator.comparing(CampusResource::getId))
                .collect(Collectors.toList()));
    }

    /**
     * Persists the current list of resources to disk.
     */
static void persistResource() {
        FileUtil.saveAllData(RESOURCE_PATH, campusResources, CampusResourceSerializer.INSTANCE);
    }
}