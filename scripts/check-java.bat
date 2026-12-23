@echo off
rem Stops with a clear message if no JDK 17 or newer is available. Used by run.bat and test.bat.
where javac >nul 2>nul
if errorlevel 1 (
    echo Java JDK was not found. Install JDK 17 or newer from https://adoptium.net and open a new terminal.
    exit /b 1
)
for /f "tokens=2" %%v in ('javac -version 2^>^&1') do set JAVAC_VERSION=%%v
for /f "delims=." %%m in ("%JAVAC_VERSION%") do set JAVAC_MAJOR=%%m
if %JAVAC_MAJOR% LSS 17 (
    echo Your Java is too old ^(javac %JAVAC_VERSION%^). Install JDK 17 or newer from https://adoptium.net.
    exit /b 1
)
exit /b 0
