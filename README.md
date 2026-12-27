# Astra Calculator

A native Android calculator built with **Java and XML**.

## Features
- Scientific operations: trigonometry (degrees), logarithms, square root and powers
- Calculation history with clear action
- Light/dark display toggle
- Unit converter for distance, temperature and weight
- GitHub Actions workflow to build a debug APK

## Build
Open the project in Android Studio, or run:

```bash
gradle assembleDebug
```

The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## CI
Every push to `main` triggers the **Android APK** workflow. Download the APK from the workflow run's Artifacts section.
