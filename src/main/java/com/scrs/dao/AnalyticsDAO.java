package com.scrs.dao;

import com.scrs.util.DBConnection;
import java.sql.*;
import java.util.*;

public class AnalyticsDAO {

    public Map<String, Integer> getSkillCountByCategory(int studentId) {
        String sql = "SELECT sc.name as category, COUNT(*) as count " +
                     "FROM student_skills ss " +
                     "JOIN skills_master sm ON ss.skill_id = sm.id " +
                     "JOIN skill_categories sc ON sm.category_id = sc.id " +
                     "WHERE ss.student_id = ? " +
                     "GROUP BY sc.name " +
                     "ORDER BY count DESC";
        Map<String, Integer> result = new LinkedHashMap<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                result.put(rs.getString("category"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    public Map<String, Integer> getTopSkillsAcrossAllStudents(int limit) {
        String sql = "SELECT sm.name as skill_name, COUNT(*) as count " +
                     "FROM student_skills ss " +
                     "JOIN skills_master sm ON ss.skill_id = sm.id " +
                     "GROUP BY sm.name " +
                     "ORDER BY count DESC LIMIT ?";
        Map<String, Integer> result = new LinkedHashMap<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, limit);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                result.put(rs.getString("skill_name"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    public Map<String, Integer> getStudentCountByLevel() {
        String sql = "SELECT " +
                     "  CASE " +
                     "    WHEN SUM(CASE proficiency_level " +
                     "             WHEN 'Beginner' THEN 1 " +
                     "             WHEN 'Intermediate' THEN 2 " +
                     "             WHEN 'Advanced' THEN 3 " +
                     "             ELSE 0 END) <= 10 THEN 'Beginner' " +
                     "    WHEN SUM(CASE proficiency_level " +
                     "             WHEN 'Beginner' THEN 1 " +
                     "             WHEN 'Intermediate' THEN 2 " +
                     "             WHEN 'Advanced' THEN 3 " +
                     "             ELSE 0 END) <= 25 THEN 'Intermediate' " +
                     "    ELSE 'Advanced' " +
                     "  END as level, " +
                     "  COUNT(*) as student_count " +
                     "FROM student_profiles sp " +
                     "LEFT JOIN student_skills sk ON sp.id = sk.student_id " +
                     "GROUP BY sp.id";
        
        String wrapperSql = "SELECT level, SUM(student_count) as total_count FROM (" + sql + ") as subquery GROUP BY level";
        
        Map<String, Integer> result = new LinkedHashMap<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(wrapperSql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                result.put(rs.getString("level"), rs.getInt("total_count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    public List<String> getStudentsWithMultipleCategories(int minCategories) {
        String sql = "SELECT u.username, COUNT(DISTINCT sc.name) as cat_count " +
                     "FROM users u " +
                     "JOIN student_profiles sp ON u.id = sp.user_id " +
                     "JOIN student_skills ss ON sp.id = ss.student_id " +
                     "JOIN skills_master sm ON ss.skill_id = sm.id " +
                     "JOIN skill_categories sc ON sm.category_id = sc.id " +
                     "GROUP BY u.id, u.username " +
                     "HAVING cat_count >= ? " +
                     "ORDER BY cat_count DESC";
        List<String> result = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, minCategories);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                result.add(rs.getString("username") + " (" + rs.getInt("cat_count") + " categories)");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    public Map<String, Double> getAverageScoreByDepartment() {
        String sql = "SELECT d.name as department, " +
                     "  AVG(CASE sk.proficiency_level " +
                     "      WHEN 'Beginner' THEN 1 " +
                     "      WHEN 'Intermediate' THEN 2 " +
                     "      WHEN 'Advanced' THEN 3 " +
                     "      ELSE 0 END) as avg_score " +
                     "FROM student_profiles sp " +
                     "JOIN departments d ON sp.department_id = d.id " +
                     "LEFT JOIN student_skills sk ON sp.id = sk.student_id " +
                     "GROUP BY d.name";
        Map<String, Double> result = new LinkedHashMap<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                double avg = rs.getDouble("avg_score");
                avg = Math.round(avg * 100.0) / 100.0;
                result.put(rs.getString("department"), avg);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }
}
