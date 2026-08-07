import logging
from sqlalchemy.orm import Session
from sqlalchemy import func
from app.models.library import Exercise, Muscle, Equipment, BodyPart, ExerciseCategory, exercise_muscles, ExerciseMedia

logger = logging.getLogger(__name__)

class DatabaseAuditor:
    def __init__(self, db: Session):
        self.db = db

    def audit_exercise_library(self):
        report = {
            "duplicates": self._check_duplicates(),
            "orphans": self._check_orphans(),
            "media_health": self._check_media(),
            "integrity": self._check_foreign_keys()
        }
        self._log_report(report)
        return report

    def _check_duplicates(self):
        dup_names = self.db.query(Exercise.name).group_by(Exercise.name).having(func.count(Exercise.id) > 1).all()
        dup_muscles = self.db.query(Muscle.name).group_by(Muscle.name).having(func.count(Muscle.id) > 1).all()
        return {"exercises": len(dup_names), "muscles": len(dup_muscles)}

    def _check_orphans(self):
        # Exercises without muscles linked
        orphaned_exercises = self.db.query(Exercise).outerjoin(exercise_muscles).filter(exercise_muscles.c.exercise_id == None).count()
        return {"exercises_no_muscles": orphaned_exercises}

    def _check_media(self):
        missing_media = self.db.query(Exercise).outerjoin(ExerciseMedia).filter(ExerciseMedia.id == None).count()
        return {"exercises_no_media": missing_media}

    def _check_foreign_keys(self):
        # SQLAlchemy handles this at the model level, but we check for nulls where not expected
        null_cats = self.db.query(Exercise).filter(Exercise.category_id == None).count()
        return {"exercises_no_category": null_cats}

    def _log_report(self, report):
        logger.info("--- AUDIT REPORT ---")
        for section, results in report.items():
            logger.info(f"[{section.upper()}] {results}")
