# 🚀 Quick Start Guide

## First Time Setup

Follow these steps to build and run the app for the first time:

### 1. Open Project in Android Studio

```
File > Open > Navigate to: c:\Users\Yash\AndroidStudioProjects\TaskApp
```

### 2. Wait for Gradle Sync

Android Studio will automatically sync Gradle dependencies. This may take 5-10 minutes on first run.

**If sync fails:**
```powershell
.\gradlew --stop
.\gradlew clean
.\gradlew build --refresh-dependencies
```

### 3. Generate SQLDelight Files

The first build will generate database code from the `.sq` file:

```powershell
.\gradlew generateCommonMainTaskDatabaseInterface
```

### 4. Build the Project

```powershell
.\gradlew build
```

Expected output:
```
BUILD SUCCESSFUL in 2m 30s
```

### 5. Run on Device/Emulator

**Option A: From Android Studio**
- Click the green Run button (▶️)
- Or press `Shift + F10`

**Option B: Command Line**
```powershell
.\gradlew installDebug
```

---

## 🎯 Testing the App Flow

Once the app launches, test this flow:

1. **Start Screen**
   - Tap "Start Sample Task"

2. **Noise Test Screen**
   - Tap "Start Noise Test"
   - Wait 5 seconds
   - If environment is quiet, tap "Continue to Tasks"
   - If too noisy, tap "Test Again"

3. **Task Selection Screen**
   - Choose "Text Reading"

4. **Text Reading Task Screen**
   - Read the displayed text
   - Tap the red microphone button to start recording
   - Record for 10-20 seconds
   - Tap stop button
   - Play back to verify
   - Check all three verification boxes
   - Tap "Submit Task"

5. **View Task History**
   - From Start Screen, tap "View Task History"
   - See your completed task
   - Tap play button to hear recording
   - Tap delete to remove task

---

## 🔧 Common Issues & Solutions

### Issue: Gradle Sync Failed

**Solution:**
```powershell
.\gradlew --stop
.\gradlew clean build --refresh-dependencies
```

### Issue: SQLDelight Files Not Generated

**Solution:**
```powershell
.\gradlew clean
.\gradlew generateCommonMainTaskDatabaseInterface
.\gradlew build
```

### Issue: Permission Denied (Audio/Camera)

**Solution:**
1. Open device Settings
2. Apps > TaskApp > Permissions
3. Enable "Microphone" and "Camera"
4. Restart the app

### Issue: Build Error "Duplicate class"

**Solution:**
```powershell
.\gradlew clean
.\gradlew cleanBuildCache
.\gradlew build
```

### Issue: Android Studio can't find MainActivity

**Solution:**
1. File > Invalidate Caches > Invalidate and Restart
2. Wait for indexing to complete
3. Rebuild project

---

## 📦 APK Location

After successful build:

**Debug APK:**
```
composeApp\build\outputs\apk\debug\composeApp-debug.apk
```

**Release APK:**
```
composeApp\build\outputs\apk\release\composeApp-release.apk
```

---

## 🧪 Quick Verification Checklist

- [ ] Project opens in Android Studio without errors
- [ ] Gradle sync completes successfully
- [ ] `.\gradlew build` succeeds
- [ ] App installs on device/emulator
- [ ] Start screen displays correctly
- [ ] Navigation between screens works
- [ ] Audio recording starts and stops
- [ ] Recording saves to database
- [ ] Task history shows saved tasks
- [ ] Audio playback works
- [ ] Permissions are requested at startup

---

## 🎨 Customization Ideas

### Change Primary Color

Edit `composeApp/src/commonMain/kotlin/com/example/taskapp/ui/theme/Color.kt`:

```kotlin
val PrimaryBlue = Color(0xFF0A73E9) // Change this hex value
```

### Modify Sample Text

Edit `TaskAppNavigation.kt` line ~65:

```kotlin
TextReadingTaskScreen(
    taskText = "Your custom text here..."
)
```

### Adjust Recording Duration

Edit `AudioComponents.kt` in `AudioRecorderControls`:

```kotlin
maxDuration = 30 // Change from 20 to 30 seconds
```

And update validation in `TaskRecordingViewModel.kt`:

```kotlin
if (duration < 10 || duration > 30) // Update max to 30
```

---

## 📱 Minimum Requirements

- **OS:** Windows 10/11 (or macOS/Linux)
- **Android Studio:** 2024.2.1+ (Ladybug)
- **JDK:** 21 (bundled with Android Studio)
- **Android Device:** API 24+ (Android 7.0+)
- **Disk Space:** 5 GB free for build cache
- **RAM:** 8 GB minimum, 16 GB recommended

---

## 🚀 Ready to Go!

Your complete Task Recording App is ready to build and run. Execute:

```powershell
.\gradlew build
```

Then run from Android Studio or install via:

```powershell
.\gradlew installDebug
```

**Enjoy your new app! 🎉**
