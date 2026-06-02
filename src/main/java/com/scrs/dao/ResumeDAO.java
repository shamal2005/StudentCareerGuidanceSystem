package com.scrs.dao;

import com.scrs.model.Resume;
import com.scrs.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ResumeDAO {

    public Resume getResumeByStudentId(int studentId) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return null;

        String sql = "SELECT * FROM resumes WHERE student_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Resume resume = new Resume();
                    resume.setId(rs.getInt("id"));
                    resume.setStudentId(rs.getInt("student_id"));
                    resume.setName(rs.getString("name"));
                    resume.setEducation(rs.getString("education"));
                    resume.setCgpa(rs.getDouble("cgpa"));
                    resume.setExperience(rs.getString("experience"));
                    resume.setCertificates(rs.getString("certificates"));
                    resume.setGithubLink(rs.getString("github_link"));
                    resume.setLinkedinLink(rs.getString("linkedin_link"));
                    resume.setProfilePhotoPath(rs.getString("profile_photo_path"));
                    return resume;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean saveOrUpdateResume(Resume resume) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;

        // Check if it exists
        if (getResumeByStudentId(resume.getStudentId()) != null) {
            String sql = "UPDATE resumes SET name=?, education=?, cgpa=?, experience=?, certificates=?, github_link=?, linkedin_link=?, profile_photo_path=? WHERE student_id=?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, resume.getName());
                pstmt.setString(2, resume.getEducation());
                pstmt.setDouble(3, resume.getCgpa());
                pstmt.setString(4, resume.getExperience());
                pstmt.setString(5, resume.getCertificates());
                pstmt.setString(6, resume.getGithubLink());
                pstmt.setString(7, resume.getLinkedinLink());
                pstmt.setString(8, resume.getProfilePhotoPath());
                pstmt.setInt(9, resume.getStudentId());
                return pstmt.executeUpdate() > 0;
            } catch (SQLException e) {
                e.printStackTrace();
                return false;
            }
        } else {
            String sql = "INSERT INTO resumes (student_id, name, education, cgpa, experience, certificates, github_link, linkedin_link, profile_photo_path) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, resume.getStudentId());
                pstmt.setString(2, resume.getName());
                pstmt.setString(3, resume.getEducation());
                pstmt.setDouble(4, resume.getCgpa());
                pstmt.setString(5, resume.getExperience());
                pstmt.setString(6, resume.getCertificates());
                pstmt.setString(7, resume.getGithubLink());
                pstmt.setString(8, resume.getLinkedinLink());
                pstmt.setString(9, resume.getProfilePhotoPath());
                return pstmt.executeUpdate() > 0;
            } catch (SQLException e) {
                e.printStackTrace();
                return false;
            }
        }
    }
}
