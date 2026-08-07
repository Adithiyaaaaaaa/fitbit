# FreeFit Database Documentation (V2 - AI & Analytics Ready)

## 1. Core Tables

### exercises
*   **Purpose:** Central storage for all movements.
*   **Key Fields:**
    *   `parent_exercise_id`: Enables **Variations**. E.g., "Barbell Bench Press" points to "Bench Press".
    *   `difficulty`: Enum (Beginner to Elite) for level-based filtering.
    *   `exercise_type`: Enum (Strength, Mobility, etc.) for categorizing training style.
    *   `aliases` (JSONB): Stores common names and misspellings for AI search resilience.
    *   `tags` (JSONB): Flexible metadata like "Home Friendly" or "Shoulder Pain".

### exercise_muscles
*   **Purpose:** Many-to-Many mapping with activation data.
*   **Key Field:** `activation_percentage`. Allows the app to calculate which muscle is hit hardest in a workout.

### equipment_alternatives
*   **Purpose:** Self-referential Many-to-Many on equipment.
*   **Usage:** If a user doesn't have a "Barbell", the system suggests "Dumbbells" or "Smith Machine".

### exercise_progressions
*   **Purpose:** Links exercises into a hierarchy of difficulty.
*   **Types:** `progression`, `regression`, `prerequisite`, `replacement`.

---

## 2. Relationships & Constraints
*   **Foreign Keys:** All relationships use `ON DELETE CASCADE` to prevent orphaned instructions or media.
*   **Unique Constraints:** `external_id` (dataset identifier) and `slug` must be unique to prevent duplicates.
*   **Normalization:** Muscles, Equipment, and Body Parts are fully normalized into individual entities to ensure data consistency.

---

## 3. Performance & AI Recommendations

### Caching
*   **Strategy:** Cache static libraries (Muscles, Equipment, Exercises) in **Redis** or **Room (Android)**. 
*   **Reason:** These datasets change rarely (only on Admin import) but are queried constantly.

### Search
*   **Implementation:** Use PostgreSQL **GIN Indexes** on `JSONB` fields (aliases/tags) and **Trigram (pg_trgm)** on name fields.
*   **AI Readiness:** The `tags` and `aliases` fields allow a simple LLM to map natural language queries ("I have shoulder pain") to specific exercise tags ("shoulder-safe").

### Android Optimization
*   **Strategy:** Use **Paging 3** for library browsing.
*   **Strategy:** Use **Room Pre-population** with the JSON datasets to ensure immediate offline availability.
