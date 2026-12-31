# CareCircle Android Screenshots

This folder holds native Android emulator / device screenshots referenced by the root [README.md](../../README.md).

Filenames mirror the companion [CareCircle-iOS](https://github.com/Raj1952/CareCircle-iOS) repository **1:1** so both platforms stay aligned screen for screen.

Capture each screen while it is visible on your emulator or USB-connected device using `adb`:

```bash
adb exec-out screencap -p > docs/screenshots/<filename>.png
```

> **Windows PowerShell tip:** Redirecting binary output with `>` in PowerShell 5.1 can alter encoding. Use `cmd /c "adb exec-out screencap -p > docs\screenshots\<filename>.png"` or Git Bash on Windows to produce valid PNG files.

## Expected Filenames

### Onboarding & Authentication
- `01-welcome.png` — `WelcomeScreen`
- `02-phone-login.png` — `PhoneLoginScreen`
- `03-otp-verification.png` — `OtpVerificationScreen`
- `04-profile-setup.png` — `ProfileSetupScreen`
- `05-family-setup.png` — `FamilySetupScreen` (Create & Join tabs)
- `06-notification-permission.png` — `NotificationPermissionScreen`

### Parent Mode
- `07-parent-home-unchecked.png` — `ParentHomeScreen` (waiting to check in)
- `08-parent-home-checked-in.png` — `ParentHomeScreen` (after tapping "I'm okay today.")
- `09-parent-help-modal.png` — `ParentHelpModal`

### Family Mode
- `10-family-dashboard.png` — `FamilyDashboardScreen` (normal state with Radial Status Circles)
- `11-family-dashboard-alert.png` — `FamilyDashboardScreen` (missed check-in alert banner active)
- `12-resolve-alert-sheet.png` — `ResolveAlertSheet`
- `13-family-circle.png` — `FamilyCircleScreen`
- `14-invite-member-sheet.png` — `InviteMemberSheet`
- `15-care-schedule.png` — `CareScheduleScreen`
- `16-add-schedule-entry-sheet.png` — `AddScheduleEntrySheet`
- `17-health-log.png` — `HealthLogScreen`
- `18-add-health-record-sheet.png` — `AddHealthRecordSheet`
- `19-alerts-history.png` — `AlertsHistoryScreen`
