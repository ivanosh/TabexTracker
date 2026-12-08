<div align="center">

<img src="androidApp/src/main/play/listings/en-GB/graphics/icon/1.png" width="96" alt="">

# Cytisine Course

**A free, open-source pill reminder and intake log for the 25-day cytisine course.**
No account. No ads. No tracking. Your data never leaves your phone.

[![CI](https://github.com/ivanosh/TabexTracker/actions/workflows/ci.yml/badge.svg)](https://github.com/ivanosh/TabexTracker/actions/workflows/ci.yml)
[![Latest release](https://img.shields.io/github/v/release/ivanosh/TabexTracker?label=release)](https://github.com/ivanosh/TabexTracker/releases/latest)
[![License: GPL v3](https://img.shields.io/badge/license-GPLv3-blue.svg)](LICENSE)
![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)

[<img src="https://github.com/ImranR98/Obtainium/blob/main/assets/graphics/badge_obtainium.png?raw=true" height="56" alt="Get it on Obtainium">](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/ivanosh/TabexTracker)
[<img src="https://img.shields.io/badge/Get%20it%20on-GitHub-181717?style=for-the-badge&logo=github" height="40" alt="Get it on GitHub">](https://github.com/ivanosh/TabexTracker/releases/latest)

<img src="androidApp/src/main/play/listings/en-GB/graphics/phone-screenshots/1.png" width="23%" alt="Today screen">
<img src="androidApp/src/main/play/listings/en-GB/graphics/phone-screenshots/2.png" width="23%" alt="Screenshot 2">
<img src="androidApp/src/main/play/listings/en-GB/graphics/phone-screenshots/3.png" width="23%" alt="Screenshot 3">
<img src="androidApp/src/main/play/listings/en-GB/graphics/phone-screenshots/4.png" width="23%" alt="Screenshot 4">

</div>

## Why this exists

Cytisine is an old, cheap smoking-cessation medicine, but its course is fiddly: **100 tablets over 25 days**, six a day at first, then gradually fewer with longer breaks, and the time of each pill depends on when you actually took the previous one. Miss the rhythm and you're doing arithmetic on a leaflet at 2 pm with a craving.

This app does the arithmetic. You tap **Taken** when you take a pill, and it reminds you when the next one is due under the leaflet's schedule.

## Features

- ⏰ **Reminders for every pill** of the 25-day schedule, timed from when you *actually* took the previous one
- ✅ **Log a pill straight from the notification**, or set the exact time if you forgot to tap
- 🌙 **Bedtime** – no pills scheduled and no reminders at night; the course day changes at night, not at midnight
- 🔁 **Gentle repeat** if a pill hasn't been logged
- 📅 **Progress**: today's pills, a 25-day calendar with completed and missed days, pills left
- 🚬 **Smoking guidance from the leaflet**: you may still smoke between pills during the first days, and should quit **by day 5**; the app reminds you and offers an optional cigarette counter
- ▶️ **Start mid-course**: already on day 6? Enter the current day and the pills taken today
- 📖 **Key leaflet info** at hand: how to take it, side effects, overdose signs, contraindications
- 🌍 **17 languages**: English, Russian, Ukrainian, Kazakh, Polish, Bulgarian, Serbian (Cyrillic & Latin), Montenegrin, German, Czech, Romanian, Italian, Spanish, French, Portuguese, Dutch
- 🔄 **Self-updating** GitHub build (can be turned off), or a fully offline F-Droid build

## Why it's not on Google Play

It was supposed to be. The app went through closed testing with enough testers, and then hit a wall:

1. Google classified a **pill reminder** as a *medical* app and rejected it for an *"Inaccurate Health Apps Declaration"*: it wants the **Medical → Medication and treatment management** category ticked.
2. That category is **only available to organisation developer accounts**. I'm an individual developer (a sole trader, not a company).
3. Without that category, the app is rejected as a medical app. With it, the account isn't allowed to publish.

So a free, offline reminder app with no ads and no data collection, written by one person for people going through a quit-smoking course, can't get past a form. So here it is, on GitHub, under the GPL.

## Install

| Source | Updates | Network access |
| --- | --- | --- |
| **[Obtainium](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/ivanosh/TabexTracker)** (recommended) | automatic, via Obtainium | update check only |
| **[GitHub Releases](https://github.com/ivanosh/TabexTracker/releases/latest)**: download the `.apk` | built-in updater | update check only |
| **F-Droid** *(submission in progress)* | via F-Droid | none (no internet permission) |

Notes:
- The GitHub build checks `api.github.com` for a newer release at most once a day and asks before installing. Turn it off in **Settings → Check for updates automatically**. That is the app's only network request.
- The APK's SHA-256 and the signing certificate fingerprint are listed in every [release's notes](https://github.com/ivanosh/TabexTracker/releases).
- GitHub and F-Droid builds are signed with different keys, so one can't be installed over the other. To switch, uninstall and install the other build, then use *Already taking* to continue from your current day. There's no cloud, so the old log doesn't carry over.

## Privacy

Everything you enter (course start, pill times, cigarettes, settings) is stored **only on your device**. No account, no analytics, no ads, no crash reporting. See the [privacy policy](docs/privacy-policy.md).

## ⚠️ Medical disclaimer

This app is **not a medical device** and gives no medical advice. It doesn't diagnose, prescribe, or calculate or change doses. It only shows the standard schedule printed in the leaflet and records what you log. Read your medicine's leaflet, check that it uses the same 25-day schedule, and **consult your doctor or pharmacist** before starting.

Cytisine is contraindicated, among other things, in acute myocardial infarction or after a recent stroke, unstable angina, severe atherosclerosis, arrhythmias, severe hypertension, pregnancy and breastfeeding, in people under 18 or over 65, and in hypersensitivity to any of the ingredients.

## Building from source

Requirements: JDK 17, Android SDK 36.

```sh
./gradlew :androidApp:assembleGithubDebug     # GitHub flavor, with the updater
./gradlew :androidApp:assembleFdroidRelease   # F-Droid flavor: no network, unsigned without a key
./gradlew ktlintCheck :shared:testDebugUnitTest
python3 scripts/check_translations.py         # every locale has every string
```

### How it's built

- **Kotlin Multiplatform**: all course logic lives in [`shared/src/commonMain`](shared/src/commonMain/kotlin/me/ivanosh/tabex), free of Android and UI. It covers the schedule ([`TabexSchedule`](shared/src/commonMain/kotlin/me/ivanosh/tabex/domain/TabexSchedule.kt)), next-pill calculation from the actual intake time ([`CourseCalculator`](shared/src/commonMain/kotlin/me/ivanosh/tabex/domain/CourseCalculator.kt)), quiet hours and reminder planning ([`ReminderPlanner`](shared/src/commonMain/kotlin/me/ivanosh/tabex/domain/ReminderPlanner.kt)), and update resolution. iOS is planned; the shared module already compiles for it.
- **Jetpack Compose + Material 3** UI in [`androidApp`](androidApp/src/main/java/me/ivanosh/tabex).
- **Exact alarms** via `AlarmManager`, restored after reboot, time change and app update.
- **Two flavors**: `github` (adds `INTERNET` + `REQUEST_INSTALL_PACKAGES` and a [`PackageInstaller`-based updater](androidApp/src/github/java/me/ivanosh/tabex/update/GithubUpdater.kt) that verifies the APK's SHA-256), and `fdroid` (neither). CI fails if the F-Droid APK ever requests network access.
- **Releases**: pushing a tag `X.Y` runs [CI](.github/workflows/release.yml), which builds, signs and publishes the APK to GitHub Releases.

## Contributing

Issues and PRs are welcome, especially **translations** and **iOS**. Strings live in `androidApp/src/main/res/values*/strings.xml`; run `python3 scripts/check_translations.py` before sending a PR.

## License

[GPL-3.0-or-later](LICENSE). Follows the standard schedule of cytisine 1.5 mg products such as Tabex®, Belnifrem, Cytisinicline Adamed and Citidaron. Tabex® is a registered trademark of Sopharma AD; these and all other product names mentioned are trademarks of their respective owners. This project is not affiliated with or endorsed by them.
