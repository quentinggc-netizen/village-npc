@echo off
rem Compile le jeu dans le dossier out\
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 (
    echo ECHEC de la compilation
    exit /b 1
)
echo Compilation OK dans out\
