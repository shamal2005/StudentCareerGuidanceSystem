package com.scrs.ui;

import com.scrs.ml.MLCareerPredictor;
import com.scrs.model.Skill;
import com.scrs.service.AuthService;
import com.scrs.service.SkillService;
import com.scrs.util.SceneManager;
import com.scrs.util.Session;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.List;

public class MLPredictionController {

    @FXML private Label userName;
    @FXML private Button analyzeBtn;
    @FXML private VBox resultsContainer;
    @FXML private Label topMatchLabel;
    @FXML private Label topConfidenceLabel;
    @FXML private BarChart<String, Number> predictionChart;
    @FXML private VBox loadingOverlay;

    private SkillService skillService = new SkillService();
    private AuthService authService = new AuthService();
    private MLCareerPredictor mlPredictor;

    @FXML
    public void initialize() {
        userName.setText("Welcome, " + Session.getInstance().getUsername());
        
        // Initialize Weka model asynchronously so UI doesn't freeze
        loadingOverlay.setVisible(true);
        new Thread(() -> {
            mlPredictor = new MLCareerPredictor(); // Builds the random forest
            Platform.runLater(() -> loadingOverlay.setVisible(false));
        }).start();
    }

    @FXML
    public void handleAnalyze() {
        if (mlPredictor == null) return; // Still loading
        
        analyzeBtn.setDisable(true);
        
        new Thread(() -> {
            List<Skill> skills = skillService.getCurrentStudentSkills();
            List<MLCareerPredictor.PredictionResult> results = mlPredictor.predict(skills);
            
            Platform.runLater(() -> {
                displayResults(results);
                analyzeBtn.setDisable(false);
            });
        }).start();
    }
    
    private void displayResults(List<MLCareerPredictor.PredictionResult> results) {
        if (results == null || results.isEmpty()) {
            topMatchLabel.setText("No Data");
            return;
        }
        
        MLCareerPredictor.PredictionResult top = results.get(0);
        topMatchLabel.setText(top.careerTitle);
        topConfidenceLabel.setText(String.format("%.1f%% Confidence", top.confidence));
        
        predictionChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        
        for (MLCareerPredictor.PredictionResult res : results) {
            series.getData().add(new XYChart.Data<>(res.careerTitle, res.confidence));
        }
        
        predictionChart.getData().add(series);
        resultsContainer.setVisible(true);
        resultsContainer.setManaged(true);
    }

    @FXML public void handleNavDashboard() { SceneManager.switchTo(SceneManager.DASHBOARD); }
    @FXML public void handleNavSkills() { SceneManager.switchTo(SceneManager.SKILLS); }
    @FXML public void handleNavInsights() { SceneManager.switchTo(SceneManager.INSIGHTS); }
    @FXML public void handleNavAI() { SceneManager.switchTo(SceneManager.AI_GUIDANCE); }
    @FXML public void handleNavResumeMaker() { SceneManager.switchTo(SceneManager.RESUME_MAKER); }
    @FXML public void handleLogout() {
        authService.logout();
        SceneManager.switchTo(SceneManager.LOGIN);
    }
}
