# How to Run SOHB Digital Assistant

## Quick Start (5 minutes)

### Prerequisites
- Android Studio installed
- Android SDK (minimum API 28)
- Device or emulator with Android 9+ installed
- Project cloned and dependencies downloaded

### Step 1: Build the Project
```bash
cd "/run/media/vortex/CSE/CSE 327 NBM/Demo2/myapp"
./gradlew clean build
```

Expected output: `BUILD SUCCESSFUL`

### Step 2: Install on Device/Emulator
```bash
./gradlew installDebug
```

Or through Android Studio:
1. Click "Run" → "Run app"
2. Select your device/emulator
3. Click OK

### Step 3: Launch the App
1. Find "SOHB Digital Assistant" in the launcher
2. The icon should show the SOHB logo (blue circle with silver accents)
3. Tap to open

## First Run Experience

### Expected Screens

**Screen 1: Splash/Loading**
- App initializes database connections
- Services are created through AppContainer
- Takes 2-3 seconds

**Screen 2: SOHB Digital Assistant Screen**
- Header: "SOHB Digital Assistant" with subtitle
- Large empty area with welcome message
- Input field at the bottom with Send button

### Try These Actions

1. **Type a test query**: "What is SOHB?"
2. **Press Send button** or keyboard Send key
3. **Observe response**:
   - Currently shows: "I couldn't find specific information..." (empty database)
   - Shows ⚠ External Source badge
   - Confidence: ~50%

## Testing the Integration

### Test Case 1: Basic Message Flow
```
Input:  "What is SOHB?"
Action: Press Send
Expected:
  - Message appears right-aligned (user message)
  - Assistant response appears left-aligned
  - Loading indicator shows briefly
  - Response has source badge
  - Timestamp displays
```

### Test Case 2: Multiple Messages
```
Input 1: "Tell me about procedures"
Input 2: "What is quality assurance?"
Input 3: "How do I update the handbook?"

Expected:
  - All messages appear in order
  - Auto-scrolls to show latest
  - Each has correct timestamp
```

### Test Case 3: Long Messages
```
Input: [Long query with many words]
Expected:
  - Text field expands (up to 120dp)
  - Wraps text appropriately
  - Response also wraps correctly
```

## Populating Database (Optional)

To test real SOHB queries:

### Option A: Quick Setup (Recommended)
1. Open Android Studio Database Inspector
2. Right-click `sohb_edition` table
3. Insert sample edition entry
4. Add content to `sohb_content` table
5. Restart app and try queries

See `SOHB_DATABASE_SETUP.md` for detailed instructions.

### Option B: Programmatic Setup
Add to `SOHBAssistantActivity.onCreate()`:
```kotlin
lifecycleScope.launch {
    setupSampleData()
}

private suspend fun setupSampleData() {
    val db = WorkflowDatabase.getDatabase(this)

    // Create edition
    db.sohbEditionDao().insertEdition(
        SOHBEditionEntity(
            editionNumber = 1,
            versionName = "SOHB v1.0",
            releaseDate = "2024-11-22",
            isActive = true
        )
    )

    // Add content...
}
```

## Expected Query Results (With Sample Data)

| Query | Source | Badge | Example Response |
|-------|--------|-------|------------------|
| "SOHB" | SOHB | ✓ Green | "The Standard Operating Handbook is..." |
| "procedure" | SOHB | ✓ Green | "Procedures are organized by..." |
| "quality" | SOHB | ✓ Green | "Quality ensures consistency..." |
| "unknown xyz" | External | ⚠ Orange | "I couldn't find specific information..." |

## Troubleshooting

### App Won't Build
```bash
# Clear caches and rebuild
./gradlew clean
./gradlew build
```

### App Crashes on Launch
- Check logcat output
- Ensure minimum API level 28+
- Verify database file isn't corrupted
- Clear app data: Settings → Apps → SOHB → Storage → Clear

### No Messages Appearing
- Check device/emulator has enough storage
- Verify app has permission to access storage
- Check logcat for database errors
- Restart the emulator

### Messages Not Scrolling
- This is automatic - should scroll on new message
- If stuck, rotate device to refresh UI

### External Source Always Shows
- This is expected until database is populated
- See "Populating Database" section above
- Check Database Inspector to verify content exists

## Development Features

### Debug Logging
The app logs to Android logcat. Filter by:
```bash
adb logcat | grep SOHBAssistant
```

### Database Inspector
In Android Studio:
1. View → Tool Windows → App Inspection
2. Select running app
3. Click "Databases"
4. Browse tables and data

### Monitor Performance
```bash
# View CPU/Memory usage
adb shell dumpsys meminfo com.localllm.myapplication
```

## File Locations

**Installed APK**: `/data/app/com.localllm.myapplication*/base.apk`

**Database**: `/data/data/com.localllm.myapplication/databases/workflow_database`

**Logs**: Android Studio logcat or `adb logcat`

## Next Steps

1. **Test with Sample Data**
   - Follow SOHB_DATABASE_SETUP.md
   - Verify SOHB source attribution works

2. **Test Error Cases**
   - Very long queries
   - Special characters
   - Rapid message sending
   - Network disconnection (if external APIs enabled)

3. **Test on Different Devices**
   - Different screen sizes
   - Different Android versions (API 28-35)
   - Landscape orientation

4. **Performance Testing**
   - Large number of messages (100+)
   - Large database (1000+ content entries)
   - Concurrent user scenario

## Tips for Testing

### Enable Layout Bounds
Settings → Developer Options → Show Layout Bounds
Helps verify UI alignment and spacing

### Use Emulator Fast Boot
AVD Settings → Boot option: Quick boot
Makes launch much faster for repeated tests

### Record Test Scenarios
Use Device File Explorer in Android Studio to pull logs:
Right-click → Pull

### Generate Sample Data
Use Database Inspector to bulk insert test data quickly

## Resources

- **Architecture**: See SOHB_INTEGRATION_GUIDE.md
- **Database Setup**: See SOHB_DATABASE_SETUP.md
- **Feature Details**: See SOHB_FEATURES.md
- **Status Report**: See SOHB_IMPLEMENTATION_STATUS.md
- **Quick Reference**: See README_QUICK_REFERENCE.md

## Contact & Support

If you encounter issues:
1. Check the relevant documentation file
2. Review logcat output for error messages
3. Verify database state using Database Inspector
4. Check git log for recent changes

## Success Indicators

✅ App builds without errors
✅ App launches without crashes
✅ Messages appear correctly formatted
✅ Source badges display
✅ Confidence scores show
✅ Multiple messages work
✅ Long messages wrap correctly
✅ With sample data, SOHB responses appear

---

**Happy Testing!** 🚀
