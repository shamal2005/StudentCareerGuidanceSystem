package com.scrs.service;

import com.scrs.dao.ProfileDAO;
import com.scrs.model.StudentProfile;
import com.scrs.util.Session;

public class ProfileService {
    private ProfileDAO profileDAO = new ProfileDAO();
    private String lastError = "";

    public boolean createProfile(String fullName, String department, int yearOfStudy) {
        int userId = Session.getInstance().getUserId();
        if (fullName == null || fullName.trim().isEmpty()) {
            lastError = "Full name cannot be empty";
            return false;
        }
        if (department == null || department.trim().isEmpty()) {
            lastError = "Department cannot be empty";
            return false;
        }
        if (yearOfStudy < 1 || yearOfStudy > 5) {
            lastError = "Year of study must be between 1 and 5";
            return false;
        }
        try {
            if (profileDAO.profileExists(userId)) {
                lastError = "Profile already exists";
                return false;
            }
            boolean success = profileDAO.createProfile(userId, fullName, department, yearOfStudy);
            if (success) {
                StudentProfile newProfile = profileDAO.getProfileByUserId(userId);
                if (newProfile != null) {
                    Session.getInstance().setStudentProfileId(newProfile.getId());
                }
            } else {
                lastError = "Database failed to create profile";
            }
            return success;
        } catch (Exception e) {
            lastError = "An error occurred: " + e.getMessage();
            return false;
        }
    }

    public StudentProfile getCurrentProfile() {
        int userId = Session.getInstance().getUserId();
        return profileDAO.getProfileByUserId(userId);
    }

    public boolean updateProfile(String fullName, String department, int yearOfStudy) {
        if (fullName == null || fullName.trim().isEmpty()) {
            lastError = "Full name cannot be empty";
            return false;
        }
        if (department == null || department.trim().isEmpty()) {
            lastError = "Department cannot be empty";
            return false;
        }
        if (yearOfStudy < 1 || yearOfStudy > 5) {
            lastError = "Year of study must be between 1 and 5";
            return false;
        }
        try {
            int userId = Session.getInstance().getUserId();
            boolean success = profileDAO.updateProfile(userId, fullName, department, yearOfStudy);
            if (!success) {
                lastError = "Database failed to update profile";
            }
            return success;
        } catch (Exception e) {
            lastError = "An error occurred: " + e.getMessage();
            return false;
        }
    }

    public boolean hasProfile() {
        int userId = Session.getInstance().getUserId();
        return profileDAO.profileExists(userId);
    }

    public String getLastError() {
        return lastError;
    }
}
