from sqlalchemy import Column, String, Float, ForeignKey, DateTime, Date, Enum, JSON
from sqlalchemy.dialects.postgresql import UUID
from sqlalchemy.orm import relationship
from sqlalchemy.sql import func
import uuid
import enum
from app.db.base_class import Base

class PhotoType(str, enum.Enum):
    FRONT = "FRONT"
    SIDE = "SIDE"
    BACK = "BACK"

class WeightLog(Base):
    __tablename__ = "weight_logs"
    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    user_id = Column(UUID(as_uuid=True), ForeignKey("users.id", ondelete="CASCADE"), nullable=False)
    weight = Column(Float, nullable=False)
    body_fat_percentage = Column(Float, nullable=True)
    logged_at = Column(DateTime(timezone=True), server_default=func.now())

class BodyMeasurement(Base):
    __tablename__ = "body_measurements"
    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    user_id = Column(UUID(as_uuid=True), ForeignKey("users.id", ondelete="CASCADE"), nullable=False)
    neck = Column(Float)
    chest = Column(Float)
    waist = Column(Float)
    hips = Column(Float)
    biceps_left = Column(Float)
    biceps_right = Column(Float)
    thigh_left = Column(Float)
    thigh_right = Column(Float)
    logged_at = Column(DateTime(timezone=True), server_default=func.now())

class ProgressPhoto(Base):
    __tablename__ = "progress_photos"
    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    user_id = Column(UUID(as_uuid=True), ForeignKey("users.id", ondelete="CASCADE"), nullable=False)
    photo_url = Column(String, nullable=False)
    photo_type = Column(Enum(PhotoType), default=PhotoType.FRONT)
    logged_at = Column(DateTime(timezone=True), server_default=func.now())

class Achievement(Base):
    __tablename__ = "achievements"
    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    name = Column(String, unique=True, index=True)
    description = Column(String)
    icon_url = Column(String)

class UserAchievement(Base):
    __tablename__ = "user_achievements"
    user_id = Column(UUID(as_uuid=True), ForeignKey("users.id", ondelete="CASCADE"), primary_key=True)
    achievement_id = Column(UUID(as_uuid=True), ForeignKey("achievements.id", ondelete="CASCADE"), primary_key=True)
    earned_at = Column(DateTime(timezone=True), server_default=func.now())
