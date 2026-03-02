**Mobile Development 2025/26 Portfolio**
# Requirements

Student ID: `C24059454`

Functional Requirements
•	FR1: User Authentication & Activity Tracking The system must provide a secure login mechanism. Upon authentication, the application shall load user-specific orders to ensure precise tracking of employee activity and performance.
•	FR2: Order Management & Synchronization The application must display a real-time list of orders assigned by administrators to specific employees, ensuring data consistency across all user sessions.
•	FR3: Automated Notifications The system shall trigger push notifications to inform employees of critical order updates, including deletions, status completions, or administrative modifications.
•	FR4: Map Integration & Geospatial Navigation The application must integrate the Google Maps API to provide interactive "Map Views," enabling users to navigate to job sites directly within the interface.
•	FR5: Context-Aware Navigation The UI must utilize a Bottom Navigation Bar with labels dynamically generated based on the view state. The interface must adapt contextually; for instance, the Map View must display an overlay containing task-specific metadata (e.g., customer name, service address, and job details).
________________________________________
Non-Functional Requirements
NFRs define the system's operational constraints and quality attributes.
•	NFR1: UI/UX Standards The user interface must strictly adhere to Google’s Material 3 (Material Design) guidelines to ensure a modern, consistent, and accessible user experience.
•	NFR2: Performance & Latency The application must exhibit high responsiveness, with all views, transitions, and data states loading within a maximum threshold of 2 seconds.
•	NFR3: Scalability & Architecture The system must employ a Layered Software Architecture (e.g., Clean Architecture or MVVM) to ensure separation of concerns, allowing the system to scale without compromising structural integrity.
•	NFR4: Maintainability & Documentation To facilitate seamless handovers and collaborative development, all methods and classes must include comprehensive Docstrings and technical documentation.
•	NFR5: Role-Based Access Control (RBAC) The system must enforce strict role-based permissions. The interface and available features (menus, actions, and data visibility) must dynamically adjust or be restricted based on whether the authenticated user is an Admin or an Employee
