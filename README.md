# WhereIt

WhereIt is an Android app for capturing things you want to remember and *where* they are. Snap a photo or record a short video, add a description, tag the location, and optionally set a due date. Everything is saved to a personal library tied to your account.

Built by **Group 6** for a mobile applications course.

## Features

- **Account sign-in**: email and password sign-up/login via Firebase Authentication.
- **Photo and video capture**: in-app camera built on CameraX, with a Photo/Video mode switch and a recording timer.
- **Item library**: scrollable "My Items" list with thumbnails, description, saved time, location, and due date.
- **Pin items**: pin important items so they sort to the top of the library.
- **Edit and delete**: tap an item to edit it, or delete it from the list.
- **Location tagging**:
    - Use your current GPS location, or type an address.
    - Addresses are resolved through OpenStreetMap Nominatim, with the Android Geocoder as a fallback.
    - Pick or adjust the location on an embedded Google Map.
- **Voice input**: speak the description instead of typing it.
- **Due dates**: choose a date, with an optional time of day.
- **Light/Dark theme**: toggle in-app; the choice is remembered between launches.
- **Smart start screen**: new users open straight to the camera, returning users open to their library.

## Tech Stack

| Area | Technology |
|------|------------|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Local storage | Room (SQLite), database file `whereit.db` |
| Auth | Firebase Authentication (Firebase BoM) |
| Camera | CameraX (core, camera2, lifecycle, video, view) |
| Maps and location | Google Maps SDK, Fused Location (Play Services) |
| Images | Coil 3 |
| Async | Kotlin Coroutines and Flow |
| Build | Gradle (Kotlin DSL), version catalog, KSP |

**Android config:** `minSdk 24`, `targetSdk 37`, `compileSdk 37`, Java 11, application ID `com.group6.whereit`.

## Project Structure

```
app/src/main/java/com/group6/whereit/
├── MainActivity.kt          # Entry point, navigation between auth / camera / library
├── AuthScreen.kt            # Sign up and log in
├── ItemsListScreen.kt       # "My Items" library
├── ItemCreationScreen.kt    # Description, location, due date, save
├── EditItemActivity.kt      # Edit an existing item
├── ItemMap.kt               # Google Map location picker
├── LocationService.kt       # GPS, geocoding, reverse geocoding
├── camera/
│   ├── CameraFlow.kt        # Capture -> create-item flow
│   └── CameraScreen.kt      # CameraX photo and video capture
├── data/
│   ├── SpotItem.kt          # Room entity
│   ├── SpotItemDao.kt       # Queries
│   ├── SpotRepository.kt    # Data access layer
│   ├── WhereItDatabase.kt   # Room database
│   └── DueDate.kt           # Date/time helpers
└── ui/                      # Theme, colors, typography
```

## Getting Started

### Prerequisites

- [Android Studio](https://developer.android.com/studio) (a recent version that supports AGP 9.x)
- JDK 11 or newer
- An Android device or emulator running Android 7.0 (API 24) or higher
- A Google Maps API key

### Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/noto-21/mobappsproject.git
   cd mobappsproject
   ```

2. **Add your Google Maps API key.** Create a `local.properties` file in the project root (it is git-ignored) and add:
   ```properties
   MAPS_API_KEY=your_google_maps_api_key
   ```
   The key is injected into the manifest at build time. Without it the app builds, but the map will not load.

3. **Firebase.** The project includes a `google-services.json` for the `com.group6.whereit` app. To use your own Firebase project, replace `app/google-services.json` with the file from your Firebase console and enable **Email/Password** sign-in under Authentication.

4. **Build and run.** Open the project in Android Studio, let Gradle sync, then run the `app` configuration. Or from the command line:
   ```bash
   ./gradlew installDebug
   ```

### Permissions

The app requests the following at runtime:

| Permission | Used for |
|------------|----------|
| Camera | Photo and video capture |
| Microphone | Video audio |
| Fine / coarse location | Tagging items with your location |
| Internet | Firebase Auth, Maps, address lookup |

## Data and Privacy

Photos, videos, and item details are stored **locally on the device** in a Room database. Firebase is used only for authentication. Items are scoped to the signed-in user's ID.
