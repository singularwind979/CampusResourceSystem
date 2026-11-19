package com.zhaoyuyang.crs.service;

import com.zhaoyuyang.crs.dao.DaoFactory;
import com.zhaoyuyang.crs.dao.UserDao;
import com.zhaoyuyang.crs.entity.Result;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.entity.UserRole;
import com.zhaoyuyang.crs.exception.*;
import com.zhaoyuyang.crs.util.ValidationUtil;

import java.time.LocalDateTime;

/**
 * Business service layer for user operations.
 * Handles authentication, registration and permission checks,
 * delegating persistence to the user DAO and returning unified {@link Result} outcomes.
 * Implemented as an enum singleton to guarantee global uniqueness.
 */
public enum UserService {

    /** The singleton instance of the UserService. */
    INSTANCE;

    private final UserDao userDao = DaoFactory.getUserDao();

    public static boolean isAdmin(User user) {
        return user != null && UserRole.ADMIN.equals(user.getRole());
    }

    public static boolean isStudent(User user) {
        return user != null && UserRole.STUDENT.equals(user.getRole());
    }

    public static void requireAdmin(User user) {
        if (!isAdmin(user)) {
            throw new PermissionDeniedException("Only admins can perform this operation");
        }
    }

    public static void requireStudent(User user) {
        if (!isStudent(user)) {
            throw new PermissionDeniedException("Only students can perform this operation");
        }
    }

    public static boolean isValidUsername(String username) {
        return username != null && username.length() >= 3;
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    /**
     * Looks up a user by username.
     * @param username the username to search for
     * @return Result containing the matching User, or Result.fail if not found
     */
    public Result<User> findByUsername(String username) {
        return userDao.findByUsername(username)
                .map(Result::success)
                .orElseGet(() -> Result.fail("User \"" + username + "\" not found"));
    }

    /**
     * Authenticates a user with the given credentials.
     * @param username the account username (must not be blank)
     * @param password the account password (must not be blank)
     * @return Result containing the authenticated User
     * @throws ParameterEmptyException  if username or password is blank
     * @throws UserNotFoundException     if no user with the given username exists
     * @throws PasswordMismatchException if the password does not match the stored value
     */
    public Result<User> login(String username, String password) {
        ValidationUtil.requireNonBlank(username, "Username");
        ValidationUtil.requireNonBlank(password, "Password");
        requireUserExists(username);
        User user = findByUsername(username).getData();
        requirePasswordMatches(user, password);
        return Result.success("Login successful", user);
    }

    /**
     * Creates a new user account and persists it to disk.
     * @param username the new username (must not be blank, must be unique)
     * @param role     the role of the new user (ADMIN or STUDENT)
     * @param password the account password (must not be blank, 6+ chars recommended)
     * @return Result containing the newly registered User
     * @throws ParameterEmptyException    if username or password is blank
     * @throws UserAlreadyExistsException if a user with the same username already exists
     */
    public Result<User> register(String username, UserRole role, String password) {
        ValidationUtil.requireNonBlank(username, "Username");
        ValidationUtil.requireNonBlank(password, "Password");
        requireUserNotExists(username);
        User newUser = new User(userDao.getMaxId() + 1, username, password, role, LocalDateTime.now());
        userDao.add(newUser);
        userDao.saveAll();
        return Result.success("Registration successful", newUser);
    }

    /**
     * Ensures a user with the given username exists.
     * @param username the username to check
     * @throws UserNotFoundException if no user with the given username exists
     */
    private void requireUserExists(String username) {
        if (!userDao.existsByUsername(username)) {
            throw new UserNotFoundException("User \"" + username + "\" not found");
        }
    }

    /**
     * Ensures a user with the given username does not exist.
     * @param username the username to check
     * @throws UserAlreadyExistsException if a user with the same username already exists
     */
    private void requireUserNotExists(String username) {
        if (userDao.existsByUsername(username)) {
            throw new UserAlreadyExistsException("Username \"" + username + "\" is already taken");
        }
    }

    /**
     * Ensures the password matches the stored value for the given user.
     * @param user the user to check
     * @param password the password to validate
     * @throws PasswordMismatchException if the password does not match the stored value
     */
    private static void requirePasswordMatches(User user, String password) {
        if (!user.getPassword().equals(password)) {
            throw new PasswordMismatchException("Password mismatch for user \"" + user.getUsername() + "\"");
        }
    }
}