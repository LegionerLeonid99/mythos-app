**Mobile Development 2025/26 Portfolio**
# Retrospective

Student ID: `24059454`

What I set out to build: My goal was to create a unified productivity tool that bridges the gap between task planning and execution for users with attention difficulties. I aimed to build a reliable Pomodoro timer integrated directly into a Room-backed task manager.
What went well and why: The core integration of the ForegroundService with the Compose UI was a success. By utilising a persistent notification, I ensured the focus session remained a high-priority system task, meeting my goal of background reliability.
What went badly or changed: Initially, I struggled with "theme flickering" during startup. I pivoted by using runBlocking (JetBrains, 2026) in MainActivity to fetch ThemePreferences before setContent. While effective for UI consistency, I recognise this blocks the main thread and isn't ideal for long-term scalability.
What I would do differently: If restarting, I would implement a proper Dependency Injection framework like Hilt (Dagger, 2024). My manual DI in MainActivity is becoming a "God Object" that is difficult to unit test. I would also define my data models more rigidly before building the UI to avoid state-handling bugs.
What I would add with more time: I would implement detailed focus analytics using Room to help users visualise their productivity trends over time.
