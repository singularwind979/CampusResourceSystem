package com.zhaoyuyang.crs.ui.console;

import com.zhaoyuyang.crs.entity.CampusResource;
import com.zhaoyuyang.crs.entity.ReserveRecord;
import com.zhaoyuyang.crs.entity.ReserveStatus;
import com.zhaoyuyang.crs.entity.ResourceStatus;
import com.zhaoyuyang.crs.entity.ResourceType;
import com.zhaoyuyang.crs.entity.Result;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.exception.BusinessException;
import com.zhaoyuyang.crs.service.ReserveService;
import com.zhaoyuyang.crs.service.ResourceService;
import com.zhaoyuyang.crs.util.PromptUtil;

import java.util.List;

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
            "4. Delete Resource\n" +
            "5. List All Reservations\n" +
            "6. Review Reservation\n" +
            "7. Search Reservations\n" +
            "8. List Pending Reservations\n";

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
                int choice = PromptUtil.promptInt(ADMIN_MENU + "Please enter your choice: ", 0, 8);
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
                    case 5:
                        listAllReservationsMenu(user);
                        break;
                    case 6:
                        reviewReservationMenu(user);
                        break;
                    case 7:
                        searchReservationsMenu(user);
                        break;
                    case 8:
                        listPendingReservationsMenu(user);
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
        ResourceService.INSTANCE.getAllResources(user).getData().forEach(System.out::println);
        System.out.println("List all resources completed.");
    }

    /**
     * Update resource sub-menu.
     * @param user the logged-in admin user
     */
    private static void updateResourceMenu(User user) {
        System.out.println("Update Resource Menu:");
        int id = PromptUtil.promptInt("Please enter the resource id: ");
        Result<CampusResource> result = ResourceService.INSTANCE.findResourceById(id);
        if (result.isFail()) {
            System.out.println(result.getMessage());
            return;
        }
        CampusResource resource = result.getData();
        boolean modified = false;
        while (true) {
            int choice = PromptUtil.promptInt(UPDATE_RESOURCE_MENU + "Please enter your choice: ", 0, 5);
            switch (choice) {
                case 0:
                    if (modified) {
                        Result<Void> updateResult = ResourceService.INSTANCE.updateResource(user, resource);
                        System.out.println(updateResult.getMessage());
                    }
                    return;
                case 1:
                    resource.setName(PromptUtil.promptValid("Please enter the resource name: ",
                            ResourceService::isValidResourceName, "Invalid resource name. Please enter again."));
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
                    resource.setLocation(PromptUtil.promptValid("Please enter the resource location: ",
                            ResourceService::isValidResourceLocation, "Location cannot be empty. Please enter again."));
                    modified = true;
                    break;
                case 5:
                    resource.setDescription(PromptUtil.promptValid("Please enter the resource description: ",
                            ResourceService::isValidResourceDescription, "Description cannot be empty. Please enter again."));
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
        resource.setId(ResourceService.INSTANCE.getMaxId() + 1);
        resource.setName(PromptUtil.promptValid("Please enter the resource name: ",
                ResourceService::isValidResourceName, "Invalid resource name. Please enter again."));
        resource.setType(
                PromptUtil.promptEnum("Please enter the resource type(classroom/lab/equipment/venue): ",
                        ResourceType.class));
        resource.setStatus(ResourceStatus.AVAILABLE);
        resource.setLocation(PromptUtil.promptValid("Please enter the resource location: ",
                ResourceService::isValidResourceLocation, "Location cannot be empty. Please enter again."));
        resource.setDescription(PromptUtil.promptValid("Please enter the resource description: ",
                ResourceService::isValidResourceDescription, "Description cannot be empty. Please enter again."));
        Result<Void> result = ResourceService.INSTANCE.addResource(user, resource);
        System.out.println(result.getMessage());
    }

    /**
     * Delete resource sub-menu.
     * @param user the logged-in admin user
     */
    private static void deleteResourceMenu(User user) {
        System.out.println("Delete Resource Menu:");
        int id = PromptUtil.promptInt("Please enter the resource id: ");
        Result<Void> result = ResourceService.INSTANCE.deleteResource(user, id);
        System.out.println(result.getMessage());
    }

    /**
     * List all reservations sub-menu.
     * @param user the logged-in admin user
     */
    private static void listAllReservationsMenu(User user) {
        System.out.println("List All Reservations Menu:");
        Result<List<ReserveRecord>> result = ReserveService.INSTANCE.getAllReservations(user);
        List<ReserveRecord> reservations = result.getData();
        if (reservations.isEmpty()) {
            System.out.println("No reservations found.");
        } else {
            reservations.forEach(System.out::println);
        }
        System.out.println("List all reservations completed.");
    }

    /**
     * List pending (PENDING only) reservations sub-menu.
     * @param user the logged-in admin user
     */
    private static void listPendingReservationsMenu(User user) {
        System.out.println("List Pending Reservations Menu:");
        Result<List<ReserveRecord>> result = ReserveService.INSTANCE.getPendingReservations(user);
        List<ReserveRecord> reservations = result.getData();
        if (reservations.isEmpty()) {
            System.out.println("No pending reservations found.");
        } else {
            reservations.forEach(System.out::println);
        }
        System.out.println("List pending reservations completed.");
    }

    /**
     * Review reservation sub-menu.
     * @param user the logged-in admin user
     */
    private static void reviewReservationMenu(User user) {
        System.out.println("Review Reservation Menu:");
        int recordId = PromptUtil.promptInt("Please enter the reservation record id: ");
        String action = PromptUtil.prompt("Approve or Reject? (approve/reject): ").trim().toLowerCase();
        Result<Void> result;
        if ("approve".equals(action)) {
            result = ReserveService.INSTANCE.approveReservation(user, recordId);
        } else if ("reject".equals(action)) {
            String rejectReason = PromptUtil.prompt("Please enter the reject reason: ");
            result = ReserveService.INSTANCE.rejectReservation(user, recordId, rejectReason);
        } else {
            System.out.println("Invalid action. Please enter 'approve' or 'reject'.");
            return;
        }
        System.out.println(result.getMessage());
    }

    /**
     * Search reservations sub-menu.
     * @param user the logged-in admin user
     */
    private static void searchReservationsMenu(User user) {
        System.out.println("Search Reservations Menu:");
        int resourceIdInput = PromptUtil.promptInt("Please enter the resource id (-1 to skip): ");
        Integer resourceId = resourceIdInput == -1 ? null : resourceIdInput;
        String applicant = PromptUtil.prompt("Please enter the applicant username (empty to skip): ");
        if (applicant.isEmpty()) {
            applicant = null;
        }
        String statusInput = PromptUtil.prompt("Please enter the reservation status (PENDING/PASS/REJECT/CANCEL, empty to skip): ");
        ReserveStatus status = null;
        if (!statusInput.isEmpty()) {
            try {
                status = ReserveStatus.valueOf(statusInput.toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid status.");
                return;
            }
        }
        Result<List<ReserveRecord>> result = ReserveService.INSTANCE.searchReservations(resourceId, applicant, status);
        List<ReserveRecord> reservations = result.getData();
        if (reservations.isEmpty()) {
            System.out.println("No reservations found.");
        } else {
            reservations.forEach(System.out::println);
        }
        System.out.println("Search reservations completed.");
    }

}