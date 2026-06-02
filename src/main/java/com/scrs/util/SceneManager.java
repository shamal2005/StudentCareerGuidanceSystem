package com.scrs.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SceneManager {
    private static Stage primaryStage;
    private static final String FXML_PATH = "/com/scrs/";

    public static final String LOGIN = "login.fxml";
    public static final String DASHBOARD = "dashboard.fxml";
    public static final String SKILLS = "skills.fxml";
    public static final String INSIGHTS = "insights.fxml";
    public static final String AI_GUIDANCE = "ai_guidance.fxml";
    public static final String PROFILE_SETUP = "profile_setup.fxml";
    public static final String RESUME_MAKER = "resume_maker.fxml";
    public static final String ML_PREDICTION = "ml_prediction.fxml";

    public static void setPrimaryStage(Stage stage) {
        primaryStage = stage;
    }

    public static void switchTo(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource(FXML_PATH + fxmlFile));
            Parent root = loader.load();
            
            if (primaryStage.getScene() == null) {
                Scene scene = new Scene(root);
                scene.getStylesheets().add(SceneManager.class.getResource("/styles/main.css").toExternalForm());
                primaryStage.setScene(scene);
                primaryStage.show();
            } else {
                primaryStage.getScene().setRoot(root);
            }
            

            
        } catch (Exception e) {
            System.err.println("Failed to load FXML: " + fxmlFile);
            e.printStackTrace();
        }
    }

    public static Stage getStage() {
        return primaryStage;
    }
}
