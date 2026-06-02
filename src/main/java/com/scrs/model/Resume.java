package com.scrs.model;

public class Resume {
    private int id;
    private int studentId;
    private String name;
    private String education;
    private double cgpa;
    private String experience;
    private String certificates;
    private String githubLink;
    private String linkedinLink;
    private String profilePhotoPath;

    public Resume() {
    }

    public Resume(int studentId, String name, String education, double cgpa, String experience, String certificates,
            String githubLink, String linkedinLink, String profilePhotoPath) {
        this.studentId = studentId;
        this.name = name;
        this.education = education;
        this.cgpa = cgpa;
        this.experience = experience;
        this.certificates = certificates;
        this.githubLink = githubLink;
        this.linkedinLink = linkedinLink;
        this.profilePhotoPath = profilePhotoPath;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEducation() {
        return education;
    }

    public void setEducation(String education) {
        this.education = education;
    }

    public double getCgpa() {
        return cgpa;
    }

    public void setCgpa(double cgpa) {
        this.cgpa = cgpa;
    }

    public String getExperience() {
        return experience;
    }

    public void setExperience(String experience) {
        this.experience = experience;
    }

    public String getCertificates() {
        return certificates;
    }

    public void setCertificates(String certificates) {
        this.certificates = certificates;
    }

    public String getGithubLink() {
        return githubLink;
    }

    public void setGithubLink(String githubLink) {
        this.githubLink = githubLink;
    }

    public String getLinkedinLink() {
        return linkedinLink;
    }

    public void setLinkedinLink(String linkedinLink) {
        this.linkedinLink = linkedinLink;
    }

    public String getProfilePhotoPath() {
        return profilePhotoPath;
    }

    public void setProfilePhotoPath(String profilePhotoPath) {
        this.profilePhotoPath = profilePhotoPath;
    }
}
