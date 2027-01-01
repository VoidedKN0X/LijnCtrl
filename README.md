# LijnCtrl

**Live De Lijn departures for your stops.**

[![Latest release](https://img.shields.io/github/v/release/VoidedKN0X/LijnCtrl?label=download)](https://github.com/VoidedKN0X/LijnCtrl/releases/latest) ![Android 15+](https://img.shields.io/badge/Android-15%2B-3DDC84?logo=android&logoColor=white) [![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-blue)](LICENSE) ![Telemetry-free](https://img.shields.io/badge/telemetry-none-brightgreen) [![Sponsor](https://img.shields.io/badge/sponsor-GitHub-ea4aaa?logo=githubsponsors&logoColor=white)](https://github.com/sponsors/VoidedKN0X)

LijnCtrl is an Android app for De Lijn buses and trams in Flanders, built on De Lijn's open data with your own free API key.

Part of the [Ctrl series](#the-ctrl-series) by VKNXWorks.

<a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/VoidedKN0X/LijnCtrl"><img src=".github/assets/badge_obtainium.png" alt="Get it on Obtainium" height="80"></a> <a href="https://voidedkn0x.github.io/CtrlF-Droid/"><img src=".github/assets/badge_ctrlf-droid.png" alt="Get it from our F-Droid repo" height="80"></a>

## Screenshots

<p>
<img src=".github/assets/screenshots/1-stops.png" width="200" alt="Stops">
<img src=".github/assets/screenshots/2-stop.png" width="200" alt="Stop">
<img src=".github/assets/screenshots/3-departures.png" width="200" alt="Departures">
<img src=".github/assets/screenshots/4-search.png" width="200" alt="Search">
<img src=".github/assets/screenshots/5-stops-light.png" width="200" alt="Stops light">
</p>

## Features

- **Stops tab** with your saved stops and lines; each stop shows its next departures, refreshing live every 30 seconds
- **Live times** from the bus or tram's position, with how late or early it is, topped up with the timetable so quiet stops and lines without live data never look empty; cancelled trips are crossed out
- **Line badges in De Lijn's own colours**, with the number that's on the bus or tram
- **Stop pages** with the next 30 departures, the lines that call there, and today's disruptions and diversions
- **Full timetable** for any stop, today or the next six days, per hour and per line
- **Trip pages**: every stop of a bus or tram run, with live times while it's on the road, and a **Share** button that sends the departure (line, destination, your stop and its time, live or timetable) to any app
- **Line pages**: both directions stop by stop, where the next vehicles are heading, and the line's disruptions
- **Route planner** from your location, a stop or an address to anywhere, leaving now, at a time or arriving by a time; planned by Transitous with every Belgian operator, trains included, and live delays, with each route shown on a map (which can follow your location) and your recent routes one tap away. Each walk in a route can be handed to **MapsCtrl** (or another map app) for walking directions
- **Live buses and trams** on the trip map, the route map and the line map (every vehicle on the line), with their line number and heading (needs De Lijn's free GTFS Realtime key). When De Lijn's live feed says how full a bus or tram is, the map shows it (for example "Few seats free"), and service alerts in that feed for a stop show on the stop's page
- **Go home / Go to work** in one tap, also as launcher shortcuts on the app icon (or on your home screen), a **departures board** of every bus leaving near you, and **line filters** so a stop only shows the lines you take
- **Trip guidance**: follow a planned route with a notification that tells you when to leave, when your bus is coming and when to get off, with live times. On Android 16 and newer the notification is a **Live Update**: it sits in the status bar chip and at the top of the lock screen, counts down to your next step and shows the journey's legs as a progress bar
- **"Your bus leaves in X minutes" alerts**: from a departure, get a notification 2 to 30 minutes before it leaves your stop, set as far ahead as you like today. Shortly before, LijnCtrl checks the live time and moves the alert with it; the alert shows the line, where it's going, your stop and the minutes left, and tells you if the trip is cancelled. No running notification while it waits, and no permission of its own is needed (exact alarms are optional, see Permissions)
- **"Time to leave" reminders** (optional) for the route between Home and Work, one for each way: pick the time and the days of the week (Monday to Friday to start with), and LijnCtrl reminds you to leave. They work without a connection and no service runs in between (Android's alarm clock wakes LijnCtrl up). With Transitous on, the reminder also names the first departure; tap it to see the route planned from now. Android may show a reminder up to an hour late while the phone lies still, unless you let LijnCtrl set exact alarms (offered on the Leave reminders page; bus alerts then come on the minute too). A reminder that would come more than an hour late (the phone was off) is skipped
- **Disruption alerts** (optional) when De Lijn reports a new disruption on your saved stops or lines
- **Search** for stops by name (in any word order) or the number on their sign, lines by number, every stop in a town, and (if you switch it on) shops, addresses and landmarks with the stops around them
- **Departures of other Belgian operators:** with Transitous on, Search also finds NMBS/SNCB stations and STIB/MIVB and TEC stops; opening one shows its next departures with line, destination, operator and platform, live for NMBS/SNCB and TEC (STIB/MIVB timetable only), from Transitous's open API without any extra key
- **Nearby** stops as a list or on an OpenStreetMap map
- **Disruptions on the departure board**: a departure hit by a disruption or diversion shows a warning you can tap open for the full message, and trip pages list the disruptions on their line
- **Disruption messages** in English, Dutch, French or German: your phone's language until you pick one in Settings
- **Export and import** your saved stops and lines, line filters, Home and Work and settings to a file (never your API keys, PIN or app lock and privacy switches); an import shows what it replaces and asks first
- **API keys on more than one device:** export them to a file of their own, always encrypted with a password you choose, and import it on another phone or in [LijnCtrl for Linux](https://github.com/VoidedKN0X/LijnCtrl-Linux), also from the first page of a new install
- **Rename** saved stops ("Home", "Work") and put them in your own order
- **Short vibrations** when you switch tabs, flip a switch or type your PIN; a firmer one after a wrong PIN. They are Android's own touch feedback, which has its setting in Android
- **English, Dutch, French and German**, following your phone's language (no language setting in the app; disruption messages have their own setting, which follows the phone until you change it)
- **Minutes to go or clock times**, always in Belgian time
- **App lock** with its own PIN and optional fingerprint unlock; your API key stays encrypted with the PIN while the app is locked
- **Hide in screenshots** and **Hide in recent apps**, two separate switches, both off by default

## Requirements

- Android 15 or newer, on a 64-bit ARM phone (nearly every phone from the last several years)
- A free De Lijn API key (see [Getting started](#getting-started))
- **Google-free and de-Googled:** no Google Play services, Firebase or other Google services, and the app never contacts Google. It works the same on de-Googled phones (GrapheneOS, CalyxOS, /e/OS, LineageOS without Google apps). Nearby uses Android's own location service.

## Install

1. Download the latest `.apk` file from the [Releases page](https://github.com/VoidedKN0X/LijnCtrl/releases/latest).
2. Open it on your phone. Android may ask you to allow installing apps from your browser or file manager.
3. Updates install over the old version. Your settings and saved stops are kept.

**Automatic updates:** on your phone, tap one of the buttons below.

- **Obtainium:** install [Obtainium](https://github.com/ImranR98/Obtainium) first. The button adds LijnCtrl and installs every new release for you.
- **F-Droid:** adds the [CtrlF-Droid repo](https://voidedkn0x.github.io/CtrlF-Droid/) to F-Droid, Droid-ify or Neo Store, with every Ctrl app and automatic updates.

<a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/VoidedKN0X/LijnCtrl"><img src=".github/assets/badge_obtainium.png" alt="Get it on Obtainium" height="80"></a> <a href="https://voidedkn0x.github.io/CtrlF-Droid/"><img src=".github/assets/badge_ctrlf-droid.png" alt="Get it from our F-Droid repo" height="80"></a>

If the Obtainium button doesn't open the app, add `https://github.com/VoidedKN0X/LijnCtrl` in Obtainium by hand.

## Getting started

1. Make a free account on De Lijn's developer portal, [data.delijn.be](https://data.delijn.be/).
2. Under **Products**, subscribe to the free **Open Data** product. One key covers both APIs LijnCtrl uses: departures (Core API) and stop search (Search API).
3. Copy your primary key from your profile on the portal, paste it into LijnCtrl and tap **Check and save**.
4. Find your stops with **Search** or **Nearby** and tap the star to add them to the **Stops** tab.

Your API key, **Settings** and About are behind the profile picture at the top right.

## App lock

Turn it on under the profile picture › **Settings > Privacy and security > App lock**. It's off until you turn it on.

- **Its own app PIN** of at least 6 digits, separate from your phone's screen lock. Very obvious PINs such as 111111 or 123456 are refused.
- **Unlock with fingerprint** (optional) only accepts strong biometrics, such as the fingerprint sensor, checked by the phone's secure hardware. Face unlock that only uses the camera isn't accepted. Turning it on asks for your app PIN first. The PIN is still needed after the phone restarts and at least every 72 hours, and adding a new fingerprint to the phone turns fingerprint unlock off until you turn it on again.
- **Your API key is encrypted with the PIN while LijnCtrl is locked.** The key only exists in memory while the app is unlocked and is wiped the moment it locks. The PIN itself is never stored: it's stretched with 600,000 rounds of PBKDF2 and mixed with a key held in the phone's secure hardware, so a copy of the app's files isn't enough to guess it on a computer.
- **Wrong PINs:** after 5 tries you wait 30 seconds, doubling up to 15 minutes. Restarting the app or the phone, or changing the clock, doesn't skip the wait.
- **Lock again:** as soon as you leave the app (the default), after 1, 5 or 15 minutes or 1 hour away, or only when the app restarts. Opening a link, the location settings or the location permission question don't count as leaving, unless you stay away for more than 5 minutes.
- **Change app PIN** asks for your current PIN first, and turning the app lock off asks for the PIN too.
- **Forgot your PIN?** It can't be recovered, and the lock can only go together with everything it protects. The lock screen lists what LijnCtrl erases on the phone (your API keys, Home and Work, saved stops and lines, recent routes, reminders, bus alerts and settings) and asks twice; then the app closes and starts as if it was just installed. Your API key itself stays valid at De Lijn. If the phone has a screen lock, you confirm with it first.
- **With the app lock on**, the recent-apps screen always shows a blank card.
- **Bus alerts while locked:** while an alert is set, a copy of the API key stays in LijnCtrl's memory (never on storage) so the alert can check the live time after the app locks. If Android ends LijnCtrl in the meantime, the alert still goes off, at the last known time.

Two more switches in the same section work with or without the app lock, and are both off until you turn them on:

- **Hide in screenshots**: screenshots and screen recordings show a blank screen (and so does the recent-apps view).
- **Hide in recent apps**: the recent-apps view shows a blank card instead of LijnCtrl. Screenshots still work.

The API key screen and the lock and PIN screens are always kept out of screenshots and recordings, whatever these switches say.

**Nothing can be drawn over the lock screen or PIN pad.** While the lock screen, a PIN screen or a confirmation (such as removing your API key or **Forgot PIN?**) is showing, other apps' floating windows such as chat heads are hidden, so they can't cover a button to trick you into tapping it. Apps that aren't real accessibility tools also can't read the lock and PIN screens; screen readers such as TalkBack still work. Floating windows show again as soon as those screens close.

## Tips and troubleshooting

- **"De Lijn didn't accept your API key"**: check that your subscription to the Open Data product is active on data.delijn.be, then paste the key again under the profile picture › **Change API key**.
- **Times without the live mark** are the timetable: De Lijn has no live position for that trip right now.
- **Nearby can't find you**: check that location is on, and try outside or near a window. LijnCtrl only reads your location when you open Nearby or tap **Find stops near me**.
- **A stop you know isn't in Search**: try the number on its sign, or search for the town and pick **All stops in …**. On the Nearby tab, a larger distance can be set under **Settings > Nearby**, or use the map.
- **A shop or address isn't a stop name**: switch on **Search addresses and places** in Settings (or tap **Turn on** in Search), then search for it; it shows under **Places and addresses**, with the stops around it.
- **The Plan tab asks to turn on Transitous**: routes are planned by Transitous, which receives the start and end of the routes you plan, so it's only used once you agree (at setup, on the Plan tab or under **Settings > Route planner**).
- **No departures soon**: **Full timetable** on the stop page shows when the next ones are, today or on another day.

## Check a download

Every release is built from this repo by [the build workflow](.github/workflows/build.yml) on GitHub Actions and signed with the same release key. Android refuses an update signed with a different key, and the CtrlF-Droid repo only accepts APKs signed with this one. The signing key is kept away from the build: one job builds the APK without any secrets, and a separate job that runs no code from this repo signs it and checks the signature against the fingerprint below. Its SHA-256 certificate fingerprint is:

```
FA:BA:C3:F4:A9:95:15:D9:C2:FF:5C:8B:9E:E5:4E:8D:B2:AD:44:EF:87:78:D0:35:CB:E5:0E:C9:33:32:3E:30
```

Advanced users can compare it with [AppVerifier](https://github.com/soupslurpr/AppVerifier).

- The APK's SHA-256 checksum is at the bottom of each release's notes. Compare it with `sha256sum LijnCtrl-vX.Y.Z.apk` (or `Get-FileHash` on Windows).
- Each release also has a signed build provenance attestation. With the [GitHub CLI](https://cli.github.com/), `gh attestation verify LijnCtrl-vX.Y.Z.apk -R VoidedKN0X/LijnCtrl` proves the APK was built by this repo's build workflow from the tagged commit, not uploaded by hand.

## Permissions

Every permission LijnCtrl has, and what it's for:

| Permission | What LijnCtrl uses it for |
| --- | --- |
| Internet (`INTERNET`) | Departures, stops and disruptions from De Lijn's API, map tiles from OpenStreetMap and, if you turn it on, route planning with Transitous (see [Privacy](#privacy)) |
| Network state (`ACCESS_NETWORK_STATE`) | Only checking for disruptions when the phone is online |
| Location (`ACCESS_COARSE_LOCATION`, `ACCESS_FINE_LOCATION`) | Stops near you, routes from "My location" and your position on the route map. Only asked for when you first use one of these, and read from Android's own location service |
| Notifications (`POST_NOTIFICATIONS`) | Bus alerts, "time to leave" reminders, disruption alerts and trip guidance; asked for when you turn one of them on |
| Alarms & reminders (`SCHEDULE_EXACT_ALARM`) | Optional and off until you allow it in Android's settings (the Leave reminders page takes you there): "time to leave" reminders and bus alerts then come on the minute. Without it they use Android's ordinary alarms, which can be late while the phone lies still |
| Foreground service (`FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_DATA_SYNC`) | Keeping trip guidance running, with its notification showing, while you're in another app (bus alerts use Android's alarm clock instead and need no permission of their own) |
| Run at startup (`RECEIVE_BOOT_COMPLETED`) | Setting the disruption checks (Android's WorkManager) and the "time to leave" reminders up again after the phone restarts; LijnCtrl's own part of this is switched off unless a reminder is on |
| Prevent phone from sleeping (`WAKE_LOCK`) | Keeping the phone awake for the few seconds a disruption check takes (added by WorkManager) |
| Live Updates (`POST_PROMOTED_NOTIFICATIONS`) | Android 16 and newer: lets the trip guidance notification ask to be shown as a Live Update (status bar chip, top of the lock screen). Granted at install, no prompt; you can turn Live Updates off for LijnCtrl in Android's notification settings |
| Biometrics (`USE_BIOMETRIC`) | Optional fingerprint unlock for the app lock |
| Hide other apps' floating windows (`HIDE_OVERLAY_WINDOWS`) | Hide other apps' floating windows over the PIN screen, the lock screen and confirmations, so nothing can be drawn over them to trick a tap |

Android also lists a "dynamic receiver" permission (`DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`) that AndroidX adds to every app so only LijnCtrl itself can send it internal broadcasts; it gives the app no access to anything. LijnCtrl has no camera, microphone, contacts, storage or phone permissions, and no background location: your location is only read while the app is open.

## Privacy

**Telemetry-free.** LijnCtrl has no analytics, crash reporting, usage stats or tracking of any kind, and no servers of its own. It only talks to De Lijn's API (api.delijn.be), over HTTPS; every other address is refused. The exceptions are the maps and, if you turn it on, Transitous for route planning and address search, both below. Your API key is stored encrypted on the phone (and with your app PIN while the app lock is on) and is only sent to De Lijn. Live vehicle positions come from De Lijn too (its GTFS Realtime feed on api.delijn.be), only while a map with live vehicles is open and only if you've added that key, which is stored encrypted like the main one. Alerts are worked out on the phone from De Lijn's data; disruption alerts check De Lijn every half hour only while that switch is on. Your saved stops and recent routes stay on the phone (recent routes can be switched off in Settings). They're stored encrypted there, together with your saved lines and your Home and Work places (AES-256-GCM, with a key that's protected by the phone's secure hardware and never leaves the phone), so a copy of LijnCtrl's files taken off the phone doesn't show them; an older version of LijnCtrl can't read that file, so don't install one over this version. Your location is read only when you ask for nearby stops or plan a route from "My location" (including with the Go home / Go to work shortcuts), sent only to De Lijn to look up stops or, for routes, to Transitous, and never kept.

**Route planning and address search** use [Transitous](https://transitous.org) (api.transitous.org), a free, open-source community planner, and only once you turn on **Use Transitous** (at setup, on the Plan tab or in Settings). Then the start, end and time of each route you plan, and the addresses and places you type in Search or in From and To, go to Transitous over its own connection that can't reach anything else. De Lijn's open data can't plan routes or search addresses, which is why. A "time to leave" reminder, while Transitous is on, sends Home and Work to it once at the reminder's time to find the first departure; with Transitous off the reminder contacts nobody. De Lijn stops are always searched with De Lijn. When you open a stop or station of another operator from Search, its id goes to Transitous to fetch its departures, every 30 seconds while that page is open. Transitous's data sources are listed at [transitous.org/sources](https://transitous.org/sources/).

**The maps** (Nearby, route and trip maps) load its map tiles from OpenStreetMap (tile.openstreetmap.org), which sees the area you're looking at, the same as any website with a map. Tiles are only loaded while the map is open and are cached on the phone. Everything else still only comes from De Lijn. The map library knows other tile servers too, but LijnCtrl only ever uses OpenStreetMap's.

**Links:** the De Lijn developer portal (data.delijn.be), Transitous's source list, and the Support, Report a bug, Source code and Licence rows under About open in your browser, only when you tap them. LijnCtrl itself never contacts them.

LijnCtrl isn't made or endorsed by De Lijn. Departures, stops and disruptions come from [De Lijn's open data](https://data.delijn.be/).

## Security

Found a security problem? Please don't open a public issue: [report it privately](https://github.com/VoidedKN0X/LijnCtrl/security/advisories/new). [SECURITY.md](SECURITY.md) says what counts, which versions get fixes and how releases are built and protected.

## Build from source

You need [Android Studio](https://developer.android.com/studio), or JDK 17 and the Android SDK.

1. Clone the repo:
   ```bash
   git clone https://github.com/VoidedKN0X/LijnCtrl.git
   cd LijnCtrl
   ```
2. Build the app:
   ```bash
   ./gradlew assembleDebug
   ```
   On Windows, use `gradlew.bat assembleDebug`.
3. The APK is in `app/build/outputs/apk/debug/`. Copy it to your phone and install it.

Or open the folder in Android Studio and press **Run** with your phone connected.

Every library and Gradle plugin download is checked against the SHA-256 checksums in `gradle/verification-metadata.xml`; the build stops if anything doesn't match. When a dependency or plugin changes, run the **Dependency verification metadata** workflow (Actions tab), check the diff of the file it prints, and commit the new file in the same push. On Windows or macOS, Android's `aapt2` tool is a different download that isn't listed, so add `--dependency-verification=lenient` to local builds there.

## Support the project

LijnCtrl is free and open source. If it's useful to you, tap **Support LijnCtrl** under **About** on the You page (tap the profile picture) to sponsor development on [GitHub Sponsors](https://github.com/sponsors/VoidedKN0X). Found a problem or have an idea? Tap **Report a bug** in the same section, or [open an issue](https://github.com/VoidedKN0X/LijnCtrl/issues). Starring the repo helps too.

## The Ctrl series

Native apps for self-hosted services and everyday tools, all with the same Ctrl Tonal design, dark or light with your phone. Most of them exist for Android and for Linux phones (postmarketOS / Phosh). The Android apps install from their Releases page or the [CtrlF-Droid](https://github.com/VoidedKN0X/CtrlF-Droid) F-Droid repo, the Linux apps with apk from the [Ctrl apk repository](https://github.com/VoidedKN0X/ctrl-apk).

| App | What it's for | Android | Linux |
| --- | --- | --- | --- |
| AdCtrl | Control your AdGuard Home DNS server | [AdCtrl](https://github.com/VoidedKN0X/AdCtrl) | [AdCtrl-Linux](https://github.com/VoidedKN0X/AdCtrl-Linux) |
| ArrCtrl | Radarr, Sonarr, Prowlarr, Bazarr, qBittorrent, autobrr and Cleanuparr in one app | [ArrCtrl](https://github.com/VoidedKN0X/ArrCtrl) | [ArrCtrl-Linux](https://github.com/VoidedKN0X/ArrCtrl-Linux) |
| AskCtrl | Chat with Claude, OpenAI and your own AI servers, with your own keys | [AskCtrl](https://github.com/VoidedKN0X/AskCtrl) | [AskCtrl-Linux](https://github.com/VoidedKN0X/AskCtrl-Linux) |
| AuthCtrl | Offline two-factor authenticator with an encrypted vault | [AuthCtrl](https://github.com/VoidedKN0X/AuthCtrl) | [AuthCtrl-Linux](https://github.com/VoidedKN0X/AuthCtrl-Linux) |
| BeamCtrl | TV remote for phones with an IR blaster | [BeamCtrl](https://github.com/VoidedKN0X/BeamCtrl) | – |
| BinCtrl | Waste collection calendar for Belgium, with reminders | [BinCtrl](https://github.com/VoidedKN0X/BinCtrl) | [BinCtrl-Linux](https://github.com/VoidedKN0X/BinCtrl-Linux) |
| CallCtrl | Phone app: dialer, call history and in-call screen | [CallCtrl](https://github.com/VoidedKN0X/CallCtrl) | – |
| CameraCtrl | Private camera with RAW (DNG) on every lens | [CameraCtrl](https://github.com/VoidedKN0X/CameraCtrl) | [CameraCtrl-Linux](https://github.com/VoidedKN0X/CameraCtrl-Linux) |
| ChatCtrl | Matrix chat client for matrix.org and self-hosted Synapse | [ChatCtrl](https://github.com/VoidedKN0X/ChatCtrl) | [ChatCtrl-Linux](https://github.com/VoidedKN0X/ChatCtrl-Linux) |
| ClockCtrl | Alarms, timers, stopwatch and world clock | [ClockCtrl](https://github.com/VoidedKN0X/ClockCtrl) | [ClockCtrl-Linux](https://github.com/VoidedKN0X/ClockCtrl-Linux) |
| ContactCtrl | Contacts: browse, edit, import and export | [ContactCtrl](https://github.com/VoidedKN0X/ContactCtrl) | – |
| CordCtrl | Unofficial, native Discord client | [CordCtrl](https://github.com/VoidedKN0X/CordCtrl) | [CordCtrl-Linux](https://github.com/VoidedKN0X/CordCtrl-Linux) |
| CraftyCtrl | Manage Minecraft servers on Crafty Controller | [CraftyCtrl](https://github.com/VoidedKN0X/CraftyCtrl) | [CraftyCtrl-Linux](https://github.com/VoidedKN0X/CraftyCtrl-Linux) |
| DateCtrl | Calendar for the calendars on your phone and your accounts | [DateCtrl](https://github.com/VoidedKN0X/DateCtrl) | [DateCtrl-Linux](https://github.com/VoidedKN0X/DateCtrl-Linux) |
| DiagCtrl | Offline phone tests and reports | [DiagCtrl](https://github.com/VoidedKN0X/DiagCtrl) | – |
| DocCtrl | Private, offline viewer for PDFs, e-books and comics | [DocCtrl](https://github.com/VoidedKN0X/DocCtrl) | [DocCtrl-Linux](https://github.com/VoidedKN0X/DocCtrl-Linux) |
| FilesCtrl | File manager with NFS, SMB, SFTP, FTP and WebDAV | [FilesCtrl](https://github.com/VoidedKN0X/FilesCtrl) | [FilesCtrl-Linux](https://github.com/VoidedKN0X/FilesCtrl-Linux) |
| FluxCtrl | Native Fluxer chat client with voice and video calls | [FluxCtrl](https://github.com/VoidedKN0X/FluxCtrl) | [FluxCtrl-Linux](https://github.com/VoidedKN0X/FluxCtrl-Linux) |
| FrigateCtrl | Watch and review your Frigate NVR cameras | [FrigateCtrl](https://github.com/VoidedKN0X/FrigateCtrl) | [FrigateCtrl-Linux](https://github.com/VoidedKN0X/FrigateCtrl-Linux) |
| GalleryCtrl | Private, offline gallery with an encrypted vault | [GalleryCtrl](https://github.com/VoidedKN0X/GalleryCtrl) | [GalleryCtrl-Linux](https://github.com/VoidedKN0X/GalleryCtrl-Linux) |
| HomeCtrl | Native app for your Home Assistant | [HomeCtrl](https://github.com/VoidedKN0X/HomeCtrl) | [HomeCtrl-Linux](https://github.com/VoidedKN0X/HomeCtrl-Linux) |
| ImmichCtrl | Photos and backup for your Immich server | [ImmichCtrl](https://github.com/VoidedKN0X/ImmichCtrl) | [ImmichCtrl-Linux](https://github.com/VoidedKN0X/ImmichCtrl-Linux) |
| JellyCtrl | Movies, shows, music and Live TV from Jellyfin | [JellyCtrl](https://github.com/VoidedKN0X/JellyCtrl) | [JellyCtrl-Linux](https://github.com/VoidedKN0X/JellyCtrl-Linux) |
| **LijnCtrl** (this app) | Live De Lijn bus and tram departures | [LijnCtrl](https://github.com/VoidedKN0X/LijnCtrl) | [LijnCtrl-Linux](https://github.com/VoidedKN0X/LijnCtrl-Linux) |
| LinkCtrl | Connect your phone and computer (KDE Connect) | [LinkCtrl](https://github.com/VoidedKN0X/LinkCtrl) | [LinkCtrl-Linux](https://github.com/VoidedKN0X/LinkCtrl-Linux) |
| LumenCtrl | Private, offline photo and video editor | [LumenCtrl](https://github.com/VoidedKN0X/LumenCtrl) | [LumenCtrl-Linux](https://github.com/VoidedKN0X/LumenCtrl-Linux) |
| MailCtrl | Email for Gmail and Proton Mail | [MailCtrl](https://github.com/VoidedKN0X/MailCtrl) | [MailCtrl-Linux](https://github.com/VoidedKN0X/MailCtrl-Linux) |
| MapsCtrl | Private, offline maps and navigation | [MapsCtrl](https://github.com/VoidedKN0X/MapsCtrl) | [MapsCtrl-Linux](https://github.com/VoidedKN0X/MapsCtrl-Linux) |
| MemoCtrl | Notes on your Memos server | [MemoCtrl](https://github.com/VoidedKN0X/MemoCtrl) | [MemoCtrl-Linux](https://github.com/VoidedKN0X/MemoCtrl-Linux) |
| NaviCtrl | Music player for Navidrome servers | [NaviCtrl](https://github.com/VoidedKN0X/NaviCtrl) | [NaviCtrl-Linux](https://github.com/VoidedKN0X/NaviCtrl-Linux) |
| NtfyCtrl | Shared ntfy push service for the Ctrl apps, with topics and history | – | [NtfyCtrl-Linux](https://github.com/VoidedKN0X/NtfyCtrl-Linux) |
| PaperCtrl | Scan and browse documents on Paperless-ngx | [PaperCtrl](https://github.com/VoidedKN0X/PaperCtrl) | [PaperCtrl-Linux](https://github.com/VoidedKN0X/PaperCtrl-Linux) |
| PrintCtrl | Bambu Lab printers through Bambuddy, and Spoolman spools | [PrintCtrl](https://github.com/VoidedKN0X/PrintCtrl) | [PrintCtrl-Linux](https://github.com/VoidedKN0X/PrintCtrl-Linux) |
| ProxCtrl | Manage your Proxmox VE server | [ProxCtrl](https://github.com/VoidedKN0X/ProxCtrl) | [ProxCtrl-Linux](https://github.com/VoidedKN0X/ProxCtrl-Linux) |
| RecorderCtrl | Private, offline voice recorder | [RecorderCtrl](https://github.com/VoidedKN0X/RecorderCtrl) | [RecorderCtrl-Linux](https://github.com/VoidedKN0X/RecorderCtrl-Linux) |
| ReelCtrl | Video and music player for the files on your phone and network streams | [ReelCtrl](https://github.com/VoidedKN0X/ReelCtrl) | [ReelCtrl-Linux](https://github.com/VoidedKN0X/ReelCtrl-Linux) |
| RideCtrl | Offline maintenance, fuel and mod log for your vehicles | [RideCtrl](https://github.com/VoidedKN0X/RideCtrl) | [RideCtrl-Linux](https://github.com/VoidedKN0X/RideCtrl-Linux) |
| SeerrCtrl | Request movies and shows on Seerr / Jellyseerr | [SeerrCtrl](https://github.com/VoidedKN0X/SeerrCtrl) | [SeerrCtrl-Linux](https://github.com/VoidedKN0X/SeerrCtrl-Linux) |
| SendCtrl | Send files and text to nearby devices with LocalSend | [SendCtrl](https://github.com/VoidedKN0X/SendCtrl) | [SendCtrl-Linux](https://github.com/VoidedKN0X/SendCtrl-Linux) |
| ShutterCtrl | Remote control and photo transfer for Canon cameras | [ShutterCtrl](https://github.com/VoidedKN0X/ShutterCtrl) | – |
| SkyCtrl | Weather, air quality, pollen and warnings for your places | [SkyCtrl](https://github.com/VoidedKN0X/SkyCtrl) | [SkyCtrl-Linux](https://github.com/VoidedKN0X/SkyCtrl-Linux) |
| SoundCtrl | JBL headphones and speakers, without the account | [SoundCtrl](https://github.com/VoidedKN0X/SoundCtrl) | – |
| SumCtrl | Offline calculator, unit converter and work tools | [SumCtrl](https://github.com/VoidedKN0X/SumCtrl) | [SumCtrl-Linux](https://github.com/VoidedKN0X/SumCtrl-Linux) |
| SynapseCtrl | Administer your Matrix Synapse server | [SynapseCtrl](https://github.com/VoidedKN0X/SynapseCtrl) | [SynapseCtrl-Linux](https://github.com/VoidedKN0X/SynapseCtrl-Linux) |
| TalkCtrl | Cardo intercom settings, radio and updates | [TalkCtrl](https://github.com/VoidedKN0X/TalkCtrl) | – |
| TapoCtrl | Tapo plugs, bulbs and cameras on your home network | [TapoCtrl](https://github.com/VoidedKN0X/TapoCtrl) | [TapoCtrl-Linux](https://github.com/VoidedKN0X/TapoCtrl-Linux) |
| TextCtrl | Private SMS and MMS messaging | [TextCtrl](https://github.com/VoidedKN0X/TextCtrl) | – |
| TrueCtrl | Monitor and manage your TrueNAS server | [TrueCtrl](https://github.com/VoidedKN0X/TrueCtrl) | [TrueCtrl-Linux](https://github.com/VoidedKN0X/TrueCtrl-Linux) |
| TubeCtrl | YouTube without ads, with SponsorBlock, Return YouTube Dislike and DeArrow | [TubeCtrl](https://github.com/VoidedKN0X/TubeCtrl) | [TubeCtrl-Linux](https://github.com/VoidedKN0X/TubeCtrl-Linux) |
| VaultCtrl | Bitwarden and Vaultwarden password manager | [VaultCtrl](https://github.com/VoidedKN0X/VaultCtrl) | [VaultCtrl-Linux](https://github.com/VoidedKN0X/VaultCtrl-Linux) |
| WakeCtrl | Keep the screen awake, per app or while charging | [WakeCtrl](https://github.com/VoidedKN0X/WakeCtrl) | – |
| WrtCtrl | Manage your OpenWrt router | [WrtCtrl](https://github.com/VoidedKN0X/WrtCtrl) | [WrtCtrl-Linux](https://github.com/VoidedKN0X/WrtCtrl-Linux) |

## License

LijnCtrl is licensed under the [GNU General Public License v3.0](LICENSE). © VKNXWorks

LijnCtrl bundles no fonts: it uses your phone's own fonts. The map uses [osmdroid](https://github.com/osmdroid/osmdroid) (Apache 2.0) and map data © [OpenStreetMap](https://www.openstreetmap.org/copyright) contributors.
