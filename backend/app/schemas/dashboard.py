from typing import List, Optional
from pydantic import BaseModel
from uuid import UUID
from datetime import date
from app.schemas.meal_log import DailyNutritionSummary
from app.schemas.workout_log import WorkoutLog

class DashboardData(BaseModel):
    nutrition: DailyNutritionSummary
    water_ml: int
    sleep_hours: float
    workout_streak: int
    today_workout: Optional[WorkoutLog] = None
    weekly_workout_count: int
    recent_meals: List[dict]
    recent_workouts: List[WorkoutLog]
