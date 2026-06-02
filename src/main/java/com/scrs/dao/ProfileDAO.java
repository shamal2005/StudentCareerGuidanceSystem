package com.scrs.dao;

import com.scrs.model.StudentProfile;
import com.scrs.util.DBConnection;
import java.sql.*;

public class ProfileDAO {

    private int getOrInsertDepartment(Connection conn, String departmentName) throws SQLException {
        // Try to find the department first
        String selectSql = "SELECT id FROM departments WHERE name = ?";
        try (PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
            selectStmt.setString(1, departmentName);
            try (ResultSet rs = selectStmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }
        
        // If not found, insert it
        String insertSql = "INSERT INTO departments (name) VALUES (?)";
        try (PreparedStatement insertStmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            insertStmt.setString(1, departmentName);
            insertStmt.executeUpdate();
            try (ResultSet rs = insertStmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to get or insert department");
    }

    public boolean createProfile(int userId, String fullName, String department, int yearOfStudy) {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return false;
            
            try {
                conn.setAutoCommit(false);
                
                // Normalize department
                int departmentId = getOrInsertDepartment(conn, department);
                
                String sql = "INSERT INTO student_profiles (user_id, full_name, department_id, year_of_study) VALUES (?, ?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setInt(1, userId);
                    pstmt.setString(2, fullName);
                    pstmt.setInt(3, departmentId);
                    pstmt.setInt(4, yearOfStudy);
                    boolean success = pstmt.executeUpdate() > 0;
                    conn.commit();
                    return success;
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

    public StudentProfile getProfileByUserId(int userId) {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return null;
            
            String sql = "SELECT sp.*, d.name AS department FROM student_profiles sp " +
                         "JOIN departments d ON sp.department_id = d.id " +
                         "WHERE sp.user_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, userId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        return mapRowToProfile(rs);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean profileExists(int userId) {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return false;
            
            String sql = "SELECT COUNT(*) FROM student_profiles WHERE user_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, userId);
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

    public boolean updateProfile(int userId, String fullName, String department, int yearOfStudy) {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return false;
            
            try {
                conn.setAutoCommit(false);
                
                // Normalize department
                int departmentId = getOrInsertDepartment(conn, department);
                
                String sql = "UPDATE student_profiles SET full_name=?, department_id=?, year_of_study=? WHERE user_id=?";
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, fullName);
                    pstmt.setInt(2, departmentId);
                    pstmt.setInt(3, yearOfStudy);
                    pstmt.setInt(4, userId);
                    boolean success = pstmt.executeUpdate() > 0;
                    conn.commit();
                    return success;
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

    public StudentProfile getProfileByStudentId(int studentId) {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return null;
            
            String sql = "SELECT sp.*, d.name AS department FROM student_profiles sp " +
                         "JOIN departments d ON sp.department_id = d.id " +
                         "WHERE sp.id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, studentId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        return mapRowToProfile(rs);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private StudentProfile mapRowToProfile(ResultSet rs) throws SQLException {
        StudentProfile profile = new StudentProfile();
        profile.setId(rs.getInt("id"));
        profile.setUserId(rs.getInt("user_id"));
        profile.setFullName(rs.getString("full_name"));
        profile.setDepartment(rs.getString("department"));
        profile.setYearOfStudy(rs.getInt("year_of_study"));
        return profile;
    }
}
