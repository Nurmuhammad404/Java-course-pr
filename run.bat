@echo off
rem Compiles the application and starts it. No Maven or Gradle needed.
rem Usage: run.bat [path\to\app.properties]
cd /d "%~dp0"
call scripts\check-java.bat
if errorlevel 1 goto :done
if exist out\main rmdir /s /q out\main
mkdir out\main
javac -d out\main -sourcepath src src\com\warehouse\Main.java
if errorlevel 1 goto :done
java -cp out\main com.warehouse.Main %*
:done
rem when the file was started by a double click, keep the window open so messages can be read
echo %cmdcmdline% | find /i "/c" >nul && pause
