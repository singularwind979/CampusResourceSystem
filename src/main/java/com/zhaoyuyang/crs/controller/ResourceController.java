package com.zhaoyuyang.crs.controller;

import com.zhaoyuyang.crs.common.BusinessException;
import com.zhaoyuyang.crs.common.LogAspect;
import com.zhaoyuyang.crs.common.Result;
import com.zhaoyuyang.crs.entity.CampusResource;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.enums.ResourceStatus;
import com.zhaoyuyang.crs.exception.ParameterEmptyException;
import com.zhaoyuyang.crs.exception.PermissionDeniedException;
import com.zhaoyuyang.crs.exception.ResourceAlreadyExistsException;
import com.zhaoyuyang.crs.exception.ResourceOccupiedException;
import com.zhaoyuyang.crs.exception.ResourceNotFoundException;
import com.zhaoyuyang.crs.service.ResourceService;
import com.zhaoyuyang.crs.util.ValidationUtil;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * MVC Controller for campus resource operations.
 * Orchestrates {@link ResourceService} calls,
 * wraps outcomes into {@link Result},
 * and translates business exceptions into user-friendly messages.
 */
public final class ResourceController {

    private static final ResourceService resourceService = ResourceService.getInstance();

    private ResourceController() {
    }

    /**
     * Returns all resources in the system (admin-only), sorted by id ascending.
     *
     * @param user the requesting admin
     * @return a {@link Result} containing the sorted resource list on success
     */
    public static Result<List<CampusResource>> getAll(User user) {
        try {
            ValidationUtil.requireNonNull(user, "User");
            List<CampusResource> list = resourceService.getAllResources(user);
            List<CampusResource> sorted = list.stream()
                    .sorted(Comparator.comparingInt(CampusResource::getId))
                    .collect(Collectors.toList());
            return Result.success("Found " + sorted.size() + " resources", sorted);
        } catch (PermissionDeniedException e) {
            return Result.fail("Permission denied: " + e.getMessage());
        } catch (ParameterEmptyException e) {
            return Result.fail("Invalid input: " + e.getMessage());
        } catch (BusinessException e) {
            return Result.fail("Query failed: " + e.getMessage());
        }
    }

    /**
     * Returns all currently available resources.
     *
     * @return a {@link Result} containing the sorted list of available resources
     */
    public static Result<List<CampusResource>> getAllAvailable() {
        List<CampusResource> list = resourceService.getAllResourcesByStatus(ResourceStatus.AVAILABLE);
        List<CampusResource> sorted = list.stream()
                .sorted(Comparator.comparingInt(CampusResource::getId))
                .collect(Collectors.toList());
        return Result.success("Found " + sorted.size() + " available resources", sorted);
    }

    /**
     * Finds a resource by its id.
     *
     * @param id the resource id
     * @return a {@link Result} containing the found resource, or a failure message if not found
     */
    public static Result<CampusResource> findById(int id) {
        try {
            ValidationUtil.requirePositive(id, "Resource id");
            CampusResource resource = resourceService.findResourceById(id);
            return Result.success("Query successful", resource);
        } catch (ResourceNotFoundException e) {
            return Result.fail("Resource not found: " + e.getMessage());
        } catch (ParameterEmptyException e) {
            return Result.fail("Invalid input: " + e.getMessage());
        } catch (BusinessException e) {
            return Result.fail("Query failed: " + e.getMessage());
        }
    }

    /**
     * Adds a new resource to the system (admin-only).
     *
     * @param user     the requesting admin
     * @param resource the resource to add (status is auto-set to AVAILABLE)
     * @return a {@link Result} indicating success or failure
     */
    public static Result<Void> add(User user, CampusResource resource) {
        try {
            ValidationUtil.requireNonNull(user, "User");
            ValidationUtil.requireNonNull(resource, "Resource");
            LogAspect.invoke(resourceService, "addResource", user.getUsername(), user, resource);
            return Result.success("Resource added successfully (id=" + resource.getId() + ")");
        } catch (PermissionDeniedException e) {
            return Result.fail("Permission denied: " + e.getMessage());
        } catch (ResourceAlreadyExistsException e) {
            return Result.fail("Resource already exists: " + e.getMessage());
        } catch (ParameterEmptyException e) {
            return Result.fail("Invalid input: " + e.getMessage());
        } catch (BusinessException e) {
            return Result.fail("Add failed: " + e.getMessage());
        }
    }

    /**
     * Updates an existing resource (admin-only).
     * Callers mutate the resource object fields before invoking this method.
     *
     * @param user     the requesting admin
     * @param resource the modified resource (must already exist)
     * @return a {@link Result} indicating success or failure
     */
    public static Result<Void> update(User user, CampusResource resource) {
        try {
            ValidationUtil.requireNonNull(user, "User");
            ValidationUtil.requireNonNull(resource, "Resource");
            ValidationUtil.requirePositive(resource.getId(), "Resource id");
            LogAspect.invoke(resourceService, "updateResource", user.getUsername(), user, resource);
            return Result.success("Resource updated successfully (id=" + resource.getId() + ")");
        } catch (PermissionDeniedException e) {
            return Result.fail("Permission denied: " + e.getMessage());
        } catch (ResourceNotFoundException e) {
            return Result.fail("Resource not found: " + e.getMessage());
        } catch (ParameterEmptyException e) {
            return Result.fail("Invalid input: " + e.getMessage());
        } catch (BusinessException e) {
            return Result.fail("Update failed: " + e.getMessage());
        }
    }

    /**
     * Deletes a resource by id (admin-only).
     * Fails if the resource is occupied or has active PASS reservations.
     *
     * @param user the requesting admin
     * @param id   the resource id to delete
     * @return a {@link Result} indicating success or failure
     */
    public static Result<Void> delete(User user, int id) {
        try {
            ValidationUtil.requireNonNull(user, "User");
            ValidationUtil.requirePositive(id, "Resource id");
            LogAspect.invoke(resourceService, "deleteResource", user.getUsername(), user, id);
            return Result.success("Resource deleted successfully (id=" + id + ")");
        } catch (PermissionDeniedException e) {
            return Result.fail("Permission denied: " + e.getMessage());
        } catch (ResourceNotFoundException e) {
            return Result.fail("Resource not found: " + e.getMessage());
        } catch (ResourceOccupiedException e) {
            return Result.fail("Resource is occupied: " + e.getMessage());
        } catch (ParameterEmptyException e) {
            return Result.fail("Invalid input: " + e.getMessage());
        } catch (BusinessException e) {
            return Result.fail("Delete failed: " + e.getMessage());
        }
    }

    /**
     * Validates whether a resource name is non-null and non-empty.
     *
     * @param name the resource name to validate
     * @return {@code true} if the name is valid
     */
    public static boolean isValidName(String name) {
        return ResourceService.isValidResourceName(name);
    }

    /**
     * Validates whether a resource location is non-null and non-empty.
     *
     * @param location the resource location to validate
     * @return {@code true} if the location is valid
     */
    public static boolean isValidLocation(String location) {
        return ResourceService.isValidResourceLocation(location);
    }

    /**
     * Validates whether a resource description is non-null and non-empty.
     *
     * @param desc the resource description to validate
     * @return {@code true} if the description is valid
     */
    public static boolean isValidDescription(String desc) {
        return ResourceService.isValidResourceDescription(desc);
    }
}