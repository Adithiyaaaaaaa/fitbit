from typing import Any, List, Optional
from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from sqlalchemy import func, cast, Date
from app.api import deps
from app.models.meal_log import MealLog, MealEntry
from app.models.user import User
from app.schemas.meal_log import MealLog as MealLogSchema, MealLogCreate, DailyNutritionSummary

router = APIRouter()

@router.post("/", response_model=MealLogSchema)
def create_meal_log(
    *,
    db: Session = Depends(deps.get_db),
    log_in: MealLogCreate,
    current_user: User = Depends(deps.get_current_active_user),
) -> Any:
    db_log = MealLog(
        user_id=current_user.id,
        meal_type=log_in.meal_type,
        logged_at=log_in.logged_at or func.now()
    )
    db.add(db_log)
    db.flush()

    for entry_in in log_in.entries:
        db_entry = MealEntry(
            meal_log_id=db_log.id,
            food_id=entry_in.food_id,
            recipe_id=entry_in.recipe_id,
            servings=entry_in.servings,
            calories=entry_in.calories,
            protein=entry_in.protein,
            carbs=entry_in.carbs,
            fats=entry_in.fats,
            fiber=entry_in.fiber,
            sugar=entry_in.sugar,
            sodium=entry_in.sodium
        )
        db.add(db_entry)

    db.commit()
    db.refresh(db_log)
    return db_log

@router.get("/daily-summary", response_model=DailyNutritionSummary)
def get_daily_summary(
    db: Session = Depends(deps.get_db),
    current_user: User = Depends(deps.get_current_active_user),
    date_str: Optional[str] = None # format YYYY-MM-DD
) -> Any:
    target_date = date_str or datetime.now().strftime("%Y-%m-%d")

    summary = db.query(
        func.sum(MealEntry.calories).label("total_calories"),
        func.sum(MealEntry.protein).label("total_protein"),
        func.sum(MealEntry.carbs).label("total_carbs"),
        func.sum(MealEntry.fats).label("total_fats"),
        func.sum(MealEntry.fiber).label("total_fiber")
    ).join(MealLog).filter(
        MealLog.user_id == current_user.id,
        cast(MealLog.logged_at, Date) == target_date
    ).first()

    return {
        "date": target_date,
        "total_calories": summary.total_calories or 0,
        "total_protein": summary.total_protein or 0,
        "total_carbs": summary.total_carbs or 0,
        "total_fats": summary.total_fats or 0,
        "total_fiber": summary.total_fiber or 0
    }
