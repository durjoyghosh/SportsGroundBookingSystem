@echo off
:: ============================================================
::  run-ui.bat — Compile and launch the JavaFX UI
::  Smart Sports Ground Booking & Management System
:: ============================================================

setlocal

set ROOT=%~dp0
set SRC=%ROOT%src
set BIN=%ROOT%bin
set LIB=%ROOT%lib
set RES=%ROOT%resources

:: ── JavaFX module path (all JARs in lib\javafx\)
set JAVAFX_MODS=%LIB%\javafx

:: ── Build classpath: all JARs in lib\ (MySQL etc) + bin + resources
set CP=%BIN%;%RES%;%LIB%\mysql-connector-j-8.3.0.jar;%LIB%\slf4j-api-2.0.12.jar;%LIB%\slf4j-simple-2.0.12.jar

:: Append all JavaFX JARs to classpath
for %%f in (%JAVAFX_MODS%\*.jar) do set CP=%%f;%CP%

:: ── Ensure bin directory exists
if not exist "%BIN%" mkdir "%BIN%"

echo.
echo ============================================================
echo  Compiling Smart Sports Ground Booking System (JavaFX UI)
echo ============================================================
echo.

:: Collect all .java source files into a temp list
dir /s /b "%SRC%\*.java" > "%TEMP%\sources.txt"

javac --module-path "%JAVAFX_MODS%" ^
      --add-modules javafx.controls,javafx.fxml ^
      -cp "%CP%" ^
      -d "%BIN%" ^
      @"%TEMP%\sources.txt"

if errorlevel 1 (
    echo.
    echo [ERROR] Compilation failed. Check the errors above.
    pause
    exit /b 1
)

echo.
echo [SUCCESS] Compilation complete.
echo.

:: Copy resources (FXML, CSS, SQL, properties) into bin\
xcopy /s /y /q "%RES%\*" "%BIN%\" >nul 2>&1

echo ============================================================
echo  Launching JavaFX Application ...
echo ============================================================
echo.

java --module-path "%JAVAFX_MODS%" ^
     --add-modules javafx.controls,javafx.fxml ^
     -cp "%CP%" ^
     main.JavaFXApp

endlocal
