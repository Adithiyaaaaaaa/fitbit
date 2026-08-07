from typing import Any, List, Optional
from fastapi import APIRouter, Depends, HTTPException, Query
from sqlalchemy.orm import Session
from sqlalchemy import func, or_
from app.api import deps
from app.core import security
from app.models.user import User
from app.models.goals import UserGoal
from app.models.library import Exercise, Recipe, Food
from app.schemas.admin import AdminDashboardStats, UserAdminView, StatCard
from app.schemas.user_management import UserAdminUpdate, UserGoalUpdate, UserManagementView

router = APIRouter()

@router.get("/stats", response_model=AdminDashboardStats)
def get_admin_stats(
    db: Session = Depends(deps.get_db),
    current_user: User = Depends(deps.get_current_active_superuser),
) -> Any:
    total_users = db.query(User).count()
    total_exercises = db.query(Exercise).count()
    total_recipes = db.query(Recipe).count()
    total_foods = db.query(Food).count()

    cards = [
        StatCard(label="Total Users", value=str(total_users), trend=5.2),
        StatCard(label="Exercises", value=str(total_exercises)),
        StatCard(label="Recipes", value=str(total_recipes)),
        StatCard(label="Food Library", value=str(total_foods))
    ]

    return {
        "cards": cards,
        "user_growth": [], # Logic for time-series data
        "popular_exercises": [] # Logic for top exercises
    }

@router.get("/users", response_model=List[UserManagementView])
def read_users(
    db: Session = Depends(deps.get_db),
    skip: int = 0,
    limit: int = 100,
    search: Optional[str] = None,
    is_active: Optional[bool] = None,
    current_user: User = Depends(deps.get_current_active_superuser),
) -> Any:
    query = db.query(User)
    if search:
        search_filter = f"%{search}%"
        query = query.filter(
            or_(
                User.email.ilike(search_filter),
                User.first_name.ilike(search_filter),
                User.last_name.ilike(search_filter)
            )
        )
    if is_active is not None:
        query = query.filter(User.is_active == is_active)

    users = query.offset(skip).limit(limit).all()
    return users

@router.patch("/users/{user_id}", response_model=UserManagementView)
def update_user(
    user_id: str,
    user_in: UserAdminUpdate,
    db: Session = Depends(deps.get_db),
    current_user: User = Depends(deps.get_current_active_superuser),
) -> Any:
    user = db.query(User).filter(User.id == user_id).first()
    if not user:
        raise HTTPException(status_code=404, detail="User not found")

    update_data = user_in.dict(exclude_unset=True)
    if "password" in update_data:
        user.hashed_password = security.get_password_hash(update_data["password"])
        del update_data["password"]

    for field, value in update_data.items():
        setattr(user, field, value)

    db.add(user)
    db.commit()
    db.refresh(user)
    return user

@router.delete("/users/{user_id}")
def delete_user(
    user_id: str,
    db: Session = Depends(deps.get_db),
    current_user: User = Depends(deps.get_current_active_superuser),
) -> Any:
    user = db.query(User).filter(User.id == user_id).first()
    if not user:
        raise HTTPException(status_code=404, detail="User not found")
    db.delete(user)
    db.commit()
    return {"msg": "User deleted"}

@router.patch("/users/{user_id}/goals", response_model=UserManagementView)
def update_user_goals(
    user_id: str,
    goals_in: UserGoalUpdate,
    db: Session = Depends(deps.get_db),
    current_user: User = Depends(deps.get_current_active_superuser),
) -> Any:
    user = db.query(User).filter(User.id == user_id).first()
    if not user:
        raise HTTPException(status_code=404, detail="User not found")

    goal = db.query(UserGoal).filter(UserGoal.user_id == user_id).first()
    if not goal:
        goal = UserGoal(user_id=user_id)
        db.add(goal)

    update_data = goals_in.dict(exclude_unset=True)
    for field, value in update_data.items():
        setattr(goal, field, value)

    db.commit()
    db.refresh(user)
    return user

@router.delete("/exercises/{exercise_id}")
def delete_exercise(
    exercise_id: str,
    db: Session = Depends(deps.get_db),
    current_user: User = Depends(deps.get_current_active_superuser),
) -> Any:
    exercise = db.query(Exercise).filter(Exercise.id == exercise_id).first()
    if not exercise:
        raise HTTPException(status_code=404, detail="Exercise not found")
    db.delete(exercise)
    db.commit()
    return {"msg": "Exercise deleted"}
