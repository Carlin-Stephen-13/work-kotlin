# FocusMode — Behaviour Intervention Focus Mode App
### Complete Android Native App in Kotlin

---

## 📁 Project Structure

```
FocusMode/
├── app/
│   └── src/main/
│       ├── kotlin/com/focusmode/
│       │   ├── manager/
│       │   │   ├── FocusSessionManager.kt    ← Session state (SharedPrefs)
│       │   │   ├── FocusTimerManager.kt       ← Countdown timer logic
│       │   │   ├── AppSelectionManager.kt     ← Fetches installed apps
│       │   │   └── UsageMonitor.kt            ← UsageStatsManager wrapper
│       │   ├── service/
│       │   │   ├── FocusForegroundService.kt  ← Persistent session service
│       │   │   └── FocusAccessibilityService.kt ← App switch detection
│       │   ├── ui/
│       │   │   ├── MainActivity.kt            ← Home dashboard
│       │   │   ├── FocusConfigurationActivity.kt ← Duration + app picker
│       │   │   ├── AppSelectionActivity.kt    ← Searchable app list
│       │   │   └── BlockOverlayActivity.kt    ← Blocking screen
│       │   └── receiver/
│       │       └── BootReceiver.kt            ← Restore after reboot
│       ├── res/
│       │   ├── layout/        ← All XML layouts
│       │   ├── values/        ← Colors, strings, themes
│       │   ├── drawable/      ← Vector icons
│       │   ├── menu/          ← Bottom nav menu
│       │   └── xml/           ← Accessibility service config
│       └── AndroidManifest.xml
└── build.gradle (project + app)
```

---

## ⚙️ Setup Instructions

### Prerequisites
- **Android Studio** Hedgehog (2023.1.1) or newer
- **Android SDK** API 26+ (minSdk 26, targetSdk 34)
- **Kotlin** 1.9.x
- **Gradle** 8.2+

### Step 1: Open Project
1. Open Android Studio
2. Select **File → Open**
3. Navigate to the `FocusMode/` folder
4. Click **OK**

### Step 2: Sync Gradle
- Android Studio will auto-sync. If not: **File → Sync Project with Gradle Files**

### Step 3: Build APK
```
Build → Build Bundle(s) / APK(s) → Build APK(s)
```
Output: `app/build/outputs/apk/debug/app-debug.apk`

Or via command line:
```bash
cd FocusMode
./gradlew assembleDebug
```

---

## 📱 First-Run Permissions Setup

The app requires **3 special permissions** that must be granted manually the first time:

### 1. Accessibility Service (REQUIRED for app detection)
> Settings → Accessibility → Installed Services → FocusMode Blocker → Enable

### 2. Usage Access (REQUIRED for foreground app monitoring)
> Settings → Apps → Special App Access → Usage Access → FocusMode → Allow

### 3. Display Over Other Apps (REQUIRED for overlay)
> Settings → Apps → Special App Access → Display Over Other Apps → FocusMode → Allow

The app will prompt you automatically when you first tap "Start Focus Mode".

---

## 🔄 App Flow

```
HOME DASHBOARD
    │
    ├─ "Start Focus Mode" ──→ PERMISSION CHECK
    │                              │
    │                         Configure Session
    │                          ├─ Duration (15/30/45/60/Custom min)
    │                          └─ Select apps to block
    │
    └─ Session ACTIVE
            │
            ├─ FocusForegroundService (persistent)
            │   └─ Countdown timer + notification
            │
            └─ FocusAccessibilityService
                └─ Detect app switch
                    └─ If blocked app → BlockOverlayActivity
                                            └─ Redirect to HOME
```

---

## 🧩 Component Responsibilities

| Component | Role |
|-----------|------|
| `FocusSessionManager` | SharedPrefs-backed session state. Single source of truth. |
| `FocusTimerManager` | `CountDownTimer` wrapper with tick/finish callbacks |
| `AppSelectionManager` | `PackageManager` query → filters system apps |
| `UsageMonitor` | `UsageStatsManager` → last active app in past 5s |
| `FocusForegroundService` | Persistent service: timer + 500ms polling for blocked apps |
| `FocusAccessibilityService` | `TYPE_WINDOW_STATE_CHANGED` events for instant detection |
| `BlockOverlayActivity` | Full-screen overlay; auto-redirects home in 2.5s |
| `BootReceiver` | Restores active session after device reboot |

---

## 🔐 Permissions Explained

| Permission | Why |
|------------|-----|
| `SYSTEM_ALERT_WINDOW` | Show block overlay over other apps |
| `PACKAGE_USAGE_STATS` | Detect which app is in the foreground |
| `BIND_ACCESSIBILITY_SERVICE` | React instantly to app switches |
| `FOREGROUND_SERVICE` | Keep monitoring service alive |
| `RECEIVE_BOOT_COMPLETED` | Resume sessions after reboot |
| `QUERY_ALL_PACKAGES` | List all installed apps for selection |

---

## ✅ Session Lifecycle

```
startSession(duration, packages)
    → isFocusModeEnabled = true
    → sessionEndTime = now + duration
    → FocusForegroundService.start()

During session:
    → AccessibilityService detects app switch
    → IF app in selectedPackages → BlockOverlay
    → BlockOverlay → goes home

endSession() — triggered by:
    → Timer expiry (automatic)
    → User taps "End Session" (manual)
    → Notification "End Session" action

    → isFocusModeEnabled = false
    → Services stopped
    → All apps accessible again
```

---

## 🎨 UI Screens

1. **Home Dashboard** — Greeting, status card, timer display, start/end button
2. **Focus Config** — Chip group for duration, custom input, app selection CTA
3. **App Selection** — Searchable RecyclerView with checkboxes, icon, package name
4. **Block Overlay** — Dark full-screen with lock icon, quote, remaining time, redirect

---

## 🐛 Troubleshooting

| Issue | Fix |
|-------|-----|
| Apps not being blocked | Enable Accessibility Service in Settings |
| Timer not showing | Grant Usage Access permission |
| Overlay not appearing | Grant "Display over other apps" permission |
| Session lost after reboot | Handled by BootReceiver automatically |

---

## 📝 Notes

- **No ML** — pure rule-based session management
- **No backend** — fully offline, SharedPreferences only
- **Dual detection** — both Accessibility (fast) + UsageStats (fallback) run simultaneously
- **Cooldown** — 1.5s cooldown on overlay to prevent rapid re-triggers
- **Session safety** — session state persists across process death
