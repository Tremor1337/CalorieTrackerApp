# Calorie Tracker App

Calorie Tracker App is an Android application that identifies food from a camera or gallery image, looks up nutrition data through USDA FoodData Central, and saves calorie entries in an on-device history.

Food recognition runs locally with a bundled LiteRT model. Nutrition results are stored with Room so previous entries remain available for review, editing, and deletion.

## Features

- Capture a food photo with the device camera
- Select an existing image from the gallery
- On-device food classification with a bundled LiteRT model
- Calorie and nutrient lookup through the USDA FoodData Central API
- Local food history backed by Room
- Edit or delete saved food entries
- Persistent scan state with ViewModel and LiveData
- Light and dark theme support
- Navigation drawer and bottom navigation interface

## How It Works

1. The user captures or selects a food image.
2. The image is resized and classified locally using `food_model.tflite`.
3. The detected label is sent to USDA FoodData Central.
4. The app displays calories, serving information, and available nutrient details.
5. The result is saved locally and can be managed from the history screen.

## Requirements

- Android Studio
- JDK 11 or newer
- Android SDK 35
- Minimum supported Android version: Android 7.0 (API 24)
- A USDA FoodData Central API key

## API Key Setup

Create a free API key through the [USDA FoodData Central API guide](https://fdc.nal.usda.gov/api-guide.html), then use either of these options:

1. Add the key to the root `local.properties` file:

   ```properties
   USDA_API_KEY=your_api_key_here
   ```

2. Set an environment variable named `USDA_API_KEY` before building.

`local.properties` is ignored by Git and must never be committed. The key is injected into `BuildConfig` during the build.

## Getting Started

```bash
git clone https://github.com/Tremor1337/CalorieTrackerApp.git
cd CalorieTrackerApp
```

Open the project in Android Studio, add the USDA API key as described above, allow Gradle to sync, and run the `app` configuration on an emulator or Android device.

Camera access is optional until the camera scanning feature is used. Gallery scanning can be used without a device camera.

## Build and Test

On Windows:

```powershell
.\gradlew.bat build
.\gradlew.bat test
```

On macOS or Linux:

```bash
./gradlew build
./gradlew test
```

## Project Structure

```text
app/src/main/
├── assets/                    LiteRT model and food label map
├── java/.../                  Activities, fragments, API client, and ML processing
├── java/.../data/             Room entities, database, and persistence helper
├── res/layout/                Application screens and dialogs
├── res/menu/                  Drawer and bottom navigation menus
└── res/xml/                   FileProvider and backup configuration
```

## Technology

- Kotlin
- Android Views and XML layouts
- Google LiteRT
- Google ML Kit Text Recognition
- USDA FoodData Central API
- OkHttp and Retrofit
- Room Database
- ViewModel, LiveData, and Kotlin Coroutines
- Material Components

## Privacy Notes

- Food classification is performed on the device.
- Detected food names are sent to USDA FoodData Central for nutrition lookup.
- Scan history is stored locally in the app database.

## License

No license has been specified. All rights are reserved by the repository owner.
