package com.zhaoyuyang.crs.service;

import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.enums.UserRole;
import com.zhaoyuyang.crs.exception.PasswordMismatchException;
import com.zhaoyuyang.crs.exception.ParameterEmptyException;
import com.zhaoyuyang.crs.exception.PermissionDeniedException;
import com.zhaoyuyang.crs.exception.UserAlreadyExistsException;
import com.zhaoyuyang.crs.exception.UserNotFoundException;
import com.zhaoyuyang.crs.support.TestHarness;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class UserServiceTest {

    private final UserService service = UserService.getInstance();

    @Before
    public void setUp() {
        TestHarness.clearAll();
    }

    @Test
    public void registerPersistsUserWithGeneratedId() {
        User user = service.register("alice", UserRole.STUDENT, "secret1");
        assertTrue(user.getUserId() > 0);
        assertEquals("alice", user.getUsername());
        User loaded = service.findByUsername("alice");
        assertEquals(user.getUserId(), loaded.getUserId());
    }

    @Test(expected = UserAlreadyExistsException.class)
    public void registerDuplicateUsernameFails() {
        service.register("dup", UserRole.STUDENT, "secret1");
        service.register("dup", UserRole.ADMIN, "secret2");
    }

    @Test(expected = ParameterEmptyException.class)
    public void registerBlankUsernameFails() {
        service.register("   ", UserRole.STUDENT, "secret1");
    }

    @Test(expected = ParameterEmptyException.class)
    public void registerBlankPasswordFails() {
        service.register("alice", UserRole.STUDENT, "");
    }

    @Test
    public void loginSuccessReturnsUser() {
        service.register("bob", UserRole.ADMIN, "secret1");
        User user = service.login("bob", "secret1");
        assertEquals("bob", user.getUsername());
        assertEquals(UserRole.ADMIN, user.getRole());
    }

    @Test(expected = UserNotFoundException.class)
    public void loginUnknownUserFails() {
        service.login("ghost", "x");
    }

    @Test(expected = PasswordMismatchException.class)
    public void loginWrongPasswordFails() {
        service.register("carol", UserRole.STUDENT, "secret1");
        service.login("carol", "wrong");
    }

    @Test(expected = ParameterEmptyException.class)
    public void loginBlankUsernameFails() {
        service.login("", "x");
    }

    @Test(expected = UserNotFoundException.class)
    public void findByUsernameUnknownFails() {
        service.findByUsername("ghost");
    }

    @Test
    public void roleChecksIdentifyAdminAndStudent() {
        User admin = TestHarness.persistAdmin("a");
        User student = TestHarness.persistStudent("s");
        assertTrue(UserService.isAdmin(admin));
        assertFalse(UserService.isAdmin(student));
        assertFalse(UserService.isAdmin(null));
        assertTrue(UserService.isStudent(student));
        assertFalse(UserService.isStudent(admin));
        assertFalse(UserService.isStudent(null));
    }

    @Test(expected = PermissionDeniedException.class)
    public void requireAdminRejectsStudent() {
        UserService.requireAdmin(TestHarness.student("s"));
    }

    @Test(expected = PermissionDeniedException.class)
    public void requireStudentRejectsAdmin() {
        UserService.requireStudent(TestHarness.admin("a"));
    }

    @Test
    public void validatorsEnforceMinimumLengths() {
        assertTrue(UserService.isValidUsername("abc"));
        assertFalse(UserService.isValidUsername("ab"));
        assertFalse(UserService.isValidUsername(null));
        assertFalse(UserService.isValidUsername(""));

        assertTrue(UserService.isValidPassword("123456"));
        assertFalse(UserService.isValidPassword("12345"));
        assertFalse(UserService.isValidPassword(null));
    }

    @Test
    public void registerAndLoginRoundTrip() {
        service.register("dave", UserRole.STUDENT, "pw12345");
        User logged = service.login("dave", "pw12345");
        assertNotNull(logged);
        assertEquals(UserRole.STUDENT, logged.getRole());
    }
}