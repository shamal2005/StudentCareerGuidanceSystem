package com.scrs.ui;

import com.scrs.ai.OpenAIService;
import com.scrs.ai.SkillScoringSystem;
import com.scrs.model.Skill;
import com.scrs.service.AuthService;
import com.scrs.service.SkillService;
import com.scrs.util.SceneManager;
import com.scrs.util.Session;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;
import java.util.stream.Collectors;

public class AIGuidanceController {

    @FXML private Label userName;
    @FXML private Label userLevel;
    @FXML private Button navDashboard;
    @FXML private Button navSkills;
    @FXML private Button navInsights;
    @FXML private Button navAI;
    @FXML private Button logoutBtn;

    @FXML private Button getGuidanceBtn;
    @FXML private ProgressIndicator loadingIndicator;
    @FXML private TextArea aiResponseArea;

    @FXML private TextField customQuestionField;
    @FXML private Button askBtn;
    @FXML private TextArea customResponseArea;

    private OpenAIService geminiService = new OpenAIService();
    private SkillService skillService = new SkillService();
    private SkillScoringSystem scorer = new SkillScoringSystem();
    private AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        userName.setText("Welcome, " + Session.getInstance().getUsername());
        loadingIndicator.setVisible(false);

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
    }

    @FXML
    public void handleGetGuidance() {
        loadingIndicator.setVisible(true);
        getGuidanceBtn.setDisable(true);

        Task<String> task = new Task<>() {
            @Override
            protected String call() {
                List<Skill> skills = skillService.getCurrentStudentSkills();
                String name = Session.getInstance().getUsername();
                String level = scorer.generateReport(skills).getLevel();
                List<String> skillNames = skills.stream().map(Skill::getSkillName).collect(Collectors.toList());

                return geminiService.getCareerGuidance(name, skillNames, level);
            }
        };

        task.setOnSucceeded(e -> {
            Platform.runLater(() -> {
                aiResponseArea.setText(task.getValue());
                loadingIndicator.setVisible(false);
                getGuidanceBtn.setDisable(false);
            });
        });

        task.setOnFailed(e -> {
            Platform.runLater(() -> {
                aiResponseArea.setText("Failed to connect to AI service.");
                loadingIndicator.setVisible(false);
                getGuidanceBtn.setDisable(false);
            });
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    @FXML
    public void handleAskQuestion() {
        String question = customQuestionField.getText();
        if (question == null || question.trim().isEmpty()) {
            return;
        }

        askBtn.setDisable(true);
        customResponseArea.setText("Thinking...");

        Task<String> task = new Task<>() {
            @Override
            protected String call() {
                List<Skill> skills = skillService.getCurrentStudentSkills();
                List<String> skillNames = skills.stream().map(Skill::getSkillName).collect(Collectors.toList());
                String context = "Name: " + Session.getInstance().getUsername() + ", Skills: " + String.join(", ", skillNames);
                return geminiService.askCustomQuestion(question, context);
            }
        };

        task.setOnSucceeded(e -> {
            Platform.runLater(() -> {
                customResponseArea.setText(task.getValue());
                askBtn.setDisable(false);
            });
        });

        task.setOnFailed(e -> {
            Platform.runLater(() -> {
                customResponseArea.setText("Failed to connect to AI service.");
                askBtn.setDisable(false);
            });
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    @FXML public void handleNavDashboard() { SceneManager.switchTo(SceneManager.DASHBOARD); }
    @FXML public void handleNavSkills() { SceneManager.switchTo(SceneManager.SKILLS); }
    @FXML public void handleNavInsights() { SceneManager.switchTo(SceneManager.INSIGHTS); }
    @FXML public void handleNavResumeMaker() { SceneManager.switchTo(SceneManager.RESUME_MAKER); }
    @FXML public void handleNavML() { SceneManager.switchTo(SceneManager.ML_PREDICTION); }
    @FXML public void handleLogout() {
        authService.logout();
        SceneManager.switchTo(SceneManager.LOGIN);
    }
}
