package com.scrs.dao;

import com.scrs.model.Skill;
import com.scrs.util.DBConnection;
import java.sql.*;
import java.util.*;

public class SkillDAO {

    private int getOrInsertCategory(Connection conn, String categoryName) throws SQLException {
        String selectSql = "SELECT id FROM skill_categories WHERE name = ?";
        try (PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
            selectStmt.setString(1, categoryName);
            try (ResultSet rs = selectStmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }
        
        String insertSql = "INSERT INTO skill_categories (name) VALUES (?)";
        try (PreparedStatement insertStmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            insertStmt.setString(1, categoryName);
            insertStmt.executeUpdate();
            try (ResultSet rs = insertStmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to get or insert category");
    }

    private int getOrInsertSkillMaster(Connection conn, String skillName, int categoryId) throws SQLException {
        String selectSql = "SELECT id FROM skills_master WHERE name = ?";
        try (PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
            selectStmt.setString(1, skillName);
            try (ResultSet rs = selectStmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }
        
        String insertSql = "INSERT INTO skills_master (name, category_id) VALUES (?, ?)";
        try (PreparedStatement insertStmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            insertStmt.setString(1, skillName);
            insertStmt.setInt(2, categoryId);
            insertStmt.executeUpdate();
            try (ResultSet rs = insertStmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to get or insert skill_master");
    }

    public boolean addSkill(int studentId, String skillName, String proficiencyLevel, String category) {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return false;
            
            try {
                conn.setAutoCommit(false);
                
                // Normalize category
                int categoryId = getOrInsertCategory(conn, category);
                
                // Normalize skill
                int skillId = getOrInsertSkillMaster(conn, skillName, categoryId);
                
                // Insert junction
                String sql = "INSERT INTO student_skills (student_id, skill_id, proficiency_level) VALUES (?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setInt(1, studentId);
                    pstmt.setInt(2, skillId);
                    pstmt.setString(3, proficiencyLevel);
                    boolean success = pstmt.executeUpdate() > 0;
                    conn.commit();
                    return success;
                } catch (SQLIntegrityConstraintViolationException e) {
                    System.out.println("Skill already exists for student");
                    conn.rollback();
                    return false;
                }
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Skill> getSkillsByStudentId(int studentId) {
        List<Skill> skills = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return skills;
            
            String sql = "SELECT ss.id, ss.student_id, sm.name as skill_name, ss.proficiency_level, sc.name as category " +
                         "FROM student_skills ss " +
                         "JOIN skills_master sm ON ss.skill_id = sm.id " +
                         "JOIN skill_categories sc ON sm.category_id = sc.id " +
                         "WHERE ss.student_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, studentId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        skills.add(mapRowToSkill(rs));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return skills;
    }

    public boolean deleteSkill(int skillId) {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return false;
            
            String sql = "DELETE FROM student_skills WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, skillId);
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean skillExists(int studentId, String skillName) {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return false;
            
            String sql = "SELECT COUNT(*) FROM student_skills ss " +
                         "JOIN skills_master sm ON ss.skill_id = sm.id " +
                         "WHERE ss.student_id = ? AND sm.name = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, studentId);
                pstmt.setString(2, skillName);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1) > 0;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public int getSkillCountByStudentId(int studentId) {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return 0;
            
            String sql = "SELECT COUNT(*) FROM student_skills WHERE student_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, studentId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public List<Skill> getSkillsByCategory(int studentId, String category) {
        List<Skill> skills = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return skills;
            
            String sql = "SELECT ss.id, ss.student_id, sm.name as skill_name, ss.proficiency_level, sc.name as category " +
                         "FROM student_skills ss " +
                         "JOIN skills_master sm ON ss.skill_id = sm.id " +
                         "JOIN skill_categories sc ON sm.category_id = sc.id " +
                         "WHERE ss.student_id = ? AND sc.name = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, studentId);
                pstmt.setString(2, category);
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        skills.add(mapRowToSkill(rs));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return skills;
    }

    public List<Skill> getAllStudentSkills() {
        List<Skill> skills = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return skills;
            
            String sql = "SELECT ss.id, ss.student_id, sm.name as skill_name, ss.proficiency_level, sc.name as category " +
                         "FROM student_skills ss " +
                         "JOIN skills_master sm ON ss.skill_id = sm.id " +
                         "JOIN skill_categories sc ON sm.category_id = sc.id";
            try (PreparedStatement pstmt = conn.prepareStatement(sql);
                 ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    skills.add(mapRowToSkill(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return skills;
    }

    private Skill mapRowToSkill(ResultSet rs) throws SQLException {
        Skill skill = new Skill();
        skill.setId(rs.getInt("id"));
        skill.setStudentId(rs.getInt("student_id"));
        skill.setSkillName(rs.getString("skill_name"));
        skill.setProficiencyLevel(rs.getString("proficiency_level"));
        skill.setCategory(rs.getString("category"));
        return skill;
    }
}
