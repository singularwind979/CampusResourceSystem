package com.zhaoyuyang.crs.view.console;

import com.zhaoyuyang.crs.util.ThreadPoolUtil;
import com.zhaoyuyang.crs.view.console.menu.MainMenu;

/**
 * Console entry point for the Campus Resource System (CRS).
 * Bootstraps the banner, runs the character-mode main menu, and shuts down
 * the async thread pool on exit.
 * Run this class to start the console UI independently, or let {@code SystemMain}
 * route here when {@code viewType=console}.
 */
public final class ConsoleMain {

    private static final String SYSTEM_NAME = "Campus Resource System";

    private ConsoleMain() {
    }

    /**
     * Launches the console UI: prints the banner, runs the main menu loop,
     * then shuts down the thread pool.
     * Called by {@code SystemMain} for routing, or directly by {@link #main}.
     */
    public static void launch() {
        System.out.println("=====================================");
        System.out.println("Welcome to " + SYSTEM_NAME);
        System.out.println("=====================================");

        MainMenu.mainMenu();

        ThreadPoolUtil.shutdown();
    }

    /**
     * Standalone entry point for the console UI.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        launch();
    }
}