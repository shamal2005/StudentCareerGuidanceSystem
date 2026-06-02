package com.scrs.ai;

import io.github.cdimascio.dotenv.Dotenv;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

public class OpenAIService {
    private String apiUrl;
    private String apiKey;
    private String modelName;
    private HttpClient httpClient;

    public OpenAIService() {
        Dotenv dotenv = null;
        try {
            dotenv = Dotenv.load();
        } catch (Exception e) {
            // Ignore if .env doesn't exist
        }

        apiKey = (dotenv != null && dotenv.get("OPENAI_API_KEY") != null) ? dotenv.get("OPENAI_API_KEY") : System.getenv("OPENAI_API_KEY");
        // Allow overriding URL for Groq, OpenRouter, LMStudio etc.
        apiUrl = (dotenv != null && dotenv.get("OPENAI_API_URL") != null) ? dotenv.get("OPENAI_API_URL") : "https://api.openai.com/v1/chat/completions";
        modelName = (dotenv != null && dotenv.get("OPENAI_MODEL") != null) ? dotenv.get("OPENAI_MODEL") : "gpt-3.5-turbo";

        httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();
    }

    private String sendRequest(String prompt) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            return "AI guidance unavailable. Please set OPENAI_API_KEY in .env file.";
        }

        try {
            JSONObject message = new JSONObject();
            message.put("role", "user");
            message.put("content", prompt);

            JSONArray messages = new JSONArray();
            messages.put(message);

            JSONObject requestBody = new JSONObject();
            requestBody.put("model", modelName);
            requestBody.put("messages", messages);
            requestBody.put("temperature", 0.7);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                    .timeout(Duration.ofSeconds(30))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() != 200) {
                return "AI guidance unavailable. Error: HTTP " + response.statusCode() + "\n" + response.body();
            }

            JSONObject jsonResponse = new JSONObject(response.body());
            return jsonResponse.getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content");

        } catch (IOException | InterruptedException e) {
            return "AI guidance unavailable. Connection error.";
        } catch (Exception e) {
            return "AI guidance unavailable. Parsing error.";
        }
    }

    public String getCareerGuidance(String studentName, List<String> skills, String currentLevel) {
        String skillsStr = String.join(", ", skills);
        String prompt = "You are a career guidance counselor. A student named " + studentName +
                " has the following skills: " + skillsStr + ". " +
                "Their current skill level is: " + currentLevel + ".\n" +
                "Please provide:\n" +
                "1. Top 3 career paths suitable for this student\n" +
                "2. Key skills they should learn next for each career\n" +
                "3. Estimated time to job-ready for each career\n" +
                "4. One actionable step they can take this week\n" +
                "Keep the response concise and practical.";
        return sendRequest(prompt);
    }

    public String askCustomQuestion(String question, String context) {
        String prompt = "Context about the student: " + context + "\n" +
                "Student question: " + question + "\n" +
                "Please provide a helpful, specific answer.";
        return sendRequest(prompt);
    }

    public String getCompanySpecificResumeAdvice(String currentExperience, String currentSkills, String targetCompany, String jobRole, String jobDescription) {
        String prompt = "You are an expert ATS (Applicant Tracking System) optimizer and Executive Resume Writer. " +
                "Analyze the following user's experience and skills against the target company and role.\n\n" +
                "Target Company: " + targetCompany + "\n" +
                "Target Role: " + jobRole + "\n" +
                "Job Description: " + (jobDescription == null || jobDescription.isEmpty() ? "None provided" : jobDescription) + "\n\n" +
                "User's Current Skills: " + currentSkills + "\n" +
                "User's Current Experience & Projects:\n" + currentExperience + "\n\n" +
                "Return EXACTLY a JSON object with the following strictly defined keys and format:\n" +
                "{\n" +
                "  \"matchScore\": (integer between 0 and 100 representing how well the current resume fits the role),\n" +
                "  \"missingKeywords\": (array of strings, top 5 keywords or skills missing from the resume based on the role/company),\n" +
                "  \"structureAdvice\": (string, 1-2 sentences of advice on how to structure the resume for this company),\n" +
                "  \"rewrittenExperience\": (string, a completely rewritten and ATS-optimized version of the User's Current Experience & Projects using action verbs and metrics, tailored for " + targetCompany + ")\n" +
                "}\n" +
                "DO NOT include markdown formatting like ```json or any conversational text. Return ONLY the JSON object.";
        return sendRequest(prompt);
    }
}
