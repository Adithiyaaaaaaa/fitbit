# FreeFit REST API Documentation

**Version:** 1.0  
**Base URL:** `https://api.freefit.app/v1`  
**Format:** JSON  

---

## 1. Authentication
Endpoints for securing access to the application.

### POST `/auth/login`
Authenticates a user and returns a JWT.
*   **Method:** `POST`
*   **Auth Required:** No
*   **Role Required:** N/A
*   **Request Body:**
    ```json
    {
      "email": "user@example.com",
      "password": "secure_password"
    }
    ```
*   **Response (200 OK):**
    ```json
    {
      "token": "jwt_token_here",
      "user": { "id": "uuid", "role": "ADMIN|USER", "name": "John Doe" }
    }
    ```
*   **Status Codes:** 200 (Success), 401 (Unauthorized).

---

## 2. Admin: User Management
Strictly for accounts with the `ADMIN` role.

### POST `/admin/users`
Creates a new user account.
*   **Method:** `POST`
*   **Auth Required:** Yes
*   **Role Required:** ADMIN
*   **Request Body:**
    ```json
    {
      "email": "newuser@example.com",
      "password": "temporary_password",
      "first_name": "Jane",
      "last_name": "Smith",
      "role_id": "uuid"
    }
    ```
*   **Response (201 Created):** `{ "id": "uuid", "status": "created" }`
*   **Status Codes:** 201, 400, 403.

### GET `/admin/users`
Lists all users.
*   **Method:** `GET`
*   **Auth Required:** Yes
*   **Role Required:** ADMIN
*   **Response (200 OK):** `[{ "id": "uuid", "email": "...", "is_active": true }]`

---

## 3. Libraries (Exercises, Foods, Recipes)
Curated data access for all roles.

### GET `/exercises`
Search and filter exercises.
*   **Method:** `GET`
*   **Auth Required:** Yes
*   **Role Required:** USER, ADMIN
*   **Parameters:** `?query=bench&category_id=uuid`
*   **Response (200 OK):** `[{ "id": "uuid", "name": "Bench Press", "category": "Strength" }]`

### GET `/foods`
Search food library.
*   **Method:** `GET`
*   **Auth Required:** Yes
*   **Role Required:** USER, ADMIN
*   **Parameters:** `?query=chicken`
*   **Response (200 OK):** `[{ "id": "uuid", "name": "Chicken Breast", "calories": 165 }]`

---

## 4. Workout Planning & Logs
Logging and retrieving workout data.

### POST `/workouts/logs`
Records a completed workout session.
*   **Method:** `POST`
*   **Auth Required:** Yes
*   **Role Required:** USER
*   **Request Body:**
    ```json
    {
      "template_id": "uuid",
      "start_time": "2023-10-01T10:00:00Z",
      "end_time": "2023-10-01T11:00:00Z",
      "sets": [
        { "exercise_id": "uuid", "weight": 60.5, "reps": 10, "set_number": 1 }
      ]
    }
    ```
*   **Response (201 Created):** `{ "log_id": "uuid" }`

### GET `/workouts/history`
Retrieves user's workout history.
*   **Method:** `GET`
*   **Auth Required:** Yes
*   **Role Required:** USER
*   **Response (200 OK):** `[{ "id": "uuid", "date": "...", "duration": "60m" }]`

---

## 5. Nutrition Logging
Tracking daily intake.

### POST `/nutrition/logs`
Logs a meal (food or recipe).
*   **Method:** `POST`
*   **Auth Required:** Yes
*   **Role Required:** USER
*   **Request Body:**
    ```json
    {
      "meal_id": "uuid",
      "food_id": "uuid",
      "servings": 1.5,
      "logged_at": "2023-10-01T12:30:00Z"
    }
    ```
*   **Response (201 Created):** `{ "id": "uuid" }`

---

## 6. Progress & Measurements
Longitudinal health data.

### POST `/progress/weight`
Logs current body weight.
*   **Method:** `POST`
*   **Auth Required:** Yes
*   **Role Required:** USER
*   **Request Body:** `{ "weight": 75.2, "logged_at": "..." }`

### POST `/progress/photos`
Uploads a progress photo.
*   **Method:** `POST`
*   **Auth Required:** Yes
*   **Role Required:** USER
*   **Request Body:** `Multipart/Form-Data` (photo file, photo_type)
*   **Response (201 Created):** `{ "photo_url": "..." }`

---

## 7. Notifications & Settings

### GET `/notifications`
Fetch user notifications.
*   **Method:** `GET`
*   **Auth Required:** Yes
*   **Role Required:** USER, ADMIN
*   **Response (200 OK):** `[{ "id": "uuid", "title": "Reminder", "is_read": false }]`

### PATCH `/settings`
Update user preferences.
*   **Method:** `PATCH`
*   **Auth Required:** Yes
*   **Role Required:** USER, ADMIN
*   **Request Body:** `{ "dark_mode": true, "unit_system": "metric" }`

---

## 8. Admin: System Operations

### POST `/admin/import`
Trigger JSON dataset import.
*   **Method:** `POST`
*   **Auth Required:** Yes
*   **Role Required:** ADMIN
*   **Request Body:** `{ "type": "EXERCISES|FOODS|RECIPES", "data": [...] }`
*   **Response (202 Accepted):** `{ "job_id": "uuid", "status": "processing" }`
*   **Status Codes:** 202, 403, 500.
