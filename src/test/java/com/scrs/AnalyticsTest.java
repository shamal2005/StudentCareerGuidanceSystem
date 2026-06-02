package com.scrs;

import com.scrs.dao.AnalyticsDAO;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AnalyticsTest {

    private final AnalyticsDAO dao = new AnalyticsDAO();

    @Test
    @Order(1)
    public void testSkillCountByCategory() {
        Map<String, Integer> map = dao.getSkillCountByCategory(1);
        assertNotNull(map);
        System.out.println("--- testSkillCountByCategory ---");
        map.forEach((k, v) -> System.out.println(k + ": " + v));
    }

    @Test
    @Order(2)
    public void testTopSkillsAcrossAllStudents() {
        Map<String, Integer> map = dao.getTopSkillsAcrossAllStudents(5);
        assertNotNull(map);
        System.out.println("--- testTopSkillsAcrossAllStudents ---");
        map.forEach((k, v) -> System.out.println(k + ": " + v));
    }

    @Test
    @Order(3)
    public void testStudentCountByLevel() {
        Map<String, Integer> map = dao.getStudentCountByLevel();
        assertNotNull(map);
        System.out.println("--- testStudentCountByLevel ---");
        map.forEach((k, v) -> System.out.println(k + ": " + v));
    }

    @Test
    @Order(4)
    public void testAverageScoreByDepartment() {
        Map<String, Double> map = dao.getAverageScoreByDepartment();
        assertNotNull(map);
        System.out.println("--- testAverageScoreByDepartment ---");
        map.forEach((k, v) -> System.out.println(k + ": " + v));
    }

    @Test
    @Order(5)
    public void testStudentsWithMultipleCategories() {
        List<String> list = dao.getStudentsWithMultipleCategories(2);
        assertNotNull(list);
        System.out.println("--- testStudentsWithMultipleCategories ---");
        list.forEach(System.out::println);
    }
}
