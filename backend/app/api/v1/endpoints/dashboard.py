from typing import Any
from fastapi import APIRouter, Depends
from sqlalchemy.orm import Session
from sqlalchemy import func, cast, Date
from app.api import deps
from app.models.user import User
from app.models.health import WaterLog, SleepLog
from app.models.meal_log import MealLog, MealEntry
from app.models.workout_log import WorkoutLog
from app.schemas.dashboard import DashboardData
from datetime import datetime, date

router = APIRouter()

@router.get("/", response_model=DashboardData)
def get_dashboard(
    db: Session = Depends(deps.get_db),
    current_user: User = Depends(deps.get_current_active_user),
) -> Any:
    today = date.today()

    # 1. Nutrition Summary (Recalculated for today)
    nutrition = db.query(
        func.sum(MealEntry.calories).label("total_calories"),
        func.sum(MealEntry.protein).label("total_protein"),
        func.sum(MealEntry.carbs).label("total_carbs"),
        func.sum(MealEntry.fats).label("total_fats"),
        func.sum(MealEntry.fiber).label("total_fiber")
    ).join(MealLog).filter(
        MealLog.user_id == current_user.id,
        cast(MealLog.logged_at, Date) == today
    ).first()

    # 2. Water
    water = db.query(func.sum(WaterLog.amount_ml)).filter(
        WaterLog.user_id == current_user.id,
        WaterLog.date == today
    ).scalar() or 0

    # 3. Sleep
    sleep = db.query(SleepLog.hours).filter(
        SleepLog.user_id == current_user.id,
        SleepLog.date == today
    ).scalar() or 0.0

    # 4. Recent Workouts
    recents = db.query(WorkoutLog).filter(
        WorkoutLog.user_id == current_user.id
    ).order_by(WorkoutLog.start_time.desc()).limit(3).all()

    return {
        "nutrition": {
            "date": str(today),
            "total_calories": nutrition.total_calories or 0,
            "total_protein": nutrition.total_protein or 0,
            "total_carbs": nutrition.total_carbs or 0,
            "total_fats": nutrition.total_fats or 0,
            "total_fiber": nutrition.total_fiber or 0
        },
        "water_ml": water,
        "sleep_hours": sleep,
        "workout_streak": 3, # Placeholder for streak logic
        "today_workout": recents[0] if recents and recents[0].start_time.date() == today else None,
        "weekly_workout_count": 4,
        "recent_meals": [],
        "recent_workouts": recents
    }
