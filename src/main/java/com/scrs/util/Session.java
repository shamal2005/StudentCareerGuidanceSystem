package com.scrs.util;

public class Session {
    private static Session instance;

    private int userId;
    private String username;
    private int studentProfileId;
    private boolean loggedIn;

    private Session() {
        logout();
    }

    public static Session getInstance() {
        if (instance == null) {
            instance = new Session();
        }
        return instance;
    }

    public void login(int userId, String username, int studentProfileId) {
        this.userId = userId;
        this.username = username;
        this.studentProfileId = studentProfileId;
        this.loggedIn = true;
    }

    public void logout() {
        this.userId = 0;
        this.username = null;
        this.studentProfileId = 0;
        this.loggedIn = false;
    }

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public int getStudentProfileId() {
        return studentProfileId;
    }

    public void setStudentProfileId(int studentProfileId) {
        this.studentProfileId = studentProfileId;
    }

    public boolean isLoggedIn() {
        return loggedIn;
    }
}
