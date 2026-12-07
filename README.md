# Smart Queue

Native Android Studio project for the Smart Queue UI preview. It uses Kotlin, XML, ViewBinding, Material Components and Jetpack Navigation. The application ID is `com.example.smartqueue`.

## Open and run

1. Extract the ZIP and open the **SmartQueue** folder containing `settings.gradle` in Android Studio Ladybug (2024.2.1) or newer.
2. Let Gradle sync using an internet connection. Use Android Studio’s embedded Gradle JDK (17 or newer) and install Android SDK Platform 34 if prompted.
3. Select the **app** run configuration and click **Run** with an emulator or Android device on API 24 or newer.

For a command-line debug build, run `gradlew.bat :app:assembleDebug` on Windows or `./gradlew :app:assembleDebug` on macOS or Linux. The Gradle wrapper is included.

## Explore the preview

- **Customer** — tap **Open customer preview** or sign in using `user@example.com` / `sample123`. Browse services, get a sample token and view or cancel it. Registration validates the form and opens an in-memory preview profile. Use made-up details.
- **Staff** — tap **Open staff preview**. In General Enquiry, the first sample token is already called. Complete, skip or cancel it to enable **Call next**.

The queues and accounts are simulated on the device and reset on sign-out or process restart. This build uses no Firebase configuration. Real authentication, server-issued tokens, cross-device updates and staff authorization require a backend.
