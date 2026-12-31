# CareCircle (Android)

**CareCircle** is a private, family-only Android app built with **Kotlin**, **Jetpack Compose**, and **Material 3** for coordinating daily well-being check-ins, medications, care schedules, and shared health records between aging parents and their adult children.

It separates the experience into **two purpose-built shells**:
- **Parent Mode** — one radically simple, high-contrast daily check-in screen with large tap targets, haptics, and today's medications.
- **Family Mode** — a calm coordination dashboard centered on signature **Radial Status Circles ("Seats at the Table")**, shared care schedules, searchable health logs, and an alert audit trail.

> [!NOTE]
> **Standalone Repository:** `CareCircle-Android` is fully self-contained and can be copied out of its parent folder directly into its own repository (`https://github.com/Raj1952/CareCircle-Android`). It is the native Android companion to [**CareCircle-iOS**](https://github.com/Raj1952/CareCircle-iOS), sharing the exact same design tokens, screen flows, and data model.

---

## Tech Stack

- **Language:** Kotlin `2.0.21` (Java 17 bytecode)
- **UI:** Jetpack Compose (BOM `2024.12.01`), Material 3, Material Icons Extended
- **State:** `StateFlow` / Kotlin Coroutines (`1.9.0`) via `CareCircleRepository`
- **Build:** Gradle `8.14`, Android Gradle Plugin `8.13.2`, Version Catalog (`libs.versions.toml`)
- **SDK Support:** `minSdk 26` (Android 8.0) · `targetSdk 36` · `compileSdk 36`
- **Tests:** JUnit 4 (`4.13.2`) unit tests covering repository state transitions and edge cases
- **Backend (Ready to Wire):** Shared Firebase schema (`com.carecircle.app` + gitignored `google-services.json`)

---

## Navigation & Screen Flow

```mermaid
flowchart TD
    Root["RootScreen (Shell Switcher)"] --> Auth{"Authenticated?"}
    Auth -- "No / Test Auth Flow" --> Welcome["1. WelcomeScreen"]
    Welcome -->|"Get Started / I have an invite code"| Phone["2. PhoneLoginScreen"]
    Phone -->|"Continue with SMS"| OTP["3. OtpVerificationScreen"]
    OTP -->|"6 digits entered / Verify"| Profile["4. ProfileSetupScreen (Role & Name)"]
    Profile -->|"Continue"| FamilySetup["5. FamilySetupScreen (Create / Join)"]
    FamilySetup -->|"Create / Join Circle"| Notif["6. NotificationPermissionScreen"]

    Notif -->|"Role == PARENT"| ParentHome["ParentHomeScreen"]
    Notif -->|"Role == CHILD"| FamilyDash["FamilyDashboardScreen (Tab 1)"]
    Root -.->|"Skip to Demo"| FamilyDash

    ParentHome -->|"Help pill (corner)"| ParentHelp["ParentHelpModal"]

    subgraph FamilyShell ["FamilyShellScaffold (5 Tabs)"]
        FamilyDash -->|"Tap Resolve Alert"| ResolveSheet["ResolveAlertSheet"]
        FamilyDash --- TabCircle["FamilyCircleScreen (Tab 2)"]
        FamilyDash --- TabSchedule["CareScheduleScreen (Tab 3)"]
        FamilyDash --- TabHealth["HealthLogScreen (Tab 4)"]
        FamilyDash --- TabAlerts["AlertsHistoryScreen (Tab 5)"]
    end

    TabCircle -->|"Invite Member by Phone"| InviteSheet["InviteMemberSheet"]
    TabSchedule -->|"Assign Day or Add Note"| ScheduleSheet["AddScheduleEntrySheet"]
    TabHealth -->|"Photograph Prescription / Report"| HealthSheet["AddHealthRecordSheet"]
```

---

## Grace Period & Alert Lifecycle

```mermaid
flowchart LR
    Morning["Daily Cutoff (10:00 AM ET)"] --> Check{"Parent checked in?"}
    Check -- "Yes" --> Ok["status: OK (Hearth)"]
    Check -- "No" --> Waiting["status: WAITING (Gold)\n+90 min grace window"]
    Waiting --> Grace{"Grace expired?"}
    Grace -- "Parent checks in" --> Ok
    Grace -- "Expired" --> Missed["status: MISSED (Brick Red)"]
    Missed --> AlertFn["Missed Check-In Alert\nCreate alert + notify children"]
    AlertFn --> Resolve["Child resolves in ResolveAlertSheet\n(CONFIRMED_OK / FALSE_ALARM)"]
    Resolve --> Sync["Update check-in & clear activeAlert\nRecord in AlertsHistoryScreen"]
```

---

## Design System

CareCircle follows a flat, warm, high-contrast visual language with **no shadows, no gradients, and no glassmorphism** — calm paper surfaces paired with a single hairline border (`#1F2A24` at 10% opacity). Tokens match CareCircle iOS **1:1**.

| Token | Hex | Compose Color | Role |
| :--- | :--- | :--- | :--- |
| **Paper** | `#F7F5EF` | `CcPaper` | Primary app background & system bars |
| **Linen** | `#E7E2D4` | `CcLinen` | Card and elevated flat surfaces |
| **Ink** | `#1F2A24` | `CcInk` | Primary text (warm near-black, never pure black) |
| **Hearth** | `#B75B3E` | `CcHearth` | Confirmed check-in and primary action (warm clay) |
| **Waiting** | `#D8A93E` | `CcWaiting` | 90-minute grace period state (dusty gold) |
| **Alert** | `#A63D3D` | `CcAlert` | Confirmed missed check-in (brick red, sparingly) |
| **Hairline** | `#1F2A241A` | `CcHairline` | Single border style (`1.dp`, Ink at 10% opacity) |

Typography ([`Typography.kt`](app/src/main/java/com/carecircle/app/ui/theme/Typography.kt)):
- **Parent Mode:** Bold rounded-feel sans-serif styles scaled for maximum legibility.
- **Family Mode Headings:** Serif display headings (`FamilyHeadingLarge`, `FamilyHeadingMedium`, `FamilyHeadingSmall`).
- **Family Mode Body:** Clean sans-serif (`FamilyBody`, `FamilyBodyBold`, `FamilyCaption`).
- **Family Mode Numerals / Timestamps:** Monospace with tabular figures (`familyNumeral(sizeSp)` using `fontFeatureSettings = "tnum"`).

---

## Screens & User Flows

### 1. Onboarding & Authentication

Coordinated by [`AuthFlowCoordinator.kt`](app/src/main/java/com/carecircle/app/ui/auth/AuthFlowCoordinator.kt) with animated slide/fade transitions across all 6 steps.

| Screen | Screenshot Slot | What It Does | How It Connects | How It Helps |
| :--- | :--- | :--- | :--- | :--- |
| **Welcome**<br>[`WelcomeScreen.kt`](app/src/main/java/com/carecircle/app/ui/auth/WelcomeScreen.kt) | Pending capture:<br>`docs/screenshots/01-welcome.png` | Displays the concentric CareCircle emblem, tagline, three core value pillars inside a linen container, **Get Started** button, and **I have an invite code** button. | Entry point for unauthenticated users from `RootScreen`. Both CTAs advance to `PhoneLoginScreen`; `RootScreen` overlays **Skip to Demo** to jump straight to `FamilyDashboardScreen`. | Sets calm expectations immediately before asking for a phone number. |
| **Phone Number Login**<br>[`PhoneLoginScreen.kt`](app/src/main/java/com/carecircle/app/ui/auth/PhoneLoginScreen.kt) | Pending capture:<br>`docs/screenshots/02-phone-login.png` | Passwordless SMS sign-in with a country code dropdown (`+1`, `+44`, `+61`, `+91`, `+49`), numeric phone input with hearth focus border, and validation enabling **Continue with SMS** once at least 10 digits are entered. | `Back` returns to `WelcomeScreen`; **Continue with SMS** advances to `OtpVerificationScreen` with the formatted phone number. | Eliminates passwords that older adults and busy family members forget or mistype. |
| **OTP Verification**<br>[`OtpVerificationScreen.kt`](app/src/main/java/com/carecircle/app/ui/auth/OtpVerificationScreen.kt) | Pending capture:<br>`docs/screenshots/03-otp-verification.png` | 6-digit PIN box grid backed by a numeric `BasicTextField`, hearth active-cell border, haptic feedback, and a 45-second resend countdown using tabular numerals. | `Back` returns to `PhoneLoginScreen`; auto-advances and calls verification when the 6th digit is entered (or via **Verify & Continue**) to open `ProfileSetupScreen`. | Prevents typos and streamlines SMS verification with automatic progression. |
| **Profile & Role Setup**<br>[`ProfileSetupScreen.kt`](app/src/main/java/com/carecircle/app/ui/auth/ProfileSetupScreen.kt) | Pending capture:<br>`docs/screenshots/04-profile-setup.png` | Selectable role cards for **Parent Mode** and **Family Caregiver** with checkmark indicator and haptics, plus a display name field with role-aware placeholder examples. | `Back` returns to `OtpVerificationScreen`; passes `selectedRole` and `displayName` to `FamilySetupScreen`. | Tailors the app shell, typography, and notification copy to the right person from day one. |
| **Family Circle Setup**<br>[`FamilySetupScreen.kt`](app/src/main/java/com/carecircle/app/ui/auth/FamilySetupScreen.kt) | Pending capture:<br>`docs/screenshots/05-family-setup.png` | Segmented capsule toggle between **Create Circle** (family name input, default *"The Johnsons"*) and **Join Circle** (uppercase monospaced 6-char invite code, e.g. `CARE92`). | `Back` returns to `ProfileSetupScreen`; both actions advance to `NotificationPermissionScreen`. | Keeps every family isolated in its own private coordination space. |
| **Notification Permission**<br>[`NotificationPermissionScreen.kt`](app/src/main/java/com/carecircle/app/ui/auth/NotificationPermissionScreen.kt) | Pending capture:<br>`docs/screenshots/06-notification-permission.png` | Role-aware pre-permission screen with a sample CareCircle notification card. Requests Android 13+ `POST_NOTIFICATIONS` permission via `ActivityResultContracts.RequestPermission()`. | Both **Turn on Notifications** and **Maybe later** invoke `completeAuth(...)` on `CareCircleRepository`, launching `ParentHomeScreen` (`PARENT`) or `FamilyDashboardScreen` (`CHILD`). | Explains *why* notifications matter before showing the system prompt, improving opt-in for missed check-in alerts. |

---

### 2. Parent Mode

Designed for aging parents: one uncluttered screen, high contrast, generous spacing, large rounded typography, haptics, and rich TalkBack semantics.

| Screen / Modal | Screenshot Slot | What It Does | How It Connects | How It Helps |
| :--- | :--- | :--- | :--- | :--- |
| **Parent Home (Before Check-In)**<br>[`ParentHomeScreen.kt`](app/src/main/java/com/carecircle/app/ui/parent/ParentHomeScreen.kt) | Pending capture:<br>`docs/screenshots/07-parent-home-unchecked.png` | Single `240.dp` hearth-colored circular button labeled **"I'm okay today."**, hairline divider, **Today's Medications** with large `44.dp` checkboxes, and a quiet top-right **Help** pill. | Launched for `MemberRole.PARENT` or via the floating **Parent Mode** capsule. Tapping the circle calls `recordParentCheckin`; tapping a row calls `toggleMedicationTaken`. | Removes cognitive load and navigation anxiety — one unmistakable tap reassures the whole family. |
| **Parent Home (Checked In)**<br>[`ParentHomeScreen.kt`](app/src/main/java/com/carecircle/app/ui/parent/ParentHomeScreen.kt) | Pending capture:<br>`docs/screenshots/08-parent-home-checked-in.png` | Primary circle transitions smoothly to a flat linen surface with a bold checkmark, **"You're checked in"**, and formatted check-in timestamp. Checked medications display a hearth box and strikethrough. | Shares `ParentHomeScreen` state backed by `parentCheckins[parentMemberId]`. Immediately flips the parent's seat on `FamilyDashboardScreen` to filled Hearth. | Gives instant, reassuring confirmation without flashing banners or clutter. |
| **Parent Help Modal**<br>[`ParentHelpModal.kt`](app/src/main/java/com/carecircle/app/ui/parent/ParentHelpModal.kt) | Pending capture:<br>`docs/screenshots/09-parent-help-modal.png` | Calm emergency bottom sheet with a brick-red **Call 911 (Emergency)** action (`Intent.ACTION_DIAL` to `tel:911`), a linen **Contact Family** button, and **Close**. | Opened from the low-contrast **Help** pill on `ParentHomeScreen`. Dismissing returns cleanly to `ParentHomeScreen`. | Keeps urgent help one tap away without alarming the everyday morning check-in screen. |

---

### 3. Family Mode

Hosted inside `FamilyShellScaffold` in [`RootScreen.kt`](app/src/main/java/com/carecircle/app/ui/RootScreen.kt) with a 5-tab Material 3 `NavigationBar` tinted in Hearth (`#B75B3E`): **Dashboard**, **Circle**, **Schedule**, **Health Log**, and **Alerts**.

| Screen / Sheet | Screenshot Slot | What It Does | How It Connects | How It Helps |
| :--- | :--- | :--- | :--- | :--- |
| **Family Dashboard (Normal)**<br>[`FamilyDashboardScreen.kt`](app/src/main/java/com/carecircle/app/ui/family/FamilyDashboardScreen.kt) + [`RadialStatusCircles.kt`](app/src/main/java/com/carecircle/app/ui/family/RadialStatusCircles.kt) | Pending capture:<br>`docs/screenshots/10-family-dashboard.png` | Family title, date badge, signature **Family Table** radial status circles (outline = Waiting, Hearth = Checked In, Gold = Grace Window, Brick Red = Missed), read-only **Medications Checklist**, **This Week's Care Schedule** summary, and **Live Backend Loop Simulator**. | Tab 1 (`Dashboard`). Reads live `StateFlow<CareCircleUiState>`. Simulator pills call `simulateGracePeriodTrigger`, `simulateMissedAlertTrigger`, and `recordParentCheckin`. | Lets adult children check the entire family's daily well-being at a single glance. |
| **Family Dashboard (Active Alert)**<br>[`FamilyDashboardScreen.kt`](app/src/main/java/com/carecircle/app/ui/family/FamilyDashboardScreen.kt) | Pending capture:<br>`docs/screenshots/11-family-dashboard-alert.png` | When any unresolved `CareAlert` exists, a brick-red **Missed Check-In Alert** banner appears at the top with the parent's name, date, and **Resolve Alert** button while their seat turns brick red. | Triggered when `alerts` contains an unresolved incident (or via **Simulate Missed**). **Resolve Alert** opens `ResolveAlertSheet`. | Surfaces real exceptions unmistakably while staying completely quiet on normal days. |
| **Resolve Alert Sheet**<br>[`ResolveAlertSheet.kt`](app/src/main/java/com/carecircle/app/ui/family/ResolveAlertSheet.kt) | Pending capture:<br>`docs/screenshots/12-resolve-alert-sheet.png` | One-tap resolution bottom sheet offering **Confirmed OK** (sets status back to `OK`) or **False Alarm** (clears banner, preserves `MISSED`), plus **Cancel**. | Opened from the active alert banner on `FamilyDashboardScreen`. Calls `resolveAlert(alertId, resolution)` and records the incident in `AlertsHistoryScreen`. | Closes the coordination loop so siblings never duplicate panicked phone calls. |
| **Family Circle**<br>[`FamilyCircleScreen.kt`](app/src/main/java/com/carecircle/app/ui/family/FamilyCircleScreen.kt) | Pending capture:<br>`docs/screenshots/13-family-circle.png` | Member count and flat linen list of all parents and children with initials avatar, display name, monospaced phone number, role pill (`Parent` / `Child`), and **Invite Member by Phone**. | Tab 2 (`Circle`). Reads `state.members`. **Invite Member by Phone** opens `InviteMemberSheet`. | Shows who belongs to the private circle and each person's role. |
| **Invite Member Sheet**<br>[`FamilyCircleScreen.kt`](app/src/main/java/com/carecircle/app/ui/family/FamilyCircleScreen.kt) (`InviteMemberSheet`) | Pending capture:<br>`docs/screenshots/14-invite-member-sheet.png` | Bottom sheet form for full name, phone number, and role (`Parent` or `Child`). | Calls `inviteMember(...)`; inviting a `PARENT` also initializes a daily check-in so a new seat appears immediately on the **Family Table**. | Makes onboarding additional parents or siblings effortless. |
| **Care Schedule**<br>[`CareScheduleScreen.kt`](app/src/main/java/com/carecircle/app/ui/family/CareScheduleScreen.kt) | Pending capture:<br>`docs/screenshots/15-care-schedule.png` | Sunday–Saturday weekly list displaying assigned family members and notes per day (or clearly marked *Unassigned*), plus **Assign Day or Add Note**. | Tab 3 (`Schedule`). Reads `state.careSchedule` (synced with the summary on `FamilyDashboardScreen`). Button opens `AddScheduleEntrySheet`. | Shares visits, grocery runs, and calls fairly across siblings. |
| **Add Schedule Entry Sheet**<br>[`CareScheduleScreen.kt`](app/src/main/java/com/carecircle/app/ui/family/CareScheduleScreen.kt) (`AddScheduleEntrySheet`) | Pending capture:<br>`docs/screenshots/16-add-schedule-entry-sheet.png` | Bottom sheet with day-of-week selector, family member picker, and notes field. | Calls `addCareScheduleEntry(...)`, updating both the weekly schedule and the `FamilyDashboardScreen` summary card. | Turns loose family text threads into a structured weekly plan. |
| **Health & Prescription Log**<br>[`HealthLogScreen.kt`](app/src/main/java/com/carecircle/app/ui/family/HealthLogScreen.kt) | Pending capture:<br>`docs/screenshots/17-health-log.png` | Searchable chronological list of doctor visits and prescriptions with doctor name, monospaced visit date, optional **Follow-up** badge, document thumbnail, and wrapping tag pills (`FlowRow`). | Tab 4 (`Health Log`). Filters `state.healthRecords` by doctor name or tag in real time. Button opens `AddHealthRecordSheet`. | Keeps prescriptions, doctor names, and follow-ups organized in one shared place. |
| **Add Health Record Sheet**<br>[`HealthLogScreen.kt`](app/src/main/java/com/carecircle/app/ui/family/HealthLogScreen.kt) (`AddHealthRecordSheet`) | Pending capture:<br>`docs/screenshots/18-add-health-record-sheet.png` | Form with doctor/clinic name, member picker, Material 3 `DatePickerDialog` visit date, optional follow-up date toggle, Android Photo Picker (`PickVisualMedia`), and custom tag chips. | Calls `addHealthRecord(...)`, prepending the new record to `state.healthRecords` immediately. | Replaces buried camera-roll photos with structured, searchable medical context. |
| **Alerts History**<br>[`AlertsHistoryScreen.kt`](app/src/main/java/com/carecircle/app/ui/family/AlertsHistoryScreen.kt) | Pending capture:<br>`docs/screenshots/19-alerts-history.png` | Incident audit trail showing parent name, monospaced date, resolution badge (`Confirmed OK` / `False Alarm` / `Unresolved`), trigger timestamp, resolution timestamp, and resolver name. Includes a calm empty state. | Tab 5 (`Alerts`). Displays `state.alerts` created via `simulateMissedAlertTrigger` and resolved via `ResolveAlertSheet`. | Gives families transparency and a reliable record to spot recurring patterns. |

---

## Project Structure

```text
CareCircle-Android/
├── app/
│   ├── build.gradle.kts               # App config (com.carecircle.app, API 26–36, Compose)
│   ├── proguard-rules.pro
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml    # POST_NOTIFICATIONS, adaptive icon, MainActivity
│       │   ├── res/                   # Themes, colors, strings, adaptive launcher icon
│       │   └── java/com/carecircle/app/
│       │       ├── CareCircleApplication.kt
│       │       ├── MainActivity.kt    # Edge-to-edge Paper (#F7F5EF) host
│       │       ├── model/Models.kt    # Enums, data classes, CareCircleUiState
│       │       ├── data/              # DateUtils & CareCircleRepository (StateFlow)
│       │       └── ui/
│       │           ├── RootScreen.kt  # Dual-shell switcher & floating demo pills
│       │           ├── theme/         # Colors, Typography, DesignTokens, Theme
│       │           ├── auth/          # 6-screen onboarding flow
│       │           ├── parent/        # ParentHomeScreen & ParentHelpModal
│       │           └── family/        # Dashboard, Radial Circles, Circle, Schedule, Health, Alerts
│       └── test/java/com/carecircle/app/
│           └── CareCircleRepositoryTest.kt  # JUnit 4 unit tests
├── docs/screenshots/README.md         # Screenshot checklist & adb capture command
├── gradle/libs.versions.toml          # Version catalog
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew / gradlew.bat
├── ANDROID_STUDIO_RUN_GUIDE.md        # Step-by-step setup, demo & Firebase guide
└── README.md
```

---

## Getting Started

See [`ANDROID_STUDIO_RUN_GUIDE.md`](ANDROID_STUDIO_RUN_GUIDE.md) for full details.

1. Open `CareCircle-Android/` in **Android Studio** (Meerkat / Ladybug / Koala) and click **Run** on an API **26–36** emulator or device.
2. Or build and test from the command line:

   ```bash
   ./gradlew assembleDebug
   ./gradlew test
   ```

   *(On Windows PowerShell, use `.\gradlew.bat assembleDebug` and `.\gradlew.bat test`.)*

3. To capture emulator screenshots matching the companion iOS repo, follow [`docs/screenshots/README.md`](docs/screenshots/README.md):

   ```bash
   adb exec-out screencap -p > docs/screenshots/<filename>.png
   ```

---

## Companion Repository

- **iOS (SwiftUI + Firebase backend):** [https://github.com/Raj1952/CareCircle-iOS](https://github.com/Raj1952/CareCircle-iOS)
