# Privacy Policy — Cytisine Tracker

_Last updated: 8 December 2026_

Cytisine Tracker ("the app", package `me.ivanosh.tabex`) is an independent personal reminder and intake log for the fixed 25-day schedule printed in the package leaflet of cytisine 1.5 mg tablets. This policy explains what happens with your data.

## Data we collect
**None.** The app does not collect, transmit, sell or share any personal or sensitive data.

- No account or sign-in.
- No analytics, advertising or tracking SDKs.
- The app never sends your course data, pill log or settings anywhere. There is no server of ours.

## Network access (update check)
The app is published in two builds:
- **F-Droid build** — has no internet permission at all and never connects to the network. It is updated by the F-Droid client.
- **GitHub build** (downloaded from GitHub Releases or via Obtainium) — has one network feature: an update check. At most once a day on launch (or when you tap *Check for updates*) it asks the public GitHub API (`api.github.com`) for the list of releases of this app, and, if you choose to update, downloads the new APK from GitHub. The request contains no personal data, only the app version in the User-Agent header; like any web request it reveals your IP address to GitHub, which processes it under the [GitHub Privacy Statement](https://docs.github.com/site-policy/privacy-policies/github-general-privacy-statement). You can turn the automatic check off in **Settings → Check for updates automatically**.

## Data stored on your device
Everything you enter stays **only on your device**, in the app's private storage:
- the start date and day of your course;
- the times you logged taking pills;
- cigarettes you logged;
- reminder settings.

This data is used solely to time your reminders and show your progress. You can delete it at any time with **Settings → Reset the course** or by uninstalling the app.

## Permissions
- **Notifications** — to remind you to take a pill.
- **Alarms & reminders (exact alarms)** — so reminders arrive on time.
- **Run at startup** — to restore reminders after the phone restarts.
- **Internet** and **Install apps** (GitHub build only) — to download and install app updates.

## Children
The app is intended for adults (18+) and is not directed at children.

## Medical disclaimer
The app is not a medical device. It does not diagnose, prescribe, calculate or change doses, does not provide medical advice and does not replace consultation with a doctor or pharmacist. Read the package leaflet before starting the course.

Product names of cytisine medicines mentioned in the store listing are trademarks of their respective owners. This app is not affiliated with or endorsed by them.

## Changes
If this policy changes, the updated version will be published at this address.

## Contact
ivanoshh@proton.me
