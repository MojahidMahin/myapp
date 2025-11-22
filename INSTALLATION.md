# Installation Guide - SOHB Digital Assistant

## Build Status
✅ **Build Successful** - App is now ready to install

## Where to Find the APK

The compiled APK file is located at:
```
app/build/outputs/apk/debug/app-debug.apk
```

## Installation Methods

### Method 1: Install on Android Device (USB)

#### Prerequisites:
- Android device with USB debugging enabled
- USB cable
- ADB (Android Debug Bridge) installed on your computer

#### Steps:
1. Connect your Android device via USB to your computer
2. Run the following command in terminal:
   ```bash
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```
3. Wait for installation to complete
4. App will appear in your app drawer as "SOHB Digital Assistant"

### Method 2: Manual Installation (File Transfer)

1. Copy the APK to your Android device:
   ```bash
   adb push app/build/outputs/apk/debug/app-debug.apk /sdcard/Download/
   ```

2. On your Android device:
   - Open Files app
   - Navigate to Downloads folder
   - Tap on app-debug.apk
   - Tap "Install"
   - Accept permissions
   - Wait for installation

### Method 3: Using Android Studio

1. Open Android Studio
2. Connect your device or start emulator
3. Click Run → Run 'app'
4. Select your device
5. Click OK
6. App will build and install automatically

## Verification

After installation, you should see:

- App name: **SOHB Digital Assistant**
- App icon: SOHB logo (blue and silver)
- In app drawer with other applications
- Can be opened like any other app

## Troubleshooting

### If you get "Installation failed" error:

**Common causes and solutions:**

1. **"Unknown error" during installation:**
   - Clear app cache: `adb shell pm clear com.localllm.myapplication`
   - Uninstall old version: `adb uninstall com.localllm.myapplication`
   - Try installation again

2. **"Signature mismatch" error:**
   - This is expected for debug builds
   - Uninstall any previous version first
   - Or use Android Studio to reinstall

3. **Device not recognized:**
   - Check USB cable connection
   - Enable USB debugging on device (Settings → Developer Options)
   - Run: `adb devices` to verify connection
   - Windows only: Install Google USB drivers

4. **Insufficient storage:**
   - Free up space on device (at least 200MB)
   - Clear app cache on device

### If app crashes on launch:

1. Check logcat for errors:
   ```bash
   adb logcat | grep SOHB
   ```

2. Common causes:
   - Database migration issue - clear app data
   - Missing permissions - grant manually in Settings
   - SDK version incompatibility - check minimum SDK

## Post-Installation

### First Time Setup

1. **Open the app:**
   - Tap "SOHB Digital Assistant" in app drawer

2. **Grant Permissions:**
   - The app will request permissions as needed
   - Grant them to use all features

3. **Load SOHB Content:**
   - Before using query features, you need to upload SOHB content
   - See SOHB_FEATURES.md for upload instructions

4. **Start Using:**
   - Navigate to SOHB Assistant
   - Try asking a question (after content is loaded)

### Permissions Required

The app requests these permissions:
- **Calendar**: To read/write calendar events
- **Contacts**: To auto-save email contacts
- **Camera**: For image analysis features
- **Audio**: For audio transcription
- **Storage**: To access files and photos
- **Location**: For geofencing and location-based features
- **Internet**: For external source queries and API calls

## Uninstallation

To remove the app:

### Method 1: Using Device Settings
Settings → Apps → SOHB Digital Assistant → Uninstall

### Method 2: Using ADB
```bash
adb uninstall com.localllm.myapplication
```

## Build Details

- **Build Type**: Debug APK (development version)
- **File Size**: ~123 MB
- **Minimum SDK**: Android 8.0 (API 26)
- **Target SDK**: Android 14 (API 34)
- **Language**: Kotlin
- **Framework**: Jetpack Compose

## What's Included

✅ SOHB Digital Assistant with:
- Chat interface for queries
- SOHB knowledge base search
- External source fallback
- Query history tracking
- Edition management

✅ Existing Features (preserved):
- Workflow automation
- Gmail/Telegram integration
- Image analysis with AI
- Geofencing capabilities
- Background services

## Next Steps

1. **Install the APK** using one of the methods above
2. **Grant permissions** when prompted
3. **Load SOHB content** (see SOHB_FEATURES.md)
4. **Start using** the SOHB Assistant!

## Support

For issues or questions:
1. Check the logcat logs
2. Review SOHB_FEATURES.md for feature details
3. Check SOHB_QUICKSTART.md for usage guide
4. Review source code in app/src/main

## Build Commands Reference

```bash
# Clean build
./gradlew clean

# Build APK
./gradlew build

# Build debug APK only (faster)
./gradlew assembleDebug

# Install on device
adb install app/build/outputs/apk/debug/app-debug.apk

# View logs
adb logcat

# Clear app data
adb shell pm clear com.localllm.myapplication

# Uninstall
adb uninstall com.localllm.myapplication
```

---

**Status**: ✅ Ready to Install
**Date**: November 22, 2025
