package com.scrs.ui;

import com.scrs.service.AuthService;
import com.scrs.util.SceneManager;
import com.scrs.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class LoginController {

    @FXML private Label appTitle;
    @FXML private Label appSubtitle;
    @FXML private TextField loginUsername;
    @FXML private PasswordField loginPassword;
    @FXML private Button loginBtn;
    @FXML private Label loginError;
    @FXML private TextField signupUsername;
    @FXML private TextField signupEmail;
    @FXML private PasswordField signupPassword;
    @FXML private PasswordField signupConfirmPassword;
    @FXML private Button signupBtn;
    @FXML private Label signupMessage;

    private AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        if (loginError != null) loginError.setVisible(false);
        if (signupMessage != null) signupMessage.setVisible(false);
    }

    @FXML
    public void handleLogin() {
        loginError.setVisible(false);
        String username = loginUsername.getText();
        String password = loginPassword.getText();

        if (username.trim().isEmpty() || password.isEmpty()) {
            loginError.setText("Please fill in all fields");
            loginError.setVisible(true);
            return;
        }

        if (authService.login(username, password)) {
            if (Session.getInstance().getStudentProfileId() == -1) {
                SceneManager.switchTo(SceneManager.PROFILE_SETUP);
            } else {
                SceneManager.switchTo(SceneManager.DASHBOARD);
            }
        } else {
            loginError.setText(authService.getLastError());
            loginError.setVisible(true);
        }
    }

    @FXML
    public void handleSignup() {
        signupMessage.setVisible(false);
        String username = signupUsername.getText();
        String email = signupEmail.getText();
        String password = signupPassword.getText();
        String confirm = signupConfirmPassword.getText();

        if (username.trim().isEmpty() || email.trim().isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            signupMessage.setText("Please fill in all fields");
            signupMessage.setStyle("-fx-text-fill: #e94560;");
            signupMessage.setVisible(true);
            return;
        }

        if (!password.equals(confirm)) {
            signupMessage.setText("Passwords do not match");
            signupMessage.setStyle("-fx-text-fill: #e94560;");
            signupMessage.setVisible(true);
            return;
        }

        if (password.length() < 6) {
            signupMessage.setText("Password must be at least 6 characters");
            signupMessage.setStyle("-fx-text-fill: #e94560;");
            signupMessage.setVisible(true);
            return;
        }

        if (authService.register(username, email, password)) {
            signupMessage.setText("Account created! Please login.");
            signupMessage.setStyle("-fx-text-fill: #00d4aa;");
            signupMessage.setVisible(true);
            signupUsername.clear();
            signupEmail.clear();
            signupPassword.clear();
            signupConfirmPassword.clear();
        } else {
            signupMessage.setText(authService.getLastError());
            signupMessage.setStyle("-fx-text-fill: #e94560;");
            signupMessage.setVisible(true);
        }
    }
}
