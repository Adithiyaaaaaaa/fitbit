from typing import Any, List, Optional
from fastapi import APIRouter, Depends, HTTPException, UploadFile, File
from sqlalchemy.orm import Session
from sqlalchemy import func, cast, Date
from app.api import deps
from app.models.progress import WeightLog, BodyMeasurement, ProgressPhoto, UserAchievement, Achievement
from app.models.workout_log import WorkoutLog
from app.models.meal_log import MealEntry, MealLog as MealLogModel
from app.models.user import User
from app.schemas.progress import WeightLogSchema, WeightLogCreate, MeasurementSchema, MeasurementCreate, ProgressPhotoSchema, DashboardAnalytics
from datetime import datetime, timedelta

router = APIRouter()

@router.post("/weight", response_model=WeightLogSchema)
def log_weight(
    *,
    db: Session = Depends(deps.get_db),
    weight_in: WeightLogCreate,
    current_user: User = Depends(deps.get_current_active_user),
) -> Any:
    db_obj = WeightLog(
        user_id=current_user.id,
        weight=weight_in.weight,
        body_fat_percentage=weight_in.body_fat_percentage
    )
    db.add(db_obj)
    db.commit()
    db.refresh(db_obj)
    return db_obj

@router.get("/analytics", response_model=DashboardAnalytics)
def get_analytics(
    db: Session = Depends(deps.get_db),
    current_user: User = Depends(deps.get_current_active_user),
) -> Any:
    # 1. Weight History
    weights = db.query(WeightLog).filter(WeightLog.user_id == current_user.id).order_by(WeightLog.logged_at.asc()).limit(30).all()

    # 2. Workout Frequency (Last 7 days)
    seven_days_ago = datetime.utcnow() - timedelta(days=7)
    workouts = db.query(
        cast(WorkoutLog.start_time, Date).label("date"),
        func.count(WorkoutLog.id).label("count")
    ).filter(
        WorkoutLog.user_id == current_user.id,
        WorkoutLog.start_time >= seven_days_ago
    ).group_by(cast(WorkoutLog.start_time, Date)).all()

    # 3. Achievements
    earned = db.query(Achievement).join(UserAchievement).filter(UserAchievement.user_id == current_user.id).all()

    # 4. Simple BMI Calculation (using last weight log)
    last_weight = weights[-1].weight if weights else 70.0
    bmi = last_weight / (1.75 ** 2) # Hardcoded height placeholder for now

    return {
        "weight_history": weights,
        "workout_frequency": [{"date": str(w.date), "count": w.count} for w in workouts],
        "calories_consumed": [],
        "earned_achievements": earned,
        "bmi": round(bmi, 1)
    }

@router.post("/measurements", response_model=MeasurementSchema)
def log_measurements(
    *,
    db: Session = Depends(deps.get_db),
    m_in: MeasurementCreate,
    current_user: User = Depends(deps.get_current_active_user),
) -> Any:
    db_obj = BodyMeasurement(user_id=current_user.id, **m_in.dict())
    db.add(db_obj)
    db.commit()
    db.refresh(db_obj)
    return db_obj
