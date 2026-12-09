@echo off
setlocal
where gradle >nul 2>nul
if errorlevel 1 (
  echo [ERROR] Gradle 9.2.1 was not found in PATH.
  echo Install Gradle 9.2.1 and keep Java 21 installed, then reopen this window.
  echo Guide: https://docs.gradle.org/current/userguide/installation.html
  exit /b 1
)
java -version
if errorlevel 1 exit /b 1
gradle --version
if errorlevel 1 exit /b 1
gradle clean build --no-daemon
if errorlevel 1 (
  echo [FAILED] Earth Nations did not build. Check the error above.
  exit /b 1
)
echo [SUCCESS] JAR created under build\libs\
endlocal
