# FreeFit Final Project Folder Structure

**Version:** 1.0  
**Project Root:** `/freefit`

---

## 1. Directory Tree

```text
freefit/
├── android/                 # Android Mobile Application (Kotlin/Compose)
│   ├── app/                 # Main application module
│   ├── core/                # Shared logic (Data, Domain layers)
│   └── features/            # UI Feature modules
├── backend/
├── app/
│   ├── api/
│   │   ├── v1/
│   │   │   ├── endpoints/    # Route handlers
│   │   │   └── api.py        # Main router assembly
│   │   └── deps.py           # Dependencies (DB session, Auth)
│   ├── core/
│   │   ├── config.py         # Settings & Environment variables
│   │   └── security.py       # JWT & Password hashing
│   ├── db/
│   │   ├── base_class.py     # SQLAlchemy Base
│   │   └── session.py        # Database engine & Session setup
│   ├── models/               # SQLAlchemy models
│   ├── schemas/              # Pydantic schemas (DTOs)
│   └── services/             # Business logic (Optional layer)
├── alembic/                  # Database migrations
├── tests/                    # Backend tests
├── main.py                   # FastAPI entry point (Health checks & Middleware)
├── prestart.sh               # Startup script (Migrations + Gunicorn)
├── railway.json              # Railway deployment configuration
├── Dockerfile                # Multi-stage production container
├── docker-compose.yml        # Development environment
└── requirements.txt          # Production dependencies
├── database/                # Database Management
│   ├── migrations/          # PostgreSQL schema migration files
│   ├── seeds/               # Initial data population scripts
│   └── schemas/             # ER Diagrams and SQL DDL files
├── datasets/                # Curated JSON Data
│   ├── exercises.json       # Exercise library source
│   ├── foods.json           # Food nutrition source
│   └── recipes.json         # Recipe source
├── docs/                    # Project Documentation
│   ├── srs.md               # Software Requirements Specification
│   ├── database_design.md   # Schema & ER Diagrams
│   ├── api_docs.md          # REST API Specification
│   └── architecture.md      # Android & System Architecture
├── assets/                  # Shared Static Assets
│   ├── brand/               # Logos, Favicons, Banners
│   ├── exercises/           # GIF and Image assets (Organized by muscle/slug)
│   ├── mockups/             # UI/UX Design Mockups
│   └── raw/                 # Video/Audio resources for exercises
├── scripts/                 # Utility Scripts
│   ├── data_importer.py     # Script to parse and validate JSON datasets
│   ├── dev_setup.sh         # Environment setup script
│   └── deploy.ps1           # Deployment automation
├── testing/                 # Cross-platform Testing
│   ├── unit/                # Backend & Logic unit tests
│   ├── integration/         # API & Database integration tests
│   └── ui_automation/       # Espresso/Compose UI tests
└── .github/                 # CI/CD (GitHub Actions)
    └── workflows/           # Build, Test, and Deploy pipelines
```

---

## 2. Folder Explanations

### 2.1 `/android`
Contains the complete Android Studio project. It follows a multi-module approach where `core` contains the Domain and Data layers, and `features` contains the Presentation layer (UI) as defined in the Architecture Design.

### 2.2 `/backend`
Houses the REST API source code. This layer handles Authentication, Admin user management, and serving the library data.

### 2.3 `/database`
Dedicated to PostgreSQL management. The `migrations` folder ensures that the database schema is version-controlled and reproducible across environments.

### 2.4 `/datasets`
The "Source of Truth" for the app's content. These JSON files are ingested by the `scripts/data_importer.py` and synced to the database via the API.

### 2.5 `/docs`
The central knowledge base. It contains the SRS, API Docs, and Design Systems generated during the planning phase.

### 2.6 `/assets`
Non-code resources. This includes high-resolution branding and the "raw" assets like exercise video demonstrations and recipe photos.

### 2.7 `/scripts`
Contains automation tools. Specifically, the importer script that validates the `datasets/` against the database schema before ingestion.

### 2.8 `/testing`
A unified folder for all test suites. This includes unit tests for business logic, integration tests for the API, and automated UI tests for the Android app.

### 2.9 `/.github/workflows`
The CI/CD pipeline. Automatically builds the Android APK/AAB, runs backend tests, and deploys updates to the server or staging environment upon code pushes.
