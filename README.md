# Chấm công (ChamCong)

Android timesheet app — **version 1.0.5 (versionCode 8)**.

Open-source source of truth for Google Play package `app.chamcong`.  
iOS lives in a separate repo: [ChamCong-iOS](https://github.com/nguyenthemanh/ChamCong-iOS).

## Stack

- Kotlin + Jetpack Compose
- Adaptive UI (phone / Fold / tablet)
- DataStore local storage
- Optional Firebase Auth + Firestore sync
- PDF/JPG export (theme-independent full sheet)

## Build

1. JDK 17, Android SDK 36
2. Copy `app/google-services.json.example` → `app/google-services.json` and fill Firebase values (or disable Google services if unused)
3. Optional release signing: `keystore.properties` + `*.jks` (never commit these)
4. `./gradlew.bat :app:assembleDebug` or `:app:bundleRelease`

## Domain rules (do not change casually)

- Pay: `workDays × wage`, OT `minutes × yenPerHour / 60`, flag bonus, net = gross − deduction  
  (`CalendarFactory.summarize` in `Models.kt`)
- Rest sites: prefixes `やすみ` / `ヤスミ` / `休み`
- Export ignores UI theme — always classic full timesheet
- AdaptiveShell / IME / cover header fixes must not regress

## AI / Android Studio handoff

Paste into the next agent:

```
Repo: https://github.com/nguyenthemanh/ChamCong
Version locked: 1.0.5 / versionCode 8
Keep Android domain rules above. Do not commit secrets (keystore, google-services.json).
Prefer editing existing files; no drive-by refactors.
```

## License

Source published by the app author for development continuity. Respect Play listing and user data rules when shipping builds.
