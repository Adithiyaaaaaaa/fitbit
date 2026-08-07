from sqlalchemy import Column, String, Text, Integer, Float, ForeignKey, DateTime, Boolean
from sqlalchemy.dialects.postgresql import UUID
from sqlalchemy.orm import relationship
import uuid
from datetime import datetime
from app.db.base_class import Base

class WorkoutLog(Base):
    __tablename__ = "workout_logs"
    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    user_id = Column(UUID(as_uuid=True), ForeignKey("users.id", ondelete="CASCADE"), nullable=False)
    template_id = Column(UUID(as_uuid=True), ForeignKey("workout_templates.id", ondelete="SET NULL"), nullable=True)
    start_time = Column(DateTime, default=datetime.utcnow)
    end_time = Column(DateTime, nullable=True)
    notes = Column(Text)

    exercises = relationship("WorkoutLogExercise", back_populates="log", cascade="all, delete-orphan")

class WorkoutLogExercise(Base):
    __tablename__ = "workout_log_exercises"
    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    log_id = Column(UUID(as_uuid=True), ForeignKey("workout_logs.id", ondelete="CASCADE"), nullable=False)
    exercise_id = Column(UUID(as_uuid=True), ForeignKey("exercises.id", ondelete="CASCADE"), nullable=False)
    order = Column(Integer, default=0)
    notes = Column(Text)

    log = relationship("WorkoutLog", back_populates="exercises")
    exercise = relationship("Exercise")
    sets = relationship("WorkoutLogSet", back_populates="log_exercise", cascade="all, delete-orphan")

class WorkoutLogSet(Base):
    __tablename__ = "workout_log_sets"
    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    log_exercise_id = Column(UUID(as_uuid=True), ForeignKey("workout_log_exercises.id", ondelete="CASCADE"), nullable=False)
    reps = Column(Integer)
    weight = Column(Float)
    is_completed = Column(Boolean, default=True)
    order = Column(Integer, default=0)

    log_exercise = relationship("WorkoutLogExercise", back_populates="sets")
