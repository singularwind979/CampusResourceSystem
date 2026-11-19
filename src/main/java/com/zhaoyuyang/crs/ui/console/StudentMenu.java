package com.zhaoyuyang.crs.ui.console;

import com.zhaoyuyang.crs.entity.ReserveRecord;
import com.zhaoyuyang.crs.entity.ResourceStatus;
import com.zhaoyuyang.crs.entity.Result;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.exception.BusinessException;
import com.zhaoyuyang.crs.service.ReserveService;
import com.zhaoyuyang.crs.service.ResourceService;
import com.zhaoyuyang.crs.util.PromptUtil;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Student menu class for the Campus Resource System (CRS).
 * This class handles the student menu after successful login.
 */
public class StudentMenu {
    /**
     * Private constructor to prevent instantiation.
     */
    private StudentMenu() {
    }

    /**
     * Student menu options.
     */
    private static final String STUDENT_MENU =
            "0. Exit\n" +
            "1. List All Available Resources\n" +
            "2. Submit Reservation\n" +
            "3. My Reservations\n" +
            "4. Cancel Reservation\n";

    /**
     * Student menu.
     */
    public static void studentMenu(User user) {
        System.out.println("Student Menu:");
        while (true) {
            try {
                int choice = PromptUtil.promptInt(STUDENT_MENU + "Please enter your choice: ", 0, 4);
                switch (choice) {
                    case 0:
                        return;
                    case 1:
                        listAllAvailableResourcesMenu();
                        break;
                    case 2:
                        submitReservationMenu(user);
                        break;
                    case 3:
                        myReservationsMenu(user);
                        break;
                    case 4:
                        cancelReservationMenu(user);
                        break;
                }
            } catch (BusinessException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    /**
     * List all available resources sub-menu.
     */
    private static void listAllAvailableResourcesMenu() {
        System.out.println("List All Available Resources Menu:");
        ResourceService.INSTANCE.getAllResourcesByStatus(ResourceStatus.AVAILABLE)
                .getData()
                .forEach(System.out::println);
        System.out.println("List all available resources completed.");
    }

    /**
     * Submit reservation sub-menu.
     */
    private static void submitReservationMenu(User user) {
        System.out.println("Submit Reservation Menu:");
        int resourceId = PromptUtil.promptInt("Please enter the resource id: ");
        LocalDateTime startTime = PromptUtil.promptDateTime("Please enter the start time (yyyy-MM-ddTHH:mm): ");
        LocalDateTime endTime = PromptUtil.promptDateTime("Please enter the end time (yyyy-MM-ddTHH:mm): ");
        String remark = PromptUtil.prompt("Please enter the remark: ");
        Result<Void> result = ReserveService.INSTANCE.submitReservation(user, resourceId, startTime, endTime, remark);
        System.out.println(result.getMessage());
    }

    /**
     * My reservations sub-menu.
     */
    private static void myReservationsMenu(User user) {
        System.out.println("My Reservations Menu:");
        Result<List<ReserveRecord>> result = ReserveService.INSTANCE.getMyReservations(user);
        List<ReserveRecord> reservations = result.getData();
        if (reservations.isEmpty()) {
            System.out.println("No reservations found.");
        } else {
            reservations.forEach(System.out::println);
        }
        System.out.println("My reservations completed.");
    }

    /**
     * Cancel reservation sub-menu.
     */
    private static void cancelReservationMenu(User user) {
        System.out.println("Cancel Reservation Menu:");
        int recordId = PromptUtil.promptInt("Please enter the reservation record id: ");
        Result<Void> result = ReserveService.INSTANCE.cancelReservation(user, recordId);
        System.out.println(result.getMessage());
    }
}