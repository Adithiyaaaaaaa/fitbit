from sqlalchemy import Column, String, Text, Integer, Float, ForeignKey, Boolean, Table, UniqueConstraint, Index, Enum as SqlEnum
from sqlalchemy.dialects.postgresql import UUID, JSONB
from sqlalchemy.orm import relationship, backref
import uuid
from app.db.base_class import Base
from app.models.enums import Difficulty, ExerciseType, TrainingGoal

# --- M2M Junction Tables ---

exercise_muscles = Table(
    "exercise_muscles",
    Base.metadata,
    Column("exercise_id", UUID(as_uuid=True), ForeignKey("exercises.id", ondelete="CASCADE"), primary_key=True),
    Column("muscle_id", UUID(as_uuid=True), ForeignKey("muscles.id", ondelete="CASCADE"), primary_key=True),
    Column("activation_percentage", Float, default=0.0), # Supports % based activation
    Column("is_primary", Boolean, default=True)
)

exercise_equipment_link = Table(
    "exercise_equipment_link",
    Base.metadata,
    Column("exercise_id", UUID(as_uuid=True), ForeignKey("exercises.id", ondelete="CASCADE"), primary_key=True),
    Column("equipment_id", UUID(as_uuid=True), ForeignKey("equipment.id", ondelete="CASCADE"), primary_key=True),
    Column("is_optional", Boolean, default=False)
)

equipment_alternatives = Table(
    "equipment_alternatives",
    Base.metadata,
    Column("equipment_id", UUID(as_uuid=True), ForeignKey("equipment.id", ondelete="CASCADE"), primary_key=True),
    Column("alternative_id", UUID(as_uuid=True), ForeignKey("equipment.id", ondelete="CASCADE"), primary_key=True)
)

exercise_progressions = Table(
    "exercise_progressions",
    Base.metadata,
    Column("exercise_id", UUID(as_uuid=True), ForeignKey("exercises.id", ondelete="CASCADE"), primary_key=True),
    Column("progression_id", UUID(as_uuid=True), ForeignKey("exercises.id", ondelete="CASCADE"), primary_key=True),
    Column("type", String) # 'progression', 'regression', 'prerequisite', 'replacement'
)

# --- Library Entities ---

class ExerciseCategory(Base):
    __tablename__ = "exercise_categories"
    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    name = Column(String, unique=True, index=True, nullable=False)
    exercises = relationship("Exercise", back_populates="category")

class BodyPart(Base):
    __tablename__ = "body_parts"
    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    name = Column(String, unique=True, index=True, nullable=False)
    exercises = relationship("Exercise", back_populates="body_part")

class Muscle(Base):
    __tablename__ = "muscles"
    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    name = Column(String, unique=True, index=True, nullable=False)

class Equipment(Base):
    __tablename__ = "equipment"
    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    name = Column(String, unique=True, index=True, nullable=False)
    alternatives = relationship(
        "Equipment",
        secondary=equipment_alternatives,
        primaryjoin=id == equipment_alternatives.c.equipment_id,
        secondaryjoin=id == equipment_alternatives.c.alternative_id
    )

class Exercise(Base):
    __tablename__ = "exercises"
    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    external_id = Column(String, unique=True, index=True)
    slug = Column(String, unique=True, index=True)
    name = Column(String, index=True, nullable=False)

    # Relationships
    category_id = Column(UUID(as_uuid=True), ForeignKey("exercise_categories.id"), index=True)
    body_part_id = Column(UUID(as_uuid=True), ForeignKey("body_parts.id"), index=True)
    parent_exercise_id = Column(UUID(as_uuid=True), ForeignKey("exercises.id"), nullable=True) # Variational support

    # AI/Search Metadata
    aliases = Column(JSONB) # List of alternative names/misspellings
    tags = Column(JSONB) # Custom tags like "home-friendly", "no-jump"

    # Categorization
    difficulty = Column(SqlEnum(Difficulty), default=Difficulty.BEGINNER)
    exercise_type = Column(SqlEnum(ExerciseType), default=ExerciseType.STRENGTH)

    # Training Metadata
    est_calories_per_hour = Column(Float)
    recommended_rest_seconds = Column(Integer)
    recommended_tempo = Column(String) # e.g. "3-1-X-1"
    recommended_rep_range = Column(String) # e.g. "8-12"
    recommended_set_range = Column(String)
    met_value = Column(Float)
    primary_goal = Column(SqlEnum(TrainingGoal))

    # Safety Information
    common_mistakes = Column(JSONB)
    warnings = Column(JSONB)
    contraindications = Column(JSONB)
    injury_risk = Column(String)
    spotter_recommended = Column(Boolean, default=False)

    # Self-Referential & M2M
    category = relationship("ExerciseCategory", back_populates="exercises")
    body_part = relationship("BodyPart", back_populates="exercises")

    variations = relationship("Exercise", backref=backref("parent", remote_side=[id]))
    target_muscles = relationship("Muscle", secondary=exercise_muscles, backref="exercises")
    equipment = relationship("Equipment", secondary=exercise_equipment_link, backref="exercises")

    instructions = relationship("ExerciseInstruction", back_populates="exercise", cascade="all, delete-orphan")
    media = relationship("ExerciseMedia", back_populates="exercise", cascade="all, delete-orphan")

    # Relationships for Progression
    progressions = relationship(
        "Exercise",
        secondary=exercise_progressions,
        primaryjoin=id == exercise_progressions.c.exercise_id,
        secondaryjoin=id == exercise_progressions.c.progression_id
    )

class ExerciseInstruction(Base):
    __tablename__ = "exercise_instructions"
    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    exercise_id = Column(UUID(as_uuid=True), ForeignKey("exercises.id", ondelete="CASCADE"), nullable=False)
    language = Column(String(5), nullable=False)
    content = Column(Text, nullable=False)

    exercise = relationship("Exercise", back_populates="instructions")
    __table_args__ = (UniqueConstraint('exercise_id', 'language', name='_exercise_lang_uc'),)

class ExerciseMedia(Base):
    __tablename__ = "exercise_media"
    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    exercise_id = Column(UUID(as_uuid=True), ForeignKey("exercises.id", ondelete="CASCADE"), nullable=False)
    media_type = Column(String, nullable=False)
    file_path = Column(String, nullable=False)
    is_thumbnail = Column(Boolean, default=False)

    exercise = relationship("Exercise", back_populates="media")

# --- Food & Recipe Models (Preserved) ---
class Food(Base):
    __tablename__ = "foods"
    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    name = Column(String, unique=True, index=True, nullable=False)
    barcode = Column(String, unique=True, index=True, nullable=True) # Barcode Ready
    calories = Column(Float)
    protein = Column(Float)
    carbs = Column(Float)
    fats = Column(Float)
    serving_size = Column(String)

    # Micronutrients
    fiber = Column(Float, default=0.0)
    sugar = Column(Float, default=0.0)
    sodium = Column(Float, default=0.0)
    potassium = Column(Float, default=0.0)

class RecipeCategory(Base):
    __tablename__ = "recipe_categories"
    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    name = Column(String, unique=True, index=True, nullable=False)
    recipes = relationship("Recipe", back_populates="category")

class Recipe(Base):
    __tablename__ = "recipes"
    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    name = Column(String, unique=True, index=True, nullable=False)
    description = Column(Text)
    instructions = Column(Text) # JSON string of steps
    prep_time_minutes = Column(Integer)
    cook_time_minutes = Column(Integer)
    servings = Column(Integer, default=1)
    image_url = Column(String)

    category_id = Column(UUID(as_uuid=True), ForeignKey("recipe_categories.id"))
    category = relationship("RecipeCategory", back_populates="recipes")

    ingredients = relationship("Food", secondary=recipe_ingredients)

# --- Indexes for AI Search ---
Index("idx_exercise_name_trgm", Exercise.name, postgresql_using="gin", postgresql_ops={"name": "gin_trgm_ops"})
Index("idx_exercise_aliases_gin", Exercise.aliases, postgresql_using="gin")
Index("idx_exercise_tags_gin", Exercise.tags, postgresql_using="gin")
