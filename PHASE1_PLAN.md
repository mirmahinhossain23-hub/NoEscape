# NO ESCAPE — ENGINEERING BLUEPRINT & ARCHITECTURE (PHASE 1)

> "Escape your distractions, not your goals."

This document establishes the official engineering architecture and project planning blueprint for **No Escape** — the premium, high-integrity productivity and focus locker for Android. Adhering to the highest industry standards, this blueprint designs the application's native Android implementation using **Kotlin**, **Jetpack Compose**, **Room Database**, and **Firebase** integrations.

---

## 1. PROJECT PLANNING & ROADMAP

The development of **No Escape** is divided into 14 sequential phases. Each phase builds a compile-safe, production-ready layer of the application.

```
[Phase 1: Architecture] ──> [Phase 2: Project Setup] ──> [Phase 3: Auth]
         │
         ▼
[Phase 4: Dashboard] ─────> [Phase 5: Focus Engine] ───> [Phase 6: Guardian]
         │
         ▼
[Phase 7: Web Filter] ────> [Phase 8: App Blocker] ────> [Phase 9: Push Notifications]
         │
         ▼
[Phase 10: Stats/Reports] ─> [Phase 11: Settings] ─────> [Phase 12: Optimization]
         │
         ▼
[Phase 13: QA & Testing] ──> [Phase 14: Deployment]
```

---

## 2. SYSTEM ARCHITECTURE

No Escape utilizes **Clean Architecture** combined with the **Model-View-ViewModel (MVVM)** pattern. It is structured to ensure strict separation of concerns, high testability, and scalability.

```
┌─────────────────────────────────────────────────────────┐
│                    Presentation Layer                   │
│  (Jetpack Compose Screens, ViewModels, StateFlow, Theme)│
└────────────────────────────┬────────────────────────────┘
                             │ Uses
                             ▼
┌─────────────────────────────────────────────────────────┐
│                      Domain Layer                       │
│    (Models, UseCases, Repository Interfaces, Rule Engine) │
└────────────────────────────▲────────────────────────────┘
                             │ Implements
                             ▼
┌─────────────────────────────────────────────────────────┐
│                       Data Layer                        │
│ (Room DB, DAOs, SharedPreferences, Firebase Auth & API)  │
└─────────────────────────────────────────────────────────┘
```

### Feature-First Folder Structure
To align with the user's architectural guidelines and scale cleanly, all source files are structured feature-first under `com.example`:

```
com.example/
│
├── core/                           # Shared architectural components and utilities
│   ├── theme/                      # Cosmic Slate Theme (Colors, Type, Theme, Shapes)
│   ├── database/                   # Room AppDatabase instance & migrations
│   ├── network/                    # Retrofit and Firebase client configurations
│   └── util/                       # Extension functions, security cryptors, date formatters
│
├── data/                           # Shared Data Sources & Repository Implementations
│   ├── model/                      # Direct data transfer objects and database entities
│   └── repository/                 # Implementations of Domain repositories
│
├── domain/                         # Business logic models & repository abstractions
│   ├── model/                      # Platform-agnostic domain models (FocusSession, Token)
│   └── repository/                 # Interfaces defining data contracts
│
└── features/                       # Modular business features (Vertical Slices)
    ├── auth/                       # Sign-In, Onboarding, and Guard Setup
    ├── dashboard/                  # Productivity central, Quick Block toggles, and Active state
    ├── focus/                      # Countdown Engine, Canvas graphics, and lock overlays
    ├── guardian/                   # Token requests, authorization forms, and cryptographic checks
    ├── blocking/                   # App list search, accessibility monitor, and DNS setup
    └── analytics/                  # Historical session logs and beautiful custom bar charts
```

---

## 3. DATABASE SCHEMA (ROOM PERSISTENCE)

We persist all local configurations, session logs, task lists, and blocked targets in a relational SQLite DB using Room. 

```
┌─────────────────┐         ┌───────────────┐         ┌───────────────────┐
│  FocusSession   │◄────────│     Task      │         │  GuardianRequest  │
├─────────────────┤         ├───────────────┤         ├───────────────────┤
│ PK id: String   │         │ PK id: String │         │ PK id: String     │
│ startTime: Long │         │ title: String │         │ reason: String    │
│ endTime: Long   │         │ isDone: Bool  │         │ targetApp: String │
│ duration: Int   │         │ session: Str  │         │ duration: Int     │
│ completed: Bool │         └───────────────┘         │ token: String     │
│ type: String    │                                   │ status: String    │
│ notes: String   │                                   └───────────────────┘
└─────────────────┘
         ▲
         │ Linked to logs
┌────────┴────────┐         ┌─────────────────┐         ┌───────────────────┐
│   BlockedApp    │         │ BlockedWebsite  │         │   SessionLog      │
├─────────────────┤         ├─────────────────┤         ├───────────────────┤
│ PK packName:Str │         │ PK domain: Str  │         │ PK id: String     │
│ appName: String │         │ isAdult: Bool   │         │ session_id: Str   │
│ isBlocked: Bool │         │ dateAdded: Long │         │ event: String     │
└─────────────────┘         └─────────────────┘         │ timestamp: Long   │
                                                        └───────────────────┘
```

---

## 4. NAVIGATION FLOW

The application navigates securely via type-safe Compose Navigation paths:

```
                  ┌──────────────────────┐
                  │     Splash Screen    │
                  └──────────┬───────────┘
                             │
                     Auth State Verified?
                   ┌─────────┴─────────┐
                No │               Yes │
                   ▼                   ▼
        ┌──────────────────┐   ┌──────────────────────┐
        │  Auth/Onboard    │   │  Main Dashboard      │
        └────────┬─────────┘   └───────┬──────┬───────┘
                 │                     │      │
                 └────── Login Success ┘      ├────────► Focus Active?
                                              │               │
                                              │            Yes│
                                              │               ▼
                                              │      ┌──────────────────┐
                                              │      │ Focus Screen     │
                                              │      └────────┬─────────┘
                                              │               │ Bypass?
                                              │               ▼
                                              │      ┌──────────────────┐
                                              │      │ Guardian Portal  │
                                              │      └──────────────────┘
                                              ├────────► Block Settings
                                              ├────────► Analytics Dashboard
                                              └────────► General Configuration
```

---

## 5. PLATFORM ARCHITECTURE & LOCK MECHANISMS

Operating systems impose strict process isolations. No Escape uses highly creative and robust native Android services to enforce locks without misleading the user:

1. **Accessibility Service (`NoEscapeAccessibilityService`)**:
   - Monitors the currently active foreground window (`AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED`).
   - If the foreground package belongs to a blocked package on our active focus list, the service intercepts the event and immediately launches an elegant, fullscreen "LOCKED" Compose Overlay.
2. **Foreground Service (`FocusSessionService`)**:
   - Spawns a persistent, non-dismissible notification.
   - Holds a **WakeLock** and maintains the countdown timer in memory even when the app is in the background or the screen is turned off.
3. **Adult Content Filtering**:
   - Configures local routing or integrates custom private DNS hosts to reject adult category domains dynamically.

---

## 6. GUARDIAN UNLOCK SYSTEM

The signature feature of No Escape. To prevent impulsive unlocks during a focus session:
- **Challenge Entry**: The user must submit a formal bypass request explaining the emergency (Reason, Requested Target, Bypass Duration).
- **Cryptographic Authorization**:
  - The request is synced with Firebase (or handled locally under strong rules if offline).
  - A secure cryptographic signature (`HMAC-SHA256`) is generated, incorporating `userId`, `deviceId`, `timestamp`, `allowedPackage`, and `expirationMinutes`.
  - The signature is hashed into an elegant 8-character token (e.g., `NE-78F2-A931`).
  - This token must be entered by the user (or authorized by their designated "Guardian") to permit a temporary bypass window.
- **Audit Logs**: Every bypass request, entry, and session interruption is locked in SQLite and synced with Cloud Firestore.

---

## 7. VISUAL DESIGN DIRECTION (COSMIC OBSIDIAN)

Inspired by professional productivity tools like Linear, Arc, and Windows 11, the app uses a dark, atmospheric, hyper-premium visual style:
- **Background**: Deep obsidian black (`#09090B`) with subtle radial blue-to-indigo atmospheric glows.
- **Primary Accents**: High-vibrancy electric cyan (`#06B6D4`) paired with rich emerald teal (`#10B981`) for focus progress, and a hot crimson/orange (`#EF4444`) for locking alerts.
- **Glassmorphic Cards**: Semitransparent card containers styled with delicate borders (`#1E293B`) and slight blur overlays.
- **Fluid Micro-Animations**: Sine-wave breathing loops, smooth radial timer progress sweeps, and state changes transitioning using spring dynamics.
- **Typography**: Clean display sans-serif headings paired with monospace fonts for countdown timers and stats.

---

## 8. DEPLOYMENT & INTEGRATION STRATEGY

- **Local Persistence First**: The app is completely functional offline using Room database to log sessions, meaning the blocker works under any cellular disconnect.
- **Cloud Sync second**: When network is detected, Room entries automatically synchronize with Firebase Firestore.
- **CI/CD Validation**: Complete local JVM test coverage with Robolectric to verify blocking triggers and state machine progression before compiling distribution APKs.
