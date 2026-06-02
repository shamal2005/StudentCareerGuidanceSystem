# Student Career Guidance System

## Overview
A Java desktop application that helps students manage their academic
profiles and receive intelligent career guidance powered by AI.

## Tech Stack
- Java 21
- JavaFX 21 (UI framework)
- MySQL 8.0 (database)
- JDBC (database connectivity)
- BCrypt (password security)
- Google Gemini API (AI guidance)
- Maven (build tool)

## Features
- Secure signup and login with BCrypt password hashing
- Student profile management (name, department, year)
- Skills management with proficiency levels
- Rule-based career recommendations
- ML-inspired skill scoring (Beginner/Intermediate/Advanced)
- AI-powered career guidance via Google Gemini
- Platform analytics with SQL aggregates
- Modern dark-themed JavaFX UI

## Project Structure
src/main/java/com/scrs/
├── Main.java
├── model/        (User, StudentProfile, Skill)
├── dao/          (UserDAO, ProfileDAO, SkillDAO, AnalyticsDAO)
├── service/      (AuthService, ProfileService, SkillService)
├── ai/           (CareerRecommendationEngine, SkillScoringSystem, GeminiAIService)
└── util/         (DBConnection, Session, SceneManager, GlobalExceptionHandler)

## Prerequisites
- JDK 21
- MySQL 8.0
- Maven 3.9+

## Setup Instructions
1. Clone/download the project
2. Create MySQL database:
   mysql -u root -p < database_setup.sql
3. Configure .env file:
   DB_HOST=localhost
   DB_PORT=3306
   DB_NAME=career_guidance_db
   DB_USER=root
   DB_PASSWORD=your_password
4. Optional: Add Gemini API key (see GEMINI_SETUP.md)
5. Run the app:
   cd StudentCareerGuidanceSystem
   mvn javafx:run

## Database Design
- users: authentication table
- student_profiles: student details linked to users
- skills: multiple skills per student
- VIEW student_skill_summary: joined view of all data
- STORED PROCEDURE GetStudentProfile: retrieves complete student data

## System Flow
Signup → Login → Profile Setup → Add Skills →
View Dashboard → Career Insights → AI Guidance
