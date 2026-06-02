package com.scrs.ml;

import weka.classifiers.trees.RandomForest;
import weka.core.Attribute;
import weka.core.DenseInstance;
import weka.core.Instance;
import weka.core.Instances;
import com.scrs.model.Skill;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MLCareerPredictor {

    private RandomForest model;
    private Instances dataset;
    private List<String> careerClasses;

    public static class PredictionResult {
        public String careerTitle;
        public double confidence;

        public PredictionResult(String careerTitle, double confidence) {
            this.careerTitle = careerTitle;
            this.confidence = confidence;
        }
    }

    public MLCareerPredictor() {
        try {
            buildModel();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void buildModel() throws Exception {
        // 1. Define attributes
        ArrayList<Attribute> attributes = new ArrayList<>();
        attributes.add(new Attribute("java"));
        attributes.add(new Attribute("python"));
        attributes.add(new Attribute("sql"));
        attributes.add(new Attribute("ml"));
        attributes.add(new Attribute("react"));
        attributes.add(new Attribute("html"));
        
        careerClasses = new ArrayList<>();
        careerClasses.add("Software Engineer");
        careerClasses.add("Data Scientist");
        careerClasses.add("Frontend Developer");
        careerClasses.add("Backend Developer");
        careerClasses.add("AI Engineer");
        careerClasses.add("Full Stack Developer");
        
        attributes.add(new Attribute("career", careerClasses));

        // 2. Create empty dataset
        dataset = new Instances("CareerDataset", attributes, 0);
        dataset.setClassIndex(dataset.numAttributes() - 1);

        // 3. Generate synthetic training data to train the model on-the-fly
        generateTrainingData();

        // 4. Train the Random Forest
        model = new RandomForest();
        model.setNumIterations(100);
        model.buildClassifier(dataset);
    }

    private void generateTrainingData() {
        Random rand = new Random(42); // Seed for reproducibility
        
        // Generate 1000 synthetic students
        for (int i = 0; i < 1000; i++) {
            double java = rand.nextDouble();
            double python = rand.nextDouble();
            double sql = rand.nextDouble();
            double ml = rand.nextDouble();
            double react = rand.nextDouble();
            double html = rand.nextDouble();
            
            // Calculate weighted scores for each role based on relevant skills
            double aiScore = (ml * 1.5) + python;
            double dsScore = (python * 1.2) + sql + (ml * 0.5);
            double fsScore = react + java + (html * 0.5) + (sql * 0.5);
            double feScore = (react * 1.5) + (html * 1.2);
            double beScore = (java * 1.5) + (sql * 1.2);
            
            // Default Software Engineer acts as a generalist baseline
            double seScore = (java + python + sql + react + html + ml) / 2.5; 
            
            // Add a small amount of random noise to prevent perfectly clean boundaries 
            // (this forces the Random Forest to learn to generalize better)
            aiScore += rand.nextDouble() * 0.2;
            dsScore += rand.nextDouble() * 0.2;
            fsScore += rand.nextDouble() * 0.2;
            feScore += rand.nextDouble() * 0.2;
            beScore += rand.nextDouble() * 0.2;
            seScore += rand.nextDouble() * 0.2;

            String target = "Software Engineer";
            double maxScore = seScore;
            
            if (aiScore > maxScore) { maxScore = aiScore; target = "AI Engineer"; }
            if (dsScore > maxScore) { maxScore = dsScore; target = "Data Scientist"; }
            if (fsScore > maxScore) { maxScore = fsScore; target = "Full Stack Developer"; }
            if (feScore > maxScore) { maxScore = feScore; target = "Frontend Developer"; }
            if (beScore > maxScore) { maxScore = beScore; target = "Backend Developer"; }
            
            addInstance(java, python, sql, ml, react, html, target);
        }
    }

    private void addInstance(double java, double python, double sql, double ml, double react, double html, String career) {
        Instance inst = new DenseInstance(7);
        inst.setValue(dataset.attribute(0), java);
        inst.setValue(dataset.attribute(1), python);
        inst.setValue(dataset.attribute(2), sql);
        inst.setValue(dataset.attribute(3), ml);
        inst.setValue(dataset.attribute(4), react);
        inst.setValue(dataset.attribute(5), html);
        inst.setValue(dataset.attribute(6), career);
        dataset.add(inst);
    }

    public List<PredictionResult> predict(List<Skill> studentSkills) {
        List<PredictionResult> results = new ArrayList<>();
        try {
            // Map student skills to our feature space (0.0 to 1.0)
            double java = getSkillScore(studentSkills, "Java", "Spring");
            double python = getSkillScore(studentSkills, "Python", "Django");
            double sql = getSkillScore(studentSkills, "SQL", "MySQL");
            double ml = getSkillScore(studentSkills, "Machine Learning", "TensorFlow");
            double react = getSkillScore(studentSkills, "React", "JavaScript");
            double html = getSkillScore(studentSkills, "HTML", "CSS");

            Instance newInst = new DenseInstance(7);
            newInst.setDataset(dataset);
            newInst.setValue(0, java);
            newInst.setValue(1, python);
            newInst.setValue(2, sql);
            newInst.setValue(3, ml);
            newInst.setValue(4, react);
            newInst.setValue(5, html);
            
            // Get prediction distribution array from Weka Random Forest
            double[] distribution = model.distributionForInstance(newInst);
            
            for (int i = 0; i < distribution.length; i++) {
                if (distribution[i] > 0) {
                    results.add(new PredictionResult(careerClasses.get(i), distribution[i] * 100));
                }
            }
            
            // Sort by confidence descending
            results.sort((a, b) -> Double.compare(b.confidence, a.confidence));
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        return results;
    }
    
    private double getSkillScore(List<Skill> skills, String... targetNames) {
        for (Skill s : skills) {
            for (String target : targetNames) {
                if (s.getSkillName().toLowerCase().contains(target.toLowerCase())) {
                    if ("Advanced".equalsIgnoreCase(s.getProficiencyLevel())) return 1.0;
                    if ("Intermediate".equalsIgnoreCase(s.getProficiencyLevel())) return 0.6;
                    return 0.3; // Beginner
                }
            }
        }
        return 0.0;
    }

    public static void main(String[] args) {
        System.out.println("Initializing ML Predictor...");
        MLCareerPredictor predictor = new MLCareerPredictor();
        System.out.println("Initialized successfully.");
    }
}
