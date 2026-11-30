@echo off
echo Starting the LMS application...
mvn javafx:run
if errorlevel 1 pause
