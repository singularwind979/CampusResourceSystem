package com.zhaoyuyang.crs.service;

import com.zhaoyuyang.crs.common.OperationLog;
import com.zhaoyuyang.crs.dao.DaoFactory;
import com.zhaoyuyang.crs.dao.UserDao;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.enums.UserRole;
import com.zhaoyuyang.crs.exception.*;
import com.zhaoyuyang.crs.util.ValidationUtil;

import java.time.LocalDateTime;

/**
 * Business service layer for user operations.
 * Handles authentication, registration and permission checks,
 * delegating persistence to {@link UserDao}.
 */
public class UserService {

    private static class Holder {
        private static final UserService INSTANCE = new UserService();
    }

    /**
     * Returns the singleton instance of {@code UserService}.
     *
     * @return the singleton UserService
     */
    public static UserService getInstance() {
        return Holder.INSTANCE;
    }

    private UserService() {
    }

    private final UserDao userDao = DaoFactory.getUserDao();

    /**
     * Checks whether the given user is an admin.
     *
     * @param user the user to check
     * @return {@code true} if the user is non-null and has {@link UserRole#ADMIN} role
     */
    public static boolean isAdmin(User user) {
        return user != null && UserRole.ADMIN.equals(user.getRole());
    }

    /**
     * Checks whether the given user is a student.
     *
     * @param user the user to check
     * @return {@code true} if the user is non-null and has {@link UserRole#STUDENT} role
     */
    public static boolean isStudent(User user) {
        return user != null && UserRole.STUDENT.equals(user.getRole());
    }

    /**
     * Throws {@link PermissionDeniedException} if the user is not an admin.
     *
     * @param user the user to check
     * @throws PermissionDeniedException if the user is not an admin
     */
    public static void requireAdmin(User user) {
        if (!isAdmin(user)) {
            throw new PermissionDeniedException("Only admins can perform this operation");
        }
    }

    /**
     * Throws {@link PermissionDeniedException} if the user is not a student.
     *
     * @param user the user to check
     * @throws PermissionDeniedException if the user is not a student
     */
    public static void requireStudent(User user) {
        if (!isStudent(user)) {
            throw new PermissionDeniedException("Only students can perform this operation");
        }
    }

    /**
     * Validates whether a username meets the minimum length requirement (>= 3 characters).
     *
     * @param username the username to validate
     * @return {@code true} if the username is valid
     */
    public static boolean isValidUsername(String username) {
        return username != null && username.length() >= 3;
    }

    /**
     * Validates whether a password meets the minimum length requirement (>= 6 characters).
     *
     * @param password the password to validate
     * @return {@code true} if the password is valid
     */
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    /**
     * Looks up a user by username.
     *
     * @param username the username to search for
     * @return the matching user
     * @throws UserNotFoundException if no user with that username exists
     */
    public User findByUsername(String username) {
        return userDao.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User \"" + username + "\" not found"));
    }

    /**
     * Authenticates a user by username and password.
     *
     * @param username the username to authenticate
     * @param password the password to verify
     * @return the authenticated user
     * @throws ParameterEmptyException if username or password is blank
     * @throws UserNotFoundException    if the username does not exist
     * @throws PasswordMismatchException if the password is incorrect
     */
    @OperationLog("User login")
    public User login(String username, String password) {
        ValidationUtil.requireNonBlank(username, "Username");
        ValidationUtil.requireNonBlank(password, "Password");
        User user = findByUsername(username);
        if (!user.getPassword().equals(password)) {
            throw new PasswordMismatchException("Password mismatch for user \"" + username + "\"");
        }
        return user;
    }

    /**
     * Creates a new user account and persists it to storage.
     *
     * @param username the new user's username
     * @param role     the new user's role
     * @param password the new user's password
     * @return the newly created user
     * @throws ParameterEmptyException   if username or password is blank
     * @throws UserAlreadyExistsException if a user with the same username already exists
     */
    @OperationLog("User registration")
    public User register(String username, UserRole role, String password) {
        ValidationUtil.requireNonBlank(username, "Username");
        ValidationUtil.requireNonBlank(password, "Password");
        if (userDao.existsByUsername(username)) {
            throw new UserAlreadyExistsException("Username \"" + username + "\" is already taken");
        }
        User newUser = new User(userDao.getMaxId() + 1, username, password, role, LocalDateTime.now());
        userDao.add(newUser);
        userDao.saveAll();
        return newUser;
    }
}