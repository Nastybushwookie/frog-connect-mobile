<<<<<<< HEAD
# frog-connect-mobile
Offline-first mobile puzzle game with frog split/merge mechanics built with React Native + Expo
=======
# 🐸 Frog Connect 2 - Android Puzzle Game

A delightful puzzle game where you guide mama frogs and their baby children to safety holes! Each baby frog must reach a hole that matches its color.

## 🎮 Game Features

- **Color-Matched Frogs**: Each hole has a unique color, and baby frogs match their target hole's color exactly
- **Mama & Baby Frogs**: Trail adorable baby frogs into their matching holes
- **Wall Breaking**: Use the hammer tool to break walls and create new paths
- **Time Management**: Manage your time wisely - don't let it run out!
- **Progressive Difficulty**: Levels get harder with more frogs, walls, and less time
- **Works on All Devices**: Phones, tablets, and all Android devices supported

## 📱 How to Play

1. Tap a frog to move it (adjacent cells only)
2. Guide baby frogs to holes that match their color
3. Use the hammer to break walls when needed
4. Complete all levels!

## 🛠️ Build Instructions (First-Time Setup)

### Option 1: Using Android Studio (Recommended)

1. **Download Android Studio** (free):
   - Visit: https://developer.android.com/studio
   - Download for Windows
   - Install and launch

2. **Open the Project**:
   - In Android Studio, choose "Open an Existing Project"
   - Navigate to: `C:/Users/madco/Projects/FrogConnect2/`
   - Click "OK"

3. **Sync Gradle Files**:
   - Android Studio will automatically sync dependencies
   - Wait for the "Sync Complete" message (may take 2-3 minutes)

4. **Build Debug APK**:
   - Click `Build` → `Build Bundle(s) / APK(s)` → `Build APK(s)`
   - Wait for build to complete (~1-2 minutes)

5. **Install on Device**:
   - Connect your Android phone via USB
   - Enable "Developer Options" → "USB Debugging" on your phone
   - Allow the debug permission when prompted
   - Click "Run" in Android Studio (green play button)
   - App will install and launch automatically

### Option 2: Manual APK Installation

1. **Build the APK**:
   ```bash
   cd C:/Users/madco/Projects/FrogConnect2
   gradlew assembleDebug
   ```

2. **Find the APK**:
   - Location: `app/build/outputs/apk/debug/FrogConnect2-debug.apk`

3. **Install on Phone**:
   - Copy the APK file to your Android phone
   - Open file manager and navigate to the APK
   - Tap to install (allow "Install from unknown sources" if prompted)

### Option 3: Using Build Script

1. **Double-click** `build-android-app.bat`
2. **Wait for build to complete** (~3-5 minutes)
3. **Copy APK** to your phone and install

## 📦 What You'll Get

After building, you'll have:

- **Debug APK**: For testing on your device (includes debug logging)
- **Release APK**: Optimized for production (when ready for Google Play)
- **Android App Bundle (AAB)**: Required for Google Play Store upload

## 🎨 Game Screenshots

The game features:
- Cute mama frog with big green eyes
- Adorable baby frogs in various colors
- Colorful holes matching each frog's color
- Smooth animations and transitions
- Beautiful hand-drawn graphics

## 🚀 Next Steps After Building

1. **Test the Game**:
   - Play through several levels
   - Test wall-breaking mechanics
   - Verify time management works

2. **Prepare for Google Play Store** (optional):
   - Create a Google Play Developer account ($25 one-time fee)
   - Create app listing (description, screenshots, icon)
   - Build release APK/AAB
   - Upload to Google Play Console

3. **Share with Friends**:
   - Share the APK file
   - Or publish on Google Play Store

## 📝 Technical Details

- **Minimum Android Version**: 7.0 (API level 24)
- **Target Android Version**: 14 (API level 34)
- **Language**: Kotlin 1.9+
- **UI Framework**: Jetpack Compose
- **Architecture**: MVVM Pattern
- **Database**: Room (for level persistence)

## 🐛 Known Issues & Solutions

### Issue: "SDK not found" error
**Solution**: Install Android SDK via Android Studio SDK Manager

### Issue: Build fails with missing dependencies
**Solution**: 
1. Open Android Studio
2. Go to `File` → `Sync Project with Gradle Files`
3. Wait for all dependencies to download

### Issue: APK won't install on phone
**Solution**:
1. Enable Developer Options (tap "Build Number" 7 times in Settings)
2. Enable USB Debugging in Developer Options
3. Allow debug permission when connecting via USB

## 📞 Support

If you encounter any issues:
1. Check the error messages in Android Studio console
2. Search for the error online (usually has a solution)
3. Review the build logs in `app/build/outputs/logs/`

## 🎯 Game Goals

- Complete all levels by saving baby frogs
- Use strategy to break walls when needed
- Manage time effectively
- Enjoy the cute frog characters!

---

**Enjoy playing Frog Connect 2!** 🐸🎮
>>>>>>> d3b3f09 (Initial commit: 2026-07-03)
