package com.scrs.ai;

import com.scrs.model.Skill;
import java.util.*;

public class SkillScoringSystem {

    public static class SkillReport {
        private int totalSkills;
        private int totalScore;
        private String level;
        private Map<String, Integer> skillsByCategory = new HashMap<>();
        private Map<String, Integer> scoreByCategory = new HashMap<>();
        private String topCategory;
        private int progressToNextLevel;

        public int getTotalSkills() { return totalSkills; }
        public void setTotalSkills(int totalSkills) { this.totalSkills = totalSkills; }
        public int getTotalScore() { return totalScore; }
        public void setTotalScore(int totalScore) { this.totalScore = totalScore; }
        public String getLevel() { return level; }
        public void setLevel(String level) { this.level = level; }
        public Map<String, Integer> getSkillsByCategory() { return skillsByCategory; }
        public void setSkillsByCategory(Map<String, Integer> skillsByCategory) { this.skillsByCategory = skillsByCategory; }
        public Map<String, Integer> getScoreByCategory() { return scoreByCategory; }
        public void setScoreByCategory(Map<String, Integer> scoreByCategory) { this.scoreByCategory = scoreByCategory; }
        public String getTopCategory() { return topCategory; }
        public void setTopCategory(String topCategory) { this.topCategory = topCategory; }
        public int getProgressToNextLevel() { return progressToNextLevel; }
        public void setProgressToNextLevel(int progressToNextLevel) { this.progressToNextLevel = progressToNextLevel; }

        @Override
        public String toString() {
            return "SkillReport{" +
                    "totalSkills=" + totalSkills +
                    ", totalScore=" + totalScore +
                    ", level='" + level + '\'' +
                    ", topCategory='" + topCategory + '\'' +
                    ", progressToNextLevel=" + progressToNextLevel + "%" +
                    '}';
        }
    }

    public int getSkillWeight(String proficiencyLevel) {
        if (proficiencyLevel == null) return 0;
        switch (proficiencyLevel.toLowerCase()) {
            case "beginner": return 1;
            case "intermediate": return 2;
            case "advanced": return 3;
            default: return 0;
        }
    }

    public SkillReport generateReport(List<Skill> skills) {
        SkillReport report = new SkillReport();
        if (skills == null || skills.isEmpty()) {
            report.setLevel("Beginner");
            report.setProgressToNextLevel(0);
            return report;
        }

        int totalScore = 0;
        Map<String, Integer> counts = new HashMap<>();
        Map<String, Integer> scores = new HashMap<>();

        for (Skill s : skills) {
            int weight = getSkillWeight(s.getProficiencyLevel());
            totalScore += weight;
            String cat = s.getCategory();
            if (cat == null) cat = "Uncategorized";
            
            counts.put(cat, counts.getOrDefault(cat, 0) + 1);
            scores.put(cat, scores.getOrDefault(cat, 0) + weight);
        }

        report.setTotalSkills(skills.size());
        report.setTotalScore(totalScore);
        report.setSkillsByCategory(counts);
        report.setScoreByCategory(scores);

        String topCat = null;
        int maxCount = -1;
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                topCat = entry.getKey();
            }
        }
        report.setTopCategory(topCat);

        if (totalScore <= 10) {
            report.setLevel("Beginner");
            report.setProgressToNextLevel((totalScore * 100) / 11);
        } else if (totalScore <= 25) {
            report.setLevel("Intermediate");
            report.setProgressToNextLevel(((totalScore - 11) * 100) / 15);
        } else {
            report.setLevel("Advanced");
            report.setProgressToNextLevel(100);
        }

        return report;
    }
}
