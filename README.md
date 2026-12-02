# Advent of Code 2026

Java 25 and Gradle starter for [Advent of Code 2026](https://adventofcode.com/2026). Each day has separate Part A and Part B entry points under `src/main/java/ac2026/dayXX`.

With a JDK 25 on `PATH` or configured via `JAVA_HOME`, use the included Gradle wrapper:

```powershell
.\gradlew.bat listDays
.\gradlew.bat runDay01a
.\gradlew.bat runDay -Pday=02 -Ppart=b
```

On macOS or Linux, use `sh ./gradlew` instead.

Add your puzzle input locally as `src/main/java/ac2026/dayXX/input.txt`. Read it from a solution with `readLines("dayXX/input.txt")`. Input files are ignored by Git.
