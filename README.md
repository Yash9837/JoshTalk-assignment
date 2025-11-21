# 🎙️ TaskApp - Voice Recording & Task Management System

A professional **Kotlin Multiplatform** mobile application for recording and managing voice-based tasks with real-time noise monitoring, built with **Compose Multiplatform** and **Material Design 3**.

[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.20-blue.svg)](https://kotlinlang.org)
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.9.1-green.svg)](https://www.jetbrains.com/lp/compose-multiplatform/)
[![Android](https://img.shields.io/badge/Platform-Android-brightgreen.svg)](https://developer.android.com)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

## 📱 Overview

TaskApp is a comprehensive voice recording application designed for capturing task-related audio with multiple task types. It features real-time ambient noise testing, professional recording controls, and detailed task history reporting.

## ✨ Key Features

### 🎯 Core Functionality
- **Multi-Type Task Recording**: Text Reading, Image Description, and Photo Capture tasks
- **Real-Time Noise Monitoring**: Speedometer-style gauge showing ambient noise levels (0-100 dB)
- **Smart Recording Controls**: Record, Pause/Resume, Stop with duration tracking
- **Audio Playback**: Review recordings before submission
- **Quality Validation**: 10-20 second recording duration enforcement
- **Noise Threshold Testing**: 40 dB ambient noise verification

### 🎨 Professional UI/UX
- **Forced Light Mode**: Consistent professional appearance regardless of system theme
- **Material Design 3**: Modern, clean interface with elevated surfaces
- **Speedometer Gauge**: Visual noise level indicator with color-coded segments
- **Professional Report**: Task history with statistics dashboard
- **Responsive Design**: Optimized for various screen sizes

### 📊 Task History & Reporting
- **Performance Summary**: Total tasks, duration, types, and averages
- **Statistics Dashboard**: Color-coded metric cards (Tasks, Duration, Types, Average)
- **Task Records**: Detailed list with preview, timestamps, and playback
- **Quick Actions**: Play audio, delete tasks directly from history

### 📷 Task Types

#### 1. **Text Reading Task**
- Display product descriptions
- Record audio while reading
- Validate clear pronunciation
- Optional quality checklist

#### 2. **Image Description Task**
- Display product images from URL
- Describe image content verbally
- Record detailed observations
- Coil 3.0 async image loading

#### 3. **Photo Capture Task**
- Camera integration via FileProvider
- Capture and preview photos
- Optional voice notes
- Image path storage in database

## 🏗️ App Architecture

### Architecture Pattern
**MVVM (Model-View-ViewModel)** with unidirectional data flow

```
┌─────────────────────────────────────────────────────────────┐
│                          UI Layer                            │
│  ┌─────────────┐  ┌──────────────┐  ┌──────────────────┐  │
│  │   Screens   │  │  Components  │  │    Navigation    │  │
│  │   (Views)   │──│  (Reusable)  │──│  (Type-Safe)     │  │
│  └─────────────┘  └──────────────┘  └──────────────────┘  │
└───────────────────────┬─────────────────────────────────────┘
                        │ StateFlow / Events
┌───────────────────────▼─────────────────────────────────────┐
│                    ViewModel Layer                           │
│  ┌──────────────────┐  ┌────────────────┐  ┌─────────────┐ │
│  │ TaskRecording    │  │  NoiseTest     │  │ TaskHistory │ │
│  │   ViewModel      │  │   ViewModel    │  │  ViewModel  │ │
│  └──────────────────┘  └────────────────┘  └─────────────┘ │
└───────────────────────┬─────────────────────────────────────┘
                        │ Business Logic
┌───────────────────────▼─────────────────────────────────────┐
│                      Data Layer                              │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────┐  │
│  │  Repository  │──│   SQLDelight │──│  AudioRecorder   │  │
│  │    (CRUD)    │  │   Database   │  │  (MediaRecorder) │  │
│  └──────────────┘  └──────────────┘  └──────────────────┘  │
└─────────────────────────────────────────────────────────────┘
```

### Project Structure

```
TaskApp/
├── composeApp/src/
│   ├── commonMain/kotlin/com/example/taskapp/
│   │   ├── data/
│   │   │   ├── models/           # Data classes (Task, TaskType)
│   │   │   └── repository/       # TaskRepository (CRUD operations)
│   │   ├── database/             # SQLDelight generated code
│   │   ├── storage/              # DatabaseDriverFactory (expect/actual)
│   │   ├── ui/
│   │   │   ├── components/       # Reusable UI components
│   │   │   │   ├── AudioComponents.kt    # Recording controls, gauge
│   │   │   │   ├── Buttons.kt            # Custom buttons
│   │   │   │   └── CommonComponents.kt   # Text, cards
│   │   │   ├── navigation/       # Navigation graph & routes
│   │   │   ├── screens/          # All 7 screens
│   │   │   │   ├── StartScreen.kt
│   │   │   │   ├── NoiseTestScreen.kt
│   │   │   │   ├── TaskSelectionScreen.kt
│   │   │   │   ├── TextReadingTaskScreen.kt
│   │   │   │   ├── ImageDescriptionTaskScreen.kt
│   │   │   │   ├── PhotoCaptureTaskScreen.kt
│   │   │   │   └── TaskHistoryScreen.kt
│   │   │   └── theme/            # Colors, Typography, Theme
│   │   ├── viewmodel/            # State management ViewModels
│   │   ├── audio/                # AudioRecorder (expect/actual)
│   │   ├── camera/               # CameraLauncher (expect/actual)
│   │   └── App.kt                # Root composable
│   │
│   ├── androidMain/kotlin/com/example/taskapp/
│   │   ├── audio/                # Android MediaRecorder implementation
│   │   ├── camera/               # Android Camera implementation
│   │   ├── storage/              # SQLite driver for Android
│   │   ├── ui/navigation/        # PlatformContext for Android
│   │   └── MainActivity.kt       # Entry point
│   │
│   └── iosMain/kotlin/com/example/taskapp/
│       └── storage/              # SQLite driver for iOS
│
├── gradle/
│   └── libs.versions.toml        # Centralized dependency versions
├── build.gradle.kts              # Root build configuration
└── settings.gradle.kts           # Project settings
```

## 🔄 Application Flow

```
┌──────────────┐
│ Start Screen │ "Let's start with a Sample Task for practice"
└──────┬───────┘
       │
       ▼
┌──────────────────┐
│ Noise Test Screen│ Measures ambient noise (5 sec test)
│  - Speedometer   │ Must be < 40 dB to continue
│  - Real-time dB  │
└──────┬───────────┘
       │ Pass (< 40 dB)
       ▼
┌────────────────────┐
│ Task Selection     │ Choose task type + History icon
│  - Text Reading    │
│  - Image Desc.     │
│  - Photo Capture   │ ◄────────┐
└────┬───────────────┘          │
     │                           │
     ▼                           │
┌────────────────────┐           │
│  Task Screen        │           │
│  (Type-specific)    │           │
│  - Show content     │           │
│  - Record audio     │           │
│  - Playback         │           │
│  - Validate checks  │           │
│  - Submit           │───────────┘ Back to Task Selection
└────┬────────────────┘
     │ View History
     ▼
┌────────────────────┐
│ Task History       │ Professional Report View
│  - Statistics      │ - Total tasks, duration, types
│  - Task Records    │ - Play recordings
│  - Play/Delete     │ - Delete tasks
└────────────────────┘
```

## 🛠️ Tech Stack

### Core Technologies
- **Kotlin Multiplatform** 2.2.20
- **Compose Multiplatform** 1.9.1
- **Java** 21 LTS (JVM_21)

### UI & Design
- **Material Design 3** - Modern UI components
- **Compose Material Icons Extended** - Comprehensive icon set
- **Coil 3.0** - Async image loading (network images)
- **Canvas API** - Custom speedometer gauge drawing

### Data & Storage
- **SQLDelight 2.0.2** - Type-safe SQL database
  - Android: SQLite driver
  - iOS: Native driver
- **Kotlinx Serialization** 1.7.3 - JSON serialization
- **Kotlinx DateTime** 0.6.1 - Cross-platform date/time

### Navigation
- **Navigation Compose** 2.8.0-alpha10
- Type-safe routes with kotlinx.serialization
- Back stack management

### Audio & Media
- **Android MediaRecorder** - Audio recording
- **FileProvider** - Secure file sharing
- Custom expect/actual audio implementation

### Camera
- **ActivityResultContracts** - Camera integration
- **FileProvider** - Photo storage & sharing
- Custom expect/actual camera launcher

### Lifecycle & State
- **Lifecycle ViewModel Compose** 2.9.5
- **Lifecycle Runtime Compose** 2.9.5
- **Kotlinx Coroutines** 1.9.0
  - Core: Shared coroutines
  - Android: Platform-specific

### Build System
- **Gradle** 8.13
- **Android Gradle Plugin** 8.13.1
- **Kotlin Serialization Plugin**
- **Compose Compiler Plugin**

## 📦 Database Schema

### TaskEntity Table
```sql
CREATE TABLE TaskEntity (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    taskType TEXT NOT NULL,           -- TEXT_READING | IMAGE_DESCRIPTION | PHOTO_CAPTURE
    text TEXT,                         -- Task description or product name
    imagePath TEXT,                    -- Photo capture path
    audioPath TEXT NOT NULL,           -- Recorded audio file path
    durationSec INTEGER NOT NULL,      -- Recording duration in seconds
    timestamp TEXT NOT NULL            -- ISO 8601 timestamp
);
```

### Queries
- `insertTask`: Add new task record
- `getAllTasks`: Retrieve all tasks ordered by timestamp DESC
- `deleteTask`: Remove task by ID

## 🎨 UI Components

### Custom Components
- **SpeedometerGauge**: Animated circular gauge with colored segments
- **NoiseMeter**: Real-time noise level display
- **AudioRecorderControls**: Record, pause/resume, stop buttons
- **AudioPlaybackControls**: Play, pause, stop playback
- **StatCard**: Metric display cards with icons
- **TaskCard**: Selectable task type cards
- **PrimaryButton** / **SecondaryButton**: Styled action buttons

### Screens (7 Total)
1. **StartScreen**: Welcome & intro
2. **NoiseTestScreen**: Ambient noise measurement
3. **TaskSelectionScreen**: Task type chooser with history icon
4. **TextReadingTaskScreen**: Display text + record
5. **ImageDescriptionTaskScreen**: Display image + record
6. **PhotoCaptureTaskScreen**: Capture photo + record
7. **TaskHistoryScreen**: Professional report with statistics

## 🔒 Permissions (Android)

```xml
<!-- Network -->
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

<!-- Audio -->
<uses-permission android:name="android.permission.RECORD_AUDIO" />

<!-- Camera -->
<uses-permission android:name="android.permission.CAMERA" />

<!-- Storage (Android 12 and below) -->
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE"
    android:maxSdkVersion="32" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE"
    android:maxSdkVersion="32" />

<!-- Media Images (Android 13+) -->
<uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />
```

## 🚀 Getting Started

### Prerequisites
- **Android Studio** Hedgehog (2023.1.1) or later
- **JDK** 21 LTS
- **Android SDK** (compileSdk 36, minSdk 24)
- **Gradle** 8.13+

### Clone Repository
```bash
git clone https://github.com/yourusername/TaskApp.git
cd TaskApp
```

### Build & Run

#### Android
```bash
# Windows
.\gradlew.bat :composeApp:assembleDebug
.\gradlew.bat :composeApp:installDebug

# macOS/Linux
./gradlew :composeApp:assembleDebug
./gradlew :composeApp:installDebug
```

#### iOS (macOS only)
```bash
# Open in Xcode
cd iosApp
open iosApp.xcodeproj
# Then build and run from Xcode
```

### Configuration Files

**libs.versions.toml** - Centralized dependency management
```toml
[versions]
kotlin = "2.2.20"
compose = "1.9.1"
sqldelight = "2.0.2"
coil = "3.0.0-alpha10"

[libraries]
# All dependencies defined here

[plugins]
# All plugins defined here
```

## 📱 Features Walkthrough

### 1. Noise Test with Speedometer
- **5-second ambient noise test**
- **Real-time dB measurement** (0-100 scale)
- **Color-coded segments**: Green → Yellow → Red
- **Animated needle** tracks noise level
- **Pass/Fail threshold**: 40 dB

### 2. Task Recording
- **10-20 second duration validation**
- **Quality checklist** before submission:
  - No background noise
  - Clear pronunciation
  - No mistakes
- **Pause/Resume** during recording
- **Playback preview** before submit

### 3. Professional Task History
- **Performance metrics**:
  - Total tasks completed
  - Total recording duration
  - Task type diversity
  - Average duration per task
- **Task details**:
  - Task ID & type badge
  - Duration & timestamp
  - Text preview or image thumbnail
  - Play audio & delete actions

### 4. State Management
- **Reset state** between tasks (no audio carryover)
- **Navigate back** to Task Selection after submit
- **Real-time UI updates** via StateFlow
- **Persistent storage** with SQLDelight

## 🔧 Development

### Key Design Patterns
- **Expect/Actual**: Platform-specific implementations (Audio, Camera, Database)
- **Repository Pattern**: Data access abstraction
- **MVVM**: Clear separation of concerns
- **Unidirectional Data Flow**: StateFlow → UI events
- **Type-Safe Navigation**: Kotlinx Serialization routes

### Code Quality
- **Kotlin Coroutines** for async operations
- **Compose State Management** with remember/mutableStateOf
- **Material 3 Components** for consistency
- **Custom Canvas Drawing** for speedometer

### File Organization
- **Common code**: Shared business logic, UI, models
- **Platform-specific**: Android/iOS implementations
- **expect/actual**: Platform abstractions
- **Modular components**: Reusable UI elements

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👨‍💻 Author

**Yash**

## 🙏 Acknowledgments

- **Kotlin Multiplatform** team for the amazing framework
- **JetBrains Compose** for declarative UI
- **Material Design** for design guidelines
- **SQLDelight** for type-safe SQL

---

**Note**: This is a Kotlin Multiplatform project targeting Android and iOS platforms. The Android implementation is feature-complete, while iOS support requires additional platform-specific implementations for audio recording and camera functionality.
