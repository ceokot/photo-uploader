# photo-uploader
Firebase Storage photo uploader

## Architectural Decisions & Trade-offs

This project follows a standard Android architecture pattern, incorporating modern Android development practices:

*   **Modularization**: The app is structured into distinct modules (e.g., `:app`, `:core:data`, `:core:domain`, `:feature:browse`) to separate concerns, improve maintainability, and enable potential future feature scaling.
*   **Clean Architecture Principles**: The project aims to follow Clean Architecture principles by separating concerns into layers:
    *   **Domain (`:core:domain`)**: Contains core business logic and use cases, independent of UI and data layers.
    *   **Data (`:core:data`)**: Implements repositories and data sources (local Room database, Firebase Storage).
    *   **Presentation (`:app`, `:feature:browse`)**: Handles UI (Jetpack Compose) and UI logic (ViewModels).
*   **Firebase Integration**: Firebase Storage is used for storing photos. Firebase Authentication is planned for user authentication.
*   **MVVM Pattern**: The Model-View-ViewModel (MVVM) pattern is employed in the presentation layers, with ViewModels managing UI-related data and business logic, interacting with use cases from the domain layer.
*   **UI Layer**: Jetpack Compose is used for building the user interface declaratively.
*   **ViewModel**: Android Architecture Components (ViewModel) are used to hold and manage UI-related data in a lifecycle-conscious way.
*   **Repository Pattern**: Implemented in the `:core:data` module to abstract data sources.
*   **Dependency Injection**: Koin is used for dependency injection, which simplifies managing dependencies, improves testability, and reduces boilerplate code.
*   **Local Persistence**: Room is used via the `:core:data` module for local database storage to persist upload information.
*   **Asynchronous Operations**: Kotlin Coroutines and Flow are used for managing background tasks and asynchronous data streams.
*   **Theming (`:core:theme`)**: A dedicated module for Jetpack Compose theming ensures UI consistency.

### Trade-offs:

*   **Initial Setup Complexity**: Introducing multiple modules, Koin, and Room adds initial setup complexity. However, this structure supports scalability and maintainability for larger projects.
*   **Learning Curve**: For developers unfamiliar with multi-module architecture, Clean Architecture principles, Jetpack Compose, Koin, or Room, there might be a steeper learning curve.
*   **Boilerplate (Koin)**: While Koin reduces DI boilerplate compared to manual injection, it might involve slightly more setup for module definitions than some other DI frameworks like Hilt (though Hilt has its own complexities with annotation processing).

## Module Structure

The project is organized into the following Gradle modules:

```
Photo-Uploader/
├── app/                  # Main application module (entry point, UI, navigation)
├── core/
│   ├── data/             # Data layer: repositories, DAOs, Room database, Firebase services
│   ├── domain/           # Domain layer: use cases, core business models/entities
│   └── theme/            # Shared Jetpack Compose theme
└── feature/
    └── browse/           # Feature module for browsing/displaying photos (example)
```

## How to Build and Run the App

1.  **Clone the Repository**:
    ```bash
    git clone git@github.com:ceokot/photo-uploader.git
    cd photo-uploader
    ```
2.  **Firebase Setup**:
    *   This project requires Firebase for photo storage (and planned authentication).
    *   Create a Firebase project at [https://console.firebase.google.com/](https://console.firebase.google.com/).
    *   In your Firebase project, register an Android app with the package name `xyz.okot.uploader` (or as per your `app/build.gradle.kts`).
    *   Download the `google-services.json` file from your Firebase project settings (Project Overview -> Project settings -> General, under "Your apps").
    *   Place the downloaded `google-services.json` file in the `app/` directory of this project.
3.  **Open in Android Studio**:
    *   Open the cloned project in Android Studio (latest stable version recommended).
4.  **Sync Gradle**:
    *   Android Studio should automatically sync Gradle files. If not, click on "Sync Project with Gradle Files" (often represented by an elephant icon with a sync arrow in the toolbar).
5.  **Build the App**:
    *   From the menu bar, select **Build -> Make Project**.
    *   Alternatively, you can run a specific build variant (e.g., `debug`) from the "Build Variants" tool window.
6.  **Run the App**:
    *   Select an emulator or connect a physical Android device.
    *   Click the **Run \'app\'** button (green play icon) in the toolbar, or select **Run -> Run \'app\'** from the menu.

### Building from Command Line:

*   To run unit tests (e.g., for debug):
    ```bash
    ./gradlew testDebugUnitTest
    ```
*   To run instrumented tests (e.g., for debug):
    ```bash
    ./gradlew connectedDebugAndroidTest
    ```
*   To build an APK (e.g., for debug):
    ```bash
    ./gradlew :app:assembleDebug
    ```
*   To install on a connected device/emulator (e.g., debug variant):
    ```bash
    ./gradlew :app:installDebug
    ```
The APKs will be located in `app/build/outputs/apk/`.
