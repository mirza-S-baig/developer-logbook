@echo off

javac -cp "lib/*" -d out src/com/logbook/*.java

if errorlevel 1 exit /b 1

java -cp "out;lib/*" com.logbook.Main
