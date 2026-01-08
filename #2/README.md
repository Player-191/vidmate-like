# Anti-Gravity Video Downloader 🚀

A modern, multi-module Android application for downloading videos, built with Jetpack Compose, Hilt, and Room.

## 🛠️ Setup & Build

### Prerequisites
- **Android Studio**: Iguana (2023.2.1) or newer
- **JDK**: Version 17
- **Android SDK**: API level 24 (Min) to 34 (Target)

### Getting Started

1. **Open Project**
   - Open Android Studio
   - Select **Open** and choose the `Anti-Gravity/#2` directory
   - Wait for Gradle Sync to complete (this will download the Gradle wrapper)

2. **Configure API Keys**
   The app uses Pexels and Pixabay APIs for video discovery. You need to add your own API keys.
   
   - Open `data/src/main/java/com/antigravity/data/di/RepositoryModule.kt`
   - Locate the `ApiKeyModule` object
   - Replace the empty strings with your keys:
     ```kotlin
     @Provides
     @Named("pexels_api_key")
     fun providePexelsApiKey(): String = "YOUR_MM_Key"

     @Named("pixabay_api_key")
     fun providePixabayApiKey(): String = "YOUR_MM_Key"
     ```
   - *Note: In a production app, these should be in `local.properties` or `secure.properties`*

3. **Run the App**
   - Connect an Android device or start an Emulator
   - Click the green **Run** ▶️ button in Android Studio

## 📱 Features

- **Home Feed**: Infinite scroll of trending videos
- **Smart Download**: Auto-detects URLs from clipboard
- **Player**: Built-in ExoPlayer with quality selection
- **Shorts**: Vertical full-screen video experience
- **Offline Library**: Manage downloaded videos and music
- **Stats & Streaks**: Track your daily activity

## 🏗️ Architecture

The app follows **Clean Architecture** with **MVVM**:

- `:app` - Main entry point and navigation
- `:core` - Shared components (UI, Database, Network)
- `:domain` - Use cases and business logic
- `:data` - Repository implementations
- `:feature` - Standalone feature modules (Feed, Player, Browser, etc.)

## ⚠️ Troubleshooting

- **"Gradle wrapper not found"**: This is expected for a freshly generated project. Opening in Android Studio will automatically generate it.
- **"API Key missing"**: Ensure you've added keys in `RepositoryModule.kt`.
- **"SDK location not found"**: Create a `local.properties` file in the root with `sdk.dir=PATH_TO_SDK`.
