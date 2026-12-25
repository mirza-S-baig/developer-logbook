@echo off
cd /d "%~dp0"

if not exist out mkdir out
if not exist data mkdir data
javac -cp "lib/*" -d out src\com\logbook\*.java || (pause & exit /b 1)
java -cp "out;lib/*" com.logbook.Main
pause
