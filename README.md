# Volume Side Handle - Android Overlay Volume Control

A sleek, floating volume control overlay for Android when your physical
buttons stop working.

## Badges

![Android](https://img.shields.io/badge/Android-13%2B-brightgreen.svg)
![Kotlin](https://img.shields.io/badge/Kotlin-1.9.0-blue.svg)
![License](https://img.shields.io/badge/License-MIT-yellow.svg)
![Tested](https://img.shields.io/badge/Tested%20On-OnePlus%20Nord%202%20(Android%2013)-orange.svg)

## Overview

Volume Side Handle is an innovative Android app that provides a floating
overlay with volume controls, perfect when your device's physical volume
buttons stop working.

## Problem Solved

-   Broken or unresponsive volume buttons
-   Hardware failure
-   Accessibility need
-   Temporary solution before repair

## Features

-   Floating overlay
-   Tap and hold for rapid adjustment
-   Sleek, compact, elegant
-   Customizable and draggable
-   Works on top of all apps
-   Lightweight

## Technical Details

### Architecture

    Volume Side Handle
    ├── MainActivity (Permission Handler)
    ├── VolumeOverlayService (Core Service)
    ├── Custom Layouts (Fancy UI)
    └── System Integration (Audio Manager)

### Core Components

#### 1. MainActivity.kt

-   Handles overlay permission
-   Starts background service
-   Minimal UI

#### 2. VolumeOverlayService.kt

Key features: - TYPE_APPLICATION_OVERLAY
- AudioManager integration
- Drag and tap gestures
- Auto-hide timer
- Tap-and-hold rapid adjustment

#### 3. Layout System

-   `volume_overlay.xml` main layout
-   Custom drawables
-   Right-side positioned handle

### Permissions

    <uses-permission android:name="android.permission.SYSTEM_ALERT_WINDOW" />
    <uses-permission android:name="android.permission.MODIFY_AUDIO_SETTINGS" />

## Prerequisites

-   Min SDK 33
-   Target SDK 34
-   Overlay permission

## Installation & Setup

### For Users

1.  Install APK
2.  Grant overlay permission
3.  Handle appears automatically

### For Developers

#### Clone Repository

``` bash
git clone https://github.com/bhowmickkrishnendu/SideVolumeController
cd volume-side-handle
```

#### Build Configuration

``` kotlin
android {
    compileSdk = 34
    defaultConfig {
        minSdk = 33
        targetSdk = 34
        applicationId = "com.krish.volumesidehandle"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.10.0")
    implementation("androidx.activity:activity-ktx:1.8.0")
}
```

## Usage

### Basic Controls

-   Tap handle to show/hide
-   Tap + or -
-   Tap and hold for rapid change
-   Auto hide after 3 seconds
-   Drag to reposition

### Advanced Features

-   Real-time percentage
-   Smooth animations
-   Minimal screen usage

## Technical Implementation

### Overlay Params

``` kotlin
WindowManager.LayoutParams(
    TYPE_APPLICATION_OVERLAY,
    FLAG_NOT_FOCUSABLE,
    PixelFormat.TRANSLUCENT
)
```

### Volume Control

``` kotlin
audioManager.adjustStreamVolume(
    AudioManager.STREAM_MUSIC,
    AudioManager.ADJUST_RAISE,
    AudioManager.FLAG_SHOW_UI
)
```

## Testing

  OnePlus Nord 2 


## Known Issues

-   Manual overlay permission needed
-   Manufacturer restrictions possible
-   Battery optimization may block service


## License

MIT License.
