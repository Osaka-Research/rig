# Rig

**Android operator console for robots—unifying planner session debugging, natural-language teleop, and on-device camera perception in one APK.**

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Android](https://img.shields.io/badge/Android-API%2028--34-3DDC84?logo=android&logoColor=white)](app/build.gradle.kts)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)](app/build.gradle.kts)
[![GitHub Stars](https://img.shields.io/github/stars/Osaka-Research/rig?style=flat)](https://github.com/Osaka-Research/rig/stargazers)

[Quick Start](#quick-start) · [Why Rig](#why-rig) · [Features](#features) · [How It Works](#how-it-works) · [Architecture & API](#architecture--api) · [Roadmap](#roadmap)

```mermaid
flowchart LR
    subgraph Android["Rig APK (Jetpack Compose · Material 3)"]
        D["Debugger Tab<br/>Planner Event Replay"]
        T["Teleop Tab<br/>Language Goal Console"]
        P["Perception Tab<br/>Camera + TFLite Slot"]
    end

    D -->|"listSessions()"| RC["RobotClient Interface"]
    T -->|"sendGoal(text)"| RC
    P -->|"CAMERA permission"| CAM["Device Camera Stream"]

    RC -->|"v0.1"| MOCK["MockRobotClient<br/>(Local Sample Data)"]
    RC -.->|"Planned"| ROS["ROS 2 Bridge<br/>(WebSocket / gRPC)"]
```

> **Current Status (`v0.1.0`):** Working Jetpack Compose shell with bottom-bar navigation across all three operator modes, `MockRobotClient` wired into Debugger and Teleop, and runtime `CAMERA` permission handling in Perception. Builds out of the box to a debug APK.

---

## Why Rig

Debugging motion planners, issuing quick task goals, and checking onboard vision usually means carrying a laptop and switching between RViz, SSH sessions, and log files. Rig puts a focused operator surface on any Android phone or tablet (Android 9.0 / API 28+).

| Capability | Rig (`v0.1.0`) | Laptop + RViz / Terminal | Custom Web Dashboard |
| :--- | :--- | :--- | :--- |
| **Form Factor** | Standalone Android APK | Laptop + desktop tools | Browser + hosted server |
| **Planner Event Timeline** | Built-in `DebuggerScreen` card & timestamp log | Manual rosbag / stdout parsing | Requires custom UI build |
| **Language Teleop Console** | Built-in `TeleopScreen` prompt & ack log | CLI topic publishing | Requires custom input & API |
| **On-Device Camera Slot** | Native Android `CAMERA` runtime flow | Requires external webcam / stream | WebRTC / MJPEG bridge needed |
| **Backend Coupling** | Clean `RobotClient` Kotlin interface | Tightly coupled to ROS workspace | Tied to backend web stack |

---

## Features

- **Planner Session Debugger:** Inspect `PlanningSession` runs (`id`, `robot`, `durationMs`, `startedAt`, pass/fail indicator) and step-by-step `PlannerEvent` timelines (`seed`, `sample`, `solve`, `simplify`, `fail`) in a monospace console view.
- **Language-Conditioned Teleop:** Enter natural-language commands (e.g. `"pick up the red cup"`) via `TeleopScreen`, dispatch them asynchronously through `RobotClient.sendGoal()`, and track command/acknowledgment logs.
- **On-Device Perception Slot:** Requests Android `CAMERA` permission natively via `ActivityResultContracts.RequestPermission` and provides the surface container wired for CameraX + TFLite inference.
- **Swappable Transport Layer:** UI screens depend on the `RobotClient` interface (`connect`, `sendGoal`, `listSessions`), keeping UI decoupled while transitioning from `MockRobotClient` to a live robot bridge.
- **Dark-First Field UI:** Material 3 dark theme (`#0E0E10` background, `#17171B` surface, `#FF7A59` primary accent) designed for lab and field readability.
- **Direct On-Device Termux Builds:** Preconfigured with `android.aapt2FromMavenOverride` in `gradle.properties` and Gradle 8.10.2 so you can compile the APK directly on Android/Termux or standard desktop hosts.

---

## Quick Start

### 1. Clone the repository

```bash
git clone https://github.com/Osaka-Research/rig.git
cd rig
```

### 2. Build the debug APK

On **Termux (Android)** (configured out of the box in `gradle.properties`):

```bash
./gradlew assembleDebug
```

> **Building on Linux / macOS / Windows?** Remove or comment out the Termux-specific AAPT2 override in `gradle.properties` before running Gradle:
> ```properties
> # android.aapt2FromMavenOverride=/data/data/com.termux/files/usr/bin/aapt2
> ```

### 3. Locate or install the APK

The build produces:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Install onto a connected device (`minSdk 28`):

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

---

## How It Works

1. `MainActivity` enables edge-to-edge rendering and mounts `RigApp()` inside Jetpack Compose.
2. `RigApp` sets up the Material 3 `RigDarkColors` palette and a `Scaffold` with a 3-tab `NavigationBar` (`Debugger`, `Teleop`, `Perception`), preserving tab state via `Navigation Compose`.
3. `DebuggerScreen` fetches `PlanningSession` records on launch via `MockRobotClient.listSessions()` and renders color-coded status dots (`#06D6A0` success / `#EF476F` failure) with millisecond-aligned event logs.
4. `TeleopScreen` launches a coroutine on button tap to call `MockRobotClient.sendGoal(text)` and appends both the sent prompt and robot response to a scrollable log card.
5. `PerceptionScreen` checks `Manifest.permission.CAMERA`, prompts the user if ungranted, and displays the camera stream & TFLite model placeholder container.

---

## Architecture & API

### Key Files

```text
rig/
├── app/
│   ├── build.gradle.kts                             # AGP 8.7.0, Compose BOM 2024.10.01, SDK 28–34
│   └── src/main/
│       ├── AndroidManifest.xml                      # INTERNET, CAMERA permissions, cleartext traffic
│       └── java/com/osakaresearch/rig/
│           ├── MainActivity.kt                      # Edge-to-edge Compose entry point
│           ├── RigApp.kt                            # Dark theme + 3-tab NavigationBar host
│           ├── robot/RobotClient.kt                 # RobotClient interface, data models, MockRobotClient
│           └── ui/
│               ├── DebuggerScreen.kt                # Planner session & event timeline viewer
│               ├── TeleopScreen.kt                  # Natural-language goal input & log
│               └── PerceptionScreen.kt              # Camera permission flow & TFLite slot
├── build.gradle.kts                                 # Kotlin 2.0.21 & Compose compiler plugins
└── gradle.properties                                # Gradle JVM args, caching, Termux AAPT2 path
```

### `RobotClient` Interface (`com.osakaresearch.rig.robot`)

| Symbol | Signature / Fields | Description |
| :--- | :--- | :--- |
| `RobotClient.connect` | `suspend fun connect(host: String, port: Int, token: String): Boolean` | Establish authenticated connection to a robot host. |
| `RobotClient.sendGoal` | `suspend fun sendGoal(text: String): String` | Dispatch a language goal and return acknowledgment text. |
| `RobotClient.listSessions` | `suspend fun listSessions(): List<PlanningSession>` | Fetch recorded planner sessions and event timelines. |
| `PlanningSession` | `id`, `robot`, `startedAt`, `durationMs`, `success`, `events` | Metadata and ordered `PlannerEvent` list for a planner run. |
| `PlannerEvent` | `timestampMs: Long`, `kind: String`, `detail: String` | Single planner trace entry (e.g., `seed`, `sample`, `solve`, `fail`). |

### Build & Manifest Configuration

| Setting | Value | Where Defined |
| :--- | :--- | :--- |
| `applicationId` / `namespace` | `com.osakaresearch.rig` | `app/build.gradle.kts` |
| `versionName` / `versionCode` | `0.1.0` / `1` | `app/build.gradle.kts` |
| `minSdk` / `targetSdk` | `28` / `34` | `app/build.gradle.kts` |
| Java / Kotlin Target | JVM `17`, Kotlin `2.0.21`, Gradle `8.10.2` | `app/build.gradle.kts`, `gradle-wrapper.properties` |
| Permissions | `INTERNET`, `CAMERA` (`required="false"`), `usesCleartextTraffic="true"` | `app/src/main/AndroidManifest.xml` |
| `android.aapt2FromMavenOverride` | `/data/data/com.termux/files/usr/bin/aapt2` | `gradle.properties` |

---

## Roadmap

- [ ] Replace `MockRobotClient` with a WebSocket / gRPC client targeting a ROS 2 bridge
- [ ] Wire CameraX live preview and TFLite bounding-box inference into `PerceptionScreen`
- [ ] Add connection and token settings UI backed by `RobotClient.connect(host, port, token)`
- [ ] Add voice input and VLM adapter support to `TeleopScreen`

---

Built by **Osaka Research**. If Rig is useful for your robotics workflow, consider starring the repo so other engineers can find it.
