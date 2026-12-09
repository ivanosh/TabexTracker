<div align="center">

<img src="site/images/banner.png" alt="Cytisine Tracker: pill reminders for the Tabex® course" width="100%">

# Cytisine Tracker

**A free, open-source Android pill reminder for the 25-day Tabex® (cytisine) quit-smoking course.**<br>
Tap *Taken* when you take a pill, and the app tells you when the next one is due.
No account, no ads, no tracking.

[![Latest release](https://img.shields.io/github/v/release/ivanosh/TabexTracker?label=release&color=2e7d6b)](https://github.com/ivanosh/TabexTracker/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/ivanosh/TabexTracker/total?color=2e7d6b)](https://github.com/ivanosh/TabexTracker/releases)
[![CI](https://github.com/ivanosh/TabexTracker/actions/workflows/ci.yml/badge.svg)](https://github.com/ivanosh/TabexTracker/actions/workflows/ci.yml)
[![License: GPL v3](https://img.shields.io/badge/license-GPLv3-blue.svg)](LICENSE)
![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)

[<img src="https://img.shields.io/badge/Download-APK-2e7d6b?style=for-the-badge&logo=android&logoColor=white" height="40" alt="Download APK">](https://github.com/ivanosh/TabexTracker/releases/latest)
[<img src="https://github.com/ImranR98/Obtainium/blob/main/assets/graphics/badge_obtainium.png?raw=true" height="40" alt="Get it on Obtainium">](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/ivanosh/TabexTracker)
[<img src="https://img.shields.io/badge/Website-ivanosh.github.io-F4A261?style=for-the-badge" height="40" alt="Website">](https://ivanosh.github.io/TabexTracker/)

**[🌐 Website](https://ivanosh.github.io/TabexTracker/) · [🇷🇺 По-русски](#по-русски) · [⬇️ Releases](https://github.com/ivanosh/TabexTracker/releases)**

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

## Why this exists

Cytisine is an old, cheap smoking-cessation medicine (sold as **Tabex®** and under other names), but its course is fiddly: **100 tablets over 25 days**. You start with six a day, then take fewer with longer breaks, and each pill is timed from when you actually took the previous one. Miss the rhythm and you're doing arithmetic on a leaflet at 2 pm with a craving.

This app does the arithmetic.

## Features

| | |
| --- | --- |
| ⏰ **A reminder for every pill** | timed from when you *actually* took the last one, not from a fixed clock |
| ✅ **Log from the notification** | tap *Taken* without opening the app, or set the exact time later |
| 🌙 **Bedtime** | nothing scheduled at night; the course day changes at night, not at midnight |
| 🔁 **Gentle repeat** | if a pill hasn't been logged |
| 📅 **Progress** | today's pills, a 25-day calendar with completed and missed days, pills left |
| 🚬 **Smoking rule from the leaflet** | you may smoke between pills in the first days; quit **by day 5**. Optional cigarette counter |
| ▶️ **Start mid-course** | already on day 6? Enter the current day and the pills taken today |
| 📖 **Leaflet info** | how to take it, side effects, overdose signs, contraindications |
| 🌍 **17 languages** | English, Russian, Ukrainian, Kazakh, Polish, Bulgarian, Serbian (Cyrillic & Latin), Montenegrin, German, Czech, Romanian, Italian, Spanish, French, Portuguese, Dutch |
| 🔄 **Updates** | self-updating GitHub build (optional), or a fully offline F-Droid build |

## The 25-day schedule

The standard schedule from the leaflet of cytisine 1.5 mg tablets such as Tabex®. The app follows it exactly; check that your medicine's leaflet uses the same one.

| Days | Pills a day | Interval |
| --- | --- | --- |
| 1–3 | 6 | every 2 hours |
| 4–12 | 5 | every 2.5 hours |
| 13–16 | 4 | every 3 hours |
| 17–20 | 3 | every 5 hours |
| 21–25 | 1–2 | |

## Works with

Any cytisine (cytisinicline) **1.5 mg** product with the standard 25-day leaflet schedule above. Known brands:

| Medicine | Where it's sold |
| --- | --- |
| **Tabex®** | Bulgaria, Russia, Ukraine, Kazakhstan, Poland, Romania, Serbia and more |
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

Brands differ in form (tablets or capsules), not in the course. Always check that *your* leaflet uses the same 25-day schedule.

**Not supported:** the US investigational *cytisinicline* regimen (3 mg three times a day for 6–12 weeks). It's a different schedule.

## Why it's not on Google Play

It was supposed to be. Closed testing passed with enough testers, and then it hit a wall:

1. Google classified a **pill reminder** as a *medical* app and rejected it for an *"Inaccurate Health Apps Declaration"*. It wants **Medical → Medication and treatment management** ticked.
2. That category is **only available to organisation developer accounts**. I'm an individual developer.
3. Without that category, the app is rejected as a medical app. With it, my account isn't allowed to publish.

So a free, offline reminder app with no ads and no data collection, written by one person for people going through a quit-smoking course, can't get past a form. Here it is on GitHub instead, under the GPL.

## Install

| Source | Updates | Network access |
| --- | --- | --- |
| **[Obtainium](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/ivanosh/TabexTracker)** (recommended) | automatic, via Obtainium | update check only |
| **[GitHub Releases](https://github.com/ivanosh/TabexTracker/releases/latest)**: download the `.apk` | built-in updater | update check only |
| **F-Droid** *(submission in progress)* | via F-Droid | none (no internet permission) |

- The GitHub build checks `api.github.com` for a newer release at most once a day and asks before installing. That's its only network request. Turn it off in **Settings → Check for updates automatically**.
- Every [release](https://github.com/ivanosh/TabexTracker/releases) lists the APK's SHA-256 and the signing certificate fingerprint.
- GitHub and F-Droid builds are signed with different keys, so one can't be installed over the other. To switch, uninstall and install the other build, then use *Already taking* to continue from your current day.

## Privacy

Everything you enter (course start, pill times, cigarettes, settings) is stored **only on your device**. No account, no analytics, no ads, no crash reporting. See the [privacy policy](docs/privacy-policy.md).

## ⚠️ Medical disclaimer

This app is **not a medical device** and gives no medical advice. It doesn't diagnose, prescribe, or calculate or change doses. It only shows the standard schedule printed in the leaflet and records what you log. Read your medicine's leaflet and **consult your doctor or pharmacist** before starting.

Cytisine is contraindicated, among other things, in acute myocardial infarction or after a recent stroke, unstable angina, severe atherosclerosis, arrhythmias, severe hypertension, pregnancy and breastfeeding, in people under 18 or over 65, and in hypersensitivity to any of the ingredients.

## По-русски

**Cytisine Tracker** — бесплатное приложение с открытым кодом для 25-дневного курса **Табекс®** (цитизин). Оно напоминает о каждой таблетке, считая время от фактического приёма предыдущей, и учитывает отбой. Отметить приём можно прямо из уведомления. Есть календарь курса, счётчик сигарет и правило из инструкции: бросить курить не позднее 5-го дня. Работает без интернета, без рекламы и регистрации, интерфейс полностью на русском.

Подходит для любого цитизина 1,5 мг с той же 25-дневной схемой: **Табекс®**, **Рецигар**, **Табенова**, **Табакетте**, **Никуриллы**, **Десигартен**, **Никозам**, **Цитизин**, а также **Desmoxan**, **Asmoken** и других (полный список выше). Проверьте, что схема в инструкции к вашему препарату совпадает.

[Скачать APK](https://github.com/ivanosh/TabexTracker/releases/latest) · [Сайт на русском](https://ivanosh.github.io/TabexTracker/ru/) · [Obtainium](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/ivanosh/TabexTracker)

<p align="center">
  <img src="site/images/ru/today.png" width="24%" alt="Экран «Сегодня»">
  <img src="site/images/ru/course.png" width="24%" alt="Экран «Курс»">
  <img src="site/images/ru/bedtime.png" width="24%" alt="Учитывает отбой">
  <img src="site/images/ru/guide.png" width="24%" alt="Инструкция">
</p>

Это не медицинское изделие и не замена консультации врача. Перед началом курса прочитайте инструкцию и посоветуйтесь с врачом или фармацевтом.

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
- **Jetpack Compose + Material 3** UI in [`androidApp`](androidApp/src/main/java/me/ivanosh/tabex), with Material You colours on Android 12+.
- **Exact alarms** via `AlarmManager`, restored after reboot, time change and app update.
- **Two flavors**: `github` (adds `INTERNET` + `REQUEST_INSTALL_PACKAGES` and a [`PackageInstaller`-based updater](androidApp/src/github/java/me/ivanosh/tabex/update/GithubUpdater.kt) that verifies the APK's SHA-256), and `fdroid` (neither). CI fails if the F-Droid APK ever requests network access.
- **Releases**: pushing a tag `X.Y` makes [CI](.github/workflows/release.yml) build, sign and publish the APK to GitHub Releases. The [website](site/) deploys to GitHub Pages from `site/`.

## Contributing

Issues and PRs are welcome, especially **translations** and **iOS**. Strings live in `androidApp/src/main/res/values*/strings.xml`; run `python3 scripts/check_translations.py` before sending a PR.

## License

[GPL-3.0-or-later](LICENSE).

Tabex® is a registered trademark of Sopharma AD. Desmoxan, Recigar, Asmoken, Decigatan, Defumoxan and all other product names mentioned are trademarks of their respective owners. This project is not affiliated with or endorsed by them.
