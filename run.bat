@echo off
setlocal
cd /d "%~dp0"

if not exist out mkdir out

set "JAVAC_CMD=javac"
set "JAVA_CMD=java"

where javac >nul 2>nul
if errorlevel 1 (
    for /d %%D in ("%USERPROFILE%\.jdks\jdk*") do (
        if exist "%%D\bin\javac.exe" (
            set "JAVAC_CMD=%%D\bin\javac.exe"
            set "JAVA_CMD=%%D\bin\java.exe"
        )
    )
)

echo Compiling Silent Signals Java sources...
"%JAVAC_CMD%" -cp "lib/*" -d out src\com\silentsignals\model\*.java src\com\silentsignals\db\*.java src\com\silentsignals\service\*.java src\com\silentsignals\web\*.java src\com\silentsignals\test\*.java src\com\silentsignals\Main.java
if errorlevel 1 (
    echo Compilation failed! Make sure JDK 17+ and lib/*.jar are present.
    pause
    exit /b 1
)

echo Starting Silent Signals on http://localhost:8080 ...
"%JAVA_CMD%" -cp "out;lib/*" com.silentsignals.Main 8080
