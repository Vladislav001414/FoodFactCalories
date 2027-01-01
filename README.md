# FoodFactCalories

An Android app for tracking calories, macronutrients and water intake, built with Kotlin and Jetpack Compose.

## Screenshots

| Diary | Food library | Barcode scanner | Water | Profile |
|---|---|---|---|---|
| <img src="docs/screenshots/diary.png" width="180"> | <img src="docs/screenshots/food.png" width="180"> | <img src="docs/screenshots/scanner.png" width="180"> | <img src="docs/screenshots/water.png" width="180"> | <img src="docs/screenshots/profile.png" width="180"> |
-->

## Features

- **Food diary** grouped by meal (breakfast, lunch, dinner, snacks), with daily calorie and macro progress and a date picker
- **Food library** with local caching and online ingredient search via the Spoonacular API
- **Barcode scanner** (CameraX + ML Kit) that looks up products in Open Food Facts, from the camera or a gallery image
- **Portion editor** that recalculates calories and macros for the chosen weight
- **Water tracking** with a daily target and periodic reminders (WorkManager)
- **Custom goals** for calories, protein, fat, carbohydrates and water
- **Settings:** light, dark or system theme, metric or imperial units, and 15 languages

## Tech stack

| Area | Libraries |
|---|---|
| Language | Kotlin, Coroutines, Flow |
| UI | Jetpack Compose, Material 3, Navigation Compose, Coil |
| Dependency injection | Hilt |
| Local storage | Room 3, Preferences DataStore |
| Networking | Retrofit, OkHttp, Gson |
| Camera and scanning | CameraX, ML Kit Barcode Scanning |
| Background work | WorkManager |
| Testing | JUnit, MockK, kotlinx-coroutines-test |

## Architecture

The app follows MVVM with three layers:

```
presentation/   Compose screens, ViewModels, UI state
domain/         Models, repository interfaces, use cases
data/           Room, DataStore, Retrofit, mappers, repository implementations
di/             Hilt modules
```

ViewModels expose UI state as `StateFlow` and depend on repository interfaces. Fetched data, such as product details and scanned items, is cached in Room.

## Getting started

### Requirements

- A recent Android Studio version that supports Android Gradle Plugin 9.5
- Android SDK 37
- A device or emulator running Android 11 (API 30) or newer
- A [Spoonacular API key](https://spoonacular.com/food-api) for the food library

### Setup

1. Clone the repository:
   ```bash
   git clone https://github.com/Vladislav001414/FoodFactCalories.git
   ```
2. Open the project in Android Studio.
3. Add your key to `local.properties` in the project root:
   ```properties
   SPOONACULAR_API_KEY=your_key_here
   ```
4. Sync Gradle and run the `app` configuration.

Without a key, the Spoonacular food library and search will not work. Barcode lookup uses Open Food Facts and needs no key.

### Tests

```bash
./gradlew testDebugUnitTest
```

## Known limitations and roadmap

- [ ] Calculate daily targets from age, height, weight, activity level and goal (they are currently entered manually)
- [ ] Replace destructive database migration with proper Room migrations
- [ ] Extend unit tests to use cases, unit conversion and ViewModels
- [ ] Improve error states for offline first launch and the profile screen

## Data sources

- [Spoonacular API](https://spoonacular.com/food-api)
- [Open Food Facts](https://world.openfoodfacts.org/) (data available under the Open Database License)
