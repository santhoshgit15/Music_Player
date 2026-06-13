# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Development Commands

- **Build the app**: `./gradlew assembleDebug`
- **Run unit tests**: `./gradlew testDebugUnitTest`
- **Run a single unit test**: `./gradlew testDebugUnitTest --tests "com.example.auramusic.ui.main.MainScreenViewModelTest.testName"`
- **Run instrumented tests**: `./gradlew connectedAndroidTest`
- **Lint the code**: `./gradlew lintDebug`
- **Run the app on a device/emulator**: `./gradlew installDebug && ./gradlew run` (or use Android Studio)
- **Clean the project**: `./gradlew clean`

## Code Architecture

The app follows a modern Android architecture with Jetpack Compose for UI, manual dependency injection (service locator pattern), and a repository pattern for data management.

### Key Layers

1. **Presentation Layer**: 
   - Located in `ui/` package
   - Uses Jetpack Compose for declarative UI
   - Screens are in `ui/screens/` (e.g., HomeScreen, PlayerScreen, LibraryScreen)
   - Components are reusable UI elements in `ui/components/` (e.g., PlaybackControlDeck, GlassCard)
   - ViewModels manage UI state and are in `ui/viewmodel/`

2. **Domain Layer**:
   - Not explicitly separated but implied through ViewModels and use cases
   - Business logic resides in ViewModels or repository interfaces

3. **Data Layer**:
   - Located in `data/` package
   - Repository implementations (`MusicRepository`, `DataRepository`)
   - Room database (`AuraDatabase.kt`, `Entities.kt`, `Daos.kt`)
   - Playback service (`MusicService.kt`, `PlaybackConnection.kt`)

### Navigation

- Uses Accompanist Navigation for Compose (`androidx.navigation3`)
- Navigation graph defined in `Navigation.kt`
- Main navigation host in `MainNavigation()` composable
- Screens are sealed objects in `NavigationKeys.kt`

### Dependency Injection

- Manual DI via `AuraContainer` (Hilt-like service locator)
- Container provided by `AuraApplication`
- ViewModels created with `AuraViewModelFactory`

### Theming

- Material3 theme defined in `theme/` package
- Color, typography, and shape definitions in `Color.kt`, `Type.kt`, `Theme.kt`

### Important Files

- `MainActivity.kt`: Entry point, sets up edge-to-edge and Compose content
- `AndroidManifest.xml`: Declares app components and permissions
- `build.gradle.kts`: Module-level build configuration (app/module)
- `settings.gradle.kts`: Project settings

### Common Tasks

- To understand UI structure: Start with `MainNavigation()` and navigate to screen files
- To modify playback: Look at `MusicService.kt` and `PlaybackConnection.kt`
- To add a new screen: 
  1. Add a sealed object in `NavigationKeys.kt`
  2. Create the screen composable in `ui/screens/`
  3. Add navigation entry in `Navigation.kt`
  4. Provide ViewModel if needed in `MainNavigation()`

### Testing

- Unit tests: `src/test/` (JUnit/Mockito)
- Instrumented tests: `src/androidTest/` (Espresso/Compose Testing)
- Test examples: `MainScreenViewModelTest.kt` and `MainScreenTest.kt`

## Notes

- The app uses Kotlin Coroutines for asynchronous operations
- Room database is used for local persistence (favorites, recent plays)
- Playback is handled by a foreground Service for continuous audio
- UI state is managed through ViewModels with StateFlow or LiveData (observeAsState in Compose)
