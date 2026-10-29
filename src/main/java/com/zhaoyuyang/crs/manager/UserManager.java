package com.zhaoyuyang.crs.manager;

import com.zhaoyuyang.crs.entity.Result;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.entity.UserRole;
import com.zhaoyuyang.crs.exception.*;
import com.zhaoyuyang.crs.util.FileUtil;
import com.zhaoyuyang.crs.util.UserSerializer;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

public final class UserManager {

    private UserManager() {
    }

    private static final Path USER_PATH = Paths.get("data/user.txt");

    private static final List<User> users = FileUtil.loadAllData(USER_PATH, UserSerializer.INSTANCE);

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
    public static Result<User> findByUsername(String username) {
        return users.stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst()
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
    public static Result<User> login(String username, String password) {
        requireNonBlank(username, "Username");
        requireNonBlank(password, "Password");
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
    public static Result<User> register(String username, UserRole role, String password) {
        requireNonBlank(username, "Username");
        requireNonBlank(password, "Password");
        requireUserNotExists(username);
        User newUser = new User(username, password, role, LocalDateTime.now());
        users.add(newUser);
        persistUser();
        return Result.success("Registration successful", newUser);
    }

    /**
     * Ensures a user with the given username exists.
     * @param username the username to check
     * @throws UserNotFoundException if no user with the given username exists
     */
    private static void requireUserExists(String username) {
        if (findByUsername(username).isFail()) {
            throw new UserNotFoundException("User \"" + username + "\" not found");
        }
    }

    /**
     * Ensures a user with the given username does not exist.
     * @param username the username to check
     * @throws UserAlreadyExistsException if a user with the same username already exists
     */
    private static void requireUserNotExists(String username) {
        if (findByUsername(username).isSuccess()) {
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

    /**
     * Ensures a string value is not null or blank.
     * @param value the value to check
     * @param fieldName the field of the value (for error messages)
     * @throws ParameterEmptyException if the value is null or blank
     */
    private static void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isEmpty()) {
            throw new ParameterEmptyException(fieldName + " cannot be empty");
        }
    }

    /**
     * Persists the current list of users to disk.
     */
    private static void persistUser() {
        FileUtil.saveAllData(USER_PATH, users, UserSerializer.INSTANCE);
    }
}