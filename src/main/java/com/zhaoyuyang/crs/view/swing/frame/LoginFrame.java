package com.zhaoyuyang.crs.view.swing.frame;

import com.zhaoyuyang.crs.common.Result;
import com.zhaoyuyang.crs.controller.UserController;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.enums.UserRole;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Login window for the Swing UI. Handles authentication and on-the-spot
 * registration; on success it disposes itself and opens the role-based
 * {@link MainFrame}. Business calls go through {@link UserController}.
 */
public class LoginFrame extends JFrame {

    private final JTextField usernameField = new JTextField(15);
    private final JPasswordField passwordField = new JPasswordField(15);

    /**
     * Builds and centres the login window.
     */
    public LoginFrame() {
        setTitle("Campus Resource System - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        buildUI();
        pack();
        setLocationRelativeTo(null);
    }

    private void buildUI() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);

        c.gridx = 0;
        c.gridy = 0;
        panel.add(new JLabel("Username:"), c);
        c.gridx = 1;
        panel.add(usernameField, c);
        c.gridx = 0;
        c.gridy = 1;
        panel.add(new JLabel("Password:"), c);
        c.gridx = 1;
        panel.add(passwordField, c);

        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("Register");
        JButton exitBtn = new JButton("Exit");
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(loginBtn);
        buttonPanel.add(registerBtn);
        buttonPanel.add(exitBtn);

        c.gridx = 0;
        c.gridy = 2;
        c.gridwidth = 2;
        panel.add(buttonPanel, c);

        loginBtn.addActionListener(e -> onLogin());
        registerBtn.addActionListener(e -> onRegister());
        exitBtn.addActionListener(e -> dispose());

        setContentPane(panel);
        getRootPane().setDefaultButton(loginBtn);
    }

    private void onLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        Result<User> result = UserController.login(username, password);
        if (result.isFail()) {
            JOptionPane.showMessageDialog(this, result.getMessage(),
                    "Login failed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        dispose();
        new MainFrame(result.getData()).setVisible(true);
    }

    private void onRegister() {
        JTextField regUser = new JTextField(15);
        JPasswordField regPwd = new JPasswordField(15);
        JPasswordField confirmPwd = new JPasswordField(15);
        JComboBox<UserRole> roleBox = new JComboBox<>(UserRole.values());

        JPanel form = new JPanel(new java.awt.GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Username:"));
        form.add(regUser);
        form.add(new JLabel("Role:"));
        form.add(roleBox);
        form.add(new JLabel("Password:"));
        form.add(regPwd);
        form.add(new JLabel("Confirm Password:"));
        form.add(confirmPwd);

        int option = JOptionPane.showConfirmDialog(this, form, "Register",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        String password = new String(regPwd.getPassword());
        if (!password.equals(new String(confirmPwd.getPassword()))) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.",
                    "Register failed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Result<User> result = UserController.register(regUser.getText().trim(),
                (UserRole) roleBox.getSelectedItem(), password);
        JOptionPane.showMessageDialog(this, result.getMessage(),
                result.isSuccess() ? "Register" : "Register failed",
                result.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }
}