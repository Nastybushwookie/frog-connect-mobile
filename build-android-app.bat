@echo off
echo ========================================
echo   FROG CONNECT 2 - BUILD SCRIPT
echo ========================================
echo.

cd /d "%~dp0"

echo [Step 1] Cleaning previous builds...
gradlew clean

echo.
echo [Step 2] Building Debug APK (for testing on your device)...
gradlew assembleDebug

echo.
echo ========================================
echo   BUILD COMPLETE!
echo ========================================
echo.
echo Your app is ready at:
echo   app\build\outputs\apk\debug\FrogConnect2-debug.apk
echo.
echo Next steps:
echo   1. Install Android Studio (if not already installed)
echo   2. Open this project in Android Studio
echo   3. Sync Gradle files
echo   4. Run the app on your device/emulator
echo.
echo OR manually install the APK:
echo   - Connect your Android phone via USB
echo   - Enable "USB Debugging" in Developer Options
echo   - Copy FrogConnect2-debug.apk to your phone
echo   - Install from the file manager
echo.
pause
