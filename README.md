<div align="center">

<img src="site/images/banner.png" alt="Cytisine Tracker: pill reminders for the Tabex® course" width="100%">

# Cytisine Tracker

**A free, open-source Android pill reminder for the 25-day Tabex® (cytisine) quit-smoking course.**<br>
Tap *Taken* when you take a pill, and the app tells you when the next one is due.<br>
No account. No ads. No tracking. Works offline.

[![Latest release](https://img.shields.io/github/v/release/ivanosh/TabexTracker?label=release&color=2e7d6b)](https://github.com/ivanosh/TabexTracker/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/ivanosh/TabexTracker/total?color=2e7d6b)](https://github.com/ivanosh/TabexTracker/releases)
[![CI](https://github.com/ivanosh/TabexTracker/actions/workflows/ci.yml/badge.svg)](https://github.com/ivanosh/TabexTracker/actions/workflows/ci.yml)
[![License: GPL v3](https://img.shields.io/badge/license-GPLv3-blue.svg)](LICENSE)
![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![17 languages](https://img.shields.io/badge/languages-17-F4A261)

[<img src="https://img.shields.io/badge/Download-APK-2e7d6b?style=for-the-badge&logo=android&logoColor=white" height="40" alt="Download APK">](https://github.com/ivanosh/TabexTracker/releases/latest)
[<img src="https://github.com/ImranR98/Obtainium/blob/main/assets/graphics/badge_obtainium.png?raw=true" height="40" alt="Get it on Obtainium">](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/ivanosh/TabexTracker)
[<img src="https://img.shields.io/badge/Website-ivanosh.github.io-F4A261?style=for-the-badge" height="40" alt="Website">](https://ivanosh.github.io/TabexTracker/)

**[Website](https://ivanosh.github.io/TabexTracker/) · [Русская версия сайта](https://ivanosh.github.io/TabexTracker/ru/) · [Releases](https://github.com/ivanosh/TabexTracker/releases) · [FAQ](#faq)**

</div>

<table>
  <tr>
    <td align="center" width="25%"><img src="site/images/en/today.png" alt="Today screen"><br><sub><b>Next pill</b><br>timed from your last one</sub></td>
    <td align="center" width="25%"><img src="site/images/en/course.png" alt="Course screen"><br><sub><b>25-day course</b><br>calendar and progress</sub></td>
    <td align="center" width="25%"><img src="site/images/en/bedtime.png" alt="Bedtime-aware schedule"><br><sub><b>Bedtime-aware</b><br>never squeezes pills in</sub></td>
    <td align="center" width="25%"><img src="site/images/en/guide.png" alt="Leaflet guide"><br><sub><b>Leaflet at hand</b><br>how to take, side effects</sub></td>
  </tr>
</table>

<p align="center"><img src="site/images/en/notification.png" alt="Reminder notification with a Taken button" width="480"><br><sub>Log the pill straight from the reminder.</sub></p>

## Contents

- [Why this exists](#why-this-exists)
- [Features](#features)
- [How the timing works](#how-the-timing-works)
- [The 25-day schedule](#the-25-day-schedule)
- [Works with](#works-with)
- [Install](#install)
- [Why it's not on Google Play](#why-its-not-on-google-play)
- [Privacy and permissions](#privacy-and-permissions)
- [FAQ](#faq)
- [Medical disclaimer](#️-medical-disclaimer)
- [Building from source](#building-from-source)
- [Roadmap](#roadmap)
- [Contributing](#contributing)
- [License](#license)

## Why this exists

Cytisine is an old, cheap and well-studied smoking-cessation medicine, sold as **Tabex®** and under many other names. Its course is fiddly, though: **100 tablets over 25 days**. You start with six a day, then take fewer with longer breaks, and each pill is timed from when you *actually* took the previous one. Lose the rhythm and you end up doing arithmetic on a leaflet in the middle of a craving.

Paper charts and generic pill reminders don't handle this well. They ring at fixed clock times, don't know that the interval changes on day 4, 13, 17 and 21, and happily schedule a pill for 1 am.

This app does the arithmetic so you don't have to.

## Features

| | |
| --- | --- |
| ⏰ **A reminder for every pill** | timed from when you *actually* took the last one, not from a fixed clock |
| ✅ **Log from the notification** | tap *Taken* without opening the app, or correct the time later |
| 🌙 **Bedtime-aware** | no reminders between bedtime and wake-up; a pill at 1 am still counts towards the previous day |
| 🔁 **Gentle repeat** | reminds you again if a pill hasn't been logged |
| 📅 **Progress** | today's pills, a 25-day calendar with completed and missed days, pills left in the pack |
| 🚬 **Smoking rule from the leaflet** | you may smoke between pills in the first days; quit **by day 5**. Optional cigarette counter |
| ▶️ **Start mid-course** | already on day 6? Enter the current day, the pills taken today and the time of the last one |
| 📖 **Leaflet info** | how to take it, side effects, overdose signs, contraindications |
| 🌍 **17 languages** | English, Russian, Ukrainian, Kazakh, Polish, Bulgarian, Serbian (Cyrillic and Latin), Montenegrin, German, Czech, Romanian, Italian, Spanish, French, Portuguese, Dutch |
| 🎨 **Material You** | dynamic colours on Android 12+, light and dark theme, works with large fonts |
| 🔄 **Updates** | self-updating GitHub build (optional), or a fully offline F-Droid build |

## How the timing works

Most pill reminders fire at fixed times. Cytisine doesn't work that way: the leaflet gives an *interval* between pills and a *maximum* per day.

1. You tap **Taken** at 08:10 on day 1. The interval on days 1–3 is 2 hours, so the next reminder is at **10:10**.
2. You're late and take the next one at 10:40. The one after that moves to **12:40**.
3. Your bedtime is 23:00. If the remaining pills no longer fit before it, the app says so ("2 more pills won't fit into today") instead of waking you up.
4. The course day changes overnight, between bedtime and wake-up, not at midnight. A pill at 00:30 belongs to the day you were still awake in.

All of this lives in plain, unit-tested Kotlin: [`CourseCalculator`](shared/src/commonMain/kotlin/me/ivanosh/tabex/domain/CourseCalculator.kt) and [`ReminderPlanner`](shared/src/commonMain/kotlin/me/ivanosh/tabex/domain/ReminderPlanner.kt).

## The 25-day schedule

The standard schedule printed in the leaflet of cytisine 1.5 mg tablets such as Tabex®. The app shows it as reference and follows it; it never changes it. Check that *your* medicine's leaflet uses the same one.

| Days | Pills a day | Interval |
| --- | --- | --- |
| 1–3 | 6 | every 2 hours |
| 4–12 | 5 | every 2.5 hours |
| 13–16 | 4 | every 3 hours |
| 17–20 | 3 | every 5 hours |
| 21–25 | 1–2 | |

Smoking: you may keep smoking between pills during the first days, cutting down, and must stop **no later than day 5**. If you're still smoking after day 5, the leaflet says to stop the course and try again in 2–3 months.

## Works with

Any cytisine (cytisinicline) **1.5 mg** product with the standard 25-day schedule above. Brands confirmed from regulators' registers or package leaflets:

| Medicine | Where it's sold |
| --- | --- |
| **Tabex®** (Табекс) | Bulgaria, Russia, Ukraine, Kazakhstan, Poland, Romania, Serbia and more |
| **Desmoxan** | Poland |
| **Recigar** (Рецигар) | Poland, Russia, Ukraine |
| **Asmoken** | Germany, Austria, Sweden |
| **Decigatan** | Netherlands, Belgium |
| **Defumoxan** | Romania, Czechia |
| **Heavis** | Czechia |
| **Todacitan**, **Jablerdiz**, **Zandraqet** | Spain |
| **Defucitan** | Italy |
| **Dextazin**, **Xistab** | Portugal |
| **Citidaron**, **Tuxerdiv**, **Cytisinicline Adamed Pharma** | Ireland |
| **Belnifrem**, generic *Cytisinicline 1.5 mg tablets* | United Kingdom |
| **Cravv** | Canada |
| **Табенова**, **Табакетте**, **Никуриллы**, **Десигартен**, **Никозам**, **Цитизин** | Russia |

Brands differ in form (tablets or capsules), not in the course.

**Not supported:** the US investigational *cytisinicline* regimen (3 mg three times a day for 6–12 weeks). It's a different schedule.

Know another brand with the same schedule? [Open an issue](https://github.com/ivanosh/TabexTracker/issues/new) with a link to its leaflet or regulator entry.

## Install

| Source | Updates | Network access |
| --- | --- | --- |
| **[Obtainium](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/ivanosh/TabexTracker)** (recommended) | automatic, via Obtainium | update check only |
| **[GitHub Releases](https://github.com/ivanosh/TabexTracker/releases/latest)**: download the `.apk` | built-in updater | update check only |
| **F-Droid** *(submission in progress)* | via F-Droid | none (no internet permission) |

Requires Android 8.0 or newer.

**First run on Android 12+:** allow notifications and *Alarms & reminders* when asked, otherwise reminders can be late. On phones with aggressive battery savers (Xiaomi, Huawei, Samsung and others), also set the app's battery usage to *Unrestricted*; see [dontkillmyapp.com](https://dontkillmyapp.com).

### Verifying the APK

Every [release](https://github.com/ivanosh/TabexTracker/releases) lists the APK's SHA-256 and the SHA-256 fingerprint of the signing certificate.

```sh
sha256sum -c SHA256SUMS.txt                           # file integrity
apksigner verify --print-certs CytisineTracker-*.apk  # compare the certificate digest with the release notes
```

The built-in updater does the same checks before installing: the download must match the SHA-256 published by GitHub, and the package name and version must match.

GitHub and F-Droid builds are signed with different keys, so one can't be installed over the other. To switch, uninstall and install the other build, then choose *Already taking* to continue from your current day.

## Why it's not on Google Play

It was supposed to be. Closed testing passed with enough testers, and then it hit a wall:

1. Google classified a **pill reminder** as a *medical* app and rejected it for an *"Inaccurate Health Apps Declaration"*. It wants **Medical → Medication and treatment management** ticked.
2. That category is **only available to organisation developer accounts**. I'm an individual developer.
3. Without that category, the app is rejected as a medical app. With it, my account isn't allowed to publish.

So a free, offline reminder app with no ads and no data collection, written by one person for people going through a quit-smoking course, can't get past a form. Here it is on GitHub instead, under the GPL.

## Privacy and permissions

Everything you enter (course start, pill times, cigarettes, settings) is stored **only on your device**. No account, no analytics, no ads, no crash reporting, no third-party SDKs. See the [privacy policy](docs/privacy-policy.md).

| Permission | Why | Build |
| --- | --- | --- |
| `POST_NOTIFICATIONS` | pill reminders | both |
| `SCHEDULE_EXACT_ALARM` | reminders on time, not "within the next hour" | both |
| `RECEIVE_BOOT_COMPLETED` | restore reminders after a reboot | both |
| `INTERNET` | check `api.github.com` for a newer release, at most once a day; can be turned off | GitHub only |
| `REQUEST_INSTALL_PACKAGES` | install an update you've confirmed | GitHub only |

The F-Droid build has no internet permission at all, and [CI](.github/workflows/ci.yml) fails if it ever gets one.

## FAQ

<details>
<summary><b>I'm already taking the pills. Can I start using the app mid-course?</b></summary>

Yes. On first launch choose *Already taking*, then enter the current day, how many pills you've taken today and when you took the last one.
</details>

<details>
<summary><b>I took a pill late, or forgot to tap the notification.</b></summary>

Log it with the actual time; the next pill is recalculated from that time. You can also tap *Taken* now and fix it later with *Edit time*.
</details>

<details>
<summary><b>Why didn't I get a reminder?</b></summary>

Usually the system: notifications or *Alarms & reminders* are denied, or a battery saver killed the app. Check both in Android settings and set battery usage to *Unrestricted*. Reminders are also intentionally silent between your bedtime and wake-up time.
</details>

<details>
<summary><b>Does it work with my brand of cytisine?</b></summary>

If your leaflet has the 25-day schedule [above](#the-25-day-schedule), yes. See [Works with](#works-with).
</details>

<details>
<summary><b>Can it change my dose or tell me what to take?</b></summary>

No. It only follows the schedule printed in the leaflet and records what you log. Dosing decisions belong to you and your doctor or pharmacist.
</details>

<details>
<summary><b>Is there an iOS version?</b></summary>

Not yet. All course logic is already in a Kotlin Multiplatform module that compiles for iOS; the UI is the missing part. Contributions are welcome.
</details>

<details>
<summary><b>Why does the GitHub build need internet access?</b></summary>

Only to check GitHub for updates and download a confirmed update. Nothing about you or your course is ever sent. Turn it off in *Settings*, or use the F-Droid build, which has no network access.
</details>

## ⚠️ Medical disclaimer

This app is **not a medical device** and gives no medical advice. It doesn't diagnose, prescribe, or calculate or change doses. It only shows the standard schedule printed in the leaflet and records what you log. Read your medicine's leaflet and **consult your doctor or pharmacist** before starting.

Cytisine is contraindicated, among other things, in acute myocardial infarction or after a recent stroke, unstable angina, severe atherosclerosis, arrhythmias, severe hypertension, pregnancy and breastfeeding, in people under 18 or over 65, and in hypersensitivity to any of the ingredients.

## Building from source

Requirements: JDK 17 and Android SDK 36.

```sh
git clone https://github.com/ivanosh/TabexTracker.git && cd TabexTracker
./gradlew :androidApp:installGithubDebug      # build and install the GitHub flavor on a connected device
./gradlew :androidApp:assembleFdroidRelease   # F-Droid flavor: no network; unsigned without a key
./gradlew ktlintCheck :shared:testDebugUnitTest
python3 scripts/check_translations.py         # every locale has every string
```

Release builds are signed only when a keystore is provided through environment variables (see [`androidApp/build.gradle.kts`](androidApp/build.gradle.kts)); otherwise they come out unsigned, the way F-Droid builds them.

### Architecture

```
shared/                Kotlin Multiplatform: no Android, no UI, no strings
  domain/              TabexSchedule, CourseCalculator, ReminderPlanner, TabexGuide
  data/                CourseRepository on a KeyValueStore (SharedPreferences / NSUserDefaults)
  update/              update resolution for the GitHub build
androidApp/
  src/main/            Jetpack Compose UI, AlarmManager reminders, 17 locales
  src/github/          PackageInstaller-based updater
  src/fdroid/          no updater, no network
site/                  landing page, deployed to GitHub Pages
```

- **Kotlin Multiplatform**: the schedule, next-pill calculation, quiet hours and reminder planning are pure Kotlin with unit tests. iOS targets are registered on macOS hosts.
- **Jetpack Compose + Material 3** UI with Material You colours on Android 12+.
- **Exact alarms** via `AlarmManager`, restored after reboot, time change and app update.
- **CI**: every push runs translation checks, ktlint, unit tests and builds both flavors. Pushing a tag `X.Y` builds, signs and publishes the APK to GitHub Releases.

## Roadmap

- [x] Android app, 17 languages
- [x] GitHub Releases with a built-in updater, Obtainium
- [ ] F-Droid
- [ ] iOS

## Contributing

Issues and pull requests are welcome, especially **translations**, **new brands** (with a link to the leaflet) and **iOS**.

- Strings live in `androidApp/src/main/res/values*/strings.xml`. Every string must exist in all 17 locales; `python3 scripts/check_translations.py` checks that, plus plurals and placeholders.
- Code style is enforced by ktlint (`./gradlew ktlintFormat` fixes most of it).
- Course logic changes need unit tests in `shared/src/commonTest`.
- Please keep the app's scope: a reminder and intake log for the leaflet schedule. No dosing advice, no medical claims.

## License

[GPL-3.0-or-later](LICENSE).

Tabex® is a registered trademark of Sopharma AD. Desmoxan, Recigar, Asmoken, Decigatan, Defumoxan and all other product names mentioned are trademarks of their respective owners. This project is not affiliated with or endorsed by them.
