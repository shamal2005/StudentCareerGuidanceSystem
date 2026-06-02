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
