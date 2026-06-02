# Front-End Module Codes

## 1. Login and Authentication Module

**Caption:** User Interface View for 1. Login and Authentication Module (login.fxml)

```xml
<?xml version="1.0" encoding="UTF-8"?>
<?import javafx.scene.layout.*?>
<?import javafx.scene.control.*?>
<?import javafx.scene.text.*?>
<?import javafx.geometry.*?>
<?import javafx.scene.shape.*?>
<?import org.kordamp.ikonli.javafx.FontIcon?>

<BorderPane xmlns="http://javafx.com/javafx/21" xmlns:fx="http://javafx.com/fxml/1" fx:controller="com.scrs.ui.LoginController" styleClass="main-background">
    <center>
        <VBox alignment="CENTER" spacing="25">
            <FontIcon iconLiteral="fas-graduation-cap" iconSize="64" style="-fx-icon-color: -color-accent-emphasis;" />
            <VBox alignment="CENTER" spacing="5">
                <Label fx:id="appTitle" text="Career Guidance System" styleClass="title-text"/>
                <Label fx:id="appSubtitle" text="Your AI-powered career advisor" styleClass="subtitle-text"/>
            </VBox>
            
            <VBox styleClass="card" maxWidth="450" spacing="20" alignment="CENTER">
                <TabPane tabClosingPolicy="UNAVAILABLE" styleClass="classic">
                    <Tab text="Login">
                        <VBox spacing="20" alignment="CENTER" style="-fx-padding: 30 20;">
                            <TextField fx:id="loginUsername" promptText="Username" prefHeight="40"/>
                            <PasswordField fx:id="loginPassword" promptText="Password" prefHeight="40"/>
                            <Button fx:id="loginBtn" text="Login" styleClass="accent" prefWidth="Infinity" prefHeight="40" onAction="#handleLogin">
                                <graphic>
                                    <FontIcon iconLiteral="fas-sign-in-alt" iconColor="white"/>
                                </graphic>
                            </Button>
                            <Label fx:id="loginError" styleClass="error-text" visible="false"/>
                        </VBox>
                    </Tab>
                    <Tab text="Sign Up">
                        <VBox spacing="15" alignment="CENTER" style="-fx-padding: 30 20;">
                            <TextField fx:id="signupUsername" promptText="Username" prefHeight="40"/>
                            <TextField fx:id="signupEmail" promptText="Email" prefHeight="40"/>
                            <PasswordField fx:id="signupPassword" promptText="Password" prefHeight="40"/>
                            <PasswordField fx:id="signupConfirmPassword" promptText="Confirm Password" prefHeight="40"/>
                            <Button fx:id="signupBtn" text="Create Account" styleClass="accent" prefWidth="Infinity" prefHeight="40" onAction="#handleSignup">
                                <graphic>
                                    <FontIcon iconLiteral="fas-user-plus" iconColor="white"/>
                                </graphic>
                            </Button>
                            <Label fx:id="signupMessage" styleClass="label-text" visible="false"/>
                        </VBox>
                    </Tab>
                </TabPane>
            </VBox>
        </VBox>
    </center>
</BorderPane>

```


**Caption:** Logic Controller for 1. Login and Authentication Module (LoginController.java)

```java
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

```


## 2. Profile Setup Module

**Caption:** User Interface View for 2. Profile Setup Module (profile_setup.fxml)

```xml
<?xml version="1.0" encoding="UTF-8"?>
<?import javafx.scene.layout.*?>
<?import javafx.scene.control.*?>
<?import javafx.scene.text.*?>
<?import javafx.geometry.*?>
<?import javafx.scene.shape.*?>
<?import org.kordamp.ikonli.javafx.FontIcon?>

<BorderPane xmlns="http://javafx.com/javafx/21" xmlns:fx="http://javafx.com/fxml/1" fx:controller="com.scrs.ui.ProfileSetupController" styleClass="main-background">
    <center>
        <VBox alignment="CENTER" spacing="20">
            <VBox styleClass="card" maxWidth="450" spacing="20" alignment="CENTER" style="-fx-padding: 40;">
                <FontIcon iconLiteral="fas-user-graduate" iconSize="56" style="-fx-icon-color: -color-accent-emphasis;"/>
                <Label fx:id="title" text="Complete Your Profile" styleClass="title-text"/>
                <Label text="Please tell us a bit more about yourself." styleClass="subtitle-text" style="-fx-padding: 0 0 10 0;"/>
                
                <TextField fx:id="fullNameField" promptText="Full Name" prefHeight="40"/>
                <TextField fx:id="departmentField" promptText="Department (e.g. Computer Science)" prefHeight="40"/>
                <ComboBox fx:id="yearCombo" promptText="Year of Study" prefWidth="450" prefHeight="40"/>
                
                <Button fx:id="saveProfileBtn" text="Save Profile" styleClass="accent" prefWidth="Infinity" prefHeight="40" onAction="#handleSaveProfile">
                    <graphic><FontIcon iconLiteral="fas-save" iconColor="white"/></graphic>
                </Button>
                <Label fx:id="profileMessage" styleClass="label-text" style="-fx-text-fill: -color-success-fg;"/>
            </VBox>
        </VBox>
    </center>
</BorderPane>

```


**Caption:** Logic Controller for 2. Profile Setup Module (ProfileSetupController.java)

```java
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

```


## 3. Main Navigation Dashboard Module

**Caption:** User Interface View for 3. Main Navigation Dashboard Module (dashboard.fxml)

```xml
<?xml version="1.0" encoding="UTF-8"?>
<?import javafx.scene.layout.*?>
<?import javafx.scene.control.*?>
<?import javafx.scene.text.*?>
<?import javafx.geometry.*?>
<?import javafx.scene.shape.*?>
<?import org.kordamp.ikonli.javafx.FontIcon?>

<BorderPane xmlns="http://javafx.com/javafx/21" xmlns:fx="http://javafx.com/fxml/1" fx:controller="com.scrs.ui.DashboardController" styleClass="main-background">
    <left>
        <VBox styleClass="sidebar" prefWidth="240" spacing="15">
            <VBox alignment="CENTER" spacing="5" style="-fx-padding: 10 20 20 20;">
                <FontIcon iconLiteral="fas-user-circle" iconSize="48" style="-fx-icon-color: -color-fg-muted;"/>
                <Label fx:id="userName" text="Welcome!" styleClass="heading-text"/>
                <Label fx:id="userLevel" styleClass="badge-beginner"/>
            </VBox>
            <Separator style="-fx-padding: 0 20; -fx-opacity: 0.2;"/>
            
            <VBox spacing="5" style="-fx-padding: 10 0;">
                <Button fx:id="navDashboard" text="Dashboard" styleClass="sidebar-btn-active">
                    <graphic><FontIcon iconLiteral="fas-tachometer-alt" style="-fx-icon-color: -color-accent-emphasis;"/></graphic>
                </Button>
                <Button fx:id="navSkills" text="My Skills" styleClass="sidebar-btn" onAction="#handleNavSkills">
                    <graphic><FontIcon iconLiteral="fas-laptop-code" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
                <Button fx:id="navInsights" text="Career Insights" styleClass="sidebar-btn" onAction="#handleNavInsights">
                    <graphic><FontIcon iconLiteral="fas-chart-pie" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
                <Button fx:id="navAI" text="AI Guidance" styleClass="sidebar-btn" onAction="#handleNavAI">
                    <graphic><FontIcon iconLiteral="fas-robot" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
                <Button fx:id="navResume" text="Resume Maker" styleClass="sidebar-btn" onAction="#handleNavResumeMaker">
                    <graphic><FontIcon iconLiteral="fas-file-alt" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
                <Button fx:id="navML" text="ML Predictor" styleClass="sidebar-btn" onAction="#handleNavML">
                    <graphic><FontIcon iconLiteral="fas-brain" style="-fx-icon-color: -color-accent-emphasis;"/></graphic>
                </Button>
            </VBox>
            
            <Region VBox.vgrow="ALWAYS"/>
            <VBox style="-fx-padding: 20;">
                <Button fx:id="logoutBtn" text="Logout" styleClass="danger" prefWidth="Infinity" onAction="#handleLogout">
                    <graphic><FontIcon iconLiteral="fas-sign-out-alt" iconColor="white"/></graphic>
                </Button>
            </VBox>
        </VBox>
    </left>
    <center>
        <ScrollPane fitToWidth="true" style="-fx-background-color: transparent;" styleClass="edge-to-edge">
            <VBox spacing="25" style="-fx-padding: 30;">
                <HBox spacing="25">
                    <VBox styleClass="card" HBox.hgrow="ALWAYS" spacing="15">
                        <HBox alignment="CENTER_LEFT" spacing="10">
                            <FontIcon iconLiteral="fas-layer-group" iconSize="24" style="-fx-icon-color: -color-accent-emphasis;"/>
                            <Label text="Total Skills" styleClass="label-text"/>
                        </HBox>
                        <Label fx:id="totalSkillsLabel" styleClass="title-text"/>
                    </VBox>
                    <VBox styleClass="card" HBox.hgrow="ALWAYS" spacing="15">
                        <HBox alignment="CENTER_LEFT" spacing="10">
                            <FontIcon iconLiteral="fas-star" iconSize="24" style="-fx-icon-color: -color-warning-emphasis;"/>
                            <Label text="Skill Score" styleClass="label-text"/>
                        </HBox>
                        <Label fx:id="skillScoreLabel" styleClass="title-text"/>
                    </VBox>
                    <VBox styleClass="card" HBox.hgrow="ALWAYS" spacing="15">
                        <HBox alignment="CENTER_LEFT" spacing="10">
                            <FontIcon iconLiteral="fas-bullseye" iconSize="24" style="-fx-icon-color: -color-success-emphasis;"/>
                            <Label text="Top Career Match" styleClass="label-text"/>
                        </HBox>
                        <Label fx:id="topCareerLabel" styleClass="title-text"/>
                    </VBox>
                </HBox>
                <HBox spacing="25">
                    <VBox styleClass="card" spacing="15" HBox.hgrow="ALWAYS">
                        <Label text="Recent Skills" styleClass="heading-text"/>
                        <ListView fx:id="recentSkillsList" prefHeight="250"/>
                    </VBox>
                    <VBox styleClass="card" spacing="15" HBox.hgrow="ALWAYS">
                        <Label text="Your Progress" styleClass="heading-text"/>
                        <Label fx:id="progressLabel" styleClass="label-text"/>
                        <ProgressBar fx:id="progressBar" prefWidth="400" progress="0.0"/>
                    </VBox>
                </HBox>
            </VBox>
        </ScrollPane>
    </center>
</BorderPane>

```


**Caption:** Logic Controller for 3. Main Navigation Dashboard Module (DashboardController.java)

```java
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

```


## 4. Student Skills Management Module

**Caption:** User Interface View for 4. Student Skills Management Module (skills.fxml)

```xml
<?xml version="1.0" encoding="UTF-8"?>
<?import javafx.scene.layout.*?>
<?import javafx.scene.control.*?>
<?import javafx.scene.text.*?>
<?import javafx.geometry.*?>
<?import javafx.scene.shape.*?>
<?import org.kordamp.ikonli.javafx.FontIcon?>

<BorderPane xmlns="http://javafx.com/javafx/21" xmlns:fx="http://javafx.com/fxml/1" fx:controller="com.scrs.ui.SkillsController" styleClass="main-background">
    <left>
        <VBox styleClass="sidebar" prefWidth="240" spacing="15">
            <VBox alignment="CENTER" spacing="5" style="-fx-padding: 10 20 20 20;">
                <FontIcon iconLiteral="fas-user-circle" iconSize="48" style="-fx-icon-color: -color-fg-muted;"/>
                <Label fx:id="userName" text="Welcome!" styleClass="heading-text"/>
                <Label fx:id="userLevel" styleClass="badge-beginner"/>
            </VBox>
            <Separator style="-fx-padding: 0 20; -fx-opacity: 0.2;"/>
            
            <VBox spacing="5" style="-fx-padding: 10 0;">
                <Button fx:id="navDashboard" text="Dashboard" styleClass="sidebar-btn" onAction="#handleNavDashboard">
                    <graphic><FontIcon iconLiteral="fas-tachometer-alt" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
                <Button fx:id="navSkills" text="My Skills" styleClass="sidebar-btn-active">
                    <graphic><FontIcon iconLiteral="fas-laptop-code" style="-fx-icon-color: -color-accent-emphasis;"/></graphic>
                </Button>
                <Button fx:id="navInsights" text="Career Insights" styleClass="sidebar-btn" onAction="#handleNavInsights">
                    <graphic><FontIcon iconLiteral="fas-chart-pie" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
                <Button fx:id="navAI" text="AI Guidance" styleClass="sidebar-btn" onAction="#handleNavAI">
                    <graphic><FontIcon iconLiteral="fas-robot" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
                <Button fx:id="navResume" text="Resume Maker" styleClass="sidebar-btn" onAction="#handleNavResumeMaker">
                    <graphic><FontIcon iconLiteral="fas-file-alt" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
                <Button fx:id="navML" text="ML Predictor" styleClass="sidebar-btn" onAction="#handleNavML">
                    <graphic><FontIcon iconLiteral="fas-brain" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
            </VBox>
            
            <Region VBox.vgrow="ALWAYS"/>
            <VBox style="-fx-padding: 20;">
                <Button fx:id="logoutBtn" text="Logout" styleClass="danger" prefWidth="Infinity" onAction="#handleLogout">
                    <graphic><FontIcon iconLiteral="fas-sign-out-alt" iconColor="white"/></graphic>
                </Button>
            </VBox>
        </VBox>
    </left>
    <center>
        <VBox style="-fx-padding: 30;" spacing="25" styleClass="edge-to-edge">
            <VBox styleClass="card" VBox.vgrow="ALWAYS" spacing="20">
                <HBox alignment="CENTER_LEFT" spacing="15">
                    <FontIcon iconLiteral="fas-cogs" iconSize="28" style="-fx-icon-color: -color-accent-emphasis;"/>
                    <Label text="Skills Manager" styleClass="title-text"/>
                </HBox>
                
                <HBox spacing="15" alignment="CENTER_LEFT">
                    <TextField fx:id="skillNameField" promptText="Skill name e.g. Java" prefWidth="250" prefHeight="36"/>
                    <ComboBox fx:id="proficiencyCombo" promptText="Proficiency" prefWidth="180" prefHeight="36"/>
                    <ComboBox fx:id="categoryCombo" promptText="Category" prefWidth="180" prefHeight="36"/>
                    <Button fx:id="addSkillBtn" text="Add Skill" styleClass="accent" prefHeight="36" onAction="#handleAddSkill">
                        <graphic><FontIcon iconLiteral="fas-plus" iconColor="white"/></graphic>
                    </Button>
                </HBox>
                <Label fx:id="skillMessage" styleClass="label-text" style="-fx-text-fill: -color-success-fg;"/>
                
                <TableView fx:id="skillsTable" VBox.vgrow="ALWAYS" styleClass="striped">
                    <columns>
                        <TableColumn fx:id="skillNameCol" text="Skill Name" prefWidth="250"/>
                        <TableColumn fx:id="proficiencyCol" text="Proficiency" prefWidth="180"/>
                        <TableColumn fx:id="categoryCol" text="Category" prefWidth="180"/>
                        <TableColumn fx:id="actionCol" text="Action" prefWidth="100"/>
                    </columns>
                </TableView>
                <HBox alignment="CENTER_RIGHT">
                    <Label fx:id="skillCountLabel" text="Total: 0 skills" styleClass="label-text"/>
                </HBox>
            </VBox>
        </VBox>
    </center>
</BorderPane>

```


**Caption:** Logic Controller for 4. Student Skills Management Module (SkillsController.java)

```java
package com.scrs.ui;

import com.scrs.model.Skill;
import com.scrs.service.AuthService;
import com.scrs.service.SkillService;
import com.scrs.util.SceneManager;
import com.scrs.util.Session;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;

import java.util.List;

public class SkillsController {

    @FXML private Label userName;
    @FXML private Label userLevel;
    @FXML private Button navDashboard;
    @FXML private Button navSkills;
    @FXML private Button navInsights;
    @FXML private Button navAI;
    @FXML private Button logoutBtn;
    
    @FXML private TextField skillNameField;
    @FXML private ComboBox<String> proficiencyCombo;
    @FXML private ComboBox<String> categoryCombo;
    @FXML private Button addSkillBtn;
    @FXML private Label skillMessage;
    
    @FXML private TableView<Skill> skillsTable;
    @FXML private TableColumn<Skill, String> skillNameCol;
    @FXML private TableColumn<Skill, String> proficiencyCol;
    @FXML private TableColumn<Skill, String> categoryCol;
    @FXML private TableColumn<Skill, Void> actionCol;
    @FXML private Label skillCountLabel;

    private SkillService skillService = new SkillService();
    private AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        userName.setText("Welcome, " + Session.getInstance().getUsername());
        skillMessage.setVisible(false);
        
        proficiencyCombo.getItems().addAll("Beginner", "Intermediate", "Advanced");
        categoryCombo.getItems().addAll("Programming", "Database", "AI", "UI", "Web", "DevOps", "Design", "Other");
        
        skillNameCol.setCellValueFactory(new PropertyValueFactory<>("skillName"));
        proficiencyCol.setCellValueFactory(new PropertyValueFactory<>("proficiencyLevel"));
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        
        setupDeleteButton();
        
        refreshTable();
    }

    private void setupDeleteButton() {
        Callback<TableColumn<Skill, Void>, TableCell<Skill, Void>> cellFactory = new Callback<>() {
            @Override
            public TableCell<Skill, Void> call(final TableColumn<Skill, Void> param) {
                return new TableCell<>() {
                    private final Button btn = new Button("Delete");

                    {
                        btn.getStyleClass().add("btn-danger");
                        btn.setOnAction(event -> {
                            Skill skill = getTableView().getItems().get(getIndex());
                            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                            alert.setTitle("Delete Skill");
                            alert.setHeaderText("Delete Confirmation");
                            alert.setContentText("Are you sure you want to delete '" + skill.getSkillName() + "'?");
                            alert.showAndWait().ifPresent(res -> {
                                if (res == ButtonType.OK) {
                                    skillService.deleteSkill(skill.getId());
                                    refreshTable();
                                }
                            });
                        });
                    }

                    @Override
                    public void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(btn);
                        }
                    }
                };
            }
        };
        actionCol.setCellFactory(cellFactory);
    }

    @FXML
    public void handleAddSkill() {
        skillMessage.setVisible(false);
        String name = skillNameField.getText();
        if (name != null) name = name.trim();
        if (name != null && !name.isEmpty()) {
            name = name.substring(0, 1).toUpperCase() + name.substring(1);
        }
        
        String prof = proficiencyCombo.getValue();
        String cat = categoryCombo.getValue();

        if (name == null || name.isEmpty() || prof == null || cat == null) {
            skillMessage.setText("Please fill all fields");
            skillMessage.setStyle("-fx-text-fill: #e94560;");
            skillMessage.setVisible(true);
            return;
        }

        if (skillService.addSkill(name, prof, cat)) {
            skillMessage.setText("Skill added successfully");
            skillMessage.setStyle("-fx-text-fill: #00d4aa;");
            skillMessage.setVisible(true);
            skillNameField.clear();
            proficiencyCombo.setValue(null);
            categoryCombo.setValue(null);
            refreshTable();
        } else {
            skillMessage.setText(skillService.getLastError());
            skillMessage.setStyle("-fx-text-fill: #e94560;");
            skillMessage.setVisible(true);
        }
    }

    private void refreshTable() {
        List<Skill> skills = skillService.getCurrentStudentSkills();
        ObservableList<Skill> data = FXCollections.observableArrayList(skills);
        skillsTable.setItems(data);
        if (skills.isEmpty()) {
            skillCountLabel.setText("No skills added yet");
        } else {
            skillCountLabel.setText("Total: " + skills.size() + " skills");
        }
    }

    @FXML public void handleNavDashboard() { SceneManager.switchTo(SceneManager.DASHBOARD); }
    @FXML public void handleNavInsights() { SceneManager.switchTo(SceneManager.INSIGHTS); }
    @FXML public void handleNavAI() { SceneManager.switchTo(SceneManager.AI_GUIDANCE); }
    @FXML public void handleNavResumeMaker() { SceneManager.switchTo(SceneManager.RESUME_MAKER); }
    @FXML public void handleNavML() { SceneManager.switchTo(SceneManager.ML_PREDICTION); }
    @FXML public void handleLogout() {
        authService.logout();
        SceneManager.switchTo(SceneManager.LOGIN);
    }
}

```


## 5. Career Insights Module

**Caption:** User Interface View for 5. Career Insights Module (insights.fxml)

```xml
<?xml version="1.0" encoding="UTF-8"?>
<?import javafx.scene.layout.*?>
<?import javafx.scene.control.*?>
<?import javafx.scene.text.*?>
<?import javafx.geometry.*?>
<?import javafx.scene.shape.*?>
<?import org.kordamp.ikonli.javafx.FontIcon?>

<BorderPane xmlns="http://javafx.com/javafx/21" xmlns:fx="http://javafx.com/fxml/1" fx:controller="com.scrs.ui.InsightsController" styleClass="main-background">
    <left>
        <VBox styleClass="sidebar" prefWidth="240" spacing="15">
            <VBox alignment="CENTER" spacing="5" style="-fx-padding: 10 20 20 20;">
                <FontIcon iconLiteral="fas-user-circle" iconSize="48" style="-fx-icon-color: -color-fg-muted;"/>
                <Label fx:id="userName" text="Welcome!" styleClass="heading-text"/>
                <Label fx:id="userLevel" styleClass="badge-beginner"/>
            </VBox>
            <Separator style="-fx-padding: 0 20; -fx-opacity: 0.2;"/>
            
            <VBox spacing="5" style="-fx-padding: 10 0;">
                <Button fx:id="navDashboard" text="Dashboard" styleClass="sidebar-btn" onAction="#handleNavDashboard">
                    <graphic><FontIcon iconLiteral="fas-tachometer-alt" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
                <Button fx:id="navSkills" text="My Skills" styleClass="sidebar-btn" onAction="#handleNavSkills">
                    <graphic><FontIcon iconLiteral="fas-laptop-code" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
                <Button fx:id="navInsights" text="Career Insights" styleClass="sidebar-btn-active">
                    <graphic><FontIcon iconLiteral="fas-chart-pie" style="-fx-icon-color: -color-accent-emphasis;"/></graphic>
                </Button>
                <Button fx:id="navAI" text="AI Guidance" styleClass="sidebar-btn" onAction="#handleNavAI">
                    <graphic><FontIcon iconLiteral="fas-robot" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
                <Button fx:id="navResume" text="Resume Maker" styleClass="sidebar-btn" onAction="#handleNavResumeMaker">
                    <graphic><FontIcon iconLiteral="fas-file-alt" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
                <Button fx:id="navML" text="ML Predictor" styleClass="sidebar-btn" onAction="#handleNavML">
                    <graphic><FontIcon iconLiteral="fas-brain" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
            </VBox>
            
            <Region VBox.vgrow="ALWAYS"/>
            <VBox style="-fx-padding: 20;">
                <Button fx:id="logoutBtn" text="Logout" styleClass="danger" prefWidth="Infinity" onAction="#handleLogout">
                    <graphic><FontIcon iconLiteral="fas-sign-out-alt" iconColor="white"/></graphic>
                </Button>
            </VBox>
        </VBox>
    </left>
    <center>
        <ScrollPane fitToWidth="true" style="-fx-background-color: transparent;" styleClass="edge-to-edge">
            <VBox spacing="25" style="-fx-padding: 30;">
                <HBox alignment="CENTER_LEFT" spacing="15">
                    <FontIcon iconLiteral="fas-lightbulb" iconSize="28" style="-fx-icon-color: -color-warning-emphasis;"/>
                    <Label text="Career Insights" styleClass="title-text"/>
                </HBox>
                
                <HBox spacing="25">
                    <VBox styleClass="card" HBox.hgrow="ALWAYS" spacing="15">
                        <Label text="Skill Analytics" styleClass="heading-text"/>
                        <Label fx:id="levelLabel" styleClass="label-text"/>
                        <Label fx:id="scoreLabel" styleClass="label-text"/>
                        <Label fx:id="topCategoryLabel" styleClass="label-text"/>
                        <ProgressBar fx:id="levelProgressBar" prefWidth="300" progress="0.0"/>
                    </VBox>
                    <VBox styleClass="card" HBox.hgrow="ALWAYS" spacing="15">
                        <Label text="Top Career Match" styleClass="heading-text"/>
                        <Label fx:id="topCareerTitle" styleClass="title-text" style="-fx-text-fill: -color-accent-fg;"/>
                        <Label fx:id="topCareerScore" styleClass="label-text"/>
                        <Label fx:id="topCareerReason" styleClass="label-text" wrapText="true" style="-fx-opacity: 0.8;"/>
                    </VBox>
                </HBox>
                
                <HBox spacing="25">
                    <VBox styleClass="card" spacing="15" HBox.hgrow="ALWAYS">
                        <Label text="All Career Matches" styleClass="heading-text"/>
                        <ListView fx:id="careerMatchesList" prefHeight="200"/>
                    </VBox>
                    <VBox styleClass="card" spacing="15" HBox.hgrow="ALWAYS">
                        <Label text="Skills to Learn Next" styleClass="heading-text"/>
                        <Label fx:id="missingSkillsLabel" wrapText="true" styleClass="label-text" style="-fx-opacity: 0.8; -fx-line-spacing: 5px;"/>
                    </VBox>
                </HBox>

                <HBox spacing="25">
                    <VBox styleClass="card" spacing="15" HBox.hgrow="ALWAYS">
                        <HBox spacing="10" alignment="CENTER_LEFT">
                            <Label text="AI Recommended Skills" styleClass="heading-text"/>
                            <Label text="Powered by ML" styleClass="badge-advanced"/>
                        </HBox>
                        <Label text="Based on peers with similar skill profiles (Collaborative Filtering)" styleClass="label-text" style="-fx-opacity: 0.7;"/>
                        <ListView fx:id="mlRecommendationsList" prefHeight="150"/>
                    </VBox>
                    <VBox styleClass="card" spacing="15" HBox.hgrow="ALWAYS">
                        <Label text="Platform Analytics" styleClass="heading-text"/>
                        <Label fx:id="platformStatsLabel" wrapText="true" styleClass="label-text" style="-fx-opacity: 0.8; -fx-line-spacing: 5px;"/>
                    </VBox>
                </HBox>
            </VBox>
        </ScrollPane>
    </center>
</BorderPane>

```


**Caption:** Logic Controller for 5. Career Insights Module (InsightsController.java)

```java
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

```


## 6. Resume Generator Module

**Caption:** User Interface View for 6. Resume Generator Module (resume_maker.fxml)

```xml
<?xml version="1.0" encoding="UTF-8"?>
<?import javafx.scene.layout.*?>
<?import javafx.scene.control.*?>
<?import javafx.scene.text.*?>
<?import javafx.scene.image.ImageView?>
<?import javafx.geometry.*?>
<?import org.kordamp.ikonli.javafx.FontIcon?>

<BorderPane xmlns="http://javafx.com/javafx/21" xmlns:fx="http://javafx.com/fxml/1" fx:controller="com.scrs.ui.ResumeMakerController" styleClass="main-background">
    <left>
        <VBox styleClass="sidebar" prefWidth="240" spacing="15">
            <VBox alignment="CENTER" spacing="5" style="-fx-padding: 10 20 20 20;">
                <FontIcon iconLiteral="fas-user-circle" iconSize="48" style="-fx-icon-color: -color-fg-muted;"/>
                <Label fx:id="userName" text="Welcome!" styleClass="heading-text"/>
            </VBox>
            <Separator style="-fx-padding: 0 20; -fx-opacity: 0.2;"/>
            
            <VBox spacing="5" style="-fx-padding: 10 0;">
                <Button fx:id="navDashboard" text="Dashboard" styleClass="sidebar-btn" onAction="#handleNavDashboard">
                    <graphic><FontIcon iconLiteral="fas-tachometer-alt" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
                <Button fx:id="navSkills" text="My Skills" styleClass="sidebar-btn" onAction="#handleNavSkills">
                    <graphic><FontIcon iconLiteral="fas-laptop-code" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
                <Button fx:id="navInsights" text="Career Insights" styleClass="sidebar-btn" onAction="#handleNavInsights">
                    <graphic><FontIcon iconLiteral="fas-chart-pie" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
                <Button fx:id="navAI" text="AI Guidance" styleClass="sidebar-btn" onAction="#handleNavAI">
                    <graphic><FontIcon iconLiteral="fas-robot" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
                <Button fx:id="navResume" text="Resume Maker" styleClass="sidebar-btn-active">
                    <graphic><FontIcon iconLiteral="fas-file-alt" style="-fx-icon-color: -color-accent-emphasis;"/></graphic>
                </Button>
                <Button fx:id="navML" text="ML Predictor" styleClass="sidebar-btn" onAction="#handleNavML">
                    <graphic><FontIcon iconLiteral="fas-brain" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
            </VBox>
            
            <Region VBox.vgrow="ALWAYS"/>
            <VBox style="-fx-padding: 20;">
                <Button fx:id="logoutBtn" text="Logout" styleClass="danger" prefWidth="Infinity" onAction="#handleLogout">
                    <graphic><FontIcon iconLiteral="fas-sign-out-alt" iconColor="white"/></graphic>
                </Button>
            </VBox>
        </VBox>
    </left>
    <center>
        <VBox spacing="25" style="-fx-padding: 30;" styleClass="edge-to-edge">
            <HBox alignment="CENTER_LEFT" spacing="15">
                <FontIcon iconLiteral="fas-file-signature" iconSize="28" style="-fx-icon-color: -color-accent-emphasis;"/>
                <Label text="Resume Maker" styleClass="title-text"/>
            </HBox>

            <TabPane VBox.vgrow="ALWAYS" tabClosingPolicy="UNAVAILABLE">
                <Tab text="My Resume">
                    <ScrollPane fitToWidth="true" style="-fx-background-color: transparent;">
                        <VBox styleClass="card" spacing="20" style="-fx-padding: 20;">
                            <HBox spacing="25">
                                <VBox spacing="15" HBox.hgrow="ALWAYS">
                                    <Label text="Personal Details" styleClass="heading-text"/>
                                    <TextField fx:id="nameField" promptText="Full Name" prefHeight="40"/>
                                    <TextField fx:id="educationField" promptText="Education (e.g. B.Tech Computer Science)" prefHeight="40"/>
                                    <HBox spacing="15">
                                        <TextField fx:id="cgpaField" promptText="CGPA (e.g. 3.8)" prefHeight="40" HBox.hgrow="ALWAYS"/>
                                        <TextField fx:id="githubField" promptText="GitHub Link" prefHeight="40" HBox.hgrow="ALWAYS"/>
                                    </HBox>
                                    <TextField fx:id="linkedinField" promptText="LinkedIn Link" prefHeight="40"/>
                                </VBox>
                                <VBox spacing="15" alignment="TOP_CENTER" style="-fx-padding: 0 20;">
                                    <Label text="Profile Photo" styleClass="heading-text"/>
                                    <ImageView fx:id="profilePhotoView" fitWidth="140" fitHeight="140" styleClass="profile-image"/>
                                    <Button text="Upload Photo" onAction="#handleUploadPhoto" styleClass="btn-secondary">
                                        <graphic><FontIcon iconLiteral="fas-camera"/></graphic>
                                    </Button>
                                    <Label fx:id="photoPathLabel" text="No file chosen" style="-fx-text-fill: -color-fg-muted; -fx-font-size: 11px;"/>
                                </VBox>
                            </HBox>
                            
                            <Separator style="-fx-opacity: 0.2;"/>
                            
                            <Label text="Professional Summary &amp; Projects" styleClass="heading-text"/>
                            <TextArea fx:id="experienceArea" promptText="Describe your work experience and key projects..." prefRowCount="5" style="-fx-font-size: 14px; -fx-padding: 10;"/>
                            
                            <Label text="Certificates &amp; Awards" styleClass="heading-text"/>
                            <TextArea fx:id="certificatesArea" promptText="List your certifications (e.g. AWS Certified Developer)..." prefRowCount="4" style="-fx-font-size: 14px; -fx-padding: 10;"/>
                            
                            <HBox spacing="15" alignment="CENTER_RIGHT" style="-fx-padding: 10 0 0 0;">
                                <Label fx:id="statusLabel" text="" styleClass="label-text" style="-fx-text-fill: -color-success-fg;"/>
                                <Button text="Save Details" onAction="#handleSaveDetails" styleClass="btn-secondary" prefHeight="40">
                                    <graphic><FontIcon iconLiteral="fas-save"/></graphic>
                                </Button>
                                <Button text="Generate PDF Resume" onAction="#handleGeneratePDF" styleClass="accent" prefHeight="40">
                                    <graphic><FontIcon iconLiteral="fas-file-pdf" iconColor="white"/></graphic>
                                </Button>
                            </HBox>
                        </VBox>
                    </ScrollPane>
                </Tab>
                
                <Tab text="AI Tailoring">
                    <ScrollPane fitToWidth="true" style="-fx-background-color: transparent;">
                        <VBox styleClass="card" spacing="20" style="-fx-padding: 20;">
                            <Label text="Tailor for a Specific Role" styleClass="heading-text"/>
                            <Label text="Enter the target company and job details. Our AI will analyze your current resume and suggest an optimized version." styleClass="label-text" style="-fx-opacity: 0.8;"/>
                            
                            <HBox spacing="15">
                                <TextField fx:id="targetCompanyField" promptText="Target Company (e.g. Google)" prefHeight="40" HBox.hgrow="ALWAYS"/>
                                <TextField fx:id="targetRoleField" promptText="Job Role (e.g. Software Engineer)" prefHeight="40" HBox.hgrow="ALWAYS"/>
                            </HBox>
                            <TextArea fx:id="jobDescriptionArea" promptText="Paste Job Description here..." prefRowCount="4" style="-fx-font-size: 14px; -fx-padding: 10;"/>
                            
                            <HBox spacing="15" alignment="CENTER_LEFT">
                                <Button fx:id="optimizeBtn" text="Analyze &amp; Optimize" styleClass="accent" prefHeight="40" onAction="#handleOptimizeResume">
                                    <graphic><FontIcon iconLiteral="fas-magic" iconColor="white"/></graphic>
                                </Button>
                                <ProgressIndicator fx:id="aiLoadingIndicator" visible="false" prefWidth="25" prefHeight="25"/>
                                <Label fx:id="aiStatusLabel" text="" styleClass="label-text" style="-fx-text-fill: -color-danger-fg;"/>
                            </HBox>

                            <Separator style="-fx-opacity: 0.2;"/>
                            
                            <HBox spacing="20">
                                <VBox spacing="10" HBox.hgrow="ALWAYS">
                                    <Label text="Match Score" styleClass="subtitle-text"/>
                                    <ProgressBar fx:id="matchScoreBar" prefWidth="200" progress="0.0"/>
                                    <Label fx:id="matchScoreLabel" text="0%" styleClass="label-text"/>
                                </VBox>
                                <VBox spacing="10" HBox.hgrow="ALWAYS">
                                    <Label text="Structure Advice" styleClass="subtitle-text"/>
                                    <Label fx:id="structureAdviceLabel" wrapText="true" styleClass="label-text" style="-fx-opacity: 0.8;"/>
                                </VBox>
                            </HBox>
                            
                            <Label text="Missing Keywords to Add" styleClass="subtitle-text"/>
                            <ListView fx:id="missingKeywordsList" prefHeight="100"/>
                            
                            <Label text="AI Rewritten Experience" styleClass="subtitle-text"/>
                            <TextArea fx:id="rewrittenExperienceArea" editable="false" wrapText="true" prefRowCount="6" style="-fx-font-size: 14px; -fx-padding: 10;"/>
                            
                            <HBox alignment="CENTER_RIGHT">
                                <Button text="Apply AI Suggestion to Resume" onAction="#handleApplyAISuggestion" styleClass="btn-secondary" prefHeight="40">
                                    <graphic><FontIcon iconLiteral="fas-check"/></graphic>
                                </Button>
                            </HBox>
                        </VBox>
                    </ScrollPane>
                </Tab>
            </TabPane>
        </VBox>
    </center>
</BorderPane>

```


**Caption:** Logic Controller for 6. Resume Generator Module (ResumeMakerController.java)

```java
package com.scrs.ui;

import com.scrs.dao.ProfileDAO;
import com.scrs.dao.ResumeDAO;
import com.scrs.model.Resume;
import com.scrs.model.StudentProfile;
import com.scrs.service.AuthService;
import com.scrs.util.SceneManager;
import com.scrs.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import javafx.application.Platform;
import com.scrs.ai.OpenAIService;

public class ResumeMakerController {

    @FXML private Label userName;
    @FXML private TextField nameField;
    @FXML private TextField educationField;
    @FXML private TextField cgpaField;
    @FXML private TextField githubField;
    @FXML private TextField linkedinField;
    @FXML private TextArea experienceArea;
    @FXML private TextArea certificatesArea;
    @FXML private ImageView profilePhotoView;
    @FXML private Label photoPathLabel;
    @FXML private Label statusLabel;
    
    // AI Tailoring FXML
    @FXML private TextField targetCompanyField;
    @FXML private TextField targetRoleField;
    @FXML private TextArea jobDescriptionArea;
    @FXML private Button optimizeBtn;
    @FXML private ProgressIndicator aiLoadingIndicator;
    @FXML private Label aiStatusLabel;
    @FXML private ProgressBar matchScoreBar;
    @FXML private Label matchScoreLabel;
    @FXML private Label structureAdviceLabel;
    @FXML private ListView<String> missingKeywordsList;
    @FXML private TextArea rewrittenExperienceArea;

    private ProfileDAO profileDAO = new ProfileDAO();
    private ResumeDAO resumeDAO = new ResumeDAO();
    private AuthService authService = new AuthService();
    private OpenAIService aiService = new OpenAIService();
    
    private StudentProfile currentProfile;
    private String currentPhotoPath = null;

    @FXML
    public void initialize() {
        userName.setText("Welcome, " + Session.getInstance().getUsername());
        loadResumeData();
    }

    private void loadResumeData() {
        int userId = Session.getInstance().getUserId();
        currentProfile = profileDAO.getProfileByUserId(userId);

        if (currentProfile != null) {
            Resume resume = resumeDAO.getResumeByStudentId(currentProfile.getId());
            if (resume != null) {
                nameField.setText(resume.getName());
                educationField.setText(resume.getEducation());
                cgpaField.setText(String.valueOf(resume.getCgpa()));
                githubField.setText(resume.getGithubLink() != null ? resume.getGithubLink() : "");
                linkedinField.setText(resume.getLinkedinLink() != null ? resume.getLinkedinLink() : "");
                experienceArea.setText(resume.getExperience());
                certificatesArea.setText(resume.getCertificates());
                if (resume.getProfilePhotoPath() != null && !resume.getProfilePhotoPath().isEmpty()) {
                    currentPhotoPath = resume.getProfilePhotoPath();
                    photoPathLabel.setText(new File(currentPhotoPath).getName());
                    try {
                        profilePhotoView.setImage(new Image(new File(currentPhotoPath).toURI().toString()));
                    } catch (Exception e) {
                        System.out.println("Could not load image: " + currentPhotoPath);
                    }
                }
            } else {
                nameField.setText(currentProfile.getFullName());
                educationField.setText(currentProfile.getDepartment() + " - Year " + currentProfile.getYearOfStudy());
            }
        }
    }

    @FXML
    public void handleUploadPhoto() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg"));
        File selectedFile = fileChooser.showOpenDialog(SceneManager.getStage());
        if (selectedFile != null) {
            currentPhotoPath = selectedFile.getAbsolutePath();
            photoPathLabel.setText(selectedFile.getName());
            profilePhotoView.setImage(new Image(selectedFile.toURI().toString()));
        }
    }

    @FXML
    public void handleSaveDetails() {
        if (currentProfile == null) {
            statusLabel.setText("Please set up your profile first.");
            statusLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        try {
            double cgpa = Double.parseDouble(cgpaField.getText().isEmpty() ? "0.0" : cgpaField.getText());
            Resume resume = new Resume(
                    currentProfile.getId(),
                    nameField.getText(),
                    educationField.getText(),
                    cgpa,
                    experienceArea.getText(),
                    certificatesArea.getText(),
                    githubField.getText(),
                    linkedinField.getText(),
                    currentPhotoPath
            );
            if (resumeDAO.saveOrUpdateResume(resume)) {
                statusLabel.setText("Details saved successfully!");
                statusLabel.setStyle("-fx-text-fill: green;");
            } else {
                statusLabel.setText("Failed to save details.");
                statusLabel.setStyle("-fx-text-fill: red;");
            }
        } catch (NumberFormatException e) {
            statusLabel.setText("Invalid CGPA format.");
            statusLabel.setStyle("-fx-text-fill: red;");
        }
    }

    @FXML
    public void handleGeneratePDF() {
        if (currentProfile == null) return;
        handleSaveDetails(); // Save before generating

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Resume PDF");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        fileChooser.setInitialFileName(nameField.getText().replace(" ", "_") + "_Resume.pdf");
        File saveFile = fileChooser.showSaveDialog(SceneManager.getStage());

        if (saveFile != null) {
            try (PDDocument document = new PDDocument()) {
                PDPage page = new PDPage();
                document.addPage(page);

                try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                    // Draw Image if exists
                    float yPosition = 700;
                    if (currentPhotoPath != null && new File(currentPhotoPath).exists()) {
                        try {
                            PDImageXObject pdImage = PDImageXObject.createFromFile(currentPhotoPath, document);
                            contentStream.drawImage(pdImage, 450, 650, 100, 100);
                        } catch (Exception e) {
                            System.out.println("Could not add image to PDF.");
                        }
                    }

                    // Write Text
                    contentStream.beginText();
                    contentStream.setFont(PDType1Font.HELVETICA_BOLD, 24);
                    contentStream.newLineAtOffset(50, yPosition);
                    contentStream.showText(nameField.getText());
                    contentStream.endText();

                    yPosition -= 40;
                    contentStream.beginText();
                    contentStream.setFont(PDType1Font.HELVETICA, 12);
                    contentStream.newLineAtOffset(50, yPosition);
                    contentStream.showText("Education: " + educationField.getText() + " | CGPA: " + cgpaField.getText());
                    contentStream.endText();

                    // Links
                    boolean hasGithub = githubField.getText() != null && !githubField.getText().isEmpty();
                    boolean hasLinkedin = linkedinField.getText() != null && !linkedinField.getText().isEmpty();
                    if (hasGithub || hasLinkedin) {
                        yPosition -= 20;
                        contentStream.beginText();
                        contentStream.setFont(PDType1Font.HELVETICA, 10);
                        contentStream.newLineAtOffset(50, yPosition);
                        String linksText = "";
                        if (hasGithub) linksText += "GitHub: " + githubField.getText() + "   ";
                        if (hasLinkedin) linksText += "LinkedIn: " + linkedinField.getText();
                        contentStream.showText(linksText);
                        contentStream.endText();
                    }

                    yPosition -= 40;
                    contentStream.beginText();
                    contentStream.setFont(PDType1Font.HELVETICA_BOLD, 14);
                    contentStream.newLineAtOffset(50, yPosition);
                    contentStream.showText("Experience & Projects");
                    contentStream.endText();

                    yPosition -= 20;
                    contentStream.beginText();
                    contentStream.setFont(PDType1Font.HELVETICA, 12);
                    contentStream.newLineAtOffset(50, yPosition);
                    contentStream.setLeading(14.5f);
                    String[] expLines = experienceArea.getText().split("\n");
                    for (String line : expLines) {
                        contentStream.showText(line);
                        contentStream.newLine();
                        yPosition -= 14.5f;
                    }
                    contentStream.endText();

                    yPosition -= 30;
                    contentStream.beginText();
                    contentStream.setFont(PDType1Font.HELVETICA_BOLD, 14);
                    contentStream.newLineAtOffset(50, yPosition);
                    contentStream.showText("Certificates & Awards");
                    contentStream.endText();

                    yPosition -= 20;
                    contentStream.beginText();
                    contentStream.setFont(PDType1Font.HELVETICA, 12);
                    contentStream.newLineAtOffset(50, yPosition);
                    contentStream.setLeading(14.5f);
                    String[] certLines = certificatesArea.getText().split("\n");
                    for (String line : certLines) {
                        contentStream.showText(line);
                        contentStream.newLine();
                        yPosition -= 14.5f;
                    }
                    contentStream.endText();
                }

                document.save(saveFile);
                statusLabel.setText("PDF generated successfully!");
                statusLabel.setStyle("-fx-text-fill: green;");
            } catch (IOException e) {
                e.printStackTrace();
                statusLabel.setText("Error generating PDF.");
                statusLabel.setStyle("-fx-text-fill: red;");
            }
        }
    }

    @FXML
    public void handleOptimizeResume() {
        if (currentProfile == null) {
            aiStatusLabel.setText("Please set up your profile first.");
            return;
        }
        String company = targetCompanyField.getText();
        String role = targetRoleField.getText();
        String jobDesc = jobDescriptionArea.getText();
        
        if (company == null || company.isEmpty() || role == null || role.isEmpty()) {
            aiStatusLabel.setText("Target Company and Job Role are required.");
            return;
        }

        aiStatusLabel.setText("");
        optimizeBtn.setDisable(true);
        aiLoadingIndicator.setVisible(true);

        String currentExp = experienceArea.getText() != null ? experienceArea.getText() : "";
        String currentSkills = certificatesArea.getText() != null ? certificatesArea.getText() : "";

        CompletableFuture.runAsync(() -> {
            try {
                String jsonResponse = aiService.getCompanySpecificResumeAdvice(currentExp, currentSkills, company, role, jobDesc);
                Platform.runLater(() -> processAIResponse(jsonResponse));
            } catch (Exception e) {
                Platform.runLater(() -> {
                    aiStatusLabel.setText("Error connecting to AI service.");
                    optimizeBtn.setDisable(false);
                    aiLoadingIndicator.setVisible(false);
                });
            }
        });
    }

    private void processAIResponse(String jsonString) {
        optimizeBtn.setDisable(false);
        aiLoadingIndicator.setVisible(false);
        
        if (jsonString.startsWith("AI guidance unavailable")) {
            aiStatusLabel.setText(jsonString);
            return;
        }

        try {
            // Strip markdown block formatting if Gemini returns it
            String cleanJson = jsonString.replaceAll("```json", "").replaceAll("```", "").trim();
            JSONObject responseObj = new JSONObject(cleanJson);
            
            int score = responseObj.optInt("matchScore", 0);
            matchScoreBar.setProgress(score / 100.0);
            matchScoreLabel.setText(score + "%");
            
            structureAdviceLabel.setText(responseObj.optString("structureAdvice", "No advice provided."));
            
            missingKeywordsList.getItems().clear();
            JSONArray keywordsArray = responseObj.optJSONArray("missingKeywords");
            if (keywordsArray != null) {
                for (int i = 0; i < keywordsArray.length(); i++) {
                    missingKeywordsList.getItems().add(keywordsArray.getString(i));
                }
            }
            
            rewrittenExperienceArea.setText(responseObj.optString("rewrittenExperience", ""));
            
        } catch (Exception e) {
            aiStatusLabel.setText("Failed to parse AI response.");
            e.printStackTrace();
        }
    }

    @FXML
    public void handleApplyAISuggestion() {
        String optimizedText = rewrittenExperienceArea.getText();
        if (optimizedText != null && !optimizedText.isEmpty()) {
            experienceArea.setText(optimizedText);
            statusLabel.setText("AI Suggestion applied! Go to 'My Resume' tab and Save.");
            statusLabel.setStyle("-fx-text-fill: -color-success-fg;");
        }
    }

    @FXML public void handleNavDashboard() { SceneManager.switchTo(SceneManager.DASHBOARD); }
    @FXML public void handleNavSkills() { SceneManager.switchTo(SceneManager.SKILLS); }
    @FXML public void handleNavInsights() { SceneManager.switchTo(SceneManager.INSIGHTS); }
    @FXML public void handleNavAI() { SceneManager.switchTo(SceneManager.AI_GUIDANCE); }
    @FXML public void handleNavML() { SceneManager.switchTo(SceneManager.ML_PREDICTION); }
    @FXML public void handleLogout() {
        authService.logout();
        SceneManager.switchTo(SceneManager.LOGIN);
    }
}

```


## 7. ML Prediction Module

**Caption:** User Interface View for 7. ML Prediction Module (ml_prediction.fxml)

```xml
<?xml version="1.0" encoding="UTF-8"?>
<?import javafx.scene.layout.*?>
<?import javafx.scene.control.*?>
<?import javafx.scene.text.*?>
<?import javafx.geometry.*?>
<?import javafx.scene.chart.*?>
<?import org.kordamp.ikonli.javafx.FontIcon?>

<BorderPane xmlns="http://javafx.com/javafx/21" xmlns:fx="http://javafx.com/fxml/1" fx:controller="com.scrs.ui.MLPredictionController" styleClass="main-background">
    <left>
        <VBox styleClass="sidebar" prefWidth="240" spacing="15">
            <VBox alignment="CENTER" spacing="5" style="-fx-padding: 10 20 20 20;">
                <FontIcon iconLiteral="fas-user-circle" iconSize="48" style="-fx-icon-color: -color-fg-muted;"/>
                <Label fx:id="userName" text="Welcome!" styleClass="heading-text"/>
            </VBox>
            <Separator style="-fx-padding: 0 20; -fx-opacity: 0.2;"/>
            
            <VBox spacing="5" style="-fx-padding: 10 0;">
                <Button fx:id="navDashboard" text="Dashboard" styleClass="sidebar-btn" onAction="#handleNavDashboard">
                    <graphic><FontIcon iconLiteral="fas-tachometer-alt" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
                <Button fx:id="navSkills" text="My Skills" styleClass="sidebar-btn" onAction="#handleNavSkills">
                    <graphic><FontIcon iconLiteral="fas-laptop-code" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
                <Button fx:id="navInsights" text="Career Insights" styleClass="sidebar-btn" onAction="#handleNavInsights">
                    <graphic><FontIcon iconLiteral="fas-chart-pie" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
                <Button fx:id="navAI" text="AI Guidance" styleClass="sidebar-btn" onAction="#handleNavAI">
                    <graphic><FontIcon iconLiteral="fas-robot" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
                <Button fx:id="navResume" text="Resume Maker" styleClass="sidebar-btn" onAction="#handleNavResumeMaker">
                    <graphic><FontIcon iconLiteral="fas-file-alt" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
                <Button fx:id="navML" text="ML Predictor" styleClass="sidebar-btn-active">
                    <graphic><FontIcon iconLiteral="fas-brain" style="-fx-icon-color: -color-accent-emphasis;"/></graphic>
                </Button>
            </VBox>
            
            <Region VBox.vgrow="ALWAYS"/>
            <VBox style="-fx-padding: 20;">
                <Button fx:id="logoutBtn" text="Logout" styleClass="danger" prefWidth="Infinity" onAction="#handleLogout">
                    <graphic><FontIcon iconLiteral="fas-sign-out-alt" iconColor="white"/></graphic>
                </Button>
            </VBox>
        </VBox>
    </left>
    <center>
        <StackPane>
            <ScrollPane fitToWidth="true" style="-fx-background-color: transparent;" styleClass="edge-to-edge">
                <VBox spacing="25" style="-fx-padding: 30;" alignment="TOP_CENTER">
                    <VBox spacing="5" alignment="CENTER">
                        <Label text="ML Career Predictor" styleClass="title-text"/>
                        <Label text="Powered by Weka Random Forest" styleClass="label-text"/>
                    </VBox>
                    
                    <VBox spacing="15" styleClass="card" alignment="CENTER" maxWidth="700">
                        <padding>
                            <Insets top="30" right="30" bottom="30" left="30"/>
                        </padding>
                        <FontIcon iconLiteral="fas-brain" iconSize="64" style="-fx-icon-color: -color-accent-emphasis;"/>
                        <Label text="Analyze Your Profile" styleClass="heading-text" style="-fx-font-size: 24px;"/>
                        <Label text="Our Machine Learning model evaluates your skills against synthetic industry data to predict your optimal career path with statistical confidence." textAlignment="CENTER" wrapText="true" style="-fx-font-size: 14px; -fx-text-fill: -color-fg-muted;"/>
                        
                        <Button fx:id="analyzeBtn" text="Run Analysis" onAction="#handleAnalyze" styleClass="accent" style="-fx-font-size: 16px; -fx-padding: 10 30 10 30;"/>
                    </VBox>
                    
                    <!-- Results section -->
                    <VBox fx:id="resultsContainer" spacing="20" visible="false" managed="false" maxWidth="700">
                        <Label text="Prediction Results" styleClass="heading-text"/>
                        
                        <VBox styleClass="card" spacing="10" alignment="CENTER">
                            <Label text="Top Match" styleClass="label-text"/>
                            <Label fx:id="topMatchLabel" text="-" styleClass="title-text" style="-fx-text-fill: -color-success-emphasis;"/>
                            <Label fx:id="topConfidenceLabel" text="-" style="-fx-font-size: 18px;"/>
                        </VBox>

                        <VBox styleClass="card" VBox.vgrow="ALWAYS" minHeight="350">
                            <Label text="Confidence Breakdown" styleClass="label-text"/>
                            <BarChart fx:id="predictionChart" animated="true" legendVisible="false" minHeight="250">
                                <xAxis>
                                    <CategoryAxis side="BOTTOM" />
                                </xAxis>
                                <yAxis>
                                    <NumberAxis side="LEFT" autoRanging="false" lowerBound="0" upperBound="100" tickUnit="20"/>
                                </yAxis>
                            </BarChart>
                        </VBox>
                    </VBox>
                </VBox>
            </ScrollPane>
            
            <!-- Loading Overlay -->
            <VBox fx:id="loadingOverlay" alignment="CENTER" spacing="20" style="-fx-background-color: rgba(13, 17, 23, 0.8);" visible="false">
                <ProgressIndicator fx:id="progressIndicator" />
                <Label text="Training Random Forest Model..." style="-fx-font-size: 18px; -fx-text-fill: white;"/>
            </VBox>
        </StackPane>
    </center>
</BorderPane>

```


**Caption:** Logic Controller for 7. ML Prediction Module (MLPredictionController.java)

```java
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

```


## 8. AI Guidance Module

**Caption:** User Interface View for 8. AI Guidance Module (ai_guidance.fxml)

```xml
<?xml version="1.0" encoding="UTF-8"?>
<?import javafx.scene.layout.*?>
<?import javafx.scene.control.*?>
<?import javafx.scene.text.*?>
<?import javafx.geometry.*?>
<?import javafx.scene.shape.*?>
<?import org.kordamp.ikonli.javafx.FontIcon?>

<BorderPane xmlns="http://javafx.com/javafx/21" xmlns:fx="http://javafx.com/fxml/1" fx:controller="com.scrs.ui.AIGuidanceController" styleClass="main-background">
    <left>
        <VBox styleClass="sidebar" prefWidth="240" spacing="15">
            <VBox alignment="CENTER" spacing="5" style="-fx-padding: 10 20 20 20;">
                <FontIcon iconLiteral="fas-user-circle" iconSize="48" style="-fx-icon-color: -color-fg-muted;"/>
                <Label fx:id="userName" text="Welcome!" styleClass="heading-text"/>
                <Label fx:id="userLevel" styleClass="badge-beginner"/>
            </VBox>
            <Separator style="-fx-padding: 0 20; -fx-opacity: 0.2;"/>
            
            <VBox spacing="5" style="-fx-padding: 10 0;">
                <Button fx:id="navDashboard" text="Dashboard" styleClass="sidebar-btn" onAction="#handleNavDashboard">
                    <graphic><FontIcon iconLiteral="fas-tachometer-alt" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
                <Button fx:id="navSkills" text="My Skills" styleClass="sidebar-btn" onAction="#handleNavSkills">
                    <graphic><FontIcon iconLiteral="fas-laptop-code" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
                <Button fx:id="navInsights" text="Career Insights" styleClass="sidebar-btn" onAction="#handleNavInsights">
                    <graphic><FontIcon iconLiteral="fas-chart-pie" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
                <Button fx:id="navAI" text="AI Guidance" styleClass="sidebar-btn-active">
                    <graphic><FontIcon iconLiteral="fas-robot" style="-fx-icon-color: -color-accent-emphasis;"/></graphic>
                </Button>
                <Button fx:id="navResume" text="Resume Maker" styleClass="sidebar-btn" onAction="#handleNavResumeMaker">
                    <graphic><FontIcon iconLiteral="fas-file-alt" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
                <Button fx:id="navML" text="ML Predictor" styleClass="sidebar-btn" onAction="#handleNavML">
                    <graphic><FontIcon iconLiteral="fas-brain" style="-fx-icon-color: -color-fg-muted;"/></graphic>
                </Button>
            </VBox>
            
            <Region VBox.vgrow="ALWAYS"/>
            <VBox style="-fx-padding: 20;">
                <Button fx:id="logoutBtn" text="Logout" styleClass="danger" prefWidth="Infinity" onAction="#handleLogout">
                    <graphic><FontIcon iconLiteral="fas-sign-out-alt" iconColor="white"/></graphic>
                </Button>
            </VBox>
        </VBox>
    </left>
    <center>
        <VBox spacing="25" style="-fx-padding: 30;" styleClass="edge-to-edge">
            <HBox alignment="CENTER_LEFT" spacing="15">
                <FontIcon iconLiteral="fas-brain" iconSize="28" style="-fx-icon-color: -color-accent-emphasis;"/>
                <Label text="AI Career Advisor" styleClass="title-text"/>
            </HBox>
            
            <VBox styleClass="card" VBox.vgrow="ALWAYS" spacing="20">
                <HBox spacing="15" alignment="CENTER_LEFT">
                    <Button fx:id="getGuidanceBtn" text="Get Personalized Career Guidance" styleClass="accent" prefHeight="40" onAction="#handleGetGuidance">
                        <graphic><FontIcon iconLiteral="fas-magic" iconColor="white"/></graphic>
                    </Button>
                    <ProgressIndicator fx:id="loadingIndicator" visible="false" prefWidth="25" prefHeight="25"/>
                </HBox>
                
                <TextArea fx:id="aiResponseArea" wrapText="true" editable="false" VBox.vgrow="ALWAYS"
                          promptText="Click the button to get AI-powered career guidance..." style="-fx-font-size: 14px; -fx-padding: 10;"/>
                
                <Separator style="-fx-opacity: 0.2;"/>
                
                <VBox spacing="15">
                    <Label text="Ask a Custom Question" styleClass="heading-text"/>
                    <HBox spacing="15">
                        <TextField fx:id="customQuestionField" promptText="e.g. What certifications should I take for backend?" HBox.hgrow="ALWAYS" prefHeight="40"/>
                        <Button fx:id="askBtn" text="Ask AI" styleClass="btn-secondary" prefHeight="40" onAction="#handleAskQuestion">
                            <graphic><FontIcon iconLiteral="fas-paper-plane"/></graphic>
                        </Button>
                    </HBox>
                    <TextArea fx:id="customResponseArea" wrapText="true" editable="false" prefHeight="150" style="-fx-font-size: 14px; -fx-padding: 10;"/>
                </VBox>
            </VBox>
        </VBox>
    </center>
</BorderPane>

```


**Caption:** Logic Controller for 8. AI Guidance Module (AIGuidanceController.java)

```java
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

```


