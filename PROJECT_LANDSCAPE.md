# Project Landscape — Calendar App

> **Common Rules:** Always follow `.agents/rules/PROJECT_COMMON_RULES.md` (auto-synced from `4. Apps/PROJECT_COMMON_RULES.md`). This file holds **only Calendar App–specific** rules, architecture map, and branding.

---

## 1. App Identity
| Field | Value |
| :--- | :--- |
| **App Name** | Calendar App |
| **Package / Application ID** | `in.wizhy.calendar` |
| **GitHub Repository** | `https://github.com/wizhy-studio/Calendar-App` |
| **Active Branch** | `main` |
| **Version / SDKs** | `1.0.0` • `minSdk = 26`, `compileSdk = 36`, `targetSdk = 36` |
| **Status** | In Progress |

---

## 2. App-Specific Rules & Branding
- **Calendar Sync & Privacy:** Follow `docs/PERMISSIONS_AND_PRIVACY.md` and `docs/CALENDAR_SYNC_DESIGN.md`; request minimal calendar/notification permissions only when needed.
- **Recurrence & Reminders:** Handle timezone/DST and recurring events carefully per `docs/RECURRENCE_AND_REMINDERS.md`.
- **Launcher Icon / Logo:** Follows the global WebP 12-asset rule in `PROJECT_COMMON_RULES.md`. Keep app-specific branding in `docs/DESIGN_SYSTEM.md`.

---

## 3. Repository & Package Map
Source root: `app/src/main/kotlin/in/wizhy/calendar/`

| Package | Responsibility |
| :--- | :--- |
| `data/` | Local storage, DAOs, calendar repositories |
| `domain/` | Event models, recurrence & scheduling logic |
| `ics/` | `.ics` calendar import/export |
| `reminder/` | Notification scheduling & alarms |
| `ui/` | Compose screens, views, theme |
| `viewmodel/` | Screen ViewModels & UI state |
| `widget/` | Home screen calendar widget |

---

## 4. Build & Test Commands
```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
```

---

## 5. Docs Pointer
- **Change History:** `docs/CHANGELOG.md` (read top entries first)
- **Deep Docs (read only when needed):** `README.md`, `docs/ARCHITECTURE.md`, `docs/DATA_MODEL.md`, `docs/DESIGN_SYSTEM.md`, `docs/FEATURE_SCOPE.md`, `docs/CALENDAR_SYNC_DESIGN.md`, `docs/RECURRENCE_AND_REMINDERS.md`, `docs/PRD.md`, `docs/TEST_PLAN.md`, `docs/QA_REPORT.md`, `docs/RELEASE_CHECKLIST.md`, `docs/GOOGLE_PLAY_PREPARATION.md`, `docs/KNOWN_ISSUES.md`
