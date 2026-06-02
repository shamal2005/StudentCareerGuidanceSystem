package com.scrs.util;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

public class GlobalExceptionHandler {

    public static void register() {
        Thread.setDefaultUncaughtExceptionHandler((thread, e) -> {
            e.printStackTrace();
            try {
                Platform.runLater(() -> showError(e));
            } catch (IllegalStateException ise) {
                // Ignore if Platform is not initialized
            }
        });
    }

    private static void showError(Throwable e) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Application Error");
        alert.setHeaderText("Something went wrong");
        alert.setContentText(e.getMessage() != null ? e.getMessage() : "An unexpected error occurred");
        alert.showAndWait();
    }
}
