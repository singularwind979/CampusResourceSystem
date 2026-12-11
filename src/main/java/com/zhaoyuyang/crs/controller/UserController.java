package com.zhaoyuyang.crs.controller;

import com.zhaoyuyang.crs.exception.BusinessException;
import com.zhaoyuyang.crs.aop.LogAspect;
import com.zhaoyuyang.crs.common.Result;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.enums.UserRole;
import com.zhaoyuyang.crs.exception.ParameterEmptyException;
import com.zhaoyuyang.crs.exception.PasswordMismatchException;
import com.zhaoyuyang.crs.exception.UserAlreadyExistsException;
import com.zhaoyuyang.crs.exception.UserNotFoundException;
import com.zhaoyuyang.crs.service.UserService;
import com.zhaoyuyang.crs.util.ValidationUtil;

/**
 * MVC Controller for user-related operations.
 * Orchestrates {@link UserService} calls,
 * wraps outcomes into {@link Result},
 * and translates business exceptions into user-friendly messages.
 */
public final class UserController {

    private static final UserService userService = UserService.getInstance();

    private UserController() {
    }

    /**
     * Authenticates a user by username and password.
     *
     * @param username the account username
     * @param password the account password
     * @return a {@link Result} containing the authenticated user on success,
     *         or a failure message on error
     */
    public static Result<User> login(String username, String password) {
        try {
            User user = (User) LogAspect.invoke(userService, "login", username, username, password);
            return Result.success("Login successful, welcome " + user.getUsername(), user);
        } catch (UserNotFoundException e) {
            return Result.fail("Account not found: " + e.getMessage());
        } catch (PasswordMismatchException e) {
            return Result.fail("Incorrect password: " + e.getMessage());
        } catch (ParameterEmptyException e) {
            return Result.fail("Invalid input: " + e.getMessage());
        } catch (BusinessException e) {
            return Result.fail("Login failed: " + e.getMessage());
        }
    }

    /**
     * Registers a new user account.
     *
     * @param username the new username
     * @param role     the role to assign
     * @param password the new password
     * @return a {@link Result} containing the created user on success,
     *         or a failure message on error
     */
    public static Result<User> register(String username, UserRole role, String password) {
        try {
            ValidationUtil.requireNonNull(role, "Role");
            User user = (User) LogAspect.invoke(userService, "register", username, username, role, password);
            return Result.success("Registration successful", user);
        } catch (UserAlreadyExistsException e) {
            return Result.fail("Username already exists: " + e.getMessage());
        } catch (ParameterEmptyException e) {
            return Result.fail("Invalid input: " + e.getMessage());
        } catch (BusinessException e) {
            return Result.fail("Registration failed: " + e.getMessage());
        }
    }

    /**
     * Checks whether the given user is an admin.
     *
     * @param user the user to check
     * @return {@code true} if the user is an admin
     */
    public static boolean isAdmin(User user) {
        return UserService.isAdmin(user);
    }

    /**
     * Checks whether the given user is a student.
     *
     * @param user the user to check
     * @return {@code true} if the user is a student
     */
    public static boolean isStudent(User user) {
        return UserService.isStudent(user);
    }

    /**
     * Validates whether a username meets the minimum length requirement (>= 3 characters).
     *
     * @param username the username to validate
     * @return {@code true} if the username is valid
     */
    public static boolean isValidUsername(String username) {
        return UserService.isValidUsername(username);
    }

    /**
     * Validates whether a password meets the minimum length requirement (>= 6 characters).
     *
     * @param password the password to validate
     * @return {@code true} if the password is valid
     */
    public static boolean isValidPassword(String password) {
        return UserService.isValidPassword(password);
    }
}