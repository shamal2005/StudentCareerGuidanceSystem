package com.scrs;

import com.scrs.service.AuthService;
import com.scrs.service.ProfileService;
import com.scrs.service.SkillService;
import com.scrs.util.Session;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ServiceTest {

    @Test
    @Order(1)
    public void testRegisterNewUser() {
        AuthService authService = new AuthService();
        boolean res = authService.register("test_student", "student@test.com", "password123");
        assertTrue(res, "Registration should succeed. Error: " + authService.getLastError());
        System.out.println("Registration: OK");
    }

    @Test
    @Order(2)
    public void testLoginSuccess() {
        AuthService authService = new AuthService();
        boolean res = authService.login("test_student", "password123");
        assertTrue(res, "Login should succeed. Error: " + authService.getLastError());
        assertTrue(Session.getInstance().isLoggedIn(), "Session should indicate logged in");
        assertEquals("test_student", Session.getInstance().getUsername());
        System.out.println("Login: OK");
        System.out.println("Session username: " + Session.getInstance().getUsername());
    }

    @Test
    @Order(3)
    public void testLoginWrongPassword() {
        AuthService authService = new AuthService();
        boolean res = authService.login("test_student", "wrongpassword");
        assertFalse(res, "Login should fail with wrong password");
        System.out.println("Wrong password rejected: OK");
    }

    @Test
    @Order(4)
    public void testLoginNonExistentUser() {
        AuthService authService = new AuthService();
        boolean res = authService.login("nobody", "password");
        assertFalse(res, "Login should fail for non-existent user");
        System.out.println("Non-existent user rejected: OK");
    }

    @Test
    @Order(5)
    public void testCreateProfile() {
        AuthService authService = new AuthService();
        authService.login("test_student", "password123");
        
        ProfileService profileService = new ProfileService();
        boolean res = profileService.createProfile("Test Student", "Computer Science", 2);
        assertTrue(res, "Profile creation should succeed. Error: " + profileService.getLastError());
        System.out.println("Profile created: OK");
    }

    @Test
    @Order(6)
    public void testAddSkill() {
        AuthService authService = new AuthService();
        authService.login("test_student", "password123");
        
        SkillService skillService = new SkillService();
        boolean res = skillService.addSkill("Java", "Intermediate", "Programming");
        assertTrue(res, "Skill add should succeed. Error: " + skillService.getLastError());
        System.out.println("Skill added: OK");
    }

    @Test
    @Order(7)
    public void testDuplicateSkill() {
        AuthService authService = new AuthService();
        authService.login("test_student", "password123");
        
        SkillService skillService = new SkillService();
        boolean res = skillService.addSkill("Java", "Intermediate", "Programming");
        assertFalse(res, "Duplicate skill should be rejected.");
        System.out.println("Duplicate skill rejected: OK");
    }

    @Test
    @Order(8)
    public void testLogout() {
        AuthService authService = new AuthService();
        authService.logout();
        assertFalse(Session.getInstance().isLoggedIn(), "Session logged in should be false after logout");
        System.out.println("Logout: OK");
    }
}
