@echo off
setlocal

:: Define local Maven directory and version
set MAVEN_DIR=%~dp0.maven
set MAVEN_VERSION=3.9.6
set MAVEN_URL=https://archive.apache.org/dist/maven/maven-3/%MAVEN_VERSION%/binaries/apache-maven-%MAVEN_VERSION%-bin.zip
set MAVEN_ZIP=%~dp0maven.zip
set LOCAL_MVN=%MAVEN_DIR%\apache-maven-%MAVEN_VERSION%\bin\mvn.cmd

:: Check if Maven is installed globally
mvn -v >nul 2>&1
if %errorlevel% equ 0 (
    echo [INFO] Global Maven found.
    set MVN_CMD=mvn
) else (
    echo [INFO] Global Maven not found. Checking local installation...
    
    :: Check if we already downloaded Maven locally
    if not exist "%LOCAL_MVN%" (
        echo [INFO] Local Maven not found. Downloading Maven %MAVEN_VERSION%...
        powershell -Command "Invoke-WebRequest -Uri '%MAVEN_URL%' -OutFile '%MAVEN_ZIP%'"
        
        if not exist "%MAVEN_ZIP%" (
            echo [ERROR] Failed to download Maven!
            pause
            exit /b 1
        )
        
        echo [INFO] Extracting Maven...
        if not exist "%MAVEN_DIR%" mkdir "%MAVEN_DIR%"
        powershell -Command "Expand-Archive -Path '%MAVEN_ZIP%' -DestinationPath '%MAVEN_DIR%' -Force"
        
        :: Clean up zip file
        del "%MAVEN_ZIP%"
        echo [SUCCESS] Local Maven installed.
    ) else (
        echo [INFO] Local Maven found.
    )
    
    set MVN_CMD="%LOCAL_MVN%"
)

:: Run the JavaFX Application
echo [INFO] Starting JavaFX Billing Dashboard...
%MVN_CMD% javafx:run

if %errorlevel% neq 0 (
    echo [ERROR] Application failed to start.
    pause
)

endlocal
