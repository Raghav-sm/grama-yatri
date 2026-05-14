# Grama-Yatri (Bus Tracker) - Project Report

## 1. Project Overview
**Grama-Yatri** is an Android-based crowdsourced transit tracking and community reporting application. It is designed to bridge the gap in public transit visibility by empowering users to share real-time updates, track bus routes, and receive live transit alerts. The platform relies heavily on community-driven data to provide accurate and dynamic transit information to all commuters.

## 2. Technology Stack
The application is built using modern Android development practices and technologies:

### Core Platform & Language
*   **Platform:** Android (Min SDK 24, Target SDK 35)
*   **Programming Language:** Kotlin (JVM Target 17)
*   **Architecture Pattern:** MVVM (Model-View-ViewModel) for a robust and testable codebase.

### User Interface (UI)
*   **UI Toolkit:** Jetpack Compose (BOM 2024.09.00) for building native UI using a declarative approach.
*   **Design System:** Material Design 3 for dynamic, modern, and accessible design components.
*   **Typography:** Google Fonts integration.

### Libraries & Frameworks
*   **Navigation:** Jetpack Navigation Compose for seamless in-app screen transitions.
*   **Asynchronous Programming:** Kotlin Coroutines for handling background tasks and reactive data streams safely.
*   **Backend & Cloud Services:** Firebase Realtime Database for live syncing of community feeds, alerts, and pings.
*   **Local Storage:** Jetpack DataStore (Preferences) for lightweight, asynchronous offline data persistence (e.g., saving user preferences and usernames).

## 3. Key Features Implemented

The application is divided into several interconnected modules focused on crowdsourcing and transit visualization:

### 1. Route Discovery & Details (`RouteListScreen`, `RouteDetailScreen`)
*   Provides a structured view of all available transit routes.
*   Users can dive into specific routes to view the sequence of stops and general transit schedules.

### 2. Real-time Community Feed (`CommunityFeedScreen`)
*   A dynamic, real-time dashboard that serves as the central hub for live transit reports.
*   Aggregates data submitted by users across the network to provide a live snapshot of the transit system's current status.

### 3. Interactive Ping Module (`PingScreen`)
*   Enables crowdsourced tracking by allowing users to "ping" updates.
*   Features diverse status options (e.g., bus spotted, delayed, crowded) and a custom message input field for specific user updates.

### 4. Stop Timeline Visualization (`StopTimelineCard`)
*   Offers a visual representation of bus stops along a route.
*   Helps users easily track the progression of a bus and estimate arrival times based on community reports.

### 5. Live Reporting System (`ReportBusBottomSheet`)
*   A streamlined interface (using a bottom sheet) for users to quickly submit live bus status reports without interrupting their current workflow.

### 6. Transit Alerts Management (`AlertsScreen`)
*   Displays critical transit alerts to users.
*   Includes administrative functionalities, such as a "Clear All" alert feature, to manage database cleanup and keep the alert feed relevant.

### 7. Multilingual Accessibility
*   In-app language toggle supporting English and Kannada.
*   Implemented using `AppCompatDelegate` and Compose `stringResource` localization to ensure the app is accessible to a broader, localized user base.
