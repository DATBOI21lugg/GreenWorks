@echo off
setlocal
cd /d "%~dp0"
rem Prefer the Java 21 toolchain already installed by Gradle on this computer.
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" goto ready
for /d %%J in ("%USERPROFILE%\.gradle\jdks\*21*") do if exist "%%~fJ\bin\java.exe" set "JAVA_HOME=%%~fJ"
:ready
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
call gradlew.bat --gradle-user-home "%~dp0.gradle-user-home" :app:run --console=plain
if errorlevel 1 pause
