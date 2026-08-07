# Migration Plan: Exercise Library V2

## Phase 1: Schema Update
1.  **Add Enums:** Create `Difficulty`, `ExerciseType`, and `TrainingGoal` types in the DB.
2.  **Alter `exercises` Table:**
    *   Add `parent_exercise_id` (FK).
    *   Add `aliases`, `tags`, `common_mistakes`, `warnings`, `contraindications` (JSONB).
    *   Add `difficulty`, `exercise_type`, `primary_goal` (Enums).
    *   Add training metadata columns (Float/Int).
3.  **Alter `exercise_muscles`:** Add `activation_percentage` (Float).
4.  **Create New Tables:** `equipment_alternatives` and `exercise_progressions`.

## Phase 2: Data Enrichment
1.  **Run Auditor:** Identify current duplicates and orphans.
2.  **Enrichment Script:**
    *   Parse `external_id` and map `parent_exercise_id` based on naming patterns (e.g., "Dumbbell X" -> "X").
    *   Initialize `activation_percentage` to 100 for primary and 0 for secondary if data is missing.
    *   Populate `aliases` with names from different languages in the dataset.

## Phase 3: Validation
1.  Run `DatabaseAuditor.audit_exercise_library()`.
2.  Verify GIN index health for search performance.
