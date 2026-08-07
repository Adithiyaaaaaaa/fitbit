from typing import Any, List, Optional
from fastapi import APIRouter, Depends, HTTPException, Query
from sqlalchemy.orm import Session
from sqlalchemy import or_
from app.api import deps
from app.models.library import Exercise, ExerciseCategory, Muscle, Equipment
from app.schemas.exercise import ExerciseList, ExerciseDetail

router = APIRouter()

@router.get("/", response_model=List[ExerciseList])
def read_exercises(
    db: Session = Depends(deps.get_db),
    skip: int = 0,
    limit: int = 20,
    search: Optional[str] = None,
    category_id: Optional[str] = None,
    muscle_id: Optional[str] = None,
    equipment_id: Optional[str] = None,
    difficulty: Optional[str] = None,
) -> Any:
    query = db.query(Exercise)

    if search:
        query = query.filter(
            or_(
                Exercise.name.ilike(f"%{search}%"),
                Exercise.aliases.contains([search])
            )
        )
    if category_id:
        query = query.filter(Exercise.category_id == category_id)
    if difficulty:
        query = query.filter(Exercise.difficulty == difficulty)

    # Muscle and Equipment filters via joins
    if muscle_id:
        query = query.join(Exercise.target_muscles).filter(Muscle.id == muscle_id)
    if equipment_id:
        query = query.join(Exercise.equipment).filter(Equipment.id == equipment_id)

    exercises = query.offset(skip).limit(limit).all()

    # Map additional fields for ExerciseList
    for ex in exercises:
        ex.category_name = ex.category.name if ex.category else None
        ex.body_part_name = ex.body_part.name if ex.body_part else None
        thumb = next((m for m in ex.media if m.is_thumbnail), None)
        ex.thumbnail_url = thumb.file_path if thumb else None

    return exercises

@router.get("/{exercise_id}", response_model=ExerciseDetail)
def read_exercise(
    exercise_id: str,
    db: Session = Depends(deps.get_db)
) -> Any:
    exercise = db.query(Exercise).filter(Exercise.id == exercise_id).first()
    if not exercise:
        raise HTTPException(status_code=404, detail="Exercise not found")

    # Enrichment
    exercise.category_name = exercise.category.name if exercise.category else None
    exercise.body_part_name = exercise.body_part.name if exercise.body_part else None

    return exercise
