from typing import List, Optional
from pydantic import BaseModel
from uuid import UUID

class WorkoutSetBase(BaseModel):
    reps: int
    weight: Optional[float] = None
    is_dropset: bool = False
    order: int = 0

class WorkoutSetCreate(WorkoutSetBase):
    pass

class WorkoutSet(WorkoutSetBase):
    id: UUID
    class Config:
        from_attributes = True

class WorkoutExerciseBase(BaseModel):
    exercise_id: UUID
    order: int = 0
    notes: Optional[str] = None
    superset_id: Optional[UUID] = None
    is_warmup: bool = False
    is_cooldown: bool = False
    rest_time_seconds: int = 60

class WorkoutExerciseCreate(WorkoutExerciseBase):
    sets: List[WorkoutSetCreate]

class WorkoutExercise(WorkoutExerciseBase):
    id: UUID
    sets: List[WorkoutSet]
    exercise_name: Optional[str] = None
    class Config:
        from_attributes = True

class WorkoutTemplateBase(BaseModel):
    name: str
    description: Optional[str] = None
    is_public: bool = True

class WorkoutTemplateCreate(WorkoutTemplateBase):
    exercises: List[WorkoutExerciseCreate]

class WorkoutTemplateUpdate(WorkoutTemplateBase):
    exercises: Optional[List[WorkoutExerciseCreate]] = None

class WorkoutTemplate(WorkoutTemplateBase):
    id: UUID
    created_by_admin: bool
    exercises: List[WorkoutExercise]
    class Config:
        from_attributes = True
