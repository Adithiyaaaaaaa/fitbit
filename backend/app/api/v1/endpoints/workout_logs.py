from typing import Any, List
from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from sqlalchemy import func
from app.api import deps
from app.models.workout_log import WorkoutLog, WorkoutLogExercise, WorkoutLogSet
from app.models.user import User
from app.schemas.workout_log import WorkoutLog as WorkoutLogSchema, WorkoutLogCreate, PersonalRecord
from app.models.library import Exercise

router = APIRouter()

@router.post("/", response_model=WorkoutLogSchema)
def create_workout_log(
    *,
    db: Session = Depends(deps.get_db),
    log_in: WorkoutLogCreate,
    current_user: User = Depends(deps.get_current_active_user),
) -> Any:
    """Record a completed workout."""
    db_log = WorkoutLog(
        user_id=current_user.id,
        template_id=log_in.template_id,
        start_time=log_in.start_time,
        end_time=log_in.end_time,
        notes=log_in.notes
    )
    db.add(db_log)
    db.flush()

    for ex_in in log_in.exercises:
        db_ex = WorkoutLogExercise(
            log_id=db_log.id,
            exercise_id=ex_in.exercise_id,
            order=ex_in.order,
            notes=ex_in.notes
        )
        db.add(db_ex)
        db.flush()

        for set_in in ex_in.sets:
            db_set = WorkoutLogSet(
                log_exercise_id=db_ex.id,
                order=set_in.order,
                reps=set_in.reps,
                weight=set_in.weight,
                is_completed=set_in.is_completed
            )
            db.add(db_set)

    db.commit()
    db.refresh(db_log)
    return db_log

@router.get("/history", response_model=List[WorkoutLogSchema])
def get_workout_history(
    db: Session = Depends(deps.get_db),
    current_user: User = Depends(deps.get_current_active_user),
    skip: int = 0,
    limit: int = 20
) -> Any:
    """Retrieve user's workout history."""
    return db.query(WorkoutLog).filter(WorkoutLog.user_id == current_user.id).order_by(WorkoutLog.start_time.desc()).offset(skip).limit(limit).all()

@router.get("/prs", response_model=List[PersonalRecord])
def get_personal_records(
    db: Session = Depends(deps.get_db),
    current_user: User = Depends(deps.get_current_active_user),
) -> Any:
    """Calculate personal records (max weight) per exercise."""
    prs = db.query(
        Exercise.id.label("exercise_id"),
        Exercise.name.label("exercise_name"),
        func.max(WorkoutLogSet.weight).label("max_weight"),
        func.max(WorkoutLog.end_time).label("date")
    ).join(WorkoutLogExercise, Exercise.id == WorkoutLogExercise.exercise_id)\
     .join(WorkoutLogSet, WorkoutLogExercise.id == WorkoutLogSet.log_exercise_id)\
     .join(WorkoutLog, WorkoutLogExercise.log_id == WorkoutLog.id)\
     .filter(WorkoutLog.user_id == current_user.id)\
     .group_by(Exercise.id, Exercise.name)\
     .all()
    return prs
