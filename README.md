# AquaGuard

A native Android prototype for monitoring household water-tank levels. The dashboard presents a tank-level gauge, recent history, and configurable alert thresholds.

> **Prototype status:** This version uses simulated readings. It is not connected to an ESP32 sensor or Firebase, and it does not send system notifications. Pump status and time-to-empty are shown as unavailable because the required sensor data is not connected.

## Features

- Tank fill percentage displayed with a visual gauge.
- Low-water and near-full states based on configurable thresholds.
- Alert thresholds can be edited in **Settings** and are saved on the device.
- A simple chart displays recent demo readings.
- **Simulate sensor reading** changes the displayed level and adds a chart point.
- Pump status and time-to-empty show as unavailable rather than displaying invented values.

## Requirements

- Android Studio with Android SDK Platform 36 installed.
- JDK 17 or newer.
- Android device or emulator running Android 6.0 (API 23) or newer.

## Open and run

1. In Android Studio, choose **Open** and select this project folder.
2. Allow Gradle sync to finish.
3. Select an Android device or create one in Device Manager.
4. Run the `app` configuration.

Alternatively, build a debug APK from PowerShell in the project folder:

```powershell
.\gradlew.bat :app:assembleDebug
```

The APK is created at:

```text
app\build\outputs\apk\debug\app-debug.apk
```

With an Android device connected and USB debugging enabled, install it with:

```powershell
adb install -r .\app\build\outputs\apk\debug\app-debug.apk
```

## Project structure

```text
app/
  src/main/
    java/com/aquaguard/
      MainActivity.java       Dashboard and alert-threshold settings
      TankGaugeView.java      Custom tank-level gauge
      HistoryChartView.java   Recent-reading chart
    res/values/               App name and theme
    AndroidManifest.xml
gradle/                       Gradle wrapper configuration
```

## Technology

- Native Android app written in Java.
- Android Gradle Plugin and Gradle wrapper.
- Custom Android `View` components for the tank gauge and history chart.

## Current limitations and next steps

The displayed readings and history are demonstration data. To make this a live IoT app, connect the ESP32's calibrated sensor readings to a data service such as Firebase Realtime Database, then replace the demo update flow with live updates. Pump status requires a connected status input; time-to-empty should only be calculated when sufficient consumption history is available.
