package com.zhaoyuyang.crs.menu;

import com.zhaoyuyang.crs.entity.CampusResource;
import com.zhaoyuyang.crs.entity.ResourceStatus;
import com.zhaoyuyang.crs.entity.ResourceType;
import com.zhaoyuyang.crs.entity.Result;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.exception.BusinessException;
import com.zhaoyuyang.crs.manager.ResourceManager;
import com.zhaoyuyang.crs.util.PromptUtil;

/**
 * Admin menu class for the Campus Resource System (CRS).
 * This class handles the admin menu after successful login.
 */
public class AdminMenu {

    /**
     * Private constructor to prevent instantiation.
     */
    private AdminMenu() {
    }

    /**
     * Admin menu options.
     */
    private static final String ADMIN_MENU =
            "0. Exit\n" +
            "1. List All Resources\n" +
            "2. Update Resource\n" +
            "3. Add Resource\n" +
            "4. Delete Resource\n";

    /**
     * Update resource sub-menu.
     */
    private static final String UPDATE_RESOURCE_MENU =
            "0. Save and exit\n" +
            "1. Update Resource Name\n" +
            "2. Update Resource Type\n" +
            "3. Update Resource Status\n" +
            "4. Update Resource Location\n" +
            "5. Update Resource Description\n";

    /**
     * Admin menu entry point.
     * @param user the logged-in admin user
     */
    public static void adminMenu(User user) {
        System.out.println("Admin Menu:");
        while (true) {
            try {
                int choice = getValidChoiceInput();
                switch (choice) {
                    case 0:
                        return;
                    case 1:
                        listAllResourcesMenu(user);
                        break;
                    case 2:
                        updateResourceMenu(user);
                        break;
                    case 3:
                        addResourceMenu(user);
                        break;
                    case 4:
                        deleteResourceMenu(user);
                        break;
                }
            } catch (BusinessException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    /**
     * List all resources sub-menu.
     * @param user the logged-in admin user
     */
    private static void listAllResourcesMenu(User user) {
        System.out.println("List All Resources Menu:");
        ResourceManager.getAllResources(user).getData().forEach(System.out::println);
        System.out.println("List all resources completed.");
    }

    /**
     * Update resource sub-menu.
     * @param user the logged-in admin user
     */
    private static void updateResourceMenu(User user) {
        System.out.println("Update Resource Menu:");
        int id = PromptUtil.promptInt("Please enter the resource id: ");
        Result<CampusResource> result = ResourceManager.findResourceById(id);
        if (result.isFail()) {
            System.out.println(result.getMessage());
            return;
        }
        CampusResource resource = result.getData();
        boolean modified = false;
        while (true) {
            int choice = getValidUpdateChoiceInput();
            switch (choice) {
                case 0:
                    if (modified) {
                        Result<Void> updateResult = ResourceManager.updateResource(user, resource);
                        System.out.println(updateResult.getMessage());
                    }
                    return;
                case 1:
                    resource.setName(getValidResourceNameInput());
                    modified = true;
                    break;
                case 2:
                    resource.setType(
                            PromptUtil.promptEnum("Please enter the resource type(classroom/lab/equipment/venue): ",
                                    ResourceType.class));
                    modified = true;
                    break;
                case 3:
                    resource.setStatus(
                            PromptUtil.promptEnum("Please enter the resource status(available/occupied/disabled): ",
                                    ResourceStatus.class));
                    modified = true;
                    break;
                case 4:
                    resource.setLocation(getValidResourceLocationInput());
                    modified = true;
                    break;
                case 5:
                    resource.setDescription(getValidResourceDescriptionInput());
                    modified = true;
                    break;
            }
        }
    }

    /**
     * Add new resource sub-menu.
     * @param user the logged-in admin user
     */
    private static void addResourceMenu(User user) {
        System.out.println("Add Resource Menu:");
        CampusResource resource = new CampusResource();
        resource.setId(ResourceManager.getMaxId() + 1);
        resource.setName(getValidResourceNameInput());
        resource.setType(
                PromptUtil.promptEnum("Please enter the resource type(classroom/lab/equipment/venue): ",
                        ResourceType.class));
resource.setStatus(ResourceStatus.AVAILABLE);
        resource.setLocation(getValidResourceLocationInput());
        resource.setDescription(getValidResourceDescriptionInput());
        Result<Void> result = ResourceManager.addResource(user, resource);
        System.out.println(result.getMessage());
    }

    /**
     * Delete resource sub-menu.
     * @param user the logged-in admin user
     */
    private static void deleteResourceMenu(User user) {
        System.out.println("Delete Resource Menu:");
        int id = PromptUtil.promptInt("Please enter the resource id: ");
        Result<Void> result = ResourceManager.deleteResource(user, id);
        System.out.println(result.getMessage());
    }

    /**
     * Get a valid resource name input from the user.
     * @return the valid resource name
     */
    private static String getValidResourceNameInput() {
        String resourceName;
        while (true) {
            resourceName = PromptUtil.prompt("Please enter the resource name: ");
            if (ResourceManager.isValidResourceName(resourceName)) {
                return resourceName;
            }
            System.out.println("Invalid resource name. Please enter again.");
        }
    }

    /**
     * Get a valid resource location input from the user.
     * @return the valid resource location
     */
    private static String getValidResourceLocationInput() {
        String location;
        while (true) {
            location = PromptUtil.prompt("Please enter the resource location: ");
            if (ResourceManager.isValidResourceLocation(location)) {
                return location;
            }
            System.out.println("Location cannot be empty. Please enter again.");
        }
    }

    /**
     * Get a valid resource description input from the user.
     * @return the valid resource description
     */
    private static String getValidResourceDescriptionInput() {
        String description;
        while (true) {
            description = PromptUtil.prompt("Please enter the resource description: ");
            if (ResourceManager.isValidResourceDescription(description)) {
                return description;
            }
            System.out.println("Description cannot be empty. Please enter again.");
        }
    }

    /**
     * Get a valid choice input from the admin menu.
     * @return the valid choice
     */
    private static int getValidChoiceInput() {
        while (true) {
            int choice = PromptUtil.promptInt(ADMIN_MENU + "Please enter your choice: ");
            if (choice >= 0 && choice <= 4) {
                return choice;
            }
            System.out.println("Invalid choice. Please enter between 0 and 4.");
        }
    }

    /**
     * Get a valid choice input from the update resource sub-menu.
     * @return the valid choice
     */
    private static int getValidUpdateChoiceInput() {
        while (true) {
            int choice = PromptUtil.promptInt(UPDATE_RESOURCE_MENU + "Please enter your choice: ");
            if (choice >= 0 && choice <= 5) {
                return choice;
            }
            System.out.println("Invalid choice. Please enter between 0 and 5.");
        }
    }
}