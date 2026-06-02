package com.scrs;

import com.scrs.dao.ProfileDAO;
import com.scrs.dao.SkillDAO;
import com.scrs.dao.UserDAO;
import com.scrs.model.Skill;
import com.scrs.model.StudentProfile;
import com.scrs.model.User;
import com.scrs.util.DBConnection;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.sql.Connection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class DAOTest {

    @Test
    @Order(1)
    public void testDBConnection() {
        Connection conn = DBConnection.getConnection();
        assertNotNull(conn, "Database connection should not be null");
        System.out.println("DB Connection: OK");
    }

    @Test
    @Order(2)
    public void testGetUserByUsername() {
        UserDAO userDao = new UserDAO();
        User user = userDao.getUserByUsername("john_doe");
        assertNotNull(user, "User john_doe should exist");
        assertEquals("john_doe", user.getUsername(), "Username should match");
        System.out.println(user.toString());
    }

    @Test
    @Order(3)
    public void testGetProfileByUserId() {
        ProfileDAO profileDao = new ProfileDAO();
        // Assuming user 1 is John Doe from the database_setup.sql script
        StudentProfile profile = profileDao.getProfileByUserId(1);
        assertNotNull(profile, "Profile for user_id 1 should exist");
        assertEquals("Computer Science", profile.getDepartment(), "Department should match");
        System.out.println(profile.toString());
    }

    @Test
    @Order(4)
    public void testGetSkillsByStudentId() {
        SkillDAO skillDao = new SkillDAO();
        // Assuming profile with id 1 belongs to John Doe
        List<Skill> skills = skillDao.getSkillsByStudentId(1);
        assertNotNull(skills, "Skills list should not be null");
        assertTrue(skills.size() >= 1, "There should be at least 1 skill");
        for (Skill skill : skills) {
            System.out.println(skill.toString());
        }
    }
}
