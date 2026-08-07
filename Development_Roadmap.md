# FreeFit Development Roadmap

**Version:** 1.0  
**Project:** FreeFit Premium Android App  
**Strategy:** Agile / Milestone-based  

---

## 1. Kanban-Style Roadmap

### [BACKLOG]
*   **Feature:** Wear OS Integration (Future Scope)
*   **Feature:** AI-Powered Meal Planning
*   **Feature:** Social Challenges (Global)

### [TO DO]
*   **Milestone 5:** Gamification & Notifications
*   **Milestone 4:** Progress Tracking & Stats

### [IN PROGRESS]
*   **Milestone 1:** Foundation & Identity (Backend + Database)

### [DONE]
*   **Phase 0:** Requirements, Database Design, API Specs, & Architecture Design

---

## 2. Detailed Milestones

### Milestone 1: Foundation & Identity (Weeks 1-3)
*   **Focus:** Core system setup and Admin control.
*   **Deliverables:** 
    *   PostgreSQL schema deployment.
    *   REST API: Auth (Login) & Admin User Management.
    *   Android: Project initialization with Hilt, Room, and NavGraph.
*   **Complexity:** Medium
*   **Dependencies:** Database Design, API Specs.

### Milestone 2: The Library & Data Sync (Weeks 4-5)
*   **Focus:** Content ingestion and browsing.
*   **Deliverables:**
    *   JSON Data Importer script.
    *   Admin API for library synchronization.
    *   Android: Exercise, Food, and Recipe library browsers (Search/Filter).
*   **Complexity:** Medium
*   **Dependencies:** Milestone 1, JSON Datasets.

### Milestone 3: Core Logging Engines (Weeks 6-8)
*   **Focus:** The "Daily Use" features.
*   **Deliverables:**
    *   Workout Logger (Sets, Reps, Weight).
    *   Meal Logger (Macros, Calorie calculation).
    *   Water & Sleep tracking widgets.
*   **Complexity:** High
*   **Dependencies:** Milestone 2 (Requires Library data).

### Milestone 4: Progress, Stats & Photos (Weeks 9-11)
*   **Focus:** Long-term value and visualization.
*   **Deliverables:**
    *   Body Measurement & Weight logging.
    *   Progress Photo gallery with side-by-side comparison.
    *   Statistics Dashboard with interactive charts.
*   **Complexity:** High
*   **Dependencies:** Milestone 3.

### Milestone 5: Engagement & Refinement (Weeks 12-14)
*   **Focus:** User retention and premium polish.
*   **Deliverables:**
    *   Achievements & Milestones engine.
    *   Admin-created Challenges.
    *   Push Notifications (Reminders & Achievement alerts).
    *   Dark/Light Theme final polish.
*   **Complexity:** Medium
*   **Dependencies:** Milestone 4.

---

## 3. Project Constraints & Risks

| Risk | Impact | Mitigation Strategy |
| :--- | :--- | :--- |
| **Data Integrity** | High | Implement strict JSON schema validation in the importer script. |
| **UI Performance** | Medium | Use Jetpack Compose optimizations (Stability, Recomposition tracking). |
| **Offline Sync** | Medium | Use Room as the single source of truth; sync to API in the background. |

---

## 4. Priority Matrix

1.  **Critical (P0):** Admin User Creation, Workout Logging, Meal Logging, Database Sync.
2.  **High (P1):** Progress Photos, Stats/Charts, Search functionality.
3.  **Normal (P2):** Achievements, Challenges, Sleep Tracker.
4.  **Low (P3):** Dark Mode, Custom Themes, Profile Customization.

---

## 5. Definition of Done (DoD)
*   Code reviewed and merged.
*   Unit tests passing (min 80% coverage on Domain logic).
*   Feature verified against SRS functional requirements.
*   UI follows the Design System spec.
