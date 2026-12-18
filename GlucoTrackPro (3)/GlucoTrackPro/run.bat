@echo off
cd /d "%~dp0"
javac -encoding UTF-8 -d bin src\glucotrack\*.java || (pause & exit /b 1)
java -cp "bin;lib\*" glucotrack.Main
pause
