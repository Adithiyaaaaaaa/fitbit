# FreeFit Pulse
Standalone Android prototype for Android 8.0 and newer. Open the project root in Android Studio with JDK 17 and Android SDK 35. Run gradlew.bat assembleDebug testDebugUnitTest on Windows. The app has its own package, com.freefit.pulse.

## Try it
1. Select a class under Hero. The crest and daily XP are shared across classes.
2. Under Train, tap Weights, enter the exercise, kg and reps, then save. Add each set separately. Calisthenics takes the additional weight only.
3. Start a four-round timer. Switch tabs and return to see elapsed progress. Log completed rounds manually. Reset stops the timer. There are no background alarms.
4. Under Fuel, log a meal or adjust the cookie estimate. The optional fasting clock runs until stopped.
5. Under Trends, add a weigh-in. The line chart uses the last entry per date for up to 30 logged days, evenly spaced. Review individual records below it. The trash icon permanently removes an entry.

## Storage and scope
Logs, class and fasting start time stay in Android app preferences on the device. No account, network access, cloud backup or migrations from other FreeFit installs. Uninstalling or clearing storage removes the data. Daily XP is recalculated from entries, with one award per category per local calendar date. The greeting is personalised in the source. This is a debug build for testing.
