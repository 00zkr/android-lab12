# GPS Map Markers

GPS Map Markers is a compact Google Maps Android app that listens for location updates and moves a marker to the latest position. The project keeps the classic Maps Activity shape while adding a small status panel for readable emulator screenshots.

## Screenshots

<img width="300" alt="map-ready" src="https://github.com/user-attachments/assets/00e8c43c-5db7-4d68-a4f3-2b88ad1b742e" />
<img width="300" alt="demo-marker" src="https://github.com/user-attachments/assets/ddb969f0-cea2-4f69-b5c1-c2569e7c9994" />


## Overview

The app uses a `SupportMapFragment` with an `OnMapReadyCallback`. After location permission is available, it listens for network or GPS location updates, places a marker, and zooms the camera to the current position.

## Features

- Google Maps fragment inside a single activity
- Runtime location permission flow
- Network/GPS location update listener
- GPS-disabled alert dialog
- One moving marker for the current position
- Camera zoom to street-level detail
- Demo marker for a stable emulator view

## Tech Stack

- Java
- XML layouts
- AndroidX AppCompat
- Google Maps SDK for Android
- Android Location APIs

## App Screens

- **Map Ready**: shows the map surface and location status panel.
- **Demo Marker**: moves the marker to a fixed Casablanca coordinate and displays the zoom details.

## Project Structure

```text
app/
  src/main/
    java/com/example/lab12/
      MainActivity.java
    res/
      layout/activity_main.xml
      values/strings.xml
docs/
  screenshots/
```

## Implementation

`MainActivity` initializes the Google Map, requests location permission, listens for location updates through `LocationManager`, and updates a single marker instead of adding many markers. The camera animates to zoom level 15 whenever a position is shown.

## Build

```powershell
.\gradlew.bat assembleDebug
```
