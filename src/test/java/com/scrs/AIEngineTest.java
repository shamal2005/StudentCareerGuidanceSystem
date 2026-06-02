package com.scrs;

import com.scrs.ai.CareerRecommendationEngine;
import com.scrs.ai.GeminiAIService;
import com.scrs.ai.SkillScoringSystem;
import com.scrs.model.Skill;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AIEngineTest {

    private List<Skill> getTestSkills() {
        List<Skill> skills = new ArrayList<>();
        skills.add(new Skill(1, 1, "Java", "Intermediate", "Programming"));
        skills.add(new Skill(2, 1, "Python", "Advanced", "Programming"));
        skills.add(new Skill(3, 1, "MySQL", "Beginner", "Database"));
        skills.add(new Skill(4, 1, "Machine Learning", "Intermediate", "AI"));
        return skills;
    }

    @Test
    @Order(1)
    public void testSkillScoring() {
        SkillScoringSystem scoringSystem = new SkillScoringSystem();
        List<Skill> skills = getTestSkills();
        SkillScoringSystem.SkillReport report = scoringSystem.generateReport(skills);

        assertNotNull(report);
        assertEquals(4, report.getTotalSkills());
        assertEquals(8, report.getTotalScore()); // 2 + 3 + 1 + 2 = 8
        assertNotNull(report.getLevel());

        System.out.println("--- Skill Scoring Report ---");
        System.out.println(report);
    }

    @Test
    @Order(2)
    public void testCareerRecommendation() {
        CareerRecommendationEngine engine = new CareerRecommendationEngine();
        List<Skill> skills = getTestSkills();

        List<CareerRecommendationEngine.CareerMatch> matches = engine.getTopCareerMatches(skills, 3);
        assertNotNull(matches);
        assertTrue(matches.size() >= 1);

        System.out.println("--- Career Recommendations ---");
        for (CareerRecommendationEngine.CareerMatch match : matches) {
            System.out.println(match.toString());
        }
    }

    @Test
    @Order(3)
    public void testMissingSkillsForCareer() {
        CareerRecommendationEngine engine = new CareerRecommendationEngine();
        List<Skill> skills = getTestSkills();

        List<String> missing = engine.getMissingSkillsForCareer("Backend Developer", skills);
        assertNotNull(missing);

        System.out.println("--- Missing Skills for Backend Developer ---");
        System.out.println(missing);
    }

    @Test
    @Order(4)
    public void testGeminiAPIConnection() {
        GeminiAIService apiService = new GeminiAIService();
        String result = apiService.getCareerGuidance("Test Student",
                List.of("Java", "MySQL", "Python"), "Intermediate");

        assertNotNull(result);
        assertTrue(result.length() > 10);

        System.out.println("--- Gemini API Guidance Response ---");
        System.out.println(result.substring(0, Math.min(result.length(), 200)) + "...");
    }
}
