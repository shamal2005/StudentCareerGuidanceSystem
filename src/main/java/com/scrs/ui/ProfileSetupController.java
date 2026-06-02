package com.scrs.ui;

import com.scrs.service.ProfileService;
import com.scrs.util.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class ProfileSetupController {

    @FXML private Label title;
    @FXML private TextField fullNameField;
    @FXML private TextField departmentField;
    @FXML private ComboBox<Integer> yearCombo;
    @FXML private Button saveProfileBtn;
    @FXML private Label profileMessage;

    private ProfileService profileService = new ProfileService();

    @FXML
    public void initialize() {
        yearCombo.getItems().addAll(1, 2, 3, 4, 5);
        if (profileMessage != null) profileMessage.setVisible(false);
    }

    @FXML
    public void handleSaveProfile() {
        profileMessage.setVisible(false);
        String fullName = fullNameField.getText();
        String department = departmentField.getText();
        Integer year = yearCombo.getValue();

        if (fullName == null || fullName.trim().isEmpty() ||
            department == null || department.trim().isEmpty() ||
            year == null) {
            profileMessage.setText("Please fill in all fields");
            profileMessage.setStyle("-fx-text-fill: #e94560;");
            profileMessage.setVisible(true);
            return;
        }

        if (profileService.createProfile(fullName, department, year)) {
            SceneManager.switchTo(SceneManager.DASHBOARD);
        } else {
            profileMessage.setText(profileService.getLastError());
            profileMessage.setStyle("-fx-text-fill: #e94560;");
            profileMessage.setVisible(true);
        }
    }
}
