# Software Requirements Specification (SRS) for FreeFit

**Version:** 1.0  
**Status:** Draft  
**Role:** Senior Software Architect  

---

## 1. Project Overview
FreeFit is a premium, comprehensive Android application designed to provide an exclusive fitness and nutrition tracking experience. Unlike standard fitness apps, FreeFit operates on a closed-loop system where user accounts are managed strictly by an Administrator. It integrates exercise libraries, nutrition tracking, and progress monitoring into a unified, high-end user interface. The app leverages pre-defined JSON datasets for exercises, foods, and recipes to ensure a high-quality, curated content library.

## 2. Objectives
*   **Exclusivity:** Provide a premium experience through controlled user access.
*   **Centralized Health Management:** Offer a single platform for workouts, nutrition, sleep, and water tracking.
*   **Data-Driven Insights:** Utilize comprehensive statistics and progress photos to motivate users.
*   **Ease of Use:** Simplify health logging through meal and workout loggers.
*   **Curated Content:** Ensure high-quality data by importing verified exercise and food datasets.

## 3. Scope
The scope of this project includes:
*   An Android Mobile Application (User and Admin views).
*   A local SQLite database (Room) for high-performance offline access to datasets.
*   An Admin Dashboard for user management and data synchronization.
*   Integration of Sleep, Water, and Body Measurement tracking.
*   *Note:* Public registration is explicitly out of scope.

## 4. Functional Requirements
### 4.1 User Management
*   **FR-1:** The system shall not allow public registration.
*   **FR-2:** The Admin shall be able to create, update, and deactivate user accounts.
*   **FR-3:** Users shall authenticate via credentials provided by the Administrator.

### 4.2 Data Management
*   **FR-4:** The system shall import Exercise, Food, and Recipe data from provided JSON datasets.
*   **FR-5:** The Admin shall have the ability to trigger a data re-sync/import.

### 4.3 Fitness & Workout
*   **FR-6:** The app shall provide a searchable Exercise Library.
*   **FR-7:** Users shall be able to log workouts (sets, reps, weight, duration).
*   **FR-8:** Users shall be able to view workout history.

### 4.4 Nutrition & Diet
*   **FR-9:** The app shall provide Food and Recipe search functionality.
*   **FR-10:** Users shall log daily meals (Breakfast, Lunch, Dinner, Snacks).
*   **FR-11:** The system shall calculate daily caloric and macronutrient intake based on logs.

### 4.5 Health Tracking
*   **FR-12:** The app shall include a Water Tracker with daily goals.
*   **FR-13:** The app shall include a Sleep Tracker to record duration and quality.
*   **FR-14:** Users shall record Body Measurements (Weight, Body Fat %, Waist, etc.).
*   **FR-15:** Users shall be able to upload and compare Progress Photos.

### 4.6 Engagement & Motivation
*   **FR-16:** The system shall display Challenges and track user participation.
*   **FR-17:** Users shall earn Achievements based on milestones.
*   **FR-18:** The system shall send push notifications for reminders (workout time, water intake).

## 5. Non-functional Requirements
*   **Performance:** App launch time < 2 seconds; search results in < 500ms.
*   **Security:** Encryption of user health data at rest; secure Admin authentication.
*   **Usability:** Minimalist, premium UI/UX following Material 3 guidelines.
*   **Availability:** Offline capability for logging workouts and meals.
*   **Reliability:** 99.9% uptime for the Admin management backend (if applicable).

## 6. User Roles
### 6.1 Administrator
*   Create and manage user accounts.
*   Import and update JSON datasets (Exercises, Foods, Recipes).
*   View global statistics (anonymized).
*   Manage app-wide challenges and achievements.

### 6.2 User
*   Log health data (workouts, meals, water, sleep).
*   Browse libraries.
*   Track personal progress and view statistics.
*   Receive personalized notifications.

## 7. Use Cases
*   **UC-1: Create User Account** (Admin): Admin enters user details and generates credentials.
*   **UC-2: Log a Workout** (User): User selects exercises from the library, enters metrics, and saves.
*   **UC-3: Import JSON Data** (Admin): Admin uploads/triggers JSON parsing to populate the library.
*   **UC-4: Compare Progress Photos** (User): User selects two dates to view side-by-side photo comparisons.
*   **UC-5: Search for Recipe** (User): User filters recipes by ingredients or meal type.

## 8. User Stories
*   *As a User*, I want to log my water intake throughout the day so that I stay hydrated.
*   *As a User*, I want to see a chart of my weight loss over the last 3 months to stay motivated.
*   *As an Admin*, I want to import a new JSON list of recipes so that users have fresh meal ideas.
*   *As a User*, I want to log my sleep so I can correlate it with my workout performance.

## 9. Screen List
1.  **Login Screen:** Secure entry point.
2.  **Dashboard:** Overview of daily goals (calories, water, next workout).
3.  **Workout Library:** Categorized list of exercises.
4.  **Workout Logger:** Interface to record active sessions.
5.  **Nutrition Dashboard:** Daily caloric breakdown and log.
6.  **Food/Recipe Search:** Searchable database with filters.
7.  **Progress Tracking:** Charts for weight/measurements.
8.  **Progress Photos:** Grid and comparison view.
9.  **Statistics:** Deep dive into workout volume and nutrition trends.
10. **Challenges & Achievements:** Gamification center.
11. **Water/Sleep Tracker:** Quick log widgets.
12. **Profile & Settings:** Personal info and notification toggles.
13. **Admin Dashboard:** User management and data import controls.

## 10. Navigation Flow
*   **Bottom Navigation:** Dashboard, Workout, Nutrition, Progress, Profile.
*   **Dashboard ->** Quick Log (Water/Sleep).
*   **Workout ->** Exercise Library -> Workout Logger.
*   **Nutrition ->** Food Search -> Meal Logger.
*   **Profile ->** Admin Dashboard (Visible only to Admin role).

## 11. Feature List
*   **Health:** Workout Logger, Meal Logger, Water Tracker, Sleep Tracker.
*   **Analysis:** Statistics, Body Measurement Tracking, Progress Photos.
*   **Content:** Exercise Library, Recipe Search, Food Database.
*   **Gamification:** Challenges, Achievements.
*   **Admin:** Account Creation, JSON Data Importer.

## 12. System Modules
*   **Auth Module:** Handles role-based access control.
*   **Storage Module:** Room database for local caching of large JSON datasets.
*   **Sync Module:** Handles the ingestion and parsing of JSON files.
*   **UI Module:** Jetpack Compose based views for premium look and feel.
*   **Analytics Module:** Local processing of user data for statistical charts.

## 13. Future Scope
*   Integration with Google Fit / Health Connect.
*   Wearable support (Wear OS).
*   AI-powered meal suggestions based on user goals.
*   Live workout streaming or video demonstrations.

## 14. Technology Stack
*   **Language:** Kotlin
*   **UI Framework:** Jetpack Compose
*   **Architecture:** MVVM (Model-View-ViewModel)
*   **Database:** Room (SQLite)
*   **Dependency Injection:** Hilt
*   **Image Loading:** Coil
*   **Charts:** MPAndroidChart or Compose-based charting library.
*   **JSON Parsing:** Kotlinx Serialization or Gson.

## 15. Risks
*   **Data Integrity:** Large JSON imports might fail if schemas are inconsistent.
*   **User Retention:** Without social features, keeping users engaged requires high-value content.
*   **Privacy:** Handling health data requires strict adherence to security best practices.

## 16. Milestones
1.  **Phase 1: Foundation:** Project setup, Database schema, JSON import logic.
2.  **Phase 2: Core Logging:** Workout and Meal loggers, User authentication.
3.  **Phase 3: Tracking & Stats:** Progress photos, measurements, and chart implementation.
4.  **Phase 4: Admin & Gamification:** Admin dashboard, Challenges, and Achievements.
5.  **Phase 5: Refinement:** UI polishing, Notifications, and Final QA.
