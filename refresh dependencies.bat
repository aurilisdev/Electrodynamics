@echo off
rem Refreshes the Gradle dependency cache and rebuilds to verify resolution.
set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-25.0.3.9-hotspot"
gradlew --refresh-dependencies build
pause
