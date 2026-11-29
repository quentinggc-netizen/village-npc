@echo off
rem Compile puis lance le jeu
call build.bat
if errorlevel 1 exit /b 1
java -Dfile.encoding=UTF-8 -cp out com.village.Main
