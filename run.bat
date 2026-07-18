@echo off
REM ================================================================
REM  run.bat  -  Compile and Run the Maze Solver (Windows)
REM ================================================================

echo.
echo  Compiling Maze Solver...
echo.

if not exist out mkdir out

javac -encoding UTF-8 -source 8 -target 8 -d out src\*.java

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo  [ERROR] Compilation failed. Please check your Java installation.
    echo  Run: java -version  to confirm Java 8+ is installed.
    pause
    exit /b 1
)

echo  Compilation successful!
echo.
echo  Starting Maze Solver...
echo.

java -cp out Main

pause
