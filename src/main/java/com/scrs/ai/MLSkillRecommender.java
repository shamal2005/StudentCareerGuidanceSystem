package com.scrs.ai;

import com.scrs.model.Skill;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Machine Learning User-Based Collaborative Filtering System.
 * Uses K-Nearest Neighbors (KNN) with Cosine Similarity to recommend skills.
 */
public class MLSkillRecommender {

    // Helper class to store recommendation results
    public static class RecommendedSkill implements Comparable<RecommendedSkill> {
        private String skillName;
        private double recommendationScore;

        public RecommendedSkill(String skillName, double recommendationScore) {
            this.skillName = skillName;
            this.recommendationScore = recommendationScore;
        }

        public String getSkillName() { return skillName; }
        public double getRecommendationScore() { return recommendationScore; }

        @Override
        public int compareTo(RecommendedSkill o) {
            return Double.compare(o.recommendationScore, this.recommendationScore); // descending
        }
    }

    /**
     * Converts a list of skills into a vector (map of skillName to proficiency weight).
     */
    private Map<String, Integer> createSkillVector(List<Skill> skills) {
        Map<String, Integer> vector = new HashMap<>();
        for (Skill s : skills) {
            int weight = 1; // Beginner
            if ("Intermediate".equalsIgnoreCase(s.getProficiencyLevel())) weight = 2;
            else if ("Advanced".equalsIgnoreCase(s.getProficiencyLevel())) weight = 3;
            vector.put(s.getSkillName().toLowerCase(Locale.ROOT), weight);
        }
        return vector;
    }

    /**
     * Calculates the Cosine Similarity between two skill vectors.
     */
    private double calculateCosineSimilarity(Map<String, Integer> vec1, Map<String, Integer> vec2) {
        Set<String> allKeys = new HashSet<>(vec1.keySet());
        allKeys.addAll(vec2.keySet());

        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        for (String key : allKeys) {
            double v1 = vec1.getOrDefault(key, 0);
            double v2 = vec2.getOrDefault(key, 0);

            dotProduct += v1 * v2;
            norm1 += v1 * v1;
            norm2 += v2 * v2;
        }

        if (norm1 == 0 || norm2 == 0) return 0.0;
        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /**
     * Recommends skills based on K-Nearest Neighbors collaborative filtering.
     * @param activeUserId The ID of the student to recommend skills for.
     * @param allSkills List of all skills for all students (the dataset).
     * @param k The number of nearest neighbors to consider.
     * @param topN The number of top recommendations to return.
     */
    public List<RecommendedSkill> recommendSkills(int activeUserId, List<Skill> allSkills, int k, int topN) {
        // 1. Group skills by student
        Map<Integer, List<Skill>> studentSkillsMap = allSkills.stream()
                .collect(Collectors.groupingBy(Skill::getStudentId));

        if (!studentSkillsMap.containsKey(activeUserId)) {
            return Collections.emptyList(); // Active user has no skills, cannot compute similarity
        }

        // 2. Create vector for active user
        Map<String, Integer> activeUserVector = createSkillVector(studentSkillsMap.get(activeUserId));

        // 3. Calculate Cosine Similarity with all other students
        Map<Integer, Double> similarityScores = new HashMap<>();
        for (Map.Entry<Integer, List<Skill>> entry : studentSkillsMap.entrySet()) {
            int studentId = entry.getKey();
            if (studentId == activeUserId) continue;

            Map<String, Integer> otherUserVector = createSkillVector(entry.getValue());
            double similarity = calculateCosineSimilarity(activeUserVector, otherUserVector);
            
            if (similarity > 0) {
                similarityScores.put(studentId, similarity);
            }
        }

        // 4. Find Top-K Nearest Neighbors
        List<Map.Entry<Integer, Double>> nearestNeighbors = similarityScores.entrySet().stream()
                .sorted(Map.Entry.<Integer, Double>comparingByValue().reversed())
                .limit(k)
                .collect(Collectors.toList());

        // 5. Aggregate skills from nearest neighbors that active user doesn't have
        Map<String, Double> recommendedSkillScores = new HashMap<>();
        
        for (Map.Entry<Integer, Double> neighbor : nearestNeighbors) {
            int neighborId = neighbor.getKey();
            double similarity = neighbor.getValue();
            
            List<Skill> neighborSkills = studentSkillsMap.get(neighborId);
            for (Skill s : neighborSkills) {
                String skillName = s.getSkillName().toLowerCase(Locale.ROOT);
                // If active user doesn't have this skill
                if (!activeUserVector.containsKey(skillName)) {
                    // Score = similarity * proficiency_weight
                    int weight = 1;
                    if ("Intermediate".equalsIgnoreCase(s.getProficiencyLevel())) weight = 2;
                    else if ("Advanced".equalsIgnoreCase(s.getProficiencyLevel())) weight = 3;

                    double currentScore = recommendedSkillScores.getOrDefault(s.getSkillName(), 0.0);
                    recommendedSkillScores.put(s.getSkillName(), currentScore + (similarity * weight));
                }
            }
        }

        // 6. Sort and return top N recommendations
        return recommendedSkillScores.entrySet().stream()
                .map(e -> new RecommendedSkill(e.getKey(), e.getValue()))
                .sorted()
                .limit(topN)
                .collect(Collectors.toList());
    }
}
