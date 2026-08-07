from typing import List, Optional
from pydantic import BaseModel
from uuid import UUID
from app.models.enums import Difficulty, ExerciseType

class MuscleBase(BaseModel):
    id: UUID
    name: str
    class Config:
        from_attributes = True

class EquipmentBase(BaseModel):
    id: UUID
    name: str
    class Config:
        from_attributes = True

class ExerciseInstructionSchema(BaseModel):
    language: str
    content: str
    class Config:
        from_attributes = True

class ExerciseMediaSchema(BaseModel):
    media_type: str
    file_path: str
    is_thumbnail: bool
    class Config:
        from_attributes = True

class ExerciseList(BaseModel):
    id: UUID
    name: str
    difficulty: Difficulty
    exercise_type: ExerciseType
    thumbnail_url: Optional[str] = None
    category_name: Optional[str] = None
    body_part_name: Optional[str] = None

    class Config:
        from_attributes = True
        # Pydantic v2 performance optimization
        populate_by_name = True

class ExerciseDetail(ExerciseList):
    description: Optional[str] = None
    instructions: List[ExerciseInstructionSchema]
    media: List[ExerciseMediaSchema]
    target_muscles: List[MuscleBase]
    equipment: List[EquipmentBase]
    common_mistakes: Optional[List[str]] = None
    warnings: Optional[List[str]] = None

    # Progressions
    related_exercises: List[ExerciseList] = []

    class Config:
        from_attributes = True
