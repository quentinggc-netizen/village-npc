@echo off
rem Compile puis lance la demo en console (sans fenetre)
call build.bat
if errorlevel 1 exit /b 1
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out com.village.Main --demo
