from sqlalchemy import Column, String, Text, Integer, ForeignKey, Boolean, Table
from sqlalchemy.dialects.postgresql import UUID
from sqlalchemy.orm import relationship
import uuid
from app.db.base_class import Base

class WorkoutTemplate(Base):
    __tablename__ = "workout_templates"
    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    name = Column(String, index=True, nullable=False)
    description = Column(Text)
    created_by_admin = Column(Boolean, default=True)
    is_public = Column(Boolean, default=True)

    exercises = relationship("WorkoutTemplateExercise", back_populates="template", order_by="WorkoutTemplateExercise.order", cascade="all, delete-orphan")

class WorkoutTemplateExercise(Base):
    __tablename__ = "workout_template_exercises"
    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    template_id = Column(UUID(as_uuid=True), ForeignKey("workout_templates.id", ondelete="CASCADE"), nullable=False)
    exercise_id = Column(UUID(as_uuid=True), ForeignKey("exercises.id", ondelete="CASCADE"), nullable=False)
    order = Column(Integer, default=0)
    notes = Column(Text)

    # Metadata for supersets/grouping
    superset_id = Column(UUID(as_uuid=True), nullable=True) # Exercises with same superset_id are grouped
    is_warmup = Column(Boolean, default=False)
    is_cooldown = Column(Boolean, default=False)
    rest_time_seconds = Column(Integer, default=60)

    template = relationship("WorkoutTemplate", back_populates="exercises")
    exercise = relationship("Exercise")
    sets = relationship("WorkoutTemplateSet", back_populates="template_exercise", order_by="WorkoutTemplateSet.order", cascade="all, delete-orphan")

class WorkoutTemplateSet(Base):
    __tablename__ = "workout_template_sets"
    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    template_exercise_id = Column(UUID(as_uuid=True), ForeignKey("workout_template_exercises.id", ondelete="CASCADE"), nullable=False)
    order = Column(Integer, default=0)
    reps = Column(Integer)
    weight = Column(Integer) # Optional suggested weight
    is_dropset = Column(Boolean, default=False)

    template_exercise = relationship("WorkoutTemplateExercise", back_populates="sets")
