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
    # Base path for the forked JahelCuadrado/ExerciseGymGifsDB repository
    # User should clone it into a folder, e.g., 'external/ExerciseGymGifsDB'
    base_path = "external/ExerciseGymGifsDB"

    if not os.path.exists(base_path):
        logger.error(f"Source repository not found at {base_path}")
        logger.info("Please clone 'https://github.com/JahelCuadrado/ExerciseGymGifsDB' into 'external/ExerciseGymGifsDB'")
        return

    db = SessionLocal()
    importer = DataImporter(db)

    try:
        logger.info(f"Starting import from {base_path}...")
        importer.import_gym_gifs_db(base_path)
        logger.info("Import process finished.")
    except Exception as e:
        logger.error(f"Import process failed: {e}")
    finally:
        db.close()

if __name__ == "__main__":
    main()
