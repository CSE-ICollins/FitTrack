# FitTrack

## App 1: Accessible Fitness Companion

FitTrack is a fitness tracking application for Android phones and Wear OS watches. It helps users monitor daily movement while focusing on accessibility, inclusivity, and real-time sensor data.

## Videos
- https://youtu.be/ze1-uVmPm1g
- https://youtube.com/shorts/BaeMmijvQiA?feature=share

## Main Purpose

FitTrack helps users track:

- Steps taken
- Distance traveled
- Current GPS location
- Current speed
- Activity intensity
- Calories burned estimate
- Progress toward a daily step goal

## Requirements Covered

- GPS
- Accelerometer
- Step counter / pedometer
- Accessibility features
- Responsive phone and watch UI

## Project Structure

- `phone`: Android phone app with dashboard, activity tracking, history, and accessibility settings.
- `wear`: Wear OS companion app with a simplified watch interface.
- `shared`: Shared models, activity classification, goal progress, calorie estimates, and formatting helpers.

## Phone App Features

The phone app includes:

- Dashboard screen
- Activity tracking screen
- History screen
- Settings screen

The dashboard displays:

- Daily step count
- Distance traveled
- Estimated calories burned
- Current activity status
- Daily goal progress
- Current GPS location

When the user presses `Start Activity`, the app:

- Requests location permission
- Starts GPS updates
- Tracks latitude and longitude
- Calculates distance traveled
- Displays current speed
- Tracks session steps

## Sensor Features

FitTrack uses the Android step counter sensor:

```kotlin
Sensor.TYPE_STEP_COUNTER
```

It also uses the accelerometer:

```kotlin
Sensor.TYPE_ACCELEROMETER
```

The accelerometer data is used to classify the user as:

- Standing
- Walking
- Running

## GPS Feature

The phone app uses Google Play Services location APIs:

```kotlin
FusedLocationProviderClient
```

The app displays:

- Latitude
- Longitude
- Speed
- Distance traveled

## Accessibility Features

FitTrack includes:

- Large text mode
- High contrast mode
- Screen-reader friendly labels
- Large buttons
- Responsive layouts

Examples of accessibility support include content descriptions for important UI elements and large touch targets for activity controls.

## Watch App Features

The Wear OS app is a simplified companion interface. It displays:

- Step count
- Daily goal progress
- Activity status

The watch layout is designed for small screens and includes a goal progress ring.

## How To Run

Open this folder in Android Studio:

```text
C:\Users\thing\OneDrive\Documents\android studio
```

To run the phone app:

1. Select the `phone` run configuration.
2. Choose a phone emulator or connected Android phone.
3. Press the green Run button.

To run the watch app:

1. Select the `wear` run configuration.
2. Choose a Wear OS emulator or connected watch.
3. Press the green Run button.

The phone app requires location and activity-recognition permissions. The watch app requires activity-recognition permission.

---

# AI Feature-Addition Proof

## Which App

App 1: FitTrack

## Feature Added With AI Help

The AI-assisted feature addition was the accessibility-focused fitness dashboard and watch companion interface. This included large text mode, high contrast mode, screen-reader labels, and a simplified Wear OS layout with goal progress.

## Prompt Used

I asked Codex to help build App 1, FitTrack, with these requirements:

```text
App 1 — FitTrack

Requirements Covered:
Inclusivity
GPS
Accelerometer
Step Counter
Phone + Watch support

The user opens the app and can start a fitness session, track steps, track movement, track distance, view current location, and view progress toward a goal. The watch acts as a lightweight companion.
```

## AI-Generated Idea

Codex suggested creating a multi-module Android project with:

- A phone module using Jetpack Compose
- A Wear OS module using Wear Compose
- A shared module for common models and helper functions
- GPS tracking through `FusedLocationProviderClient`
- Step tracking through `TYPE_STEP_COUNTER`
- Movement detection through `TYPE_ACCELEROMETER`
- Accessibility settings for large text and high contrast

## Code Added

Important files added or updated:

- `phone/src/main/java/com/example/fittrack/phone/MainActivity.kt`
- `phone/src/main/java/com/example/fittrack/phone/ui/FitTrackApp.kt`
- `phone/src/main/java/com/example/fittrack/phone/sensors/SensorTracker.kt`
- `phone/src/main/java/com/example/fittrack/phone/location/LocationTracker.kt`
- `wear/src/main/java/com/example/fittrack/wear/MainActivity.kt`
- `wear/src/main/java/com/example/fittrack/wear/ui/WearFitTrackApp.kt`
- `shared/src/main/java/com/example/fittrack/shared/FitTrackModels.kt`

Summary of code added:

- Phone dashboard for steps, distance, calories, activity status, GPS, and goal progress
- Start Activity / Stop Activity workflow
- Local workout history storage
- Large text and high contrast settings
- Screen-reader content descriptions
- Wear OS companion screen with steps, activity status, and goal progress ring

## Screenshots To Include

Add screenshots here before submitting:

- Phone dashboard screen
- Phone settings screen showing large text or high contrast mode
- Phone activity tracking screen after pressing `Start Activity`
- Watch screen showing steps, activity, and goal progress

## Short Reflection

Using AI helped me organize the app into phone, watch, and shared modules. It also helped me add accessibility features that I might have forgotten, such as screen-reader labels, high contrast mode, large text mode, and large buttons. The AI helped turn the app idea into working Android code while still matching the assignment requirements.

---

# AI Bug-Fix Proof

## Bug Fixed With AI Help

The bug was that Android Studio could not compile or launch the project correctly after project files became mixed with another app. There were also Gradle and Wear OS launch issues.

## What Was Broken

Several problems happened while building and running the app:

- Android Studio reported a Gradle plugin error.
- The Gradle wrapper version was too old.
- The phone project was accidentally mixed with Photo Journal / SnapJournal code.
- The Wear OS app showed an error saying the activity did not exist.
- Android Studio tried to launch the watch app like a watch face instead of a normal Wear OS app.

Example error messages:

```text
Cannot add extension with name 'kotlin', as there is an extension already registered with that name.
```

```text
Minimum supported Gradle version is 9.4.1. Current version is 9.3.0.
```

```text
Activity class {com.example.fittrack.wear/com.example.fittrack.wear.MainActivity} does not exist
```

```text
Watch face package is not installed.
```

## Prompt To AI

I asked Codex for help by pasting the Android Studio error messages and asking it to fix the project. I also asked it to switch the code back to FitTrack after it became mixed with the Photo Journal project.

Example prompt:

```text
I think it switched the code with the photo journal. Can you switch it back?
```

Another prompt:

```text
Activity class {com.example.fittrack.wear/com.example.fittrack.wear.MainActivity} does not exist
```

## AI Suggested Fix

Codex suggested:

- Removing duplicate Kotlin plugin setup from Gradle files
- Updating the Gradle wrapper to version `9.4.1`
- Restoring the FitTrack `MainActivity`
- Removing SnapJournal / Photo Journal files from the FitTrack project
- Restoring the app name to `FitTrack`
- Making the Wear OS manifest explicitly point to `com.example.fittrack.wear.MainActivity`
- Selecting the `wear` run configuration instead of a watch face configuration

## Fix Made

The following fixes were made:

- Updated `gradle/wrapper/gradle-wrapper.properties` to use Gradle `9.4.1`
- Removed the unnecessary KSP, CameraX, and Room dependencies from the FitTrack phone module
- Removed Photo Journal files from the FitTrack project
- Restored FitTrack phone and watch app files
- Restored FitTrack permissions for GPS, step tracking, and activity recognition
- Updated the Wear OS manifest activity declaration

## Final Working Screenshot

Add screenshots here before submitting:

- Android Studio successfully syncing the project
- The FitTrack phone app running
- The FitTrack watch app running
- The Wear OS screen showing steps and goal progress

## Short Reflection

AI helped me understand the build errors and separate real code problems from Android Studio setup problems. The most important fix was restoring the FitTrack files after the project became mixed with another app. AI also helped identify that the watch launch error was caused by the run configuration or stale install, not because the Wear OS activity was missing from the source code.

## Steps To Submit This Proof

1. Pick the FitTrack accessibility/watch feature as the AI feature-addition example.
2. Save the prompt and AI response.
3. Add screenshots of the phone dashboard, settings screen, and watch screen.
4. Use the bug-fix section to explain the Gradle/project mix-up fixes.
5. Add screenshots of the error and final working app if available.
6. Export this README or copy it into a document.
7. Save it as a PDF.
8. Submit the PDF with the assignment materials.
