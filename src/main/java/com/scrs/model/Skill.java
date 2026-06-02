package com.scrs.model;

public class Skill {
    private int id;
    private int studentId;
    private String skillName;
    private String proficiencyLevel;
    private String category;

    public Skill() {
    }

    public Skill(int id, int studentId, String skillName, String proficiencyLevel, String category) {
        this.id = id;
        this.studentId = studentId;
        this.skillName = skillName;
        this.proficiencyLevel = proficiencyLevel;
        this.category = category;
    }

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

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public String getProficiencyLevel() {
        return proficiencyLevel;
    }

    public void setProficiencyLevel(String proficiencyLevel) {
        this.proficiencyLevel = proficiencyLevel;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    @Override
    public String toString() {
        return "Skill{" +
                "id=" + id +
                ", studentId=" + studentId +
                ", skillName='" + skillName + '\'' +
                ", proficiencyLevel='" + proficiencyLevel + '\'' +
                ", category='" + category + '\'' +
                '}';
    }
}
