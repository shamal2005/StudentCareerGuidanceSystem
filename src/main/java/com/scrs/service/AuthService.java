package com.scrs.service;

import com.scrs.dao.ProfileDAO;
import com.scrs.dao.UserDAO;
import com.scrs.model.StudentProfile;
import com.scrs.model.User;
import com.scrs.util.Session;
import org.mindrot.jbcrypt.BCrypt;

public class AuthService {
    private UserDAO userDAO = new UserDAO();
    private ProfileDAO profileDAO = new ProfileDAO();
    private String lastError = "";

    public boolean register(String username, String email, String password) {
        if (username == null || username.trim().isEmpty()) {
            lastError = "Username cannot be empty";
            return false;
        }
        if (email == null || !email.contains("@")) {
            lastError = "Invalid email format";
            return false;
        }
        if (password == null || password.length() < 6) {
            lastError = "Password must be at least 6 characters";
            return false;
        }
        if (userDAO.usernameExists(username)) {
            lastError = "Username already taken";
            return false;
        }
        if (userDAO.emailExists(email)) {
            lastError = "Email already exists";
            return false;
        }
        try {
            String hash = BCrypt.hashpw(password, BCrypt.gensalt());
            boolean success = userDAO.registerUser(username, email, hash);
            if (!success) {
                lastError = "Database failed to register user";
            }
            return success;
        } catch (Exception e) {
            lastError = "An error occurred: " + e.getMessage();
            return false;
        }
    }

    public boolean login(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            lastError = "Username and password cannot be empty";
            return false;
        }
        try {
            User user = userDAO.getUserByUsername(username);
            if (user == null) {
                lastError = "User not found";
                return false;
            }
            if (!BCrypt.checkpw(password, user.getPasswordHash())) {
                lastError = "Incorrect password";
                return false;
            }
            StudentProfile profile = profileDAO.getProfileByUserId(user.getId());
            if (profile != null) {
                Session.getInstance().login(user.getId(), username, profile.getId());
            } else {
                Session.getInstance().login(user.getId(), username, -1);
            }
            return true;
        } catch (Exception e) {
            lastError = "An error occurred: " + e.getMessage();
            return false;
        }
    }

    public String getLastError() {
        return lastError;
    }

    public void logout() {
        Session.getInstance().logout();
    }
}
