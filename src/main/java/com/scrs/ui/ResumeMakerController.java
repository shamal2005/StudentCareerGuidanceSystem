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
