package com.scrs.ui;

import com.scrs.ai.CareerRecommendationEngine;
import com.scrs.ai.SkillScoringSystem;
import com.scrs.model.Skill;
import com.scrs.service.AuthService;
import com.scrs.service.SkillService;
import com.scrs.util.SceneManager;
import com.scrs.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;

public class DashboardController {

    @FXML private Label userName;
    @FXML private Label userLevel;
    @FXML private Button navDashboard;
    @FXML private Button navSkills;
    @FXML private Button navInsights;
    @FXML private Button navAI;
    @FXML private Button logoutBtn;

    @FXML private Label totalSkillsLabel;
    @FXML private Label skillScoreLabel;
    @FXML private Label topCareerLabel;
    
    @FXML private ListView<String> recentSkillsList;
    @FXML private Label progressLabel;
    @FXML private ProgressBar progressBar;

    private SkillService skillService = new SkillService();
    private SkillScoringSystem scorer = new SkillScoringSystem();
    private CareerRecommendationEngine recommender = new CareerRecommendationEngine();
    private AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        userName.setText("Welcome, " + Session.getInstance().getUsername());
        refreshDashboard();
    }

    public void refreshDashboard() {
        List<Skill> skills = skillService.getCurrentStudentSkills();
        SkillScoringSystem.SkillReport report = scorer.generateReport(skills);

        totalSkillsLabel.setText(String.valueOf(report.getTotalSkills()));
        skillScoreLabel.setText(String.valueOf(report.getTotalScore()));

        userLevel.setText(report.getLevel());
        userLevel.getStyleClass().clear();
        if (report.getLevel().equalsIgnoreCase("Beginner")) {
            userLevel.getStyleClass().add("badge-beginner");
        } else if (report.getLevel().equalsIgnoreCase("Intermediate")) {
            userLevel.getStyleClass().add("badge-intermediate");
        } else {
            userLevel.getStyleClass().add("badge-advanced");
        }

        List<CareerRecommendationEngine.CareerMatch> topCareers = recommender.getTopCareerMatches(skills, 1);
        if (!topCareers.isEmpty() && !skills.isEmpty()) {
            topCareerLabel.setText(topCareers.get(0).getCareerTitle());
        } else {
            topCareerLabel.setText("Add more skills to get recommendations");
        }

        recentSkillsList.getItems().clear();
        int count = 0;
        for (int i = skills.size() - 1; i >= 0 && count < 5; i--) {
            Skill s = skills.get(i);
            recentSkillsList.getItems().add(s.getSkillName() + " - " + s.getProficiencyLevel());
            count++;
        }
        if (skills.isEmpty()) {
            recentSkillsList.getItems().add("No skills yet â€” go add some!");
        }

        progressBar.setProgress(report.getProgressToNextLevel() / 100.0);
        String nextLevel = report.getLevel().equalsIgnoreCase("Beginner") ? "Intermediate" :
                           report.getLevel().equalsIgnoreCase("Intermediate") ? "Advanced" : "Max Level";
        progressLabel.setText(report.getProgressToNextLevel() + "% to " + nextLevel);
    }

    @FXML public void handleNavSkills() { SceneManager.switchTo(SceneManager.SKILLS); }
    @FXML public void handleNavInsights() { SceneManager.switchTo(SceneManager.INSIGHTS); }
    @FXML public void handleNavAI() { SceneManager.switchTo(SceneManager.AI_GUIDANCE); }
    @FXML public void handleNavResumeMaker() { SceneManager.switchTo(SceneManager.RESUME_MAKER); }
    @FXML public void handleNavML() { SceneManager.switchTo(SceneManager.ML_PREDICTION); }
    @FXML public void handleLogout() {
        authService.logout();
        SceneManager.switchTo(SceneManager.LOGIN);
    }
}
