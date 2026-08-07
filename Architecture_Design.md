# FreeFit Android Architecture Design

**Version:** 1.0  
**Language:** Kotlin  
**UI:** Jetpack Compose  
**Pattern:** Clean Architecture + MVVM + Repository  

---

## 1. Package Structure (Feature-Based)

The project follows a **Clean Architecture** approach, separating concerns into Data, Domain, and Presentation layers.

```text
com.freefit.app
├── di                      # Hilt Modules (Network, Database, Repository modules)
├── data
│   ├── local               # Room DB, DAOs, Entities
│   ├── remote              # Retrofit API, DTOs
│   ├── repository          # Repository Implementations
│   └── mapper              # DTO/Entity to Domain Model mappers
├── domain
│   ├── model               # Plain Kotlin data classes (Domain Models)
│   ├── repository          # Repository Interfaces
│   └── usecase             # Business logic (Workout, Nutrition, Auth use cases)
├── presentation
│   ├── components          # Reusable Compose widgets (Buttons, Cards, etc.)
│   ├── theme               # Material 3 Color, Type, Shapes
│   ├── navigation          # NavHost, Routes, Actions
│   └── features            # Feature-specific modules
│       ├── dashboard
│       ├── workout
│       ├── nutrition
│       ├── progress
│       ├── admin
│       └── profile
├── util                    # Constants, Extensions, Flow utils
└── FreeFitApp.kt           # Application class
```

---

## 2. Layer Responsibilities

### 2.1 Domain Layer (The Core)
*   **Location:** `domain/`
*   **Contents:** Repository Interfaces, UseCases, and Domain Models.
*   **Rules:** Pure Kotlin. No dependencies on Android, Room, or Retrofit.
*   **Example UseCase:** `GetWorkoutHistoryUseCase`, `LogMealUseCase`.

### 2.2 Data Layer (Implementation)
*   **Location:** `data/`
*   **Contents:** 
    *   `local/`: `FreeFitDatabase.kt`, `WorkoutDao.kt`, `UserEntity.kt`.
    *   `remote/`: `FreeFitApi.kt`, `UserDto.kt`.
    *   `repository/`: `WorkoutRepositoryImpl.kt` (Implements domain interface).
*   **Rules:** Handles data fetching strategies (e.g., Cache-first then Remote).

### 2.3 Presentation Layer (UI)
*   **Location:** `presentation/`
*   **Contents:**
    *   **Screens:** Compose functions.
    *   **ViewModels:** Managed by Hilt, exposes `StateFlow` to the UI.
    *   **State:** UI State classes (e.g., `WorkoutState`).
*   **Rules:** Observes StateFlow from ViewModels; triggers events to ViewModels.

---

## 3. Dependency Graph

```mermaid
graph TD
    UI[Presentation / Compose] --> VM[ViewModels]
    VM --> UC[UseCases]
    UC --> RI[Repository Interfaces]
    subgraph Data Layer
        RI_Impl[Repository Implementations] -.-> RI
        RI_Impl --> DAO[Room DAOs]
        RI_Impl --> API[Retrofit API]
    end
    DI[Hilt / Dependency Injection] --- UI
    DI --- VM
    DI --- UC
    DI --- RI_Impl
```

---

## 4. State Management (MVI Style in MVVM)

FreeFit uses `StateFlow` to manage UI state in a predictable manner:

1.  **UI State:** A single data class (e.g., `DashboardState`) represents everything the screen needs (loading, data, error).
2.  **UI Events:** A sealed class (e.g., `DashboardEvent`) represents user actions (e.g., `OnRefresh`, `OnLogWater`).
3.  **Side Effects:** A sealed class (e.g., `UiEffect`) for one-time events like Navigating or showing a SnackBar.

---

## 5. Navigation Graph

Using **Navigation Compose** with a Type-Safe approach:

*   **RootNavHost:** Switches between `AuthGraph` (Login) and `MainGraph` (Dashboard).
*   **MainGraph:**
    *   `Dashboard` (Home)
    *   `WorkoutGraph`: `Library` -> `Detail` -> `ActiveWorkout`.
    *   `NutritionGraph`: `MealLog` -> `FoodSearch` -> `RecipeDetail`.
    *   `ProgressGraph`: `Stats` -> `PhotoGallery` -> `Camera`.
    *   `AdminGraph`: `UserManagement` -> `JsonImport`.

---

## 6. Detailed File Placement Logic

| File Type | Folder Path | Purpose |
| :--- | :--- | :--- |
| **Room Entity** | `data/local/entities/` | Database table structure. |
| **Room DAO** | `data/local/dao/` | SQL Queries for local data. |
| **API DTO** | `data/remote/dto/` | JSON response objects from REST API. |
| **Repository Impl** | `data/repository/` | Logic for choosing Local vs Remote data. |
| **Domain Model** | `domain/model/` | Clean data classes for UI consumption. |
| **UseCase** | `domain/usecase/` | Single-responsibility business logic units. |
| **Compose Screen** | `presentation/features/.../` | UI layout for specific features. |
| **ViewModel** | `presentation/features/.../` | State holder and UseCase coordinator. |
| **Hilt Module** | `di/` | Providing Singletons (Database, Network). |

---

## 7. Async & Data Flow

1.  **Repository** returns a `Flow<Resource<DomainModel>>`.
2.  **UseCase** processes the `Flow` (filters or combines).
3.  **ViewModel** collects the `Flow` and updates the `MutableStateFlow<UiState>`.
4.  **Compose** observes `UiState` via `collectAsStateWithLifecycle()`.
5.  All heavy work is dispatched via `Dispatchers.IO` within Coroutine scopes.
