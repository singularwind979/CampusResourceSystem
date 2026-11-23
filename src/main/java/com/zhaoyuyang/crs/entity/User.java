package com.zhaoyuyang.crs.entity;

import com.zhaoyuyang.crs.enums.UserRole;

import java.time.LocalDateTime;

/**
 * User entity.
 * Represents a user in the system.
 * Includes username, password, role, and register time.
 * Provides methods for setting and getting user information.
 * Also includes a constructor for creating a new user.
 * Includes a toString method for printing user information.
 */
public class User {

    private int userId;
    private String username;
    private String password;
    private UserRole role;
    private LocalDateTime registerTime;

    /**
     * Default constructor with no parameters.
     */
    public User() {
    }

    /**
     * Constructor with parameters.
     *
     * @param userId       the unique identifier of the user
     * @param username     the username of the user
     * @param password     the password of the user
     * @param role         the role of the user
     * @param registerTime the register time of the user
     */
    public User(int userId, String username, String password, UserRole role, LocalDateTime registerTime) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.role = role;
        this.registerTime = registerTime;
    }

    /**
     * Returns the unique identifier of this user.
     *
     * @return the user id
     */
    public int getUserId() {
        return userId;
    }

    /**
     * Sets the unique identifier of this user.
     *
     * @param userId the new user id
     */
    public void setUserId(int userId) {
        this.userId = userId;
    }

    /**
     * Returns the username of this user.
     *
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the username of this user.
     *
     * @param username the new username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Returns the password of this user.
     *
     * @return the password
     */
    public String getPassword() {
        return password;
    }

    /**
     * Sets the password of this user.
     *
     * @param password the new password
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Returns the role of this user.
     *
     * @return the user role
     */
    public UserRole getRole() {
        return role;
    }

    /**
     * Sets the role of this user.
     *
     * @param role the new role
     */
    public void setRole(UserRole role) {
        this.role = role;
    }

    /**
     * Returns the registration time of this user.
     *
     * @return the register time
     */
    public LocalDateTime getRegisterTime() {
        return registerTime;
    }

    /**
     * Sets the registration time of this user.
     *
     * @param registerTime the new register time
     */
    public void setRegisterTime(LocalDateTime registerTime) {
        this.registerTime = registerTime;
    }

    /**
     * Returns a string representation of the user (password excluded for security).
     *
     * @return a string in the format: "User{username='...', role=..., registerTime=...}"
     */
    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", role=" + role +
                ", registerTime=" + registerTime +
                '}';
    }
}