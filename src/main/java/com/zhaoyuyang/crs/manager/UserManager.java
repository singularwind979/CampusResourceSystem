package com.zhaoyuyang.crs.manager;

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

    public static User findByUsername(String username) {
        return users.stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst()
                .orElse(null);
    }

    public static User login(String username, String password) {
        requireNonBlank(username, "Username");
        requireNonBlank(password, "Password");
        requireUserExists(username);
        User user = findByUsername(username);
        requirePasswordMatches(user, password);
        return user;
    }

    public static User register(String username, UserRole role, String password) {
        requireNonBlank(username, "Username");
        requireNonBlank(password, "Password");
        requireUserNotExists(username);
        User newUser = new User(username, password, role, LocalDateTime.now());
        users.add(newUser);
        persistUser();
        return newUser;
    }

    private static void requireUserExists(String username) {
        if (findByUsername(username) == null) {
            throw new UserNotFoundException("User \"" + username + "\" not found");
        }
    }

    private static void requireUserNotExists(String username) {
        if (findByUsername(username) != null) {
            throw new UserAlreadyExistsException("Username \"" + username + "\" is already taken");
        }
    }

    private static void requirePasswordMatches(User user, String password) {
        if (!user.getPassword().equals(password)) {
            throw new PasswordMismatchException("Password mismatch for user \"" + user.getUsername() + "\"");
        }
    }

    private static void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isEmpty()) {
            throw new ParameterEmptyException(fieldName + " cannot be empty");
        }
    }

    private static void persistUser() {
        FileUtil.saveAllData(USER_PATH, users, UserSerializer.INSTANCE);
    }
}