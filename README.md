# FastServerPings (Minecraft 1.8.9 Forge)

## Build Instructions
1. Ensure **Java 8 (JDK 1.8)** is installed and active.
2. Copy the Gradle wrapper (`gradlew`, `gradlew.bat`, and `gradle/wrapper/`) from the official Forge 1.8.9 MDK into this folder (or run a local Gradle 2.x/4.x installation).
3. Run:
   - `./gradlew setupDecompWorkspace`
   - `./gradlew build`
4. Find the compiled mod JAR in `build/libs/FastServerPings-1.8.9-1.0.0.jar` and drop it into your Minecraft 1.8.9 Forge `mods/` folder.

## In-Game Command
- `/fastping <address[:port] | hypixel | local | stats | clear>`
