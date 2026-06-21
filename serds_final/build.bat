@echo off
echo Building SERDS Windows installer...

REM Create installer directory if not exists
if not exist "installer" mkdir installer

jpackage ^
  --input target\ ^
  --name SERDS ^
  --main-jar serds-1.0.0.jar ^
  --main-class com.serds.Main ^
  --type exe ^
  --dest installer\ ^
  --app-version 1.0.0 ^
  --description "Smart Emergency Response and Dispatch System" ^
  --win-shortcut ^
  --win-menu ^
  --icon assets\logo.ico

if %ERRORLEVEL% EQU 0 (
    echo.
    echo SUCCESS! Installer created in installer\SERDS-1.0.0.exe
) else (
    echo.
    echo BUILD FAILED. Check errors above.
)
pause