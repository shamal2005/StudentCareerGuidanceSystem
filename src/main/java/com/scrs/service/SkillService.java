package com.scrs.service;

import com.scrs.ai.MLSkillRecommender;
import com.scrs.dao.SkillDAO;
import com.scrs.model.Skill;
import com.scrs.util.Session;
import java.util.List;

public class SkillService {
    private SkillDAO skillDAO = new SkillDAO();
    private String lastError = "";

    public boolean addSkill(String skillName, String proficiencyLevel, String category) {
        int studentId = Session.getInstance().getStudentProfileId();
        if (studentId == -1 || studentId == 0) {
            lastError = "Please complete your profile first";
            return false;
        }
        if (skillName == null || skillName.trim().isEmpty()) {
            lastError = "Skill name cannot be empty";
            return false;
        }
        if (proficiencyLevel == null || !(proficiencyLevel.equals("Beginner") || proficiencyLevel.equals("Intermediate") || proficiencyLevel.equals("Advanced"))) {
            lastError = "Proficiency level must be Beginner, Intermediate, or Advanced";
            return false;
        }
        if (category == null || category.trim().isEmpty()) {
            lastError = "Category cannot be empty";
            return false;
        }
        
        try {
            if (skillDAO.skillExists(studentId, skillName)) {
                lastError = "Skill already exists";
                return false;
            }
            boolean success = skillDAO.addSkill(studentId, skillName, proficiencyLevel, category);
            if (!success) {
                lastError = "Failed to add skill in database";
            }
            return success;
        } catch (Exception e) {
            lastError = "An error occurred: " + e.getMessage();
            return false;
        }
    }

    public List<Skill> getCurrentStudentSkills() {
        int studentId = Session.getInstance().getStudentProfileId();
        return skillDAO.getSkillsByStudentId(studentId);
    }

    public boolean deleteSkill(int skillId) {
        try {
            boolean success = skillDAO.deleteSkill(skillId);
            if (!success) {
                lastError = "Failed to delete skill in database";
            }
            return success;
        } catch (Exception e) {
            lastError = "An error occurred: " + e.getMessage();
            return false;
        }
    }

    public int getSkillCount() {
        int studentId = Session.getInstance().getStudentProfileId();
        return skillDAO.getSkillCountByStudentId(studentId);
    }

    public List<MLSkillRecommender.RecommendedSkill> getMLRecommendedSkills(int k, int topN) {
        int studentId = Session.getInstance().getStudentProfileId();
        if (studentId == -1 || studentId == 0) {
            return List.of();
        }
        List<Skill> allSkills = skillDAO.getAllStudentSkills();
        MLSkillRecommender recommender = new MLSkillRecommender();
        return recommender.recommendSkills(studentId, allSkills, k, topN);
    }

    public String getLastError() {
        return lastError;
    }
}
