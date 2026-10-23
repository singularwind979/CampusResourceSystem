package com.zhaoyuyang.crs.manager;

import com.zhaoyuyang.crs.entity.*;
import com.zhaoyuyang.crs.exception.*;
import com.zhaoyuyang.crs.util.CampusResourceSerializer;
import com.zhaoyuyang.crs.util.FileUtil;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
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

    public static CampusResource findResourceById(int id) {
        return campusResources.stream()
                .filter(r -> Objects.equals(r.getId(), id))
                .findFirst()
                .orElse(null);
    }

    public static List<CampusResource> getAllResources(User user) {
        requireAdmin(user);
        return new ArrayList<>(campusResources);
    }

    public static List<CampusResource> getAllResourcesByStatus(ResourceStatus status) {
        return campusResources.stream()
                .filter(r -> Objects.equals(r.getStatus(), status))
                .collect(Collectors.toList());
    }

    public static void addResource(User user, CampusResource newResource) {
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
    }

    public static void updateResource(User user, CampusResource resource) {
        requireNonNull(user, "User");
        requireNonNull(resource, "Resource");
        requireAdmin(user);
        requireResourceExists(resource.getId());
        persistResource();
    }

    public static void deleteResource(User user, int id) {
        requireNonNull(user, "User");
        requireAdmin(user);
        requireResourceExists(id);
        requireResourceNotOccupied(id);
        campusResources.removeIf(r -> r.getId() == id);
        persistResource();
    }

    private static void requireAdmin(User user) {
        if (!UserManager.isAdmin(user)) {
            throw new PermissionDeniedException("Only admins can perform this operation");
        }
    }

    private static void requireResourceExists(int id) {
        if (findResourceById(id) == null) {
            throw new ResourceNotFoundException("Resource id " + id + " not found");
        }
    }

    private static void requireResourceNotExists(int id) {
        if (findResourceById(id) != null) {
            throw new ResourceAlreadyExistsException("Resource id " + id + " already exists");
        }
    }

    private static void requireResourceNotOccupied(int id) {
        if (findResourceById(id).getStatus() == ResourceStatus.OCCUPIED) {
            throw new ResourceOccupiedException("Resource id " + id + " is occupied");
        }
    }

    private static void requireNonNull(Object obj, String fieldName) {
        if (obj == null) {
            throw new ParameterEmptyException(fieldName + " cannot be null");
        }
    }

    private static void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isEmpty()) {
            throw new ParameterEmptyException(fieldName + " cannot be empty");
        }
    }

    private static void persistResource() {
        FileUtil.saveAllData(RESOURCE_PATH, campusResources, CampusResourceSerializer.INSTANCE);
    }
}