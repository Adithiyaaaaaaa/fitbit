from typing import List, Optional
from pydantic import BaseModel
from uuid import UUID
from datetime import datetime

class WorkoutLogSetBase(BaseModel):
    reps: int
    weight: float
    is_completed: bool = True
    order: int = 0

class WorkoutLogSetCreate(WorkoutLogSetBase):
    pass

class WorkoutLogSet(WorkoutLogSetBase):
    id: UUID
    class Config:
        from_attributes = True

class WorkoutLogExerciseBase(BaseModel):
    exercise_id: UUID
    order: int = 0
    notes: Optional[str] = None

class WorkoutLogExerciseCreate(WorkoutLogExerciseBase):
    sets: List[WorkoutLogSetCreate]

class WorkoutLogExercise(WorkoutLogExerciseBase):
    id: UUID
    sets: List[WorkoutLogSet]
    exercise_name: Optional[str] = None
    class Config:
        from_attributes = True

class WorkoutLogBase(BaseModel):
    template_id: Optional[UUID] = None
    notes: Optional[str] = None
    start_time: datetime
    end_time: Optional[datetime] = None

class WorkoutLogCreate(WorkoutLogBase):
    exercises: List[WorkoutLogExerciseCreate]

class WorkoutLog(WorkoutLogBase):
    id: UUID
    user_id: UUID
    exercises: List[WorkoutLogExercise]
    class Config:
        from_attributes = True

class PersonalRecord(BaseModel):
    exercise_id: UUID
    exercise_name: str
    max_weight: float
    date: datetime
