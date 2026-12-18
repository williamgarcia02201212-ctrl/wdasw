#!/usr/bin/env bash
# Builds the mod jar. Requires JDK 21 and Gradle 8.12+ on PATH (only needed once to create the wrapper).
set -e
[ -f gradlew ] || gradle wrapper --gradle-version 8.12
./gradlew build
echo "Done. Jar: build/libs/spearmace-client-1.0.0.jar (copy it, not the -sources jar, into your mods folder)"
