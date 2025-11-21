# Task Recording App

A complete Kotlin Multiplatform + Compose Multiplatform mobile application for recording and managing voice tasks with audio validation.

## 📱 Features

- **Multiple Task Types**
  - Text Reading Task: Read provided text aloud and record
  - Image Description Task: Describe images verbally
  - Photo Capture Task: Take photos with voice notes

- **Audio Recording**
  - 10-20 second recording validation
  - Real-time duration tracking
  - Pause/Resume functionality
  - Audio playback with controls

- **Ambient Noise Testing**
  - Pre-recording noise level assessment
  - Visual dB meter
  - Pass/Fail validation

- **Task Management**
  - Local SQLite database storage
  - Task history with playback
  - Complete task metadata tracking

- **Modern UI/UX**
  - Material 3 Design
  - Custom color palette (#0A73E9 primary blue)
  - Smooth navigation with Jetpack Compose Navigation
  - Responsive and polished interface

## 🏗️ Architecture

```
TaskApp/
├── composeApp/
│   └── src/
│       ├── commonMain/
│       │   ├── kotlin/com/example/taskapp/
│       │   │   ├── data/
│       │   │   │   ├── models/          # Data models (Task, TaskType, etc.)
│       │   │   │   └── repository/      # TaskRepository
│       │   │   ├── storage/             # AudioRecorder, DatabaseDriverFactory
│       │   │   ├── ui/
│       │   │   │   ├── components/      # Reusable UI components
│       │   │   │   ├── screens/         # All 7 screens
│       │   │   │   ├── navigation/      # Navigation routes & graph
│       │   │   │   └── theme/           # Theme & colors
│       │   │   └── viewmodel/           # ViewModels for each feature
│       │   └── sqldelight/              # Database schema
│       ├── androidMain/                 # Android-specific implementations
│       └── iosMain/                     # iOS-specific implementations
```

## 🛠️ Technology Stack

- **Kotlin Multiplatform**: 2.2.20
- **Compose Multiplatform**: 1.9.1
- **Java Runtime**: 21 (LTS)
- **Navigation**: Jetpack Compose Navigation 2.8.0-alpha10
- **Database**: SQLDelight 2.0.2
- **Serialization**: kotlinx.serialization 1.7.3
- **Coroutines**: kotlinx.coroutines 1.9.0
- **Architecture**: MVVM with StateFlow

## 📋 Prerequisites

- **Android Studio**: Ladybug or later (2024.2.1+)
- **JDK**: 21 (configured in project)
- **Kotlin**: 2.2.20
- **Android SDK**: Min SDK 24, Target SDK 36

## 🚀 Setup & Build Instructions

### 1. Clone or Open the Project

This project is already set up in your workspace at:
```
c:\Users\Yash\AndroidStudioProjects\TaskApp
```

### 2. Sync Gradle

Open the project in Android Studio and let Gradle sync automatically, or run:

```powershell
cd c:\Users\Yash\AndroidStudioProjects\TaskApp
.\gradlew --refresh-dependencies
```

### 3. Build the Project

```powershell
.\gradlew build
```

### 4. Build Android APK

**Debug APK:**
```powershell
.\gradlew assembleDebug
```

**Release APK:**
```powershell
.\gradlew assembleRelease
```

The APK will be located at:
```
composeApp\build\outputs\apk\debug\composeApp-debug.apk
```
or
```
composeApp\build\outputs\apk\release\composeApp-release.apk
```

### 5. Run on Android Device/Emulator

From Android Studio:
1. Open the project
2. Select an Android device or emulator
3. Click the Run button (▶️) or press `Shift + F10`

From command line:
```powershell
.\gradlew installDebug
```

## 📱 Screens Overview

1. **Start Screen** - Welcome screen with app introduction and navigation options
2. **Ambient Noise Test** - Tests environment noise levels before recording
3. **Task Selection** - Choose from three task types
4. **Text Reading Task** - Read provided text and record audio
5. **Image Description Task** - Describe an image verbally
6. **Photo Capture Task** - Capture photo and add voice notes
7. **Task History** - View, playback, and manage completed tasks

## 🎨 UI Design

### Color Palette
- Primary Blue: `#0A73E9`
- Gray Text: `#6F7482`
- Background: `#FFFFFF`
- Card Background: `#F5F5F5`
- Success Green: `#4CAF50`
- Error Red: `#F44336`

### Typography
- Modern, clean sans-serif
- Bold headings for emphasis
- Clear hierarchy with size variations

## 🔐 Permissions

The app requests the following Android permissions:
- `RECORD_AUDIO` - For audio recording
- `CAMERA` - For photo capture tasks
- `READ_MEDIA_IMAGES` - For accessing captured photos (SDK 33+)
- `READ_EXTERNAL_STORAGE` / `WRITE_EXTERNAL_STORAGE` - For file storage (SDK < 33)

## 📦 Key Dependencies

```toml
[dependencies]
# Compose Multiplatform
compose-runtime
compose-foundation
compose-material3
compose-ui

# Navigation
navigation-compose = "2.8.0-alpha10"

# Database
sqldelight = "2.0.2"

# Serialization
kotlinx-serialization-json = "1.7.3"

# Coroutines
kotlinx-coroutines-core = "1.9.0"

# Lifecycle
androidx-lifecycle-viewmodel-compose = "2.9.5"
```

## 🗄️ Database Schema

```sql
CREATE TABLE TaskEntity (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    taskType TEXT NOT NULL,
    text TEXT,
    imagePath TEXT,
    audioPath TEXT,
    durationSec INTEGER NOT NULL,
    timestamp TEXT NOT NULL
);
```

## 🧪 Testing

Run tests with:
```powershell
.\gradlew test
```

Run Android instrumentation tests:
```powershell
.\gradlew connectedAndroidTest
```

## 📝 Data Model Example

```json
{
  "id": 6283,
  "task_type": "text_reading",
  "text": "Sample text for reading...",
  "audio_path": "/data/user/0/com.example.taskapp/files/recordings/recording_1234567890.m4a",
  "duration_sec": 15,
  "timestamp": "2025-11-20T10:15:00"
}
```

## 🔧 Configuration

### Java 21 Configuration

The project is configured to use Java 21 LTS:

**composeApp/build.gradle.kts:**
```kotlin
android {
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
        }
    }
}
```

## 📲 Installation

### Install Debug Build
```powershell
.\gradlew installDebug
```

### Install Release Build
```powershell
.\gradlew installRelease
```

## 🚀 Deployment

### Generate Signed APK

1. In Android Studio: `Build > Generate Signed Bundle/APK`
2. Select `APK`
3. Create or select your keystore
4. Choose release variant
5. Click `Finish`

### AAB (Android App Bundle) for Play Store

```powershell
.\gradlew bundleRelease
```

Output location:
```
composeApp\build\outputs\bundle\release\composeApp-release.aab
```

## 🐛 Troubleshooting

### SQLDelight Build Issues
If you encounter SQLDelight generation issues:
```powershell
.\gradlew clean
.\gradlew generateCommonMainTaskDatabaseInterface
.\gradlew build
```

### Gradle Sync Problems
```powershell
.\gradlew --stop
.\gradlew clean
.\gradlew build --refresh-dependencies
```

### Audio Recording Not Working
- Ensure `RECORD_AUDIO` permission is granted
- Check device audio settings
- Verify microphone hardware is available

## 📚 Additional Resources

- [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html)
- [Compose Multiplatform](https://www.jetbrains.com/lp/compose-multiplatform/)
- [SQLDelight](https://cashapp.github.io/sqldelight/)
- [Material 3 Design](https://m3.material.io/)

## 🎯 Future Enhancements

- [ ] Cloud sync for tasks
- [ ] Export tasks as audio files
- [ ] Advanced audio editing
- [ ] Task categories and tags
- [ ] Analytics dashboard
- [ ] Multi-language support
- [ ] Dark theme toggle

## 📄 License

This project is for demonstration purposes.

## 👨‍💻 Development

**Built with:** Kotlin Multiplatform + Compose Multiplatform  
**Java Runtime:** 21 LTS  
**Minimum Android SDK:** 24 (Android 7.0)  
**Target Android SDK:** 36 (Android 15)

---

**Ready to build!** Run `.\gradlew build` to compile the complete application.
