from typing import Any, List
from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from app.api import deps
from app.models.workout import WorkoutTemplate, WorkoutTemplateExercise, WorkoutTemplateSet
from app.models.user import User
from app.schemas.workout import WorkoutTemplate as WorkoutTemplateSchema, WorkoutTemplateCreate, WorkoutTemplateUpdate
from app.models.library import Exercise

router = APIRouter()

@router.post("/", response_model=WorkoutTemplateSchema)
def create_workout_template(
    *,
    db: Session = Depends(deps.get_db),
    template_in: WorkoutTemplateCreate,
    current_user: User = Depends(deps.get_current_active_superuser),
) -> Any:
    """Create a new workout template (Admin only)."""
    db_template = WorkoutTemplate(
        name=template_in.name,
        description=template_in.description,
        is_public=template_in.is_public,
        created_by_admin=True
    )
    db.add(db_template)
    db.flush()

    for ex_in in template_in.exercises:
        db_ex = WorkoutTemplateExercise(
            template_id=db_template.id,
            exercise_id=ex_in.exercise_id,
            order=ex_in.order,
            notes=ex_in.notes,
            superset_id=ex_in.superset_id,
            is_warmup=ex_in.is_warmup,
            is_cooldown=ex_in.is_cooldown,
            rest_time_seconds=ex_in.rest_time_seconds
        )
        db.add(db_ex)
        db.flush()

        for set_in in ex_in.sets:
            db_set = WorkoutTemplateSet(
                template_exercise_id=db_ex.id,
                order=set_in.order,
                reps=set_in.reps,
                weight=set_in.weight,
                is_dropset=set_in.is_dropset
            )
            db.add(db_set)

    db.commit()
    db.refresh(db_template)
    return db_template

@router.get("/", response_model=List[WorkoutTemplateSchema])
def read_workout_templates(
    db: Session = Depends(deps.get_db),
    skip: int = 0,
    limit: int = 100,
) -> Any:
    """List all workout templates."""
    templates = db.query(WorkoutTemplate).offset(skip).limit(limit).all()
    # Logic to populate exercise_name in schema could be added via join
    return templates

@router.get("/{id}", response_model=WorkoutTemplateSchema)
def read_workout_template(
    id: str,
    db: Session = Depends(deps.get_db),
) -> Any:
    """Get a specific workout template by ID."""
    template = db.query(WorkoutTemplate).filter(WorkoutTemplate.id == id).first()
    if not template:
        raise HTTPException(status_code=404, detail="Workout template not found")
    return template

@router.post("/{id}/duplicate", response_model=WorkoutTemplateSchema)
def duplicate_workout_template(
    id: str,
    db: Session = Depends(deps.get_db),
    current_user: User = Depends(deps.get_current_active_superuser),
) -> Any:
    """Duplicate an existing template (Admin only)."""
    original = db.query(WorkoutTemplate).filter(WorkoutTemplate.id == id).first()
    if not original:
        raise HTTPException(status_code=404, detail="Template not found")

    # Logic for deep copy
    new_template = WorkoutTemplate(
        name=f"{original.name} (Copy)",
        description=original.description,
        is_public=original.is_public,
        created_by_admin=True
    )
    db.add(new_template)
    db.flush()

    for ex in original.exercises:
        new_ex = WorkoutTemplateExercise(
            template_id=new_template.id,
            exercise_id=ex.exercise_id,
            order=ex.order,
            notes=ex.notes,
            superset_id=ex.superset_id,
            is_warmup=ex.is_warmup,
            is_cooldown=ex.is_cooldown,
            rest_time_seconds=ex.rest_time_seconds
        )
        db.add(new_ex)
        db.flush()
        for s in ex.sets:
            new_set = WorkoutTemplateSet(
                template_exercise_id=new_ex.id,
                order=s.order,
                reps=s.reps,
                weight=s.weight,
                is_dropset=s.is_dropset
            )
            db.add(new_set)

    db.commit()
    db.refresh(new_template)
    return new_template

@router.delete("/{id}")
def delete_workout_template(
    id: str,
    db: Session = Depends(deps.get_db),
    current_user: User = Depends(deps.get_current_active_superuser),
) -> Any:
    """Delete a workout template."""
    template = db.query(WorkoutTemplate).filter(WorkoutTemplate.id == id).first()
    if not template:
        raise HTTPException(status_code=404, detail="Template not found")
    db.delete(template)
    db.commit()
    return {"msg": "Template deleted"}
