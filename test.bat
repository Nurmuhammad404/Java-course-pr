@echo off
rem Compiles the application and the unit tests, then runs all JUnit 5 tests.
cd /d "%~dp0"
call scripts\check-java.bat
if errorlevel 1 goto :done
if exist out\main rmdir /s /q out\main
if exist out\test rmdir /s /q out\test
mkdir out\main
mkdir out\test
javac -d out\main -sourcepath src src\com\warehouse\Main.java
if errorlevel 1 goto :done
set TEST_FILES=
for /r test %%f in (*.java) do call set TEST_FILES=%%TEST_FILES%% "%%f"
javac -d out\test -cp "out\main;lib\*" %TEST_FILES%
if errorlevel 1 goto :done
java -cp "out\main;out\test;lib\*" scripts\RunTests.java
:done
echo %cmdcmdline% | find /i "/c" >nul && pause
