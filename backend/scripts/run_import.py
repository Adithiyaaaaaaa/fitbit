import sys
import os
import logging

# Add project root to path
sys.path.append(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from app.db.session import SessionLocal
from app.services.importer import DataImporter

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

def main():
    # File paths - Place your files here
    exercise_json = "datasets/exercises.json"
    nutrition_json = "datasets/nutrition_library.json"

    db = SessionLocal()
    importer = DataImporter(db)

    try:
        if os.path.exists(exercise_json):
            logger.info("Importing exercises...")
            importer.import_exercises(exercise_json)
        else:
            logger.warning(f"Exercise file not found at {exercise_json}")

        if os.path.exists(nutrition_json):
            logger.info("Importing nutrition (foods & recipes)...")
            importer.import_nutrition(nutrition_json)
        else:
            logger.warning(f"Nutrition file not found at {nutrition_json}")

        logger.info("Import process finished successfully.")
    except Exception as e:
        logger.error(f"Import process failed: {e}")
    finally:
        db.close()

if __name__ == "__main__":
    main()
