@echo off
REM Builds the mod jar. Requires JDK 21 and Gradle 8.12+ on PATH (only needed once to create the wrapper).
if not exist gradlew.bat (
  gradle wrapper --gradle-version 8.12
)
call gradlew.bat build
echo.
echo Done. Your mod jar is in build\libs\spearmace-client-1.0.0.jar
echo Copy it (NOT the -sources jar) into %%appdata%%\.minecraft\mods
pause
