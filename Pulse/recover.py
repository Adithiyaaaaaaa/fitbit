"""Convert your own FreeFit Pulse backup to CSV offline. Requires only Python 3.9+."""
import csv
import datetime
import math
import pathlib
import shutil
import sys
import tempfile
import urllib.parse
import uuid
import zlib

MODES = ["Weights", "Calisthenics", "Skipping", "HIIT", "Rest", "Meal", "Weight"]


def convert(src, dst):
    count = crc = 0
    with open(src, encoding="ascii") as f, tempfile.TemporaryFile("w+", encoding="utf-8", newline="") as tmp:
        if f.readline(1024) != "FreeFit-Pulse\t1\tid\tdate\tmode\tname-url-utf8\tamount\tcount\n":
            raise ValueError("Not a version 1 Pulse archive")
        writer = csv.writer(tmp)
        writer.writerow(["date", "type", "name", "load_kg", "reps", "jumps", "rounds",
                         "kcal", "protein_g", "weight_kg", "entry_id"])
        while True:
            raw = f.readline(1024)
            if raw.startswith("END\t"):
                if raw != f"END\t{count}\t{crc}\n" or f.read(1):
                    raise ValueError("Backup integrity check failed")
                break
            if not raw.endswith("\n"):
                raise ValueError("Missing or incomplete backup footer")
            crc = zlib.crc32(raw.encode("ascii"), crc)
            key, day, mode, name, amount, num = raw[:-1].split("\t")
            if str(uuid.UUID(key)) != key or datetime.date.fromisoformat(day).isoformat() != day:
                raise ValueError("Invalid record")
            m, a, b = int(mode), float(amount), int(num)
            if not (0 <= m < 7 and math.isfinite(a) and 0 <= a <= 99999 and 0 <= b <= 99999):
                raise ValueError("Invalid numeric value")
            name = urllib.parse.unquote_plus(name, errors="strict")
            values = [""] * 7
            if m <= 1:
                values[:2] = a, b
            elif m in (2, 3):
                values[m] = b
            elif m == 5:
                values[4:6] = a, b
            elif m == 6:
                values[6] = a
            writer.writerow([day, MODES[m], "'" + name, *values, key])
            count += 1
        tmp.seek(0)
        with open(dst, "x", encoding="utf-8-sig", newline="") as output:
            shutil.copyfileobj(tmp, output)
    return count


if __name__ == "__main__":
    if len(sys.argv) != 3:
        sys.exit("Usage: python recover.py backup.pulse new-report.csv")
    print("Recovered", convert(pathlib.Path(sys.argv[1]), pathlib.Path(sys.argv[2])), "records.")

