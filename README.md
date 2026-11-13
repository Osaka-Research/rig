# Rig

Operator surface for robots. One Android APK. Three modes.

### Debugger
Load a planner session, replay it, inspect every event. The piece of robotics tooling nobody built right — we built it.

### Teleop
Type or speak a goal. Send it. The console for language-conditioned commands.

### Perception
On-device inference. Camera in, bounding boxes out. The brain in your pocket.

---

## Status

v0.1 — Compose shell, bottom-nav, mock backend wired for all three modes. Builds to a signed debug APK out of the box.

## Build

```
./gradlew assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`

Tested building on Termux with Android SDK 34, Gradle 8.10.2, AGP 8.7, Kotlin 2.0.21.

On Termux you must override AAPT2 with the Termux-native binary — already configured in `gradle.properties`.

## Stack

- Kotlin 2.0 + Jetpack Compose
- Navigation Compose
- Material 3
- minSdk 28, targetSdk 34

## Roadmap

- Replace mock RobotClient with a real WebSocket/gRPC transport to a ROS 2 bridge
- Wire TFLite model + CameraX into the Perception tab
- Connection/auth settings screen
- VLM adapter for the Teleop tab

Osaka Research.
