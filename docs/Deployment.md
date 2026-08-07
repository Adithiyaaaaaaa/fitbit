# Production Deployment Guide: Railway

This document outlines the steps to deploy the FreeFit backend and database to [Railway](https://railway.app/).

## 1. Prerequisites
*   A Railway account.
*   The project code pushed to a GitHub repository.
*   Railway CLI installed locally (optional but recommended).

## 2. Setting Up PostgreSQL
1.  In your Railway project, click **New** -> **Database** -> **Add PostgreSQL**.
2.  Railway will automatically create the database and provide connection variables.

## 3. Setting Up the Backend Service
1.  Click **New** -> **GitHub Repo** -> Select your `freefit` repository.
2.  Set the **Root Directory** to `backend`.
3.  Add the following **Environment Variables**:
    *   `SECRET_KEY`: A long, random string for JWT signing.
    *   `POSTGRES_URL`: Railway will typically provide this if you link the services.
    *   `ENVIRONMENT`: `production`
    *   `BACKEND_CORS_ORIGINS`: Your production domain (e.g., `https://freefit.app`).
    *   `API_V1_STR`: `/api/v1`

## 4. Automatic Migrations
The `prestart.sh` script is configured as the start command in `railway.json`. It will:
1.  Run `alembic upgrade head` to apply all database migrations.
2.  Start the application using **Gunicorn** with **Uvicorn** workers.

## 5. Security Features
*   **Rate Limiting**: Configured to 60 requests/minute by default (adjustable via `RATE_LIMIT_PER_MINUTE`).
*   **Security Headers**: Automated via `SecurityHeadersMiddleware` (HSTS, NoSniff, XSS Protection).
*   **CORS**: Restricted to specified origins.

## 6. Zero-Downtime Deployment
Railway handles zero-downtime deployments by default. It starts the new version of your container and performs a health check on `/health` before routing traffic to it and shutting down the old version.

## 7. CI/CD with GitHub Actions
We have provided a `.github/workflows/deploy.yml` file.
1.  Go to your GitHub Repository **Settings** -> **Secrets and variables** -> **Actions**.
2.  Add a **New repository secret**:
    *   `RAILWAY_TOKEN`: Get this from your Railway account settings.
3.  Every push to `main` will now automatically trigger a deployment.

## 8. Backup Strategy
Railway provides managed PostgreSQL backups. 
*   **Automated**: Daily backups are retained for 7 days.
*   **Manual**: You can trigger a backup at any time via the Railway dashboard under the Database service settings.
