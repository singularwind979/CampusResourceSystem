package com.zhaoyuyang.crs.controller;

import com.zhaoyuyang.crs.common.Result;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.enums.UserRole;
import com.zhaoyuyang.crs.support.TestHarness;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class UserControllerTest {

    @Before
    public void setUp() {
        TestHarness.clearAll();
    }

    @Test
    public void loginSuccessReturnsUserInResult() {
        UserController.register("alice", UserRole.STUDENT, "secret1");
        Result<User> result = UserController.login("alice", "secret1");
        assertTrue(result.isSuccess());
        assertNotNull(result.getData());
        assertEquals("alice", result.getData().getUsername());
    }

    @Test
    public void loginUnknownUserReturnsFailWithMessage() {
        Result<User> result = UserController.login("ghost", "x");
        assertTrue(result.isFail());
        assertTrue(result.getMessage().toLowerCase().contains("not found"));
    }

    @Test
    public void loginWrongPasswordReturnsFail() {
        UserController.register("bob", UserRole.STUDENT, "secret1");
        Result<User> result = UserController.login("bob", "wrong");
        assertTrue(result.isFail());
        assertTrue(result.getMessage().toLowerCase().contains("password"));
    }

    @Test
    public void registerSuccessReturnsCreatedUser() {
        Result<User> result = UserController.register("carol", UserRole.ADMIN, "secret1");
        assertTrue(result.isSuccess());
        assertEquals("carol", result.getData().getUsername());
        assertEquals(UserRole.ADMIN, result.getData().getRole());
    }

    @Test
    public void registerDuplicateReturnsFail() {
        UserController.register("dup", UserRole.STUDENT, "secret1");
        Result<User> result = UserController.register("dup", UserRole.STUDENT, "secret2");
        assertTrue(result.isFail());
        assertTrue(result.getMessage().toLowerCase().contains("exists"));
    }

    @Test
    public void registerNullRoleReturnsFail() {
        Result<User> result = UserController.register("dave", null, "secret1");
        assertTrue(result.isFail());
    }

    @Test
    public void registerBlankUsernameReturnsFail() {
        Result<User> result = UserController.register("  ", UserRole.STUDENT, "secret1");
        assertTrue(result.isFail());
        assertTrue(result.getMessage().toLowerCase().contains("invalid"));
    }

    @Test
    public void roleAndValidatorDelegatesWork() {
        User admin = TestHarness.persistAdmin("a");
        User student = TestHarness.persistStudent("s");
        assertTrue(UserController.isAdmin(admin));
        assertFalse(UserController.isAdmin(student));
        assertTrue(UserController.isStudent(student));
        assertFalse(UserController.isStudent(admin));

        assertTrue(UserController.isValidUsername("abc"));
        assertFalse(UserController.isValidUsername("ab"));
        assertTrue(UserController.isValidPassword("123456"));
        assertFalse(UserController.isValidPassword("12345"));
    }
}