package com.zhaoyuyang.crs.view.swing.frame;

import com.zhaoyuyang.crs.controller.UserController;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.util.ThreadPoolUtil;
import com.zhaoyuyang.crs.view.swing.panel.AdminLogPanel;
import com.zhaoyuyang.crs.view.swing.panel.AdminReservationPanel;
import com.zhaoyuyang.crs.view.swing.panel.AdminResourcePanel;
import com.zhaoyuyang.crs.view.swing.panel.AdminStatisticsPanel;
import com.zhaoyuyang.crs.view.swing.panel.StudentReservationPanel;
import com.zhaoyuyang.crs.view.swing.panel.StudentResourcePanel;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Main application window. Hosts a {@link JTabbedPane} whose tabs depend on the
 * authenticated user's role: admins get resource management, reservation
 * review, statistics and operation logs; students get available-resource
 * browsing and their own reservations. Closing the window shuts down the
 * shared async thread pool so pending log writes are flushed.
 */
public class MainFrame extends JFrame {

    /**
     * Builds the main window for the given authenticated user.
     *
     * @param user the currently logged-in user
     */
    public MainFrame(User user) {
        setTitle("Campus Resource System - " + user.getUsername() + " (" + user.getRole() + ")");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        if (UserController.isAdmin(user)) {
            tabs.addTab("Resources", new AdminResourcePanel(user));
            tabs.addTab("Reservations", new AdminReservationPanel(user));
            tabs.addTab("Statistics", new AdminStatisticsPanel(user));
            tabs.addTab("Operation Logs", new AdminLogPanel(user));
        } else {
            tabs.addTab("Available Resources", new StudentResourcePanel(user));
            tabs.addTab("My Reservations", new StudentReservationPanel(user));
        }
        setContentPane(tabs);
        setSize(1000, 600);
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                ThreadPoolUtil.shutdown();
            }
        });
    }
}