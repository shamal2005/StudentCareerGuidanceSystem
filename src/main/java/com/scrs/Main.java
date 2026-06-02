package com.scrs;

import com.scrs.util.DBConnection;
import com.scrs.util.GlobalExceptionHandler;
import com.scrs.util.SceneManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import atlantafx.base.theme.PrimerDark;
import javafx.scene.text.Font;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        Font.loadFont(getClass().getResourceAsStream("/fonts/Poppins-Regular.ttf"), 14);
        Font.loadFont(getClass().getResourceAsStream("/fonts/Poppins-Medium.ttf"), 14);
        Font.loadFont(getClass().getResourceAsStream("/fonts/Poppins-SemiBold.ttf"), 14);
        Font.loadFont(getClass().getResourceAsStream("/fonts/Poppins-Bold.ttf"), 14);
        
        Application.setUserAgentStylesheet(new PrimerDark().getUserAgentStylesheet());
        GlobalExceptionHandler.register();
        
        primaryStage.setOnCloseRequest(event -> {
            Platform.exit();
            System.exit(0);
        });

        SceneManager.setPrimaryStage(primaryStage);
        primaryStage.setTitle("Student Career Guidance System");
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(650);
        SceneManager.switchTo(SceneManager.LOGIN);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
