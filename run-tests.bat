@echo off
setlocal EnableDelayedExpansion
REM   Copyright (c) 2025 Logituit. All rights reserved.

REM --- 1. SETUP ENVIRONMENT ---
REM Ensure we are in the script's folder (Fixes double-click issues)
cd /d "%~dp0"

REM Define paths to Windows tools explicitly (Fixes "Command not found" crashes)
set "SYS32=%SystemRoot%\System32"
set "PS_CMD=%SystemRoot%\System32\WindowsPowerShell\v1.0\powershell.exe"
set "LOCAL_JAVA_DIR=%~dp0local_jdk"

REM Initialize variables
set "JAVA_CMD=java"
set "JAVA_SUFFICIENT=0"

REM --- 2. CHECK SYSTEM JAVA (IS IT INSTALLED & VERSION 17+?) ---
echo Checking system for Java 17+...

REM Check if java exists in path
"%SYS32%\where.exe" java >nul 2>&1
if %ERRORLEVEL% equ 0 (
    REM Java exists, now check version
    for /f "tokens=3" %%g in ('java -version 2^>^&1 ^| "%SYS32%\findstr.exe" /i "version"') do (
        set "JVER_RAW=%%g"
    )
    set "JVER=!JVER_RAW:"=!"

    REM Get major version
    for /f "tokens=1 delims=." %%v in ("!JVER!") do (
        set "MAJOR_VER=%%v"
    )

    REM Handle versions like 1.8
    if !MAJOR_VER! EQU 1 (
        for /f "tokens=2 delims=." %%v in ("!JVER!") do (
            set "MAJOR_VER=%%v"
        )
    )

    if !MAJOR_VER! GEQ 17 (
        echo Found System Java: !JVER! (Compatible)
        set "JAVA_CMD=java"
        set "JAVA_SUFFICIENT=1"
    ) else (
        echo Found System Java: !JVER! (Too Old - Ignored)
    )
) else (
    echo System Java not found.
)

if "!JAVA_SUFFICIENT!"=="1" goto :RunTests

REM --- 3. CHECK LOCAL PORTABLE JAVA ---
if exist "%LOCAL_JAVA_DIR%\bin\java.exe" (
    echo Using local portable Java...
    set "JAVA_CMD=%LOCAL_JAVA_DIR%\bin\java.exe"
    goto :RunTests
)

REM --- 4. DOWNLOAD JAVA (IF SYSTEM IS MISSING OR OLD) ---
echo.
echo ========================================================
echo  Java 17+ is missing or too old.
echo  Downloading portable Java automatically...
echo ========================================================
echo.

if not exist "%LOCAL_JAVA_DIR%" mkdir "%LOCAL_JAVA_DIR%"

if not exist "%PS_CMD%" (
    echo Error: PowerShell not found. Cannot download Java.
    pause
    exit /b 1
)

echo Downloading JDK 17 (Please wait)...
"%PS_CMD%" -Command "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri 'https://api.adoptium.net/v3/binary/latest/17/ga/windows/x64/jdk/hotspot/normal/eclipse' -OutFile 'jdk.zip'"

if not exist "jdk.zip" (
    echo Error: Download failed. Check internet connection.
    pause
    exit /b 1
)

echo Extracting Java...
"%PS_CMD%" -Command "Expand-Archive -Path 'jdk.zip' -DestinationPath '%LOCAL_JAVA_DIR%_tmp' -Force"

REM Move extracted files to final folder
for /d %%d in ("%LOCAL_JAVA_DIR%_tmp\*") do (
    move "%%d\*" "%LOCAL_JAVA_DIR%" >nul
)
rmdir /s /q "%LOCAL_JAVA_DIR%_tmp"
del jdk.zip

set "JAVA_CMD=%LOCAL_JAVA_DIR%\bin\java.exe"

REM --- 5. RUN TESTS ---
:RunTests
echo.
echo Starting Eros Automation Tests...
echo Using Java engine: "!JAVA_CMD!"
echo.

if not exist "lib" (
    echo Error: lib directory not found!
    pause
    exit /b 1
)

if not exist "reports" mkdir reports

REM Run TestNG
"%JAVA_CMD%" -cp ".;lib\*" org.testng.TestNG -d reports\testng-raw testng.xml

REM --- 6. DISPLAY RESULTS ---
if %ERRORLEVEL% equ 0 (
    echo.
    echo ====================================
    echo  TESTS COMPLETED SUCCESSFULLY!
    echo ====================================
) else (
    echo.
    echo ====================================
    echo  TESTS COMPLETED WITH ERRORS
    echo ====================================
)

REM Pause keeps the window open for Double-Click users
pause