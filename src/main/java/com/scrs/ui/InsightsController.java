package com.scrs.ui;

import com.scrs.ai.CareerRecommendationEngine;
import com.scrs.ai.MLSkillRecommender;
import com.scrs.ai.SkillScoringSystem;
import com.scrs.model.Skill;
import com.scrs.service.AuthService;
import com.scrs.service.SkillService;
import com.scrs.util.SceneManager;
import com.scrs.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;
import java.util.Map;

public class InsightsController {

    @FXML private Label userName;
    @FXML private Label userLevel;
    @FXML private Button navDashboard;
    @FXML private Button navSkills;
    @FXML private Button navInsights;
    @FXML private Button navAI;
    @FXML private Button logoutBtn;

    @FXML private Label levelLabel;
    @FXML private Label scoreLabel;
    @FXML private Label topCategoryLabel;
    @FXML private ProgressBar levelProgressBar;

    @FXML private Label topCareerTitle;
    @FXML private Label topCareerScore;
    @FXML private Label topCareerReason;

    @FXML private ListView<String> careerMatchesList;
    @FXML private Label missingSkillsLabel;
    @FXML private Label platformStatsLabel;
    @FXML private ListView<String> mlRecommendationsList;

    private SkillService skillService = new SkillService();
    private SkillScoringSystem scorer = new SkillScoringSystem();
    private CareerRecommendationEngine recommender = new CareerRecommendationEngine();
    private AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        userName.setText("Welcome, " + Session.getInstance().getUsername());

        List<Skill> skills = skillService.getCurrentStudentSkills();
        SkillScoringSystem.SkillReport report = scorer.generateReport(skills);

        userLevel.setText(report.getLevel());
        userLevel.getStyleClass().clear();
        if (report.getLevel().equalsIgnoreCase("Beginner")) {
            userLevel.getStyleClass().add("badge-beginner");
        } else if (report.getLevel().equalsIgnoreCase("Intermediate")) {
            userLevel.getStyleClass().add("badge-intermediate");
        } else {
            userLevel.getStyleClass().add("badge-advanced");
        }

        levelLabel.setText("Level: " + report.getLevel());
        scoreLabel.setText("Score: " + report.getTotalScore());
        String topCat = report.getTopCategory();
        topCategoryLabel.setText("Top Category: " + (topCat != null ? topCat : "None"));
        levelProgressBar.setProgress(report.getProgressToNextLevel() / 100.0);

        List<CareerRecommendationEngine.CareerMatch> topCareers = recommender.getTopCareerMatches(skills, 10);
        careerMatchesList.getItems().clear();

        if (skills.isEmpty() || topCareers.isEmpty()) {
            topCareerTitle.setText("No Careers Matched");
            topCareerScore.setText("Score: 0");
            topCareerReason.setText("Add skills to see your career matches.");
            missingSkillsLabel.setText("N/A");
            careerMatchesList.getItems().add("No skills added yet");
        } else {
            CareerRecommendationEngine.CareerMatch bestMatch = topCareers.get(0);
            topCareerTitle.setText(bestMatch.getCareerTitle());
            topCareerScore.setText("Match Score: " + bestMatch.getMatchScore());
            topCareerReason.setText(bestMatch.getReason());

            for (CareerRecommendationEngine.CareerMatch m : topCareers) {
                careerMatchesList.getItems().add(m.getCareerTitle() + " - " + m.getMatchPercentage() + "% match - " + m.getReason());
            }

            List<String> missing = recommender.getMissingSkillsForCareer(bestMatch.getCareerTitle(), skills);
            if (missing.isEmpty()) {
                missingSkillsLabel.setText("You have all required skills! Build some projects to stand out.");
            } else {
                missingSkillsLabel.setText(String.join(", ", missing));
            }
        }
        
        
        loadMLRecommendations();
        loadPlatformAnalytics();
    }

    private void loadMLRecommendations() {
        if (mlRecommendationsList != null) {
            mlRecommendationsList.getItems().clear();
            List<MLSkillRecommender.RecommendedSkill> recommendedSkills = skillService.getMLRecommendedSkills(5, 5);
            
            if (recommendedSkills.isEmpty()) {
                mlRecommendationsList.getItems().add("Not enough peer data or skills to generate ML recommendations.");
            } else {
                for (MLSkillRecommender.RecommendedSkill skill : recommendedSkills) {
                    mlRecommendationsList.getItems().add(
                        String.format("%s (Confidence Score: %.2f)", skill.getSkillName(), skill.getRecommendationScore())
                    );
                }
            }
        }
    }

    private void loadPlatformAnalytics() {
        com.scrs.dao.AnalyticsDAO analyticsDAO = new com.scrs.dao.AnalyticsDAO();
        Map<String, Integer> topSkills = analyticsDAO.getTopSkillsAcrossAllStudents(5);
        Map<String, Integer> studentsByLevel = analyticsDAO.getStudentCountByLevel();
        Map<String, Double> avgScoreByDept = analyticsDAO.getAverageScoreByDepartment();

        StringBuilder sb = new StringBuilder();
        sb.append("Top skills on platform: ");
        topSkills.forEach((k, v) -> sb.append(k).append("(").append(v).append("), "));
        
        sb.append("\nStudents by level: ");
        studentsByLevel.forEach((k, v) -> sb.append(k).append(": ").append(v).append(", "));

        sb.append("\nAvg score by dept: ");
        avgScoreByDept.forEach((k, v) -> sb.append(k).append(": ").append(v).append(", "));

        if (platformStatsLabel != null) {
            platformStatsLabel.setText(sb.toString().replaceAll(", $", ""));
        }
    }

    @FXML public void handleNavDashboard() { SceneManager.switchTo(SceneManager.DASHBOARD); }
    @FXML public void handleNavSkills() { SceneManager.switchTo(SceneManager.SKILLS); }
    @FXML public void handleNavAI() { SceneManager.switchTo(SceneManager.AI_GUIDANCE); }
    @FXML public void handleNavResumeMaker() { SceneManager.switchTo(SceneManager.RESUME_MAKER); }
    @FXML public void handleNavML() { SceneManager.switchTo(SceneManager.ML_PREDICTION); }
    @FXML public void handleLogout() {
        authService.logout();
        SceneManager.switchTo(SceneManager.LOGIN);
    }
}
