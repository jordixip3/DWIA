@echo off
set CP=dwia_lib\*;dwia_build
mkdir dwia_build 2>nul

echo Cleaning...
del /Q dwia_build\*.class 2>nul

echo Compiling DWIA...
javac -d dwia_build -cp "dwia_lib\*" @sources_dwia.txt

if %errorlevel% neq 0 (
    echo Compilation failed.
    pause
    exit /b %errorlevel%
)

echo Running Dark Web Intelligence Analyzer...
java -cp "dwia_build;dwia_lib\*" com.dwia.ui.DashboardFrame
pause
