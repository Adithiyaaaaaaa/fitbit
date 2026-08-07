# PostgreSQL Database Design for FreeFit

**Version:** 1.0  
**Design Pattern:** 3rd Normal Form (3NF)  
**Primary Key Strategy:** UUID v4 (`gen_random_uuid()`)

---

## 1. Entity-Relationship Diagram (Mermaid)

```mermaid
erDiagram
    ROLES ||--o{ USERS : "assigned to"
    USERS ||--|| SETTINGS : "has"
    USERS ||--o{ WEIGHT_LOGS : "records"
    USERS ||--o{ MEASUREMENTS : "records"
    USERS ||--o{ PROGRESS_PHOTOS : "uploads"
    USERS ||--o{ NOTIFICATIONS : "receives"
    USERS ||--o{ USER_ACHIEVEMENTS : "earns"
    USERS ||--o{ USER_CHALLENGES : "participates"
    USERS ||--o{ MEAL_LOGS : "tracks"
    USERS ||--o{ WORKOUT_LOGS : "performs"
    USERS ||--o{ ASSIGNED_WORKOUTS : "assigned"

    EXERCISE_CATEGORIES ||--o{ EXERCISES : "categorizes"
    EXERCISES ||--o{ EXERCISE_MUSCLES : "targets"
    MUSCLES ||--o{ EXERCISE_MUSCLES : "is targeted by"
    EXERCISES ||--o{ EXERCISE_EQUIPMENT : "requires"
    EQUIPMENT ||--o{ EXERCISE_EQUIPMENT : "is used in"

    WORKOUT_TEMPLATES ||--o{ WORKOUT_EXERCISES : "contains"
    EXERCISES ||--o{ WORKOUT_EXERCISES : "included in"
    WORKOUT_TEMPLATES ||--o{ ASSIGNED_WORKOUTS : "assigned as"
    
    WORKOUT_LOGS ||--o{ WORKOUT_SETS : "consists of"
    EXERCISES ||--o{ WORKOUT_SETS : "executed in"

    FOODS ||--o{ RECIPE_INGREDIENTS : "ingredient in"
    RECIPES ||--o{ RECIPE_INGREDIENTS : "composed of"
    
    MEALS ||--o{ MEAL_LOGS : "categorized as"
    FOODS ||--o{ MEAL_LOGS : "consumed in"
    RECIPES ||--o{ MEAL_LOGS : "consumed in"

    ACHIEVEMENTS ||--o{ USER_ACHIEVEMENTS : "granted to"
    CHALLENGES ||--o{ USER_CHALLENGES : "joined by"
```

---

## 2. Table Definitions

### 2.1 Identity & Access
*   **roles**: Stores User and Admin roles.
    *   `id` (UUID, PK), `name` (VARCHAR, Unique), `created_at` (TIMESTAMP).
*   **users**: Core user data managed by Admin.
    *   `id` (UUID, PK), `role_id` (UUID, FK), `email` (VARCHAR, Unique), `password_hash` (TEXT), `first_name` (VARCHAR), `last_name` (VARCHAR), `is_active` (BOOLEAN), `created_at` (TIMESTAMP).
*   **settings**: User-specific preferences.
    *   `id` (UUID, PK), `user_id` (UUID, FK, Unique), `unit_system` (ENUM: metric, imperial), `dark_mode` (BOOLEAN), `notifications_enabled` (BOOLEAN).

### 2.2 Fitness Library (JSON Ingested)
*   **exercise_categories**: E.g., Strength, Cardio, Flexibility.
    *   `id` (UUID, PK), `name` (VARCHAR, Unique).
*   **muscles**: E.g., Biceps, Quads, Latissimus Dorsi.
    *   `id` (UUID, PK), `name` (VARCHAR, Unique).
*   **equipment**: E.g., Dumbbell, Barbell, None.
    *   `id` (UUID, PK), `name` (VARCHAR, Unique).
*   **exercises**: The core exercise data.
    *   `id` (UUID, PK), `category_id` (UUID, FK), `name` (VARCHAR), `description` (TEXT), `image_url` (TEXT), `video_url` (TEXT).
*   **exercise_muscles**: Junction for M:N (Primary vs Secondary).
    *   `exercise_id` (UUID, FK), `muscle_id` (UUID, FK), `is_primary` (BOOLEAN).
*   **exercise_equipment**: Junction for M:N.
    *   `exercise_id` (UUID, FK), `equipment_id` (UUID, FK).

### 2.3 Nutrition Library (JSON Ingested)
*   **foods**: Individual food items with macros.
    *   `id` (UUID, PK), `name` (VARCHAR), `calories` (INT), `protein` (DECIMAL), `carbs` (DECIMAL), `fats` (DECIMAL), `serving_size` (VARCHAR).
*   **recipes**: Curated meal instructions.
    *   `id` (UUID, PK), `name` (VARCHAR), `instructions` (TEXT), `prep_time` (INT), `image_url` (TEXT).
*   **recipe_ingredients**: Junction for M:N between recipes and foods.
    *   `recipe_id` (UUID, FK), `food_id` (UUID, FK), `quantity` (DECIMAL).

### 2.4 Workout Planning & Execution
*   **workout_templates**: Pre-defined workout routines.
    *   `id` (UUID, PK), `name` (VARCHAR), `description` (TEXT), `created_by_admin` (BOOLEAN).
*   **workout_exercises**: Junction for M:N; defines order in template.
    *   `id` (UUID, PK), `template_id` (UUID, FK), `exercise_id` (UUID, FK), `order_index` (INT).
*   **assigned_workouts**: Workouts assigned to specific users.
    *   `id` (UUID, PK), `user_id` (UUID, FK), `template_id` (UUID, FK), `assigned_date` (DATE).
*   **workout_logs**: Recorded workout sessions.
    *   `id` (UUID, PK), `user_id` (UUID, FK), `template_id` (UUID, FK, Nullable), `start_time` (TIMESTAMP), `end_time` (TIMESTAMP), `notes` (TEXT).
*   **workout_sets**: Individual sets within a log.
    *   `id` (UUID, PK), `log_id` (UUID, FK), `exercise_id` (UUID, FK), `weight` (DECIMAL), `reps` (INT), `is_completed` (BOOLEAN), `set_number` (INT).

### 2.5 Nutrition Logging
*   **meals**: Definitions like "Breakfast", "Lunch", "Pre-workout".
    *   `id` (UUID, PK), `name` (VARCHAR).
*   **meal_logs**: The event of consuming food/recipes.
    *   `id` (UUID, PK), `user_id` (UUID, FK), `meal_id` (UUID, FK), `food_id` (UUID, FK, Nullable), `recipe_id` (UUID, FK, Nullable), `servings` (DECIMAL), `logged_at` (TIMESTAMP).

### 2.6 Body & Progress Tracking
*   **weight_logs**: Daily or weekly weight check-ins.
    *   `id` (UUID, PK), `user_id` (UUID, FK), `weight` (DECIMAL), `logged_at` (TIMESTAMP).
*   **measurements**: Specific body part dimensions.
    *   `id` (UUID, PK), `user_id` (UUID, FK), `neck` (DECIMAL), `chest` (DECIMAL), `waist` (DECIMAL), `hips` (DECIMAL), `biceps` (DECIMAL), `logged_at` (TIMESTAMP).
*   **progress_photos**: Image storage references.
    *   `id` (UUID, PK), `user_id` (UUID, FK), `photo_url` (TEXT), `photo_type` (ENUM: front, side, back), `logged_at` (TIMESTAMP).

### 2.7 Engagement & Notifications
*   **achievements**: Available badges/milestones.
    *   `id` (UUID, PK), `name` (VARCHAR), `description` (TEXT), `icon_url` (TEXT).
*   **user_achievements**: Achievements earned by users.
    *   `user_id` (UUID, FK), `achievement_id` (UUID, FK), `earned_at` (TIMESTAMP).
*   **challenges**: Admin-created fitness challenges.
    *   `id` (UUID, PK), `title` (VARCHAR), `description` (TEXT), `start_date` (DATE), `end_date` (DATE).
*   **user_challenges**: Participation tracking.
    *   `user_id` (UUID, FK), `challenge_id` (UUID, FK), `status` (ENUM: joined, completed, failed).
*   **notifications**: System and reminder messages.
    *   `id` (UUID, PK), `user_id` (UUID, FK), `title` (VARCHAR), `message` (TEXT), `is_read` (BOOLEAN), `created_at` (TIMESTAMP).

---

## 3. Indexes & Constraints

*   **Primary Keys:** All `id` columns are `UUID` with `PRIMARY KEY` and `DEFAULT gen_random_uuid()`.
*   **Foreign Keys:** All relationships include `ON DELETE CASCADE` or `SET NULL` as appropriate for data integrity.
*   **Unique Constraints:**
    *   `users(email)`
    *   `roles(name)`
    *   `settings(user_id)`
*   **Indexes:**
    *   `B-Tree` on `users(email)` for fast login.
    *   `B-Tree` on `workout_logs(user_id, start_time)` for history retrieval.
    *   `B-Tree` on `meal_logs(user_id, logged_at)` for daily nutrition calculation.
    *   `GiST/GIN` (if needed) on `exercises(name)` or `foods(name)` for search optimization.

---

## 4. Relationship Explanations

1.  **Users and Roles (M:1):** Many users can share one role (e.g., several 'User' roles, one 'Admin' role).
2.  **Exercises, Muscles, and Equipment (M:N):** Exercises use junction tables because one exercise can target multiple muscles (Chest, Triceps) and require multiple pieces of equipment (Bench, Barbell).
3.  **Recipes and Foods (M:N):** A recipe is a collection of multiple food items, and a food item (e.g., Chicken) can be part of many recipes.
4.  **Workout Templates and Exercises (M:N):** Templates define a routine. The junction table `workout_exercises` includes an `order_index` to maintain the specific sequence of the routine.
5.  **Workout Logs and Sets (1:M):** A single workout session (log) contains multiple sets performed by the user.
6.  **Meal Logs (M:1:1):** Tracks which user consumed which food/recipe during which meal type (Breakfast, etc.). It uses nullable FKs for `food_id` and `recipe_id` to allow logging either a single item or a full recipe.
7.  **Progress Tracking (1:M):** Users have multiple weight logs, measurements, and photos over time, allowing for longitudinal analysis.
8.  **Achievements and Challenges (M:N):** Users can participate in many challenges and earn many achievements, tracked via junction tables to record the specific time of completion.
