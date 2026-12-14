@echo off
setlocal
cd /d "%~dp0"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" goto ready
for /d %%J in ("%USERPROFILE%\.gradle\jdks\*21*") do if exist "%%~fJ\bin\java.exe" set "JAVA_HOME=%%~fJ"
:ready
if defined JAVA_HOME (
    "%JAVA_HOME%\bin\java.exe" -cp "lib\*" css490.App
) else (
    java -cp "lib\*" css490.App
)
if errorlevel 1 pause
