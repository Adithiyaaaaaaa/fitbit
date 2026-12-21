# FreeFit Pulse 2.0

Personal offline Android fitness journal. Requires Android 8.0 or newer and targets API 35. The package com.freefit.pulse is separate from the original com.freefit.app.

## Update and keep your history

Install the supplied APK over the first Pulse build. Do not uninstall or clear storage. If Android reports a signing conflict, stop and retain your original installation. On first open the app imports the original preferences journal and its migration marker together in a SQLite transaction. It removes the old JSON preference only after commit. Check the Trends screen and export a backup before relying on the new installation.

## Practical routine

1. Log sets in Train and meals in Fuel. Enter food energy in whole kcal. Each day awards up to 60 XP for any training or rest, 30 for meals and 10 for weighing in. Multiple sets do not repeat the award.
2. View the 30 most recent logged weigh-in dates in Trends. The last inserted measurement for each date is used. Days are spaced equally. The journal shows 20 records per page, ordered by local date and insertion. The trash button moves a record to the recycle bin. Open the bin in Trends to restore it.
3. After important sessions and before changing phones, use Trends → Save verified backup. Choose a new file. Keep a second private copy outside the phone. Wait for confirmation. If verification fails, keep the previous backup and try a different document provider. No automatic cloud backup is configured.
4. On the new phone select Trends → Restore backup, select your own .pulse file and confirm. The app merges active entries by stable ID. Repeat imports skip duplicates. Entries already in the local recycle bin remain there. Independently entered copies have different IDs. This is a merge, so an older backup may introduce records absent from this device.
5. Verify your entries before retiring the old phone. Export CSV periodically so the journal remains readable in ordinary spreadsheets. The first apostrophe on each name is intentional to guard spreadsheet cells.
6. For less continuous animation enable Hero → Static rank badge. Timers use device wall time and can change if the clock is adjusted. They do not issue alarms.

## Boundaries

The backup contains active journal entries only. It excludes deleted entries, settings, ongoing timers and class. XP and charts are recalculated. Backups and CSV are unencrypted. Store privately. The checksum detects accidental damage, not malicious changes. Only open your own backups. The app has no internet permission. Your selected Android document provider may sync files separately.

## Recovery outside Android

With Python 3.9 or later, run `python recover.py backup.pulse report.csv` in this directory. It validates the file before creating a new CSV. Never overwrite the original backup. Test restoring while you still have a working installation.

Archive v1 is ASCII TSV with a header, records and an END footer. A record stores UUID, ISO local day, numeric mode, URL-encoded UTF-8 name, amount and count. Modes 0 to 6 represent lifting, calisthenics, skipping, HIIT, rest, meals and weight. Amount represents load in kg, kcal or body weight in kg as appropriate. Count represents reps, jumps, rounds or grams of protein. The footer holds record count and decimal CRC32 of record lines with LF endings. See Archive.kt for validation.

## Developer notes

Use JDK 17, Android SDK 35 and the included Gradle wrapper. Run `gradlew.bat assembleDebug testDebugUnitTest` on Windows. Dependencies must be cached or available on first build. The SQLite JDBC dependency is for JVM tests only. Release builds enable code and resource shrinking. `gradlew.bat -PpersonalBuild=true assembleRelease` uses the local debug certificate for personal builds. A new workstation generates a different certificate. The original private key is deliberately excluded. For public distribution configure your own durable signing identity and migrate by backup as needed. Retain the supplied signed APK for reinstallations where supported.

The tests cover XP, rank thresholds, timers, the archive, and a synthetic ten-year SQLite history. They do not simulate future OS versions or test device storage providers. Before public release, test an upgrade on a spare device with real data, a round trip to a second device, rotation and interrupted writes. Future Android installation policies and software dependencies can change.
