**Mobile Development 2025/26 Portfolio**
# API Description

Student ID: `24059454`

The application leverages a suite of modern Android APIs to provide a reliable and reactive user experience.
To ensure focus sessions are never interrupted, the app utilizes the Android Service API via a ForegroundService. By specifying FOREGROUND_SERVICE_TYPE_SPECIAL_USE (Android Developers, 2025; Google Play Console, 2026) (Android Developers, 2025; Google Play Console, 2026), the app explicitly communicates its requirement for continuous execution to the OS. This is paired with NotificationManager to provide a persistent "ongoing" notification, allowing users to track progress without leaving their current task.

For scheduling, the WorkManager (Android Developers, 2025) API is employed in the WorkManager (Android Developers, 2025)ReminderScheduler. This was chosen over AlarmManager (Android Developers, 2025) due to its ability to handle system-driven constraints and its guaranteed execution, ensuring that task reminders are delivered even if the app process is killed or the device is restarted.

Data management is handled through a tiered approach. The Room Persistence Library (Android Developers, 2026) provides a structured SQLite database for task storage, utilizing Flow to stream data updates directly to the UI. For lightweight configuration, Jetpack DataStore (Waiguru, 2021; Kodeco, 2021) manages user preferences. In MainActivity, runBlocking (JetBrains, 2026) is used strategically to retrieve theme settings from DataStore before the UI is drawn, preventing the "theme-flicker" common in asynchronous loading.

Finally, the UI is built with Jetpack Compose (Material 3). The implementation of enableEdgeToEdge() (Android Developers, 2025) and Dynamic Colour (Android Developers, 2026) (ref) ensures the app conforms to the latest Android 15 design guidelines. By combining these APIs within a Repository Pattern, the application maintains a strict separation of concerns, ensuring that the UI remains a pure reflection of the underlying data state stored in Room and DataStore.
