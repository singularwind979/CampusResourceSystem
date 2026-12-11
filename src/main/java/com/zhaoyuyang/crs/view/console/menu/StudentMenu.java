package com.zhaoyuyang.crs.view.console.menu;

import com.zhaoyuyang.crs.common.Result;
import com.zhaoyuyang.crs.util.PromptUtil;
import com.zhaoyuyang.crs.controller.ReserveRecordController;
import com.zhaoyuyang.crs.controller.ResourceController;
import com.zhaoyuyang.crs.entity.CampusResource;
import com.zhaoyuyang.crs.entity.ReserveRecord;
import com.zhaoyuyang.crs.entity.User;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Student menu view for the Campus Resource System (CRS).
 * Handles student reservation IO.
 */
public class StudentMenu {

    private StudentMenu() {
    }

    private static final String STUDENT_MENU =
            "0. Exit\n" +
            "1. List All Available Resources\n" +
            "2. Submit Reservation\n" +
            "3. My Reservations\n" +
            "4. Cancel Reservation\n";

    /**
     * Runs the student main menu loop. Dispatches to resource browsing,
     * reservation submission, history lookup, and cancellation submenus.
     * Exits on option 0.
     *
     * @param user the currently authenticated student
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
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private static void listAllAvailableResourcesMenu() {
        System.out.println("List All Available Resources Menu:");
        Result<List<CampusResource>> result = ResourceController.getAllAvailable();
        if (result.isFail()) {
            System.out.println(result.getMessage());
            return;
        }
        result.getData().forEach(System.out::println);
        System.out.println("List all available resources completed.");
    }

    private static void submitReservationMenu(User user) {
        System.out.println("Submit Reservation Menu:");
        int resourceId = PromptUtil.promptInt("Please enter the resource id: ");
        LocalDateTime startTime = PromptUtil.promptDateTime("Please enter the start time (yyyy-MM-ddTHH:mm): ");
        LocalDateTime endTime = PromptUtil.promptDateTime("Please enter the end time (yyyy-MM-ddTHH:mm): ");
        String remark = PromptUtil.prompt("Please enter the remark: ");
        Result<Void> result = ReserveRecordController.submit(user, resourceId, startTime, endTime, remark);
        System.out.println(result.getMessage());
    }

    private static void myReservationsMenu(User user) {
        System.out.println("My Reservations Menu:");
        Result<List<ReserveRecord>> result = ReserveRecordController.getMy(user);
        if (result.isFail()) {
            System.out.println(result.getMessage());
            return;
        }
        List<ReserveRecord> reservations = result.getData();
        if (reservations.isEmpty()) {
            System.out.println("No reservations found.");
        } else {
            reservations.forEach(System.out::println);
        }
        System.out.println("My reservations completed.");
    }

    private static void cancelReservationMenu(User user) {
        System.out.println("Cancel Reservation Menu:");
        int recordId = PromptUtil.promptInt("Please enter the reservation record id: ");
        Result<Void> result = ReserveRecordController.cancel(user, recordId);
        System.out.println(result.getMessage());
    }
}