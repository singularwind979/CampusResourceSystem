package com.zhaoyuyang.crs;

import com.zhaoyuyang.crs.util.ThreadPoolUtil;
import com.zhaoyuyang.crs.view.MainView;

/**
 * The entry point of the Campus Resource System (CRS).
 * This class bootstraps the application and handles the initial
 * authentication flow via a console-based login.
 */
public class SystemMain {
    /**
     * System name displayed at startup.
     */
    private static final String SYSTEM_NAME = "Campus Resource System";

    /**
     * Application entry point.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        // --- Show system banner ---
        System.out.println("=====================================");
        System.out.println("Welcome to " + SYSTEM_NAME);
        System.out.println("=====================================");

        // --- Main menu ---
        MainView.mainMenu();

        // --- Shutdown the async thread pool ---
        ThreadPoolUtil.shutdown();
    }
}