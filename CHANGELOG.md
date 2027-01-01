# Changelog

What changed in each LijnCtrl release. Every release on the [Releases page](https://github.com/VoidedKN0X/LijnCtrl/releases) also lists the exact changes in that build.

To publish a new version: bump `versionCode` and `versionName` in `app/build.gradle.kts`, add a section here, and push to `main`. Pushes without a version bump only build; they don't make a release.

## v0.32.3 (2027-01-01)

Checked before this release was published, with a made-up De Lijn on the test computer, made-up keys and stops, and builds shrunk like the released one that can't reach the internet, without a crash of LijnCtrl. **On a Samsung Galaxy S9:** updated from 0.32.2 with the app lock on and both keys saved, where the PIN, the keys and the saved stop were kept; the live vehicle key changed while LijnCtrl was being left and locked; the lock turned off and on again, each with a restart. After every step the made-up server was asked with the right keys. Stops and Plan with the largest text, upright and on its side. **On an Android emulator:** every field with the keyboard open, upright and on its side, in English, and in German with the largest text on its side; renaming a saved stop while the phone is turned, the calendar and the clock of the planner on its side, and a switch in the light theme, each in 0.32.2 and in this version; five settings changed and still there after a restart; saved stops and settings exported and read in again; the API keys exported with a password and read again, and refused with a wrong one; the panel for the distance of nearby stops with text at normal size to the largest, tapped, pulled and closed with Back; 32 pages, panels and questions gone through with a measuring build, in German upright and on its side and in French upright with the largest text, and in German on its side with the normal one. **Not tried:** a real finger, TalkBack, and De Lijn's own servers.

### Fixed
- **Searching on a phone on its side.** The page's title makes way for the search field while the keyboard is open. The same goes for picking a place for a trip and for the stops of a town.
- **With the keyboard open on a phone on its side, a question keeps its field in sight,** and its buttons come right after it, one swipe away.
- Turning the phone while you rename a saved stop no longer closes the keyboard.
- With the phone on its side, the calendar of the planner scrolls. The first and last days of a month were hidden or lay under its buttons.
- In the light theme, a switch that is on is easier to see: it has a darker colour.
- Saving an API key in the same moment as the app lock is turned off could leave that key sealed with a lock that was gone, so that you had to enter it again. Found by reading the code.

## v0.32.2 (2026-12-30)

Checked before this release was published, with a stand-in for De Lijn and Transitous, made-up stops and a made-up position, and without a crash of LijnCtrl. On a Samsung Galaxy S9, with test copies shrunk like the released one that can only reach the stand-in: updated from 0.32.1 with the app lock on, the PIN, the key and the saved stop were kept; the lock was turned off and on again, each with a restart; "Nearby" was loaded again twice in a row and showed its stops; the pages for stops and for planning at the largest text, upright and on its side. On an Android emulator, with such copies: the same loads in "Nearby" with slow answers, also after a new start; "Forgot PIN?" in four languages at the largest text, upright and on its side, was read to its last word; a list of choices was open while the phone changed between light and dark. On an Android emulator, with copies that measure every page: German and French at the largest text, upright and on its side, and German at the normal size on its side. **Not tried:** De Lijn and Transitous themselves, a real position, a real finger, and the route that starts guidance.

### Fixed
- **A page no longer shows an error because a newer load took its place.** "Nearby" could say that it couldn't load, with a line in English about a "coroutine scope", while the stops were on their way. The other pages that load again by themselves, such as a stop, a line, a trip and the map, got the same repair, found by reading the code.
- **With large text, the pages of LijnCtrl can be read to their end.** Names of stops and lines, directions, notices and settings get more lines instead of ending in dots, and a departure's time stands on one line. "Alert me" with its minutes, and "Choose lines", can be reached and read whole.
- With large text, Home and Work, and the two trips between them, stand under each other in the planner, so that their names fit.
- **With the phone on its side, the map of a route stands beside the route.** With large text there was no room left for the map.
- With the phone on its side, the list in "Nearby" has more room.
- With large text, the line about the live position stands above the map instead of over the route. On "Nearby", the hint to zoom in no longer lies under a message.
- With the phone on its side, or with large text, a question uses more of the screen and scrolls as a whole, so that a long one can be read to its end. Buttons that don't fit beside each other stand under each other.
- The bars at the top and bottom of the screen keep readable icons while a list of choices is open.

## v0.32.1 (2026-12-27)

Checked before this release was published, with a made-up De Lijn and made-up keys. On a Samsung Galaxy S9, a build like the released one, updated from 0.32.0 with the app lock on: the PIN, the key and a saved stop were kept, also after a restart. A wrong PIN, the PIN page on its side in German and Dutch with large text, Cancel and Back while the lock is saved, and both files saved; a file that couldn't be written left nothing behind, and an older file with stops and settings stayed as it was. On an Android emulator: a refused key was asked for once, also over a new start, a turned phone and four background checks, with one notification that went away when the key worked again; a bus alert that was set still went off; a sign-in page in between didn't count as refused. A key that couldn't be saved or removed, a lock that couldn't be turned off, damaged settings, and the pages in English, Dutch, French and German with large text. Exporting the keys over an older file that couldn't be written deleted it with 0.32.0, and no longer does. Not tried: a real key with De Lijn, a real fingerprint (a stand-in was used), and a phone whose storage is really full.

### Fixed
- **Settings that can't be read are no longer taken for the standard ones.** LijnCtrl says so, keeps the file, and lets you try again or start over. Until then "Hide in screenshots" and "Hide in recent apps" count as on, and a settings file isn't exported.
- **An API key can't be lost when you turn the app lock off.** When the key couldn't be saved without the lock, for example on a full phone, the lock went off all the same and nothing could open the key any more. Now the lock stays on. Found by reading the code, not seen on a phone.
- **An API key that De Lijn refused isn't sent again by itself.** The pages, reminders and background checks kept sending it. Now LijnCtrl stops and says why, also above departures that only come from the timetable. "Retry", pulling a page down and opening the app each ask once more, and another key ends it. A bus alert or trip guide you set asks once by itself too. When the background check for disruptions finds it, one notification says that those alerts have stopped. Tapping the live positions on a map then opens the page where you can change that key.
- An API key that can't be saved or removed says so.
- **An export of your API keys that can't start leaves the file you picked alone.** When you picked an earlier file and LijnCtrl couldn't open it to write, it deleted that file.
- A file with your stops and settings that can't be written no longer leaves an empty file behind.
- **Turning on fingerprint unlock asks for your app PIN first.** Before, somebody who got hold of the unlocked phone and could add a fingerprint to it could keep a way into LijnCtrl.
- A setting that can't be saved, for example on a full phone, says so. The switch only jumped back.
- **The PIN page fits a phone on its side**, with the digits next to the dots. The keys no longer lose their background after a wrong PIN, and a long message that goes away doesn't move them. While a PIN is being saved the page says so, and Cancel and Back wait for it.
- A long name of a setting isn't cut off after two lines any more with large text, and a chosen value is under the name instead of beside it, where it squeezed the name.

## v0.32.0 (2026-12-24)

Checked on a test phone (Galaxy S9, Android 16) with a test build, made-up keys and no connection to De Lijn: exporting with and without the app lock, a wrong PIN and the wait after five of them, cancelling at the PIN and in the file picker, LijnCtrl ended by Android while the picker was open, a wrong password, files that were cut off, made by a newer version or something else, a file with only the GTFS Realtime key, importing on the first page and in Settings, turning the phone while typing, light and dark, Dutch, French and German with large text. A file made on the phone opened in LijnCtrl for Linux and the other way round. After the update from 0.31.2 the keys, a saved stop, a reminder and the PIN were still there. Not tried: a real fingerprint (a stand-in was used), saving to a cloud folder, storage that fails while a file is being written, and a real key with De Lijn.

### New
- **Your API keys on more than one device, without looking them up again.** Settings > Export and import has **Export API keys** and **Import API keys**: a file with your De Lijn API key and, if you use one, your GTFS Realtime key. The file is always encrypted with a password you choose (at least 8 characters). With the app lock on, LijnCtrl asks for your PIN or fingerprint once more first. The same file works in LijnCtrl for Linux. Keep the file and the password apart: anyone with both can use your keys, and without the password nobody can open the file.
- **"Import from a file" on the first page of a new install,** so you don't have to type a key there.
- Before anything is saved, LijnCtrl says which keys are in the file and which ones they replace; the keys themselves are never shown. The other export, with your stops and settings, stays as it was: without keys.

### Fixed
- **Saving your stops, lines, Home, Work and reminders is safer when the phone's storage fails halfway:** a file that was cut off or couldn't be put in its place is kept aside instead of being taken for an empty list, and the only good copy is never overwritten.
- **"Forgot PIN?" stops when it can't write down that it started,** instead of erasing only a part.

## v0.31.2 (2026-12-24)

Checked on a test phone (Galaxy S9, Android 16) with test builds, a made-up API key and made-up stops, without a connection to De Lijn. After the update from 0.31.1 the stops, the reminder, the API key and the PIN were still there, also when LijnCtrl was stopped at any step of moving its key. With a key that was made useless, nothing was changed or deleted, "Start empty" kept the old file, and everything came back together when the key worked again. The right PIN was no longer called wrong, and after a stand-in for the fingerprint a new PIN could be chosen. Not tried: a phone that really lost such a key (the test phone has no separate security chip), a real fingerprint, resetting the lock with the phone's screen lock in this app, and how reminders look and sound.

### Fixed
- **A phone update that breaks Android's secure key storage no longer costs you anything you add later.** LijnCtrl's keys are ordinary Android keys now, no longer kept in the separate security chip, which some phones can't use any more after a system update. Keys that still work move over by themselves, one step per start, without anything changing for you.
- **Saved stops, lines, Home, Work and reminders that can't be opened are never overwritten or deleted.** LijnCtrl says so, keeps trying, and shows them again as soon as the key answers. "Start empty" is only offered when trying again didn't help, and keeps the old file on the phone. What was sealed with a key the phone has lost for good can't be opened by any update.
- **Your PIN is no longer called wrong when the phone's key is the problem.** The lock page says what is going on, such a try doesn't count, and you can choose a new PIN after your fingerprint or the phone's screen lock.
- **An API key that can't be read is kept,** and LijnCtrl says why it asks for it again.
- **A shortcut or a "Time to leave" reminder no longer takes away a stop's name you are typing.** The route opens underneath, and the name stays.
- **Turning the phone keeps what you were typing** and the page as it was, instead of building the page anew.

## v0.31.1 (2026-12-23)

Checked on a phone before this release was published: a test build of this version with made-up answers instead of De Lijn's own. After the update from 0.31.0 with an app lock, the API key and a saved stop with its departures were still there. "Forgot PIN?", with the app stopped right after confirming, left none of the app's files behind. Not tried on a phone: confirming the reset with the phone's screen lock.

### Changed
- **"Forgot PIN?" erases everything LijnCtrl keeps on the phone:** your API keys, Home and Work, saved stops and lines, recent routes, reminders and settings. Until now only the API keys went, and the rest could be read by whoever reset the lock. The page lists what goes and asks twice. The reset is written down first, and one that was cut off is finished at the next start.
- **The blur behind the tab bar** is the app's own code now, drawn only when what's behind it changes, instead of a library's. It looks the same.
- **The glow around the ring with the minutes to the next departure** is drawn without a blur now. It looks the same.

### Fixed
- **Departures can be read with large text.** The destination was cut to a few letters because the time stood beside it. From a text size of more than 1.3 the time goes under the destination, which gets the whole width. "Maintenant" in the ring is no longer cut in French either.

## v0.31.0 (2026-12-22)

Checked on a phone (Android 16) against a stand-in for De Lijn's and Transitous's services with made-up data: the update from 0.30.2 with saved stops, Home and Work; every tab and the new page in dark and light, English, Dutch, French and German, large text and landscape.

### New
- **"Time to leave" reminders for the route between Home and Work.** Once both places are saved, the Plan tab shows **Leave reminders**: one reminder for Home → Work and one for Work → Home, each with its own time and days of the week (Monday to Friday to start with). At that time LijnCtrl reminds you to leave; tap the reminder to see the route planned from now. They work without a connection, and nothing runs in between: Android's alarm clock wakes LijnCtrl up. With Transitous on, the reminder also names the first departure ("1 leaves Gent Korenmarkt at 07:41, in 9 min"); Home and Work are then sent to Transitous at that moment, as when you plan the route yourself. Reminders come back by themselves after the phone restarts or LijnCtrl is updated, and are part of the settings backup.
- **Reminders and bus alerts on the minute, if you allow it.** Android may deliver an ordinary alarm up to an hour late while the phone lies still. The Leave reminders page offers **Reminders on time**, which opens Android's "Alarms & reminders" setting for LijnCtrl; once allowed, reminders and "your bus leaves in X minutes" alerts come exactly on time. This is a new, optional permission and it's off until you turn it on yourself.

### Fixed
- **Nearby: the first stop shows whole.** The list under the map peeked out so little that the first stop sat half behind the tab bar; it now opens as far as its first stop, also with large text.
- **Nearby: the message and its button show whole.** "Find stops near me", "Location is off" and the other messages in the sheet under the map were cut off by the tab bar, with the button out of reach; the sheet now opens as far as the message needs, also with large text, and scrolls in landscape.
- **Maps at night are easier to read.** Dark maps were a plain colour inversion (pink parks, orange water); they now turn dark while keeping their colours: water stays blue, parks green.
- **The map no longer draws over the top bar or the side bar** while you move it.
- **The name of the selected tab** no longer disappears for good after it didn't fit once (large text, rotating the phone).
- A long stop name in the route map's label ends in "…" instead of being cut off.

### Security
- **The stop number you copy is marked as sensitive**, so it stays out of clipboard previews and keyboard suggestions.
- **Keyboards are asked not to learn** from what you type in LijnCtrl (stops, addresses, keys).
- **Releases are signed with APK Signature Scheme v3 as well as v2** (same key: updates install as before), and every release is now checked for libraries with known vulnerabilities, for permissions that weren't there before, for leftover logging, and with the unit tests.

### Changed
- **Tap the tab you're on to go back to the top.** Stops, Plan and Search scroll back to the top (Search keeps what you typed); Nearby brings its list back to the top and the sheet back down so the map shows. The same on the side bar in landscape. The map itself isn't moved: use its location button for that.
- A button with a long label (large text, French) shows it on two lines instead of cutting it off.
- **Plan tab with large text or a long language:** the Leave now / Leave at / Arrive by buttons go onto a second line instead of squeezing the last one into three lines, the Home and Work buttons show their whole name on two lines and stay the same height, and a long From or To place gets two lines.
- A late reminder: one that would come more than an hour late (the phone was off) is skipped.
- The app carries only its own four languages instead of the libraries' texts in 80 others, which makes it a little smaller.

## v0.30.2 (2026-12-16)

Checked on a phone (Android 17): the first-run setup screen at large text and display size and in landscape. Without a test server for it, the rest was checked against the code and with the unit tests, not on the phone.

### Fixed
- **No "save password?" prompts for API keys.** Other apps' autofill services are no longer offered the De Lijn or GTFS-RT key to save as if it were a login.
- **A notification, shortcut or link works after Android closed the app in the background.** Opening LijnCtrl that way after Android had ended it to free memory could ignore what it was opened for; an intent the app already handled is never taken twice.
- **Large text and display size: every tab fits.** The selected tab's label now gives way (it is left out when it doesn't fit whole) instead of pushing the last tab out of the bar; the bar no longer adds a second side margin. The tab keeps its name for TalkBack.
- **Settings switches show their whole explanation** instead of cutting it after three lines.
- **Empty and error messages stay clear of the tab bar** and scroll when they don't fit (large text, landscape).
- **Landscape: nothing sits under the navigation buttons or the camera cutout.** The background still runs edge to edge.

### Documentation
- README: LijnCtrl bundles no fonts (it uses your phone's), so the font licence note and the unused licence files are gone.

## v0.30.1 (2026-12-15)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **The floating tab bar sits lower.** It is now 12 dp above the navigation bar instead of 28 dp, so it sits closer to the bottom edge and covers less of the screen. Everything that floats above it (buttons and pop-up messages) and the room left at the end of lists move down with it, so the gaps stay the same.

### Documentation
- README: the Ctrl series table now lists DiagCtrl, the new offline phone test and report app. Docs only; the app itself is unchanged.
- README: the Ctrl series table now lists AuthCtrl, the new offline two-factor authenticator (TOTP, HOTP, Steam, Yandex and mOTP codes in an encrypted vault, with Aegis-compatible backups). Docs only; the app itself is unchanged.

## v0.30.0 (2026-12-08)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **Home → Work and Work → Home.** Once both Home and Work are set, the Plan tab shows a second row under **Go home** and **Go to work** with **Home → Work** and **Work → Home**. One tap plans that route straight away, leaving now, from one saved place to the other (not from where you are). Each button shows both place names, so you can see which way it goes. Available in English, Dutch, French and German.

## v0.29.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **A hidden easter egg.** A bus or tram with live times that is exactly on time gets "wow ✨" next to "On time".

### Changed
- **System fonts only.** The app no longer bundles its own fonts: numbers, IDs and other fixed-width text now use your phone's built-in monospace font, and everything else uses the system font as before. The app is a little smaller too.

## v0.28.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **New look: Ctrl Tonal.** The background glows are gone. Every screen is built from deep, dark tones in one colour family (soft light ones in light mode), with cards as solid rounded blocks one tone above the background instead of glass.
- **Colours follow your wallpaper.** With "Colour from wallpaper" on (the default), the background, cards, text tones and accent all come from your wallpaper. Turn it off in Settings and the same tones are worked out from the app's own colour instead.
- **Buttons and the selected tab** use the accent: main buttons are filled with it, and the selected tab sits on a soft pill of a deeper accent tone instead of a white (or black) pill.
- **Stronger blur** on the floating tab bar: what scrolls under it is blurred more, and the bar is more see-through. "Reduce transparency" in Settings still makes it solid.
- **Switches** are one solid accent colour when on (no more two-colour gradient).

## v0.27.0 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **New look: Ctrl Island.** Cards and settings lists now sit in frosted-glass islands with rounded corners and a thin edge, over a true-black (or light) background with soft glows in two colours. Text inside cards keeps clear of the edges.
- **New app icon.** A drawn yellow bus on a tile that follows your phone's theme: light in light mode, dark graphite in dark mode. With themed icons turned on, it takes your system colours like the other icons.
- **Reduce transparency** (Settings): turns the glass into solid panels and switches off the blur, if you find it easier to read or want to save a little battery.

### Changed
- **Colours from your wallpaper are now on by default.** The accent and the second glow colour come from your wallpaper (Material You). To keep the app's own yellow, turn off "Colour from wallpaper" in Settings; if you had turned it off before, it stays off.
- **Switches** run from the accent into the second colour when on, the knob is white and springs across, and the phone gives a light tick when you flip one.
- **Tab bar**: the floating tab bar is frosted glass that blurs whatever scrolls under it, and the selected tab is a soft tint of the accent instead of a solid white (or black) pill.

## v0.26.2 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Text and icons are readable again.** The previous version made screen backgrounds see-through to show the glow, and on those screens text and icons without their own colour, such as screen titles, list names and top-bar icons, fell back to black on the dark background. They use the theme's text colour again.
- **No more bright blocks in lists.** Every row drew its glow past its own edges, so the rows stacked their glow on top of each other and the top of a list showed a bright, hard-edged block of colour. Each row now draws only its own part of the glow, so the glow looks the same as on the rest of the screen.
- **Labels above the big number are no longer cut off.** The first and last letters of the small labels at the top of the main card (for example the label on the left and the sort order on the right) were clipped by the card's rounded corners, left over from when the card had a box.

## v0.26.1 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **The status bar is no longer black.** The app asked Android to paint the status bar (and the navigation bar) a solid colour, which your phone draws over the app. Both are now see-through, so the accent glow carries on behind the clock and icons, and the gesture bar sits over the app instead of a black strip.
- **The glow on every screen.** Screens, top bars, tab rows and the lock screen used to paint a plain background over the accent glow, so it only showed on some screens, or only behind the status bar. They now draw the same glow, lined up with the rest of the app, so it looks the same everywhere and nothing shows through when a list scrolls under a top bar.
- **A softer status bar over pictures.** The layer behind the clock is now slightly see-through (92%), so over a backdrop or artwork it reads as a soft shade rather than a solid band, while text that scrolls under it stays hidden.

## v0.26.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **The Pulse ring on the main screen.** The next departure now sits inside a glowing ring: the minutes left, filling as the bus or tram gets closer, with the line, destination, time and delay under it.
- **The status bar follows the theme.** The strip behind the clock and icons now shows the app's soft accent glow over its background instead of plain black (or white), and lists scroll softly under it instead of stopping at a hard edge.

## v0.25.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **Your phone's own font.** All text now uses your phone's system font (Roboto, or the font your phone maker uses) instead of the bundled Instrument Sans, so the app matches the rest of your phone. Numbers and code keep JetBrains Mono. The app is a little smaller because it no longer carries its own font.
- **A floating tab bar.** The tab bar at the bottom is now a rounded pill only as wide as its tabs, centred, slightly see-through with a soft shadow and no outline. The selected tab is a round white pill (black in light mode) with its name; the others show just their icon.
- **A smaller tab title.** Each tab's title is now 24-point semibold instead of the big bold heading, and sits right under "LijnCtrl", so lists start higher on the screen.
- **Icons in small tiles.** Icons in lists and settings sit in small rounded grey tiles, and grey icons are drawn in the text colour so they're easier to see.

## v0.24.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **Colour from wallpaper.** A new switch in Settings, "Colour from wallpaper", lets LijnCtrl use your wallpaper's colour (Material You) as its accent instead of its own, for the glow, switches, highlights and anything else in the accent colour. It's off by default; black, white and the rest of the look stay the same.

### Changed

- **No more boxes.** Lists, settings groups, cards and stat tiles no longer sit in grey boxes: everything is straight on the background, separated by spacing and thin lines, like AdCtrl.
- **The big card at the top is no longer a coloured box.** Its big number and text now sit straight on the background in white (black in light mode), with the accent kept for highlights.
- **A simpler header.** The top of each tab shows "LijnCtrl" small and grey instead of the capitalised wordmark.

## v0.23.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **A new look: Pulse.** LijnCtrl gets the calmer, more modern design that AdCtrl got first, replacing the violet "Signal" look. Dark mode is now pure black with deeper, borderless cards; light mode is a soft cool white. Dark or light still follows your phone.
- **A colour of its own.** LijnCtrl's accent is now yellow instead of violet, so each Ctrl app is easy to tell apart while they all share the same look.
- **A soft glow.** A faint yellow glow sits behind the top of the screen.
- **The selected tab is a white pill** (black in light mode) in the tab bar, instead of a violet one.
- **Main buttons are white pills** (black in light mode) instead of violet rounded rectangles.
- **Selected chips are white pills** (black in light mode) instead of violet.
- **Rounder controls.** Switches, chips, small buttons and the profile picture are now fully round.
- **A new font.** Text uses Instrument Sans instead of Space Grotesk, and small labels use it too instead of a monospaced font, so the app reads more calmly. Section names are no longer in capitals.
- **Cards no longer have outlines**; they stand out from the background by their colour alone.

## v0.22.4 (2026-11-24)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **"Leave now" finds routes again.** Planning a route with **Leave now** could end with no routes at all, while **Leave at** a chosen time worked. Two causes are fixed:
  - "Now" was sent to Transitous with milliseconds (for example 17:38:12.345), while a chosen time is always whole minutes. The time is now always sent in whole seconds.
  - Routes leaving before your time are left out (since 0.16.1), with one minute of leeway. When you leave now, the request takes a moment to reach Transitous and your phone's clock can be a little off, so a route whose first walk starts just "before now" could be dropped. Leaving now now allows three minutes of leeway; a chosen **Leave at** time keeps one minute.

## v0.22.3 (2026-11-22)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Security

- **"Forgot PIN?" now asks for your phone's screen lock first.** Resetting the app lock (which removes your API key and turns the lock off) used to need only a tap on the confirmation, so anyone holding your unlocked phone could get past LijnCtrl's lock that way. Now, after you confirm, the phone's own screen lock (PIN, pattern, password or a fingerprint) is asked for, and only then is the lock reset. Cancelling it changes nothing. If your phone has no screen lock, it works as before (the confirmation alone).

### Fixed

- **No more repeated disruption alerts.** When De Lijn's API was busy or slow for one of your saved stops or lines during the half-hourly check, LijnCtrl forgot the disruptions it had already told you about there, and announced them again as new at the next good check. If the whole API was down (or your key had expired), it forgot all of them and could re-post up to five old disruptions at once. Now a stop or line whose answer didn't come keeps what you were already told, and a check where nothing answered changes nothing.
- **Disruption alerts in the language you picked.** The background check read the "Messages in" language before your settings were loaded when it started on its own, so after the phone had closed LijnCtrl it could use the phone's language instead of the one you chose for De Lijn's messages. It now reads your saved choice first.
- **No crash on another operator's stop page.** Two departures without a trip number in the same minute (or a loop trip calling twice at the same moment) got the same internal id on the Transitous stop page, which makes the list crash. Repeats now get their own id; every departure still shows.
- **Smoother live maps.** Finding your bus or tram in De Lijn's live feed compares every trip running in Flanders; that ran every 12 seconds on the thread that draws the screen on the route, trip and line maps, and could make the map stutter. It now runs in the background, and so does finding the live service alerts for a stop.
- **The line map stops its timer in the background.** With the map on a line's page open, LijnCtrl kept working out which buses to show (every 2 seconds while waiting for live data, every 2 minutes after) even with the app in the background. It now pauses while the app isn't on screen, like the other refreshes.

## v0.22.2 (2026-11-22)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Removed

- **The "Why no live position?" check is gone.** On a route map, tapping the live status ("Looking for your bus…", "No live position" or an error) no longer opens a report of what LijnCtrl looked for in De Lijn's live feed and why it didn't match, with its Copy button. The code that built that report (a fresh download of the feed just for it, and the notes taken while looking up each ride's trip) is gone too. Live positions themselves work exactly as before: the bus is still looked up, followed and shown the same way, and the status still says whether it was found.
- **Log lines are stripped from the release build.** The release build already removed debug, verbose and info log lines; it now also removes warning, error and other log lines, so nothing LijnCtrl or a library (such as the map) writes to Android's log ends up in the app you install. LijnCtrl's own code doesn't log at all.
- Nothing else changes.

## v0.22.1 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Disruption messages follow your phone's language until you pick one.** The language for De Lijn's disruption messages used to start at English. If you never chose one in Settings, it now follows the phone: Dutch, French or German phones get messages in that language, any other language gets English. A language you chose yourself stays as it is. A settings export only carries the language when you chose it, so importing it on another phone doesn't override that phone's language.
- **Transitous answers in your language.** Route planning and other-operator departures asked Transitous for Dutch whatever your phone's language. They now ask for English, Dutch, French or German to match the phone (English for any other language), so names and notices that Transitous translates come in your language.
- **Quotes back in the alerts footer.** In English, "your bus is almost here" in the footer of the alerts settings lost its quote marks (Android drops unescaped quotes). They show again.
- **Month names follow a language change straight away.** Dates like "3 Dec" on departures and disruptions kept the language the app was started in after you changed the phone's or the app's language; they now switch with it.

## v0.22.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **LijnCtrl in French and German, following the phone's language.** Every screen, message and setting now also comes in French (polite "vous" form) and German (informal "du"), next to English and Dutch. Android's per-app language setting (Settings > Apps > LijnCtrl > Language) now offers all four. Translated by Claude and checked by script for missing strings and placeholders; not yet read through by a native speaker or run on a phone. The language of De Lijn's own disruption messages is still chosen separately in Settings (English, Nederlands, Français or Deutsch, shown in their own language), as before.

## v0.21.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **Trip guidance as an Android 16 Live Update.** On Android 16 and newer, the ongoing "trip guidance" notification now asks Android to show it as a Live Update: it gets a chip in the status bar and stays at the top of the lock screen and the notification shade. The chip counts down to your next step (leave, board, get off) when that's at least two minutes away, and the notification shows your whole journey as a progress bar with one part per leg (walks in grey, rides in the accent colour), moving along as time passes and following the live times of your rides. The text (what's next and in how many minutes) and the Stop button are as before. On Android 15 the notification looks as it did. Android, the phone maker or you (Android's notification settings for LijnCtrl) can turn Live Updates off; the notification is then an ordinary ongoing one. This needs the new install-time permission `POST_PROMOTED_NOTIFICATIONS` (no prompt), listed in the README.
- **Export and import of saved stops and settings.** Settings has a new **Export and import** group. **Export to a file** saves a small JSON file wherever you choose with your saved stops (with their own names), saved lines, the line filters per stop, Home and Work, and your settings: theme, minutes or clock times, disruption message language, Nearby distance, and whether Transitous and recent routes are on. It never contains your De Lijn or GTFS Realtime key, your PIN, the app lock timing or the Hide in screenshots / recent apps switches, and it leaves out your recent routes and the list of disruptions you were already told about. **Import from a file** checks the file first (a file that isn't a LijnCtrl export, or one from a newer version, is refused), then shows when it was made, how many stops and lines it holds against how many you have now, whether it sets Home and Work, and whether it turns Transitous on or off, and only replaces anything after you tap **Import**. Your keys, PIN, app lock and privacy switches stay as they are; disruption alerts keep their current on/off state (they need the notification permission).
- **Live departures for other Belgian operators (NMBS/SNCB, STIB/MIVB, TEC).** With **Use Transitous** on, Search now also lists the stations and stops of other operators that Transitous's place search finds (before, only De Lijn stops were shown there). Tapping one opens a new departures page with the next departures (up to 40): line number in the operator's colours, destination, minutes or clock time as in your settings, whether it's live and how late, cancelled trips, and under each one the operator, the kind of vehicle (train, metro, tram, bus) and the platform when it's known. It refreshes every 30 seconds while open. The departures come from Transitous's open, documented departures API (`/api/v6/stoptimes`), which needs no key; Transitous has live data for NMBS/SNCB and TEC, while STIB/MIVB shows timetable times only (marked as such). De Lijn stops still open their own stop page with De Lijn's data. Only the stop's id is sent to Transitous, and only while that page is open.
- **Occupancy and service alerts from the live feed.** LijnCtrl now also reads two parts of De Lijn's GTFS Realtime feed (the one used for live positions, with your GTFS Realtime key) that it skipped until now, both as described in the GTFS Realtime standard: how full a vehicle is (occupancy) and service alerts. When the feed says how full the bus or tram you're following on a map is, the live label at the top of the map shows it, for example "Live · 12 s ago · Few seats free" (empty, many seats free, few seats free, standing room only, very crowded, full, not taking passengers). A stop's page shows the service alerts from the live feed that name that stop and apply now, in your disruption message language when the feed has it (else Dutch), with a tap to read the full text; they're marked "De Lijn live feed" and come on top of De Lijn's own disruption messages shown as before. Whether De Lijn fills these fields in its feed couldn't be checked without a key, so nothing may show yet: the "Why no live position?" report now also says how many vehicles in the feed have occupancy and how many service alerts it holds. Without a GTFS Realtime key nothing changes, and no extra download is made: the stop page reuses the same feed, at most once per visit.
- **LijnCtrl in Dutch.** Every screen, message and notification now also comes in Dutch (Belgian Dutch, informal "je"). LijnCtrl follows your phone's language: with the phone in Dutch you get Dutch, in any other language English. There's no language setting in the app. The language of De Lijn's own disruption messages is still chosen in Settings, as before. Names of operators, lines, stops and the app stay as they are.
- **Share a departure.** A trip page has a new **Share** button at the top. It opens Android's share sheet with a short text such as "Line 71 to Kortrijk, from Rumbeke Kerk at 14:32 (live time)": the line number, where it's going, the stop you opened the trip from (or its first stop) and the time there in Belgian time, saying whether that's a live time, a timetable time or a cancelled trip, with the date when it isn't today. Nothing is sent anywhere until you pick an app.
- **Walks to MapsCtrl.** On a planned route, each walk now has a map button. It opens the place where the walk ends in MapsCtrl (the Ctrl series' offline maps app), ready for walking directions there. Without MapsCtrl, any other map app that opens map links is offered; with none, LijnCtrl says so. Only the end point and its name are handed over.

## v0.20.2 (2026-11-21)

### New

- **"Why no live position?" check on the maps.** When a map says **No live position for this bus right now**, tap that label (on the full-screen route map, the trip map or the line map) for a report of what LijnCtrl looked for and what it found: the ride and its stops, whether its trip was found at your stop, how big and how fresh De Lijn's live feed is, how many vehicles in it have a position, and the closest matching trip and whether its vehicle has a position. **Copy** puts the report on the clipboard so you can send it for help. It never contains your keys.

### Changed

- The route map also writes down each step of looking up your ride's trip (the departure it matched at your stop, or which departures were listed when none matched), so the check above can show where finding the bus goes wrong.

### Project

- **Checksum list regenerated without the old entries.** `gradle/verification-metadata.xml` was regenerated on CI with the fixed workflow and committed exactly as printed (its SHA-256 matches the log). It now lists only the 402 components the build downloads today; the leftovers from earlier library and build-tool versions are gone.
- **The checksum list no longer collects old entries.** The hand-started workflow that regenerates `gradle/verification-metadata.xml` used to add the new checksums to the existing file, so entries for library versions that are no longer used stayed in it. It now clears the old entries first and writes only what the build uses, and prints the file's SHA-256 so the copy that gets committed can be checked against the log. Nothing in the app changes.

## v0.20.1 (2026-11-21)

### Fixed

- **The live bus is found on the route map again, also while it's still far away.** On a planned route's map (the one at the top of the route and the full-screen one), the label said "No live position for this bus right now" until the bus was only a few stops from you. De Lijn's live feed only lists the next few stops of each bus (about 4, at most 9), and the route map looked for your bus by the stop where you get on, so it couldn't be found before that stop was among them. Now LijnCtrl first looks up the ride's whole trip at your stop (the same line, leaving at the planned time) and looks for the bus by every stop of that trip, with the delay De Lijn reports at your stop. That finds the bus wherever it is on its trip, as the trip page already did. When the trip can't be looked up, it falls back to the old way.

## v0.20.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published. It is the first release built with the new build tools (Android Gradle Plugin 9, stricter code shrinking), so update over your installed version and check that your data and settings are still there.

### Fixed

- **Fixed before release: the app would have crashed at start with the new build tools.** LijnCtrl uses WorkManager for its background work, and WorkManager stores its jobs in a small Room database that is created by name when the app starts. The shrinker (R8) in Android Gradle Plugin 9 is stricter than the old one and removed the constructor that needs, which makes the app stop right at launch (a known problem with Room 2.6.1 under Android Gradle Plugin 9). A keep rule for that constructor, the same one newer Room versions ship themselves, is now in `app/proguard-rules.pro`. No released version was affected: the new build tools have not been in any release. Built by CI only; not yet run on a phone.

### Changed

- **The Stops tab fills in faster after opening the app, with fewer downloads.** To top up the live departures, LijnCtrl downloads the whole day's timetable of every saved stop (and tomorrow's late in the evening, yesterday's just after midnight). Those were only kept in memory, so every fresh start of the app downloaded all of them again before the tab was complete. The timetables of your saved stops are now also kept on the phone for 6 hours, so opening the app again within that time shows them without downloading. Live times, delays and cancellations are still asked from De Lijn every 30 seconds as before; only the timetable part is reused. What you might notice: a timetable change De Lijn makes during the day can take up to 6 hours to show after a restart of the app (before, a restart fetched it again; without a restart it was already kept until the app closed).
- **The kept timetables are encrypted, and only cover saved stops.** They're in one file in LijnCtrl's cache folder (`timetables.bin`), encrypted with AES-256-GCM under the same key as your saved stops. It only holds stops that are on your Stops tab, so it says nothing about other stops you looked at; when you remove a stop, its timetables are removed from the file a few seconds later. If there's no encryption key on the phone, nothing is written at all (the app then works as before, from memory). If the file can't be opened, it's deleted and the timetables are downloaded again. Android may clear it at any time, and "Clear cache" in Android's app settings removes it.
- **Stop cards that didn't change aren't drawn again.** At each 30-second refresh of the Stops tab, a stop whose departures are exactly the same as before keeps its card as it was.
- **Slightly quicker start.** The "Go home" and "Go to work" launcher shortcuts are handed to Android in the background instead of while the first screen is being set up.
- **Newer build tools and libraries; nothing changes in how LijnCtrl looks or works.** LijnCtrl is now built with the current stable toolchain: Android Gradle Plugin 8.11.1 → 9.5.1, Gradle 8.14.3 → 9.9.2, Kotlin 2.2.0 → 2.4.21 (with its Compose and serialization compiler plugins) and Compose BOM 2025.07.00 → 2026.09.00 (Compose 1.12.1, Material 3 1.4.0). The libraries move to the versions the newest Ctrl apps use: activity-compose 1.10.1 → 1.13.0, core-ktx 1.16.0 → 1.18.0, lifecycle 2.9.1 → 2.10.0, navigation-compose 2.9.1 → 2.9.8, datastore-preferences 1.1.7 → 1.3.0, kotlinx-serialization-json 1.9.0 → 1.13.0 and kotlinx-coroutines-android 1.10.2 → 1.11.0. OkHttp (4.12.0), osmdroid (6.1.20) and WorkManager (2.10.0) stay as they are. No library was added, and CI still checks that no Google Play services, Firebase, ML Kit, Play Core or Tink library is in the app.
- **Compiled against the Android 17 SDK.** Compose 1.12 needs `compileSdk` 37, so that goes from 36 to 37. The Android versions LijnCtrl runs on and targets are unchanged (`minSdk` 35, `targetSdk` 36), so Android treats the app exactly as before.
- **The app is shrunk by a newer R8.** Android Gradle Plugin 9 compiles Kotlin itself (the separate Kotlin Android plugin is gone from the build files) and brings the R8 version that understands Kotlin 2.4. LijnCtrl's own keep rules are unchanged. The newer R8 shrinks more strictly than the old one, so the release build needs a check on a phone before the next release.
- The checksums Gradle verifies every download against (`gradle/verification-metadata.xml`) were regenerated on CI for the new versions. Built and checked by CI only; not yet run on a phone.

### Project

These three change how LijnCtrl is built on GitHub, not the app itself.

- **The signing key is no longer available to the build.** Until now the release key and its passwords were present in the same GitHub Actions job that runs Gradle, so any build plugin or library could in principle have read them. The build job now has no secrets at all and produces an unsigned APK. A separate job, which checks out no code and runs no Gradle, signs it with `apksigner`, and then refuses to hand it on unless it is signed by exactly the certificate published in SECURITY.md and README.md and its contents are identical to what the build job made. The key and the signature scheme (v2) are the same as before, so updates install as usual. The release step itself has not run with the new workflow yet; the next release is its first use in this repo (the same workflow already published a release of DateCtrl).
- **The build checks that the published fingerprint and the enforced one are the same.** If `build.yml`, SECURITY.md and README.md ever disagree about the signing certificate, the build fails.
- **Builds no longer use a saved Gradle cache, and the Gradle plugin portal is no longer a plugin source.** Other Ctrl apps had builds fail with "Dependency verification failed ... from repository Gradle Central Plugin Repository", and keep failing until the caches were deleted by hand. The cause was found on DateCtrl: when Maven Central can't be reached for a moment, Gradle takes the Kotlin plugin "marker" file from the plugin portal instead, the portal serves a different file under the same name, verification rightly refuses it, and the failed run then saved that state as the cache for every later run. Now every build and the weekly code scan start from a clean Gradle home, and `settings.gradle.kts` lists only Maven Central and Google's Maven for plugins; everything the build needs is there. Dependency verification itself is unchanged and as strict as before. Builds take a minute or two longer.

## v0.19.0 (2026-11-20)

**This release encrypts some of what the app stores on the phone. An older version cannot read it afterwards, so export or back up anything you need before you update (details below).** Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Security

- **What LijnCtrl remembers about where you travel is now encrypted on the phone.** Your saved stops (with the names you gave them, like "Home" and "Work"), your saved lines, the lines you chose to show per stop, your recent routes (from and to, with their positions), your Home and Work places, and the list of disruptions you were already notified about (it names your saved stops and lines) used to sit in the settings file in plain text. They're now kept together in one file, `saved.json` in LijnCtrl's private storage, encrypted with AES-256-GCM. The key is 32 random bytes made on your phone, kept in the file `data.key` next to it, and itself encrypted by a key in the phone's secure hardware (the Android Keystore, in the StrongBox chip when the phone has one) that can't be copied off the phone. It's a separate key from the one that protects your API keys, and it has nothing to do with the app lock: it needs no PIN or fingerprint. What this protects: a copy of LijnCtrl's files taken off the phone no longer shows your stops, routes, home or work. What it doesn't: someone who can use your unlocked phone, or software running inside LijnCtrl itself, sees them as before.
- **The line cache is encrypted too.** `lines.json` (the numbers and colours of the lines LijnCtrl has shown you, which says something about which lines you look at) is encrypted with the same key. It's only a cache: if it can't be opened it's deleted and fetched again from De Lijn.
- **Moving to the encrypted file can't lose anything.** At the first start after the update LijnCtrl reads the saved values from the settings file as before, writes them encrypted to a temporary file, reads that file back from storage, decrypts it and compares it with what it wrote, and puts it in place in one step. Only after that are the plain-text values removed from the settings file (your settings themselves stay where they are). If anything goes wrong before that point (no space, the secure hardware not answering, the app being closed), nothing has changed: LijnCtrl keeps using the values in the settings file and tries again at the next start. If the app is closed right after the encrypted file is in place but before the old values are removed, the next start removes them, but only when they still say exactly what the encrypted file says. On a phone where the secure hardware can't make a key at all, nothing moves and everything works as before.
- **If the key is ever lost, nothing is deleted.** The key lives in the phone's secure hardware, so it doesn't survive copying LijnCtrl's files to another phone. If the encrypted file can't be opened, LijnCtrl shows "Can't open your saved stops" with **Try again**, and writes nothing to that file while it's showing. **Start empty** (only after you confirm) moves the unreadable file aside as `saved.json.unreadable` (and the key file as `data.key.unreadable`) instead of deleting it, and lets you go on with nothing saved; your API key and settings aren't affected.
- **Background work is unchanged.** Disruption alerts still check your saved stops and lines every half hour with the app closed and the screen locked (once the phone has been unlocked after a restart, as before): the key needs no unlock of its own. Bus alerts and trip guidance don't use the saved file at all.
- **An older LijnCtrl can't read the encrypted file.** Don't install an older version over this one: it would show no saved stops, lines, routes, Home or Work, because it only looks in the settings file, where they no longer are. (The encrypted file stays on the phone and opens again in this version or a newer one.) LijnCtrl has no export for saved stops, so there is no way to carry them to an older version.

**Not encrypted, on purpose:**

- **Bus alerts that are waiting to go off** (the stop, line and time of a bus you set an alert for). Android's alarm clock wakes LijnCtrl up for them and they have a few seconds to act; they're read at moments when waiting for a key isn't acceptable, and an alert that can't read its own data is a broken alert. They're removed as soon as the alert has gone off.
- **Settings** (theme, time style, language, Nearby distance, the switches). They hold nothing about where you travel.
- **The map tile cache** (osmdroid's own files in the cache folder). It's managed by the map library, which reads it directly, and Android can clear it at any time. It does say roughly which areas you looked at on a map.
- **The API keys and the app lock** were already encrypted and are untouched.
- The live vehicle feed (GTFS Realtime) is only kept in memory, never in a file, so there's nothing to encrypt.

### Changed

- **No empty Stops tab for a split second at start.** The app now waits for your saved stops to be read before it shows the tabs, instead of briefly showing "no saved stops" first.

## v0.18.0 (2026-11-20)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **Following your bus uses far less data and battery.** Once your bus or tram is found on a route, trip or line map, LijnCtrl used to ask De Lijn for its position every 3 seconds, although vehicles only report a new position about every 15 seconds, so four out of five answers were the position it already had. It now waits until the next report is due (about once every 15 seconds) and only asks every 3 seconds again when a report is late. The bus still moves smoothly between reports, as before. While a vehicle is still being looked for, the search runs as often as before.
- **The map isn't redrawn when nothing moved.** The route map used to redraw 12 times a second as long as any vehicle was shown, also while the bus stood still or was waiting for its next report. It now only redraws when a vehicle actually moved or turned.
- **Faster start.** Reading your saved API key from the phone's secure storage (slow on phones with a StrongBox chip) and setting up the connection to De Lijn no longer happen on the main thread while the app starts; both now run in the background and are ready when the first screen needs them. With the app lock on nothing changes: the key is still only readable after you unlock.
- **Countdowns pause while the app is in the background.** The "3 min" times on stop, line and trip pages used to keep ticking every 10 seconds after you left the app. They now stop then, and are set right the moment you come back.

### Privacy

- **Nearby sends a slightly less exact position.** "Stops near me" sent your position to De Lijn with every decimal the phone has; it now sends five decimals (about one metre), which finds the same stops.

### Removed

- **The "Next departures" home-screen widget is gone.** The widget, its set-up screen (choose a stop and lines), its refresh button and its 15-minute background refresh have been removed from LijnCtrl. A widget that's still on your home screen stops working after the update and can be removed. Once after the update, LijnCtrl cancels the widget's background refresh and deletes the small file with the widget's stops and last departures. Without the widget, LijnCtrl no longer asks De Lijn for departures in the background; disruption alerts, bus alerts and trip guidance work as before. The "Go home" and "Go to work" launcher shortcuts stay. LijnCtrl never had a Quick Settings tile.
- The Jetpack Glance library, which was only used for the widget, is no longer part of the app.

## Project updates (2026-11-19)

### Project

- **The weekly code scan no longer fails at random.** CodeQL has to watch the app being compiled, but its build could take the compiled code from Gradle's build cache instead, and then the scan stopped with "CodeQL detected code written in Java/Kotlin but this run didn't build any of it" (and GitHub mailed a failed run). The scan's build now runs with `--no-build-cache`, so the code is always compiled. No app changes, so no new version.

## v0.17.0 (2026-11-20)

### Changed

- **See your bus live as soon as you open a route.** The map at the top of a planned route now shows your bus or tram live straight away (with a GTFS Realtime key), moving along the route with its line number and heading, instead of only on the full-screen map. Before, the route page's map was a still picture without any vehicles.
- **The map zooms to your bus and your stop.** Once your bus or tram is found, the map zooms so both the vehicle and the stop where you get on are in view, so you can see at a glance how far away it is. When you're already on board, it zooms to the vehicle. This also happens on the full-screen route map, and again for each route you switch to there.
- **A bigger map while your bus is coming.** When a ride of the route is on its way or leaves within the next hour and a half, the map on the route page is taller (about half as tall again), so the live bus is easier to follow. Tap it for the full-screen map as before.
- The label on the map says whether the bus was found and how fresh its position is, as on the other maps; without a GTFS Realtime key it says how to add one.

## v0.16.1 (2026-11-20)

### Fixed

- **"Leave at" and "Arrive by" now show routes for the time you picked.** Transitous looks for routes in a 15-minute window and widens it when that window has too few, so the route list could start with connections leaving well before your chosen time, and the ones that actually fit your time ended up at the bottom. Now:
  - **Leave now / Leave at** only shows routes that leave at (or at most a minute before) your time, soonest first.
  - **Arrive by** only shows routes that arrive at (or at most a minute after) your time, the latest arrival first, so the route closest to when you need to be there is at the top.
  - When dropping the routes outside your time leaves fewer than 6, LijnCtrl asks Transitous for the next window (later ones for leave at, earlier ones for arrive by), at most three requests per search, so you still get a full list.

## v0.16.0 (2026-11-13)

Bus alerts can now be set long before the bus leaves, and no longer keep a notification running while they wait.

### New

- **"Your bus leaves in X minutes" alerts, set ahead.** On a trip page opened from a stop, tap the bell to get an alert 2, 5, 10, 15, 20 or 30 minutes before the bus or tram leaves your stop (only lead times still ahead are offered). It works for any departure later today, not only buses already on the road.
- **The alert follows the live time.** Shortly before it's due (15, 5 and 1 minute before), LijnCtrl checks the bus's live time and moves the alert if it's late or early. The alert shows the line, where it's going, your stop and how many minutes are left, and says whether that's the live time or the timetable.
- **Cancelled trips:** if De Lijn cancels the trip, you get a notification instead of the alert.
- **See or cancel an alert:** the bell on the trip page shows when an alert is set; tap it to see when it goes off or to cancel it.

### Changed

- **No running notification while an alert waits.** Alerts are woken up by Android's alarm clock instead of a service watching the bus every 30 seconds, which saves battery and works for buses hours away. LijnCtrl asks for no new permission for this; Android may deliver an alert a minute or two late to save battery, and the alert always says how many minutes are really left.
- **With the app lock on**, an alert set before LijnCtrl locked still checks the live time as long as Android keeps LijnCtrl in memory; otherwise it goes off at the last known time.

## v0.15.9 (2026-11-13)

A security and housekeeping update. Departures, live buses, route planning and the widget work as before.

### Security

- **Answers from servers are size-limited.** An unexpectedly huge answer from De Lijn or Transitous, or a live-bus feed that unpacks to something enormous, is refused with a message instead of filling the phone's memory. Normal answers are far below the limits.
- **Sturdier live-bus reader:** a damaged live-bus feed can no longer trick the reader into reading past the end of the data.
- **Your API keys get the strongest hardware the phone has:** on a new install, the key that encrypts your saved API keys is kept in StrongBox, the separate security chip, when your phone has one. Keys you already saved keep working.
- **Nothing is backed up, also from device-protected storage.**
- **The build tool download is checked** against its published SHA-256 checksum.

### Performance

- De Lijn and Transitous now share one connection pool, so LijnCtrl keeps fewer connections and threads around.

## v0.15.8 (2026-11-12)

### Changed

- **Slightly smaller download.** The bundled JetBrains Mono font (numbers, readouts and labels) no longer carries the Cyrillic, Vietnamese and maths-alphabet letters LijnCtrl never shows itself, which takes about 0.1 MB off the download and 0.2 MB off the installed app. Everything looks the same; if a name or a log line shown in that font uses one of those scripts, those letters are now drawn with your phone's own font.

## v0.15.7 (2026-11-05)

LijnCtrl now needs Android 15 or newer.

### Changed

- **Needs Android 15 or newer.** Android 13 no longer gets security updates and Android 14's end early 2027, so LijnCtrl now supports Android 15, 16 and 17 only. On older phones the version you have keeps working, but it won't get updates.

## v0.15.6 (2026-11-05)

Floating windows from other apps can no longer cover the lock screen, PIN screens or confirmations.

### Security

- **No floating windows over the lock screen, PIN screens and confirmations.** While the lock screen (in the app or when setting up a widget), choosing or changing your PIN, turning the lock off, **Forgot PIN?**, or a confirmation such as removing your API key is showing, other apps' floating windows, such as chat heads and screen overlays, are hidden. A malicious app can then no longer lay something over a button to trick you into tapping it. They show again as soon as that screen closes; maps, departures and the rest of the app are never affected. This uses a new permission, "Hide other apps' floating windows", which Android grants at install without asking.
- **Lock and PIN screens are hidden from apps that misuse accessibility** (Android 14 and newer). Only real accessibility tools, such as TalkBack and other screen readers, can read the lock screen and PIN pad; other apps with accessibility access can't see what's on them. Screen readers work exactly as before.
- **Stricter handling of requests from other apps** (Android 16 and newer). Other apps can only open LijnCtrl the way it expects: the home-screen icon and setting up the **Next departures** widget keep working, and anything else is refused by Android.

### Project

- **Every library and Gradle plugin download is checked.** The build now refuses any library or plugin whose SHA-256 checksum doesn't match the list in the repo, so a changed or swapped download can't end up in the app.
- README: a new **Check a download** section (the signing-key fingerprint, the SHA-256 in the release notes and `gh attestation verify`), the new permission in the permissions table, and how to update the checksum list when a dependency changes.

## Project updates (2026-11-05)

### Project

- **Releases can be checked against this repo.** Each release now carries a signed build provenance attestation (made by GitHub with Sigstore) that ties the APK to this repo's build workflow and the tagged commit, and the release notes list the APK's SHA-256 checksum.
- **Tighter build workflows.** Every workflow starts with no permissions and each job gets only what it needs; only the release job can write, and only to publish the release and its attestation.
- **New security checks on GitHub:** zizmor checks the workflows for security problems on every workflow change, and CodeQL scans the app's code every week and on every app change (results in the Security tab; it never blocks a release).
- **New manual workflow** that records the SHA-256 of every library and Gradle plugin the build downloads, so the build can refuse anything that has been changed or swapped. No app changes, so no new version.

## v0.15.5 (2026-11-05)

Alerts no longer show your line, stop or destination on the lock screen, and other apps can't make the widget use up your De Lijn quota.

### Security

- **Alerts are private on the lock screen.** Bus alerts ("Watching your bus" and "Your bus is almost here") showed the line, destination and the stop you're waiting at on a locked phone, and the trip guide showed where you're going. On the lock screen they now only say "Bus alert" or "Trip guide"; disruption alerts only say "Disruptions" instead of naming your saved stop or line. The full notification shows as before once you unlock the phone, and alerts still sound and vibrate the same way.
- **Other apps can no longer refresh the departures widget.** Any app on the phone could send the widget a refresh, which asks De Lijn for departures and uses up the requests your API key is allowed. Only Android's home screen and LijnCtrl itself can update it now. The widget works exactly as before: it still refreshes every 15 minutes and with its refresh button.

## v0.15.4 (2026-11-05)

Release builds no longer keep library debug logging, plus a security policy and a full permission list.

### Privacy

- **No debug logging in release builds.** Debug, verbose and info messages from the libraries LijnCtrl uses (such as the map library, which logged map and tile details) are now stripped from the app, so nothing about where you look on the map can end up in the phone's system log. LijnCtrl's own code already logged nothing.
- Every permission LijnCtrl has was checked against what the app does; all of them are in use, so none were removed. Location is still only asked for when you look for stops near you or plan a route from your location, and is never read in the background.

### Project

- New **SECURITY.md**: how to report a security problem privately, what counts, how the app protects you, and the fingerprint of the key every release is signed with.
- The build now checks that the Gradle wrapper is an official Gradle release, and fails if any Google Play services, Firebase, ML Kit, Play Core or Tink library ever ends up in the app.
- `.gitignore` also covers signing-key property files, `local.properties` in any folder and `google-services.json`, so they can't be committed by accident.
- README: a new **Permissions** section with every permission and what it's for, the links the app opens listed under Privacy, a pointer to SECURITY.md, and the Ctrl series list now has all 28 apps.

## v0.15.3 (2026-11-02)

Bottom sheets look right again.

### Fixed

- **Bottom sheets no longer show a stray grey box or outline.** The pick-a-value sheets in Settings had a thin border that was drawn in the wrong place, so a grey rectangle sat partway down the open sheet (across the first options) and a loose rounded outline showed near the top of the screen. Sheets are now a plain surface with rounded top corners and no outline; the dimmed background already sets them apart. These are the sheets for **Show times as**, **Disruption language**, **Nearby distance** and **Lock again**.
- The stops sheet on the **Nearby** map, dialogs and popup menus were checked and didn't have this problem, so they're unchanged.

## v0.15.2 (2026-11-02)

Popup menus look right again.

### Fixed

- **Popup menus no longer show a grey box.** Menus used Material's default shadow, which was drawn inside the menu's own window and showed up as a grey, square-ish edge around it, most visibly in light mode. They're now flat Signal surfaces, white in light mode and dark grey in dark mode, with 16dp rounded corners, a thin border and no shadow.
- **Menu items** use the regular text colour with grey icons, and greyed-out text for anything unavailable. **Remove** stays red.
- Menus changed:
  - The **⋮ menu on each saved stop** on the Stops tab (Rename, Move up, Move down, Remove from Stops).
  - The **long-press menu on Go home / Go to work** on the Plan tab (Change place, Add to home screen, Remove).

## v0.15.1 (2026-10-25)

A clean-up and hardening release: fixes for crashes when closing the app, sturdier alerts and widget, and tighter privacy.

### Fixed

- **No more crash when closing the app with the app lock on.** With the lock set to lock as soon as you leave, pressing Back on the first screen or swiping LijnCtrl away from recent apps could crash it, because the lock screen (and its fingerprint prompt) tried to open on a window that was already closing. The app still locks as it goes, and opens locked next time.
- **Bus alerts and trip guidance can't crash the app any more.** If Android refuses to start or keep running the "watching your bus" or trip guidance notification (for example when the phone limits background work, or when Android 15's daily limit for this kind of task is reached), the alert or guidance now just stops instead of taking LijnCtrl down with it. An unexpected error while watching also ends it quietly.
- **The departures widget updates while it's on screen.** A widget that stayed visible could keep showing its old departures, the stop it showed before you changed it, or your stop after LijnCtrl had locked, until the launcher redrew it from scratch. It now reads its stop and departures again on every refresh, and switches to "LijnCtrl is locked" straight away when the app locks.
- **Background tasks can't crash the app.** A failure while saving a widget's stop, removing a widget, or checking for disruptions in the background is now ignored (and tried again next time) instead of closing the app.
- **Maps close more cleanly.** Leaving a route, trip or Nearby map now switches your location dot off before the map is taken down, so it can't keep running or fail afterwards.

### Security

- **The widget's stop picker only opens for LijnCtrl's own widgets.** Other apps can no longer open it with a made-up widget number; it closes straight away.
- **Typed API keys are never saved outside the app.** A key you're typing on the setup or live-vehicles screen stays in memory only and is no longer kept in the screen state Android saves when the app is in the background.
- **Two developer-only entry points removed.** AndroidX added two receivers that developer tools can reach over USB debugging (WorkManager diagnostics and the profile installer); LijnCtrl doesn't need them, so they're gone.

### Changed

- Internal cleanup: removed unused code and text.

## v0.15.0 (2026-10-25)

A "Next departures" widget for your home screen.

### New

- **Next departures widget.** Long-press your home screen, choose **Widgets**, and drag **Next departures** from LijnCtrl onto it. Pick one of your saved stops and, if you like, only the lines you take there (or **All lines**). The widget shows the stop's number and name and its next five buses and trams, each with its line badge in De Lijn's colours, where it's going, and the time: in the accent colour with a small square when it's live, with "+2 min late", "On time" or "Timetable" underneath. Cancelled trips say **CANCELLED** with the timetable time crossed out, and a departure hit by a disruption or diversion at that stop says so in red.
- **Clock times on the widget.** The widget shows "14:32" rather than "4 min", because a home-screen widget isn't redrawn every minute and a countdown would soon be wrong. Departures that already left are dropped at the next redraw.
- **Refreshing.** The widget refreshes every 15 minutes while you have a network connection (the shortest interval Android allows for background work, and easy on your De Lijn API key's limits), and straight away when you tap its refresh button (taps less than 20 seconds apart count once). Several widgets for the same stop share one request. When a refresh fails, the last departures stay up and the error is shown when there's nothing left to show.
- **Tap to open.** Tapping the stop's name or a departure opens that stop's page in LijnCtrl (through the app lock, when it's on). On launchers that offer it, the widget's settings let you pick another stop or other lines.
- **Light and dark.** The widget uses the Ctrl / Signal look and follows your phone's dark/light setting: a white or dark grey card with a thin border and 22dp corners.

### Security

- **Nothing on the widget while LijnCtrl is locked.** With the app lock on, your API key is sealed with your PIN whenever the app is locked, so the widget can't fetch departures. It then shows "LijnCtrl is locked" instead of your stop, without the last departures either, and fills in again (with a fresh refresh) as soon as you unlock the app.
- **The widget's stop picker** is behind the app lock like the app, and follows **Hide in screenshots** and **Hide in recent apps**. Only the launcher can open it for a widget it's adding.
- **Widget taps only work from LijnCtrl's own widget**, using the same private secret as the Go home / Go to work shortcuts, so other apps can't open pages in LijnCtrl through it.

### Changed

- **New library:** Jetpack Glance (Apache 2.0) for the widget. It's part of AndroidX and has nothing to do with Google services; LijnCtrl still never contacts Google.

## v0.14.0 (2026-10-25)

Go home and Go to work from the app icon: two launcher shortcuts that plan the route from where you are, straight away.

### New

- **"Go home" and "Go to work" shortcuts.** Long-press the LijnCtrl icon on your home screen to see them. Tapping one opens the Plan tab with From set to your location and To set to your saved Home or Work, leaving now, and plans the route at once. Your location is read once from Android's own location service (no Google services); LijnCtrl asks for the location permission the first time if it doesn't have it yet.
- **Not set yet?** If you haven't saved Home or Work, the shortcut opens the place picker first; once you pick a stop, address or place it's saved and the route is planned right away. The same now happens with the **Go home** / **Go to work** buttons on the Plan tab.
- **Shortcuts on the home screen.** Long-press the **Go home** or **Go to work** button on the Plan tab and choose **Add to home screen** to put that shortcut on your home screen as its own icon (your launcher asks you to confirm). The long-press menu now also works before a place is set.
- **App lock and setup come first.** With the app lock on, a shortcut asks for your PIN or fingerprint first and then plans the route; without an API key yet, setup comes first.

### Security

- **Only LijnCtrl's own shortcuts work.** Each shortcut carries a random secret that only this copy of LijnCtrl knows, so other apps can't make LijnCtrl read your location or plan a route by pretending to be a shortcut.

### Changed

- Route planning still needs **Use Transitous** to be on, as before; with it off, a shortcut opens the Plan tab with From and To filled in and the "Turn on Transitous" card.

## v0.13.0 (2026-10-25)

Disruptions right where you look: every departure that's hit by a De Lijn disruption or diversion now says so on the departure board, and the trip page lists them too.

### New

- **Disruptions on departures.** On a stop page, on the Stops tab and on the Nearby departures board, a bus or tram affected by a disruption (storing) or diversion (omleiding) shows a small red warning line under its destination with the message's title, and "+1", "+2" when there's more than one. Tap that line to unfold the full messages, with the lines they're about in De Lijn's colours and when they apply; tap again to fold them away. Tapping the rest of the row still opens the trip.
- **Which departures are affected.** A departure is marked when De Lijn reports the disruption at that stop for its line (and direction, when De Lijn says which way), when the disruption is about the stop as a whole, or, on stop pages and the Stops tab, when it's reported on that line direction anywhere. The Nearby board only uses each stop's own messages, to keep the number of requests low.
- **The next-departure card** shows the same warning line (in the card's own colours) and unfolds the details underneath the card.
- **Disruptions on the trip page.** A trip now starts with a short red-bordered banner for every disruption or diversion on its line direction today, and for those at the stop you opened it from that concern this line. Tap a banner to read the whole message and when it applies.

### Changed

- **Fewer requests for disruptions.** Disruption and diversion lists are kept in memory for 10 minutes per stop and per line direction (2 minutes after a failed lookup), so boards that refresh every 30 seconds don't ask De Lijn again each time, and at most three are looked up at once. Messages follow your **Language of disruption messages** setting.

## v0.12.0 (2026-10-25)

Light mode that follows the device theme: LijnCtrl is now light when your phone is set to light and dark when it's set to dark, switching by itself.

### New

- **Light mode that follows the device theme.** LijnCtrl now follows your phone's dark/light setting (including a dark-mode schedule) and switches straight away when it changes, even while the app is open. There's no setting or toggle for it in the app, on purpose: it simply follows the system. Wallpaper colours (Material You) are still not used.
- **"Signal Light".** The light look matches the dark one: a warm off-white background (#F5F5F1), white cards with thin light-grey borders, near-black text and the same lavender accent.
  - Accent-filled things look the same in both modes: the next-departure card, main buttons, the selected tab, switches that are on, PIN cells you've typed and selected chips are lavender (#B48CFF) with dark text.
  - Accent text and icons use a deeper violet (#6A3BDB) in light mode, because lavender is too pale to read on white: the slash in LIJN/CTRL, LIVE, live departure times and their dot, links, focused text fields, the fingerprint key on the lock screen, selected items in lists and saved stars. In dark mode they stay lavender.
  - Switches that are off are light grey with a grey knob; the empty PIN cells and keypad keys on the lock screen are white with thin grey borders; the floating tab bar is white with a thin border; errors are a deeper red (#D93636).
- **Status bar and navigation bar** take the background colour of the current mode, with light icons in dark mode and dark icons in light mode. The window behind the app while it starts matches too.
- **Notifications** (bus alerts, trip guidance and disruption alerts) now carry the Ctrl accent colour: violet in light mode, lavender in dark mode.

### Changed

- **Every screen works in both modes**: the tabs, stop, line, trip and timetable pages, the route planner and route pages, search, setup and key screens, the You page and settings, the lock screen and PIN screens, dialogs, menus and sheets.
- **Maps** follow the mode as well: in light mode the OpenStreetMap tiles are shown in their normal colours, in dark mode they're darkened as before. The buttons, messages and credit on the maps use the current mode's colours, and the find-me / follow buttons are accent-filled in both.
- **De Lijn's line colours** on line badges stay as they are in both modes.

## v0.11.0 (2026-10-25)

A new look: Ctrl / Signal, the dark, high-contrast design now shared by every Ctrl app. Everything works as before; only how it looks has changed.

### Changed

- **Dark only, with one accent.** LijnCtrl now always uses a near-black background (#08080A), dark grey cards with a thin border, off-white text and a single lavender accent (#B48CFF) instead of the amber one. The status bar and navigation bar take the same background colour, with light icons.
- **New fonts.** All text is now set in Space Grotesk, and numbers, times, stop numbers and section labels in JetBrains Mono. Both are bundled in the app (no font downloads) and both are free under the SIL Open Font License 1.1; their licences are included in the app. Manrope is no longer used.
- **The next departure stands out.** On the Stops tab each saved stop now shows its stop number as a small label, its name in large type, and the next bus or tram as a big card with the line, where it's going, "LIVE" when De Lijn tracks it, and the minutes to go as a giant countdown, with the clock time and any delay beside it. Your first stop's card is filled in the accent colour; the others use the same layout on a dark card. Later departures are listed underneath as simple rows separated by thin lines.
- **Stop pages** open with the stop number and town as a label and the next departure as the same big countdown card, then every later departure as a plain row.
- **Departure times** in lists are in monospaced numbers: in the accent colour with a small square dot when they're live, white when they come from the timetable. "On time", "+2 min late", "Timetable" and "Cancelled" are now small capital labels under the time.
- **New top of the main tabs.** Stops, Nearby, Plan and Search show the LIJN/CTRL wordmark at the top left and your profile picture at the top right, as a rounded square with a small accent badge; the tab's name is below it in large type. Tapping the picture still opens the You page with settings.
- **Pushed pages** (stop, line, trip, timetable, route, settings and others) have a square back button and their title, with no coloured bar behind it.
- **New tab bar.** The frosted, round "island" is replaced by a floating dark bar with rounded corners. The selected tab is a filled accent block with its icon and name; the other tabs show only their icon.
- **New switches.** Switches are rounded squares: accent with a dark knob when on, grey when off. They still work with TalkBack as switches.
- **Settings and the You page** are grouped into dark cards with thin dividers between rows, under small capital labels. The You page has a close button, the app's icon in an accent tile, and a full-width **Support LijnCtrl** button at the bottom, followed by "GOOGLE-FREE · TELEMETRY-FREE · ARM64".
- **New lock screen.** An accent lock tile, "VKNXWORKS · CTRL", "Locked" in large type, square PIN cells that fill with the accent colour, and a three-column keypad of rounded keys with monospaced digits. The fingerprint button is now a key on the keypad, outlined in the accent colour, next to 0 and the delete key. The lock itself, your PIN and fingerprint unlock work exactly as before.
- **Buttons, fields and chips.** Main buttons are accent-filled rounded rectangles; other buttons are dark with a thin border. Text fields are dark with a thin border that turns accent while you type. Filter chips (days, lines, directions, Leave now / Leave at / Arrive by, Stops / Departures, routes on the map) are rounded squares that fill with the accent colour when selected.
- **Dialogs and sheets** are dark cards with 26dp corners and a thin border.
- **Maps.** The buttons and messages on the Nearby, route, trip and line maps are rounded squares on dark cards instead of round bubbles; the "find me" button is accent-filled. The OpenStreetMap credit is in small monospaced type.
- **Route planner.** From and To use small capital labels, the "Turn on Transitous" box is a dark card with an accent border, and route results show their times in monospaced numbers.
- **Line badges** keep De Lijn's own colours, now with slightly squarer corners and monospaced numbers.
- **Disruptions** are shown on dark cards with a red border instead of a red tint.
- **Icons** use the outlined style throughout (filled stars still mark saved stops and lines).

### Removed

- **Theme and wallpaper colours.** Settings no longer has an Appearance section: the Light, Follow system and Pure black themes and **Use wallpaper colours** are gone, because the Ctrl look is dark only. A theme you picked before is ignored.

## v0.10.0 (2026-10-25)

This release also brings everything in 0.9.0 below, which wasn't published on its own.

Trip guidance: LijnCtrl walks you through a planned route.

### New

- **Trip guidance.** Open a planned route and tap **Start trip guidance**. One ongoing notification then always says what's next ("Next: Bus 71 is coming, in 4 min") and you get an alert, with sound and vibration, at each moment that matters:
  - **Time to leave**, when you need to start walking to your first stop.
  - **Your bus or tram is coming**, about 2 minutes before it arrives at your stop (with the platform for trains, when known).
  - **Get off**, about 2 minutes before your stop, and again when the vehicle is seen close to your stop if you've added a GTFS Realtime key.
  - **You've arrived**, at the end, after which guidance stops by itself.
- **Live, not just planned.** For De Lijn rides, guidance follows the live time of your bus or tram at the stop where you get on and the stop where you get off, so the alerts move with delays. Other rides (trains, other operators) follow the planned times from the route.
- **Works in the background.** Guidance keeps going with the app closed or locked, stops after four hours at most, and can be stopped any time with **Stop** in the notification or **Stop trip guidance** on the route page. LijnCtrl asks for permission to show notifications the first time.

## v0.9.0 (2026-10-25)

Quicker everyday trips: Home and Work, a departures board, and only the lines you take.

### New

- **Go home / Go to work.** The Plan tab has two new buttons under From and To. The first time you tap one, pick the place (any stop, address or place); after that, one tap plans a route from where you are to there, leaving now. Long-press a button to change or remove the place. Home and Work also show at the top of the From/To picker, and they're kept only on this phone.
- **Departures board in Nearby.** The stops sheet in Nearby now has **Stops** and **Departures** at the top. **Departures** lists every bus and tram leaving from the 8 closest stops in one list, soonest first, with the stop each one leaves from and how far away it is. Times are live where De Lijn has them, filled in from the timetable otherwise, and refresh every 30 seconds. Tap one to open its trip.
- **Choose lines per stop.** A stop served by several lines has a new filter button at the top: tick the lines you care about, and only those are shown at that stop, both on its page and on the Stops tab. The stop page says which lines it's showing, with a **Show all** button to undo it. The filter button turns amber while a filter is on.

## v0.8.0 (2026-10-25)

Alerts, and every bus on a line live.

### New

- **"Your bus is almost here" alert.** Open a trip from your stop (tap a departure) and tap the new bell at the top, then choose 2, 5, 10 or 15 minutes. LijnCtrl watches that bus's live time at your stop in a quiet ongoing notification ("8 min (live)"), and when it's that many minutes away it alerts you with sound and vibration. It also tells you if the bus is cancelled or has already left, and stops by itself after the alert, after three hours, or when you tap **Stop** in the notification. It keeps working while the app is closed or locked. LijnCtrl asks for permission to show notifications the first time.
- **Disruption alerts.** A new **Settings > Alerts > Disruption alerts** switch (off by default). Every half hour, when there's a network, LijnCtrl checks your saved stops and lines for disruptions and diversions and sends a notification for each new one, in the language you chose for messages. What's already going on when you turn it on isn't sent, so you only hear about new disruptions. Because it has to read your API key while the app is closed, it only works while the app lock is off (the setting says so when the lock is on).
- **Every bus or tram on a line, live.** Line pages have a new map button: it shows the line's route and stops (tap a stop to open it), and, with a GTFS Realtime key, every vehicle on the road in the chosen direction, moving live with its heading. Switch direction with the chips above the map. The list of vehicles is refreshed every two minutes while the map is open; their positions every few seconds.

## v0.7.0 (2026-10-25)

A simpler, cleaner LijnCtrl: fewer switches, one planner, setup on one screen, and the things you look at most made easier to read.

### Changed

- **One route planner: Transitous.** The planner that ran on the phone with De Lijn's data only (buses and trams, one change at most, timetable times) is gone. Routes are now always planned by Transitous, with every Belgian operator, trains included, more changes and live delays. Because Transitous receives the start and end of the routes you plan, the Plan tab asks once before using it, with a **Turn on Transitous** button.
- **One switch for Transitous.** **Plan with Transitous** and **Search addresses and places** are now a single **Use Transitous** switch under **Settings > Route planner**, covering route planning and finding addresses and places. If you had either switch on, it stays on.
- **Setup on one screen.** First start now asks for your De Lijn key and, on the same screen, whether to use Transitous and (optionally) your GTFS Realtime key for live buses, so everything is ready in one go. Both keys are checked with De Lijn before they're saved.
- **Nearby is one map.** Nearby now opens on the map with the stops near you in a sheet at the bottom: pull it up for the full list, push it down to see more map. The map moves to where you are when it finds you, and the refresh button at the top looks again. There's no more switching between a list and a map.
- **The next bus stands out on your saved stops.** On the Stops tab, the first departure of each saved stop is now shown big: the line badge, where it's going, whether it's on time, late, early or cancelled, and the minutes (or time) to go in large type, in the accent colour when it's live. Later departures stay listed below it, smaller.

### New

- **Route here from search results.** Every stop and place in Search now has a **Route here** button that opens the Plan tab with it as the destination (and your location as the start, if you hadn't picked one), so you don't need to open the stop first.

## v0.6.1 (2026-10-25)

Live buses and trams that keep up and move smoothly.

### Changed

- **Live positions update much faster.** Once your bus or tram is found, LijnCtrl asks De Lijn for just that vehicle every 3 seconds (a tiny request) instead of reloading the whole live feed every 15 seconds, so a new position shows up within a few seconds of the vehicle reporting it. Buses and trams themselves report about every 15 seconds. If De Lijn doesn't allow asking for one vehicle, LijnCtrl notices straight away and falls back to the whole feed every 12 seconds. The whole feed is still checked every 45 seconds, in case the vehicle starts another trip.
- **Buses and trams move smoothly on the map.** Instead of jumping from one report to the next, a vehicle now keeps moving along its route at the speed measured from its last reports, and glides to each new position when it arrives. It stops moving on after 15 seconds without a report, so it never drifts far from where it really is. The pointer turns with the route as the vehicle goes round corners.

## v0.6.0 (2026-10-25)

See where your bus or tram is right now.

### New

- **Live buses and trams on the map.** With a GTFS Realtime key (see below), LijnCtrl shows where the vehicle actually is, from De Lijn's live vehicle feed: a circle in the line's colour with its number, and a pointer showing which way it's heading. Positions update every 15 seconds while the map is open, and a chip at the top says how fresh the position is ("Live position · 12 s ago"), that it's still looking, or that De Lijn has no position for that bus right now.
- **Trip map.** A trip page has a new map button at the top: it shows the whole run with every stop (tap one to open it) and the bus or tram on its way, zooming to it the first time it's found. Tap the button again for the list of stops.
- **Your bus on the route map.** On the route planner's full-screen map, each De Lijn ride that's on its way or leaving within the next hour and a half shows its bus or tram live, so you can see it coming.
- **Live buses and trams in Settings**: a new **GTFS Realtime key** entry. Live positions come from a separate, free De Lijn subscription with its own key: on data.delijn.be, subscribe to **GTFS Realtime** and paste its key there. LijnCtrl checks the key with De Lijn before saving it, and stores it encrypted like your main key (sealed with your PIN while the app lock is on). Without it, the maps show a chip that takes you to that screen.

### Changed

- While a map with live vehicles is open, LijnCtrl downloads De Lijn's live feed (about 250 KB) at most once every 12 to 15 seconds, however many vehicles are shown. Nothing is downloaded for live positions when no such map is open, or without the key.

## v0.5.0 (2026-10-25)

Recent routes in the planner, and a route map that follows you.

### New

- **Recent routes on the Plan tab.** The places you plan between are remembered and listed under **Recent routes** until you plan again, newest first (up to 15). Each one shows where from, where to, and when you last planned it. Tap one to plan that route again straight away, from now; tap **×** to remove one, or **Clear** to remove them all. Planning the same route again moves it back to the top instead of adding it twice.
- **"My location" stays "my location".** A route planned from or to your location is remembered as just that, never as where you were at the time, so planning it again uses where you are then.
- **Remember recent routes**: a new switch under **Settings > Route planner**, on by default. Only from and to are kept, on this phone only. Turning it off forgets every route that was kept and stops remembering new ones.
- **Follow my location on the route map.** The new button in the corner of the full-screen route map centres the map on you and keeps following as you move (it turns amber while it's following). Move the map yourself or tap the button again to stop. If location isn't allowed yet, the button asks for it first.

## v0.4.0 (2026-10-25)

Routes on a map.

### New

- **Route map.** After you plan a route, tap **Map** above the results to see the routes on a full-screen OpenStreetMap map. The chips at the bottom switch between the routes found (shown by their departure and arrival time), and the card under them shows the chosen route and opens its details.
- **Map preview on each route's page.** A small map of the whole route now sits at the top of a route's details; tap it to open the full map.
- **What the map shows:** each bus, tram or train ride as a line in that line's own colour (with a thin edge so yellow lines stay visible), walks as a dotted grey line, the start as a ring and the destination as a filled dot, and a small dot where you get on and off. Tap one of those dots to open that stop's page with its live departures. Your own position shows as well when location is allowed. The map turns dark with the dark theme, like the Nearby map.
- **Real route shapes with Transitous:** when **Plan with Transitous** is on, rides and walks follow the actual streets and tracks. The planner on the phone draws each ride along the stops it passes, and walks as a straight line.

## v0.3.2 (2026-10-25)

Address and place search that actually works.

### Fixed

- **Addresses, shops and landmarks can be found again**, in Search and when picking **From** or **To** on the Plan tab, for example your own street and house number or "Vandenborre Roeselare". The place search LijnCtrl used turned out not to exist in De Lijn's open data (it always answered "not found"), so places never showed up. They now come from Transitous's free, open-source address search, which uses OpenStreetMap and is limited to results in Belgium.

### New

- **Search addresses and places**: a new switch under **Settings > Search**. It's off by default, because what you type is then also sent to Transitous (transitous.org). Stops are always searched with De Lijn only, whether it's on or not.
- **One-tap prompt**: while the switch is off, typing in Search or in **From**/**To** shows a short card explaining why addresses aren't found, with a **Turn on** button.
- **Results show what they are**: shops and landmarks, streets and exact addresses each get their own icon, with the street and town underneath. A result that is a De Lijn stop opens that stop's departures straight away (or is used as that stop in the route planner); anything else shows the De Lijn stops around it, closest first.

## v0.3.1 (2026-10-25)

### Fixed

- **Addresses and places show up in Search again** (and when picking **From** or **To** on the Plan tab). De Lijn's place search sends the nearest stop's number along with an address. LijnCtrl took every result with a stop number for a stop and left it out of **Places and addresses**, so addresses, shops and landmarks never appeared, for example your own address or "Vandenborre Roeselare". Now only results De Lijn marks as a stop are treated as stops (with a bus icon, opening that stop straight away); everything else shows as a place with the stops around it.
- **Places are read whatever shape De Lijn sends them in.** A place's name, town and position are now picked up from whichever fields De Lijn fills in, with the position either as two numbers or as text, so a different layout no longer makes places silently disappear.

### Changed

- **When the place search fails, Search says so** (with De Lijn's reason) under **Places and addresses**, instead of quietly showing nothing.

## v0.3.0 (2026-10-25)

A route planner, and search that finds shops, addresses and landmarks the way De Lijn's own app does.

### New

- **Route planner: the new Plan tab.** Choose **From** and **To** (your location, a saved stop, any stop, or an address or place), then **Leave now**, **Leave at** or **Arrive by** a date and time, and tap **Plan route**. Each route shows when you leave and arrive, how long it takes, how many changes, and its walks and rides in order. Tap a route for the details: where to walk, where to get on and off (with the platform, when known), how many stops, and how long each ride takes. Stops, lines and trips in a route open their own pages, so you can check live times.
- **Two planners to choose from**, under **Settings > Route planner**:
  - **On this phone** (the default): plans with De Lijn's own data only, so nothing else learns where you're going. It finds the stops within walking distance of both ends, direct buses and trams and routes with one change, and times them with the timetable.
  - **Transitous** (switch on **Plan with Transitous**): a free, open-source community planner with every Belgian operator (De Lijn, NMBS/SNCB, STIB/MIVB, TEC), trains included, longer routes with more changes, and live delays. The start and end of each route you plan are sent to transitous.org. Its data sources are linked under the switch.
- **Route here**: the new button at the top of stop pages and place pages puts that stop or place in **To** on the Plan tab (with your location as **From** if it was empty) and opens it.
- **Places and addresses in Search**, like in De Lijn's app. Shops, landmarks and addresses now show in their own section ("Vandenborre Roeselare", "Kerkstraat 14 Hasselt"). Tap one to see the De Lijn stops around it, closest first, looking further out (up to 2 km) when few stops are close by.

### Fixed

- **Stop names in any word order.** Searching "korenmarkt gent" found nothing, because De Lijn's search only matches the words in the order of the stop's name ("Gent Korenmarkt"). When the words as typed find nothing, LijnCtrl now searches each word and shows the stops that contain all of them.

### Privacy

- With the default planner, your routes stay between your phone and De Lijn. Transitous is only contacted when you switch it on, and then only with the start, end and time of the routes you plan, from its own connection that can't reach anything else. It identifies itself as LijnCtrl, as Transitous asks.

## v0.2.0 (2026-10-25)

More ways to find a stop, departures that no longer go missing, and the features from De Lijn's own app that were missing: lines, full timetables, trip pages and a map.

### Fixed

- **Stops no longer show "No departures coming up" while buses are timetabled.** De Lijn's live feed only covers the next stretch of time and the trips it's tracking, so quieter stops, and lines without live data (such as Flex and night buses), looked empty. Stop pages and the Stops tab now add the timetable's departures that the live feed doesn't mention. These are marked **Timetable**; live ones keep their coloured time and delay. If the live feed is down but the timetable works, you still get departures.
- **Search finds more stops.** Results now come in pages: **Show more** at the bottom loads the next 40, instead of stopping at the first 40.
- **Nearby finds more stops.** It now asks De Lijn for the full 50 stops it allows (it asked for 30) and looks within 1 km by default instead of 750 m. Only De Lijn's own stops are listed, closest first.

### New

- **Lines.** Search for the number on a bus or tram ("71", "T1") to find its line. A line page shows both directions with every stop in order, a badge at the stops where the next bus or tram is heading and when it's due, how many are on the road, and the line's disruptions and diversions. Tap the line badges on a stop page to open them too.
- **Saved lines.** The star on a line page adds it to the top of your Stops tab as a coloured badge.
- **Trip page.** Tap any departure to see every stop that bus or tram calls at, with times: live predictions while it's on the road (refreshing every 30 seconds), the timetable otherwise. Stops it has passed are dimmed, cancelled stops are crossed out, and the stop you came from is highlighted. Tap a stop to open it, or the line at the top to open the line.
- **Full timetable.** **Full timetable** on a stop page lists every departure for today or any of the next six days, grouped by hour, with a filter per line. Today opens at the current hour, and departures that already left are dimmed. Stops with nothing coming up offer it straight away.
- **Search by stop number.** Type the five- or six-digit number from the stop sign to open that stop directly.
- **Search by town.** Type a town or village to get **All stops in …**, which lists every stop there from A to Z with a filter. This finds stops whose own name doesn't mention the town.
- **Map in Nearby.** The map button on the Nearby tab shows De Lijn stops on an OpenStreetMap map. Zoom in and the stops for the area on screen appear; tap one to open it. Your position shows as a dot (when location is allowed), the location button flies to it, and the map is darkened in dark themes. The map opens where you last looked.
- **Distance for nearby stops** under **Settings > Nearby**: 500 m, 750 m, 1 km (the default), 1.5 km or 2 km.

### Changed

- Search now looks for stops, lines and towns at once, in separate sections, with the hint "Stop, line or town".

### Privacy

- The map's tiles come from OpenStreetMap (tile.openstreetmap.org), which sees the area you're looking at. They're only loaded while the map is open, and the app identifies itself as LijnCtrl as OpenStreetMap asks. Stops and departures still only come from De Lijn, and LijnCtrl's own connection to De Lijn still refuses every other address.

## v0.1.0 (2026-10-25)

The first release of LijnCtrl: live De Lijn departures for your stops, without De Lijn's own app.

### New

- **Your own De Lijn API key.** On first start LijnCtrl explains how to get a free key from De Lijn's developer portal (data.delijn.be), with a button that opens it. Paste the key and tap **Check and save**: LijnCtrl checks it against both De Lijn APIs it uses (departures and stop search) and tells you exactly which one doesn't accept it if something's wrong, before anything is saved.
- **Stops tab**: the stops you save, each with its next three departures, live. It refreshes every 30 seconds while you're looking at it (and stops refreshing when you leave), and you can pull down to refresh right away. Each stop's menu lets you **Rename** it (for example "Home" or "Work"), **Move up**, **Move down** or **Remove from Stops**.
- **Stop pages**: tap any stop for its next 20 departures, with the lines that call there as coloured badges, today's disruptions and diversions, the stop's town and number (with **Copy stop number**), and whether it's an accessible stop. The star at the top adds it to or removes it from your Stops tab.
- **Live departures**: times that come from the bus or tram's actual position show in colour with a live mark, with how many minutes late or early it is (for example "+3 min late · 14:35"). Other times are marked **Timetable**. Cancelled trips are crossed out and marked **Cancelled**, and buses that have already left are left out.
- **Line badges in De Lijn's own colours**: every departure shows the number that's on the bus or tram (such as T1 or 71), coloured like De Lijn's stop signs. LijnCtrl looks lines up once and keeps them on the phone for a week, so this costs almost no extra data.
- **Disruptions**: problems and diversions at a stop show at the top of its page with the lines involved and how long they last. Messages come in English, Dutch, French or German (**Settings > Departures > Language of disruption messages**, English by default).
- **Search tab**: find any De Lijn stop by name (or the number on its sign) as you type. Tap the star next to a result to save it.
- **Nearby tab**: stops within 750 metres, closest first, with how far away each is. Your location is read once, only when you ask, from Android's own location service (no Google services), and is only sent to De Lijn to find the stops around you. If location is off or no fix comes in, the tab says so and offers a way to fix it.
- **Show times as** minutes to go ("4 min", the default, switching to the clock time beyond an hour) or clock time ("14:32"), under **Settings > Departures**. Times are always Belgian time.
- **You page** (tap the profile picture at the top right): change or remove your API key, open the developer portal, Settings, and About (support, bug reports, source code, licence).
- **App lock** with its own PIN of at least 6 digits and optional fingerprint unlock, the same lock as in the other Ctrl apps (**Settings > Privacy and security > App lock**, off by default). While the app is locked, your API key is encrypted with the PIN and nothing is loaded.
- **Hide in screenshots** and **Hide in recent apps**, two separate switches, both off by default. The API key screen and the lock screens are always kept out of screenshots.
- Light, dark and pure black themes, wallpaper colours, and a layout with a side rail on tablets and unfolded foldables.

### Security and privacy

- LijnCtrl only ever talks to De Lijn's API, over HTTPS. Every other address, plain HTTP and redirects are refused before a request leaves the phone, and only the phone's built-in certificate authorities are trusted.
- Your API key is stored encrypted with a key held in the phone's secure hardware, and also with your PIN while the app lock is on. It's never backed up or moved to another phone.
- No telemetry, no analytics, no Google services.
