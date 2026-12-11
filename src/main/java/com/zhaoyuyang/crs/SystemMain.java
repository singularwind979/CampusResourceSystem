package com.zhaoyuyang.crs;

import com.zhaoyuyang.crs.util.ConfigUtil;
import com.zhaoyuyang.crs.view.console.ConsoleMain;
import com.zhaoyuyang.crs.view.swing.SwingMain;

/**
 * Top-level entry point of the Campus Resource System (CRS).
 * Routes to the configured view backend declared in {@code application.properties}:
 * <ul>
 *   <li>{@code console} (default) -> {@link ConsoleMain}</li>
 *   <li>{@code swing}             -> {@link SwingMain}</li>
 * </ul>
 * Falls back to {@code console} when the configured value is missing or invalid.
 */
public final class SystemMain {

    private static final String DEFAULT_VIEW_TYPE = "console";
    private static final String VIEW_TYPE = resolveViewType();

    private SystemMain() {
    }

    private static String resolveViewType() {
        String value = ConfigUtil.getProperty(ConfigUtil.VIEW_TYPE_KEY, DEFAULT_VIEW_TYPE);
        String normalized = value == null ? "" : value.trim().toLowerCase();
        if (!"console".equals(normalized) && !"swing".equals(normalized)) {
            System.err.println("Invalid viewType='" + value + "'; defaulting to " + DEFAULT_VIEW_TYPE);
            return DEFAULT_VIEW_TYPE;
        }
        return normalized;
    }

    private static boolean isSwingView() {
        return "swing".equals(VIEW_TYPE);
    }

    /**
     * Application entry point.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        if (isSwingView()) {
            SwingMain.launch();
        } else {
            ConsoleMain.launch();
        }
    }
}