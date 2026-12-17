@echo off
rem Build wrapper - pins the JDK 25 toolchain used by the 26.x targets.
set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-25.0.3.9-hotspot"
gradlew build
pause
