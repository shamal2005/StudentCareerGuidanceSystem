package com.scrs.ai;

import com.scrs.model.Skill;
import java.util.*;
import java.util.stream.Collectors;

public class CareerRecommendationEngine {

    public static class CareerMatch implements Comparable<CareerMatch> {
        private String careerTitle;
        private int matchScore;
        private int matchPercentage;
        private String reason;
        private List<String> matchedSkills = new ArrayList<>();
        private List<String> missingSkills = new ArrayList<>();

        public String getCareerTitle() { return careerTitle; }
        public void setCareerTitle(String careerTitle) { this.careerTitle = careerTitle; }
        public int getMatchScore() { return matchScore; }
        public void setMatchScore(int matchScore) { this.matchScore = matchScore; }
        public int getMatchPercentage() { return matchPercentage; }
        public void setMatchPercentage(int matchPercentage) { this.matchPercentage = matchPercentage; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
        public List<String> getMatchedSkills() { return matchedSkills; }
        public void setMatchedSkills(List<String> matchedSkills) { this.matchedSkills = matchedSkills; }
        public List<String> getMissingSkills() { return missingSkills; }
        public void setMissingSkills(List<String> missingSkills) { this.missingSkills = missingSkills; }

        @Override
        public int compareTo(CareerMatch o) {
            return Integer.compare(o.matchScore, this.matchScore);
        }

        @Override
        public String toString() {
            return String.format("%s (Score: %d, %d%% match) - %s", careerTitle, matchScore, matchPercentage, reason);
        }
    }

    private static class CareerPath {
        String title;
        List<String> requiredSkills;
        List<String> bonusSkills;

        CareerPath(String title, List<String> required, List<String> bonus) {
            this.title = title;
            this.requiredSkills = required;
            this.bonusSkills = bonus;
        }
    }

    private final List<CareerPath> careerPaths = Arrays.asList(
            new CareerPath("Backend Developer", Arrays.asList("Java", "Spring", "MySQL", "REST API", "Maven"), Arrays.asList("Docker", "Kubernetes")),
            new CareerPath("Frontend Developer", Arrays.asList("HTML", "CSS", "JavaScript", "React"), Arrays.asList("TypeScript", "Figma", "Vue.js")),
            new CareerPath("Full Stack Developer", Arrays.asList("Java", "JavaScript", "HTML", "CSS", "MySQL"), Arrays.asList("React", "Spring", "Docker")),
            new CareerPath("ML Engineer", Arrays.asList("Python", "Machine Learning", "TensorFlow"), Arrays.asList("PyTorch", "Scikit-learn", "Pandas")),
            new CareerPath("Data Scientist", Arrays.asList("Python", "SQL", "Statistics", "Pandas"), Arrays.asList("R", "Tableau", "Power BI")),
            new CareerPath("Android Developer", Arrays.asList("Java", "Android", "XML", "SQLite"), Arrays.asList("Kotlin", "Firebase", "REST API")),
            new CareerPath("DevOps Engineer", Arrays.asList("Docker", "Kubernetes", "Linux", "CI/CD"), Arrays.asList("Jenkins", "Terraform", "AWS")),
            new CareerPath("UI/UX Designer", Arrays.asList("Figma", "UI/UX", "Prototyping", "CSS"), Arrays.asList("Adobe XD", "Sketch", "Wireframing")),
            new CareerPath("Database Administrator", Arrays.asList("MySQL", "SQL", "Database Design", "Indexing"), Arrays.asList("PostgreSQL", "Oracle", "MongoDB")),
            new CareerPath("AI Engineer", Arrays.asList("Python", "Machine Learning", "TensorFlow", "NLP"), Arrays.asList("PyTorch", "LangChain", "Transformers"))
    );

    public List<CareerMatch> getTopCareerMatches(List<Skill> skills, int topN) {
        if (skills == null) skills = new ArrayList<>();
        Set<String> studentSkillNames = skills.stream()
                .map(s -> s.getSkillName().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());

        List<CareerMatch> matches = new ArrayList<>();

        for (CareerPath path : careerPaths) {
            CareerMatch match = new CareerMatch();
            match.setCareerTitle(path.title);

            int score = 0;
            int reqMatched = 0;
            List<String> onlyReqs = new ArrayList<>();
            
            for (String req : path.requiredSkills) {
                if (studentSkillNames.contains(req.toLowerCase(Locale.ROOT))) {
                    score += 3;
                    reqMatched++;
                    onlyReqs.add(req);
                    match.getMatchedSkills().add(req);
                } else {
                    match.getMissingSkills().add(req);
                }
            }

            for (String bonus : path.bonusSkills) {
                if (studentSkillNames.contains(bonus.toLowerCase(Locale.ROOT))) {
                    score += 1;
                    match.getMatchedSkills().add(bonus);
                }
            }

            if (score > 0) {
                match.setMatchScore(score);
                int maxRequiredScore = path.requiredSkills.size() * 3;
                int percentage = (maxRequiredScore == 0) ? 100 : (score * 100) / maxRequiredScore;
                if (percentage > 100) percentage = 100;
                match.setMatchPercentage(percentage);
                match.setReason(String.format("Matched %d/%d required skills: %s", 
                        reqMatched, path.requiredSkills.size(), String.join(", ", onlyReqs)));
                matches.add(match);
            }
        }

        Collections.sort(matches);
        return matches.stream().limit(topN).collect(Collectors.toList());
    }

    public List<String> getMissingSkillsForCareer(String careerTitle, List<Skill> skills) {
        if (skills == null) skills = new ArrayList<>();
        Set<String> studentSkillNames = skills.stream()
                .map(s -> s.getSkillName().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());

        for (CareerPath path : careerPaths) {
            if (path.title.equalsIgnoreCase(careerTitle)) {
                List<String> missing = new ArrayList<>();
                for (String req : path.requiredSkills) {
                    if (!studentSkillNames.contains(req.toLowerCase(Locale.ROOT))) {
                        missing.add(req);
                    }
                }
                return missing;
            }
        }
        return new ArrayList<>();
    }
}
