# 4TreesTV

A home screen for Android TV and Google TV.

> 4TreesTV is a modified version of [tvOS Launcher 2.5.0](https://github.com/techgenius1/tvOS-Launcher) by techgenius, used under the Apache License 2.0. It is not affiliated with or endorsed by techgenius or Apple. See [NOTICE](NOTICE) for what changed.

| | |
|---|---|
| [Features, Wish List and Parked Items](FEATURES.md) | What is built, what is queued and what is waiting |
| [Build history](CHANGELOG.md) | Every version, with what changed |
| [Decisions](DECISIONS.md) | What was decided, and why |
| [Detailed guide](docs/features.md) | How each part of the original launcher works |

**Get the APK:** open the **Actions** tab, choose the latest **Build APK** run, and download **4TreesTV-apk**.

The feature list below comes from the original project.

---


---

## ✨ Highlights & Features

- **Native Liquid Glass Universal Search & Home Screen Search Shortcut**
  - Redesigned **Search** in a centered macOS 26–style Liquid Glass modal matching the *Apps* UI, complete with voice dictation and keyboard support.
  - Filters **Movies & TV** results to your actually installed streaming apps and active region, plus **Search in Apps** quick launchers and **In-App Results** from installed TV apps' search providers.
  - Toggleable **Search shortcut** button next to the Weather & Control Panel buttons on the Home Screen (**Settings → Home Screen**).

- **Home Dashboard (Interactive & Customizable Widgets)**
  - Displays a horizontally scrollable row of Liquid Glass widget tiles with native Liquid Glass detail popups (**Hold OK** on any widget to **Move** or **Disable** directly from the Home Screen, and zero-flash Home button handling):
    - 🎥 **Now in Cinemas**: Current cinema releases with posters, IMDb ratings, and built-in full-screen trailer playback.
    - 📝 **Notes & Calendar**: Quick TV notes and local / iCal / device Calendar events (with **Vietnamese Lunar Calendar** support when `vi` is active).
    - 🎬 **Most Watched (Çok İzlenenler)**: Popular and trending movies and TV series across streaming platforms synced with your UI language or custom countries.
    - ⛅ **Weather**: Current temperature, condition, location name, and today's & tomorrow's forecast.
    - 📰 **US News, World News, US Sports and Entertainment**: the newest headlines with each source's own icon. OK opens the list, then a short summary and a QR code for the full story. Each profile picks its widgets and sources.
    - 🍿 **Top Movies & Series**: Highest-rated trending movies and series recommendations.
  - Fully available and configurable on both **Scenic** and **App Grid**.

- **App Lock, Profile PIN & Post-Boot Lock (Liquid Glass Keypad)**
  - **App Lock (`Settings → Apps → App Lock`)**: Set a 4-digit PIN and protect individual apps across Home, App Grid, Dock, Recent Apps, All Apps Overlay, Search, and Notifications.
  - **Profile PIN**: Optional 4-digit PIN per profile, set during Initial Setup or in **Settings → People**. It is asked when the profile is opened from **Who's Watching?**, and before Settings.

- **Dual Appearance Modes (`Scenic` & `App Grid`) + Multi-Row Dock**
  - **Scenic**: Layered foreground/background depth scenes (*Night*, *Golden Hour*, *Waterline*, *Fog*, *Rainforest Dawn*) or custom wallpapers (including **Custom Foreground PNG Depth Cutouts**) with a giant glass clock (*iPhone Duo*, *iPhone Rounded*, *Tall Glass*) or optional **Small Clock**, personalized greeting, date, live weather, and a dynamically resizing **Liquid Glass Dock (`50%` to `150%`, `1 to 3 rows`)** with smooth squircle icons.
  - **macOS 26 Applications Popup (`Apps`), System-Wide All Apps Overlay & Hidden Apps Vault**: Centered frosted-glass Applications modal (also assignable to any remote button via **Button Mapper** as a transparent/blurry **All Apps Overlay** showing all non-hidden apps). Hold **OK** on any app to **Rename**, **Change app icon**, **Move**, **Move to Apps**, or **Hide**.
  - **App Grid (tvOS 26 Clear Liquid Glass Dock)**: Crisp `15dp` rounded app tiles, `24dp` spacing, concentric `29dp` translucent optical Liquid Glass dock with specular rim, optional **Compact Square Dock** layout, **Big Clock** with `Left / Center / Right` alignment, and dynamic clock positioning.

- **Expanded Custom Wallpaper Engine (`1–60 Min Intervals` & Max Resolution Option)**
  - **Single & Multi-Wallpaper**: Unlimited wallpaper selection from internal storage or USB drives, custom foreground PNG cutouts, and an optional **Max Native Resolution** mode (`Settings → Home Screen`) for local and Reddit wallpapers.
  - **Folder Shuffle & Reddit Wallpapers**: Cycle through folders or high-res subreddits with `1–60 minute` intervals and instant "Next Wallpaper" skip.

- **Universal Continue Watching (Enabled by Default)**
  - Enabled out-of-the-box for installed media apps (YouTube, SmartTube, Netflix, Prime Video, Disney+, Apple TV+, HBO Max, Stremio, Nuvio, Lampa, and TV channels) via `TvContract` EPG / Watch Next / Preview channels, `MediaSessionManager`, and notifications, with dock-linked filtering and Stremio/Nuvio popups.

- **Standalone TV Inputs Overlay Panel & Input Manager (`Settings → Remote and Control Panel → Control Panel`)**
  - Instant input switching overlay with glass UI styling, assignable via Button Mapper or accessible from the Control Panel and Home Dock.
  - **Input Manager**: Hide unused TV/HDMI inputs or assign custom names/labels to any input directly from Settings.

- **Caffeine Mode (`Settings → This TV`)**
  - Denies Android's idle mode and prevents Android TV's automatic Ambient Mode / screensaver from turning on, keeping your TV awake during long sessions or presentations.

- **Universal Glass Control Panel (`Quick Settings`), Notifications Panel & 1×4 Media Controls**
  - Accessible from the home screen or over **any running app** via Button Mapper with selectable **Blurry** or **Transparent** background modes, vertically centered layout, and top-row `UP` wrap-around to the bottom row.
  - **Notifications Panel (Home Quick Settings)**: View and manage active TV notifications on the left side of Quick Settings, press **Left** again on a focused notification to swipe-delete it, or click the header settings icon to **Hide Apps from Notifications**.
  - **1×4 Media Controls Widget**: Automatically appears below Weather in both Home and Overlay Control Panels during active playback with album art, track info, and Play/Pause-first focus navigation (`|<`, `||`, `>|`). Both Notifications and Media Controls can be toggled in **Settings → Remote and Control Panel**.
  - Authentic **Apple TV UI Sound Effects**, **Recent Apps Tile**, **Configurable Power Tile**, **Extended Weather Panel**, **Inputs**, **Button Mapper**, **Settings**, and **Search**.

- **Recent Apps Switcher Overlay**
  - Open from any app via a mapped remote button, or with the **Recent Apps** tile in the Control Panel.
  - Synchronized custom app names and custom app icons, smooth stacked-deck cards, **DPAD UP** to close individual apps, and **Close All**.

- **Multi-Tap Remote Button Mapper, ScanCode Discrimination & 3-Mode Volume Button Hold Fix**
  - Accessibility Service available after user unlock that intercepts remote buttons with independent actions for **Single Tap (1x)**, **Double Tap (2x)**, and **Triple Tap (3x)**, plus **Send Key Code**. Keep Alive can reconnect an enabled service that has failed to bind.
  - **Hardware ScanCode Support & Bluetooth Remote Safety**: Distinguishes buttons that share the same Android keyCode (such as Philips TV *Sources* `scanCode 757` and *Settings* `scanCode 641` on keyCode `#602`) while passing standard gamepad controller buttons and keyboard D-Pad hold inputs through untouched without blocking Bluetooth TV remotes.
  - **Fix Home Button & Instant Boot Priority**: Intercepts Home key presses and launches 4TreesTV after boot/unlock, without waiting for the OEM launcher.
  - **Universal Volume Button Hold Fix**:
    - **Mode 1 (Standard — Default)**: Smooth volume repeat (`320ms` delay, `85ms` repeat) and instant stopping (`<= 45ms`) on Android 9–14 TVs.
    - **Mode 2 (HY320 / Projector)**: Binder dump watcher with IR pulse-burst handling tailored for Magcubic HY320 and Android 9–12 projectors.
    - **Mode 3 (Onn TV Box)**: Optimized repeat speed and instant release handling specifically tuned for Onn Google TV streaming boxes.

- **System launchers and ad blocking (`Settings → This TV → Permissions and connection`)**
  - Turn off stock launchers (*Google TV Home / LauncherX, Android TV Home / Leanback, TCL, Philips, Xiaomi, Sony, Amlogic/Droidlogic*) with safety confirmations, and turn them back on.
  - Ad-blocking Private DNS (AdGuard), on or off in one row.
  - **Uninstall 4TreesTV** first offers to turn disabled apps and launchers back on.

- **This TV: room name, blank screen and Plex Manager (`Settings → This TV`)**
  - The name of the room is above the greeting on Home.
  - The picture goes black after some minutes with no button pressed and nothing playing (15 by default), only while 4TreesTV is on screen. Any button brings it back. Also in the notifications menu, with **Blank screen now**.
  - The clock moves a few pixels now and then, against burn-in.
  - Connect the TV to its entry in Plex Manager with a code. Both sides then keep its name, address and version the same.

- **Settings Backup & Restore (`Settings → This TV → Backup and restore`)**
  - Full backup of launcher preferences, dock order, custom app names, custom icons, button remapping, and scene settings to `Download/tvos-launcher-settings.json`, or to a folder on your network (SMB share) that you choose by browsing the server, and back from either.
  - The same backup and restore over ADB, for the owner's home server. See [docs/deploy.md](docs/deploy.md).

- **App Icon Changer & Interactive Icon Editor (`JPG / PNG / ICO`)**
  - Hold **OK** on any app to pick any `.jpg`, `.jpeg`, `.png`, or Windows `.ico` file from internal storage or USB drives with a built-in 14-color rounded-square **App Icon Editor** (live preview, auto edge-color sampling, zoom, and pan).

- **Features, Wish List and Parked Items on the TV (`Settings → About`)**
  - The three lists from [FEATURES.md](FEATURES.md), read from GitHub, with the last copy kept for when there is no internet. View only.

- **Automatic & Manual GitHub Updates (`Settings → About`)**
  - Downloads updates into `Download/4TreesTVUpdates` without re-downloading existing files, installs silently via Local ADB (`pm install -r`) in Persistent ADB Mode or via the system PackageInstaller in Secure Mode, and automatically cleans up the update folder on first launch after updating.

- **Dual-Mode Secure Local ADB Setup (with Dynamic Port Discovery & ADB Wi-Fi TLS/SPAKE2)**
  - Automatically scans and connects to your TV's local ADB port (`5555`, `5070`, `adb.tcp.port`) OR pairs natively over **Android 11–14+ Wireless Debugging (ADB Wi-Fi)** using BoringSSL TLS 1.3 + SPAKE2 with guided on-screen pairing.
  - **Secure Mode (Default & Recommended)**: Grants permissions once and immediately closes network ADB (`adb_enabled = 0`).
  - **Persistent ADB Mode**: Keeps network ADB open for Recent Apps management, and silent background auto-updates.

- **Languages (Full RTL Support for Hebrew & Arabic)**
  - Localized in **English, Turkish, Azerbaijani (Azərbaycan dili), Swedish, Hindi, Spanish, French, German, Italian, Russian, Polish, Portuguese, Brazilian Portuguese (Português do Brasil), Arabic, Japanese, Chinese, Korean (한국어), Hebrew (עברית), and Vietnamese (Tiếng Việt)** with right-to-left UI mirroring for both Hebrew and Arabic.

- **Unknown User, Profiles & Live Weather**
  - The TV starts as the **Unknown User**: all apps, time, weather and news, without Calendar, Notes or Continue Watching. **Who's Watching?** opens when the TV wakes and lists only the profiles that are set up. With none set up, the TV stays anonymous.
  - Up to 4 profiles, each with its own app order, hidden apps, widgets, notes, calendar and Continue Watching list, plus a free 5-day weather forecast via Open-Meteo, MET Norway, or wttr.in (no API key required).

- **Ultra-Lightweight, Fast & Legacy Android TV Ready (Android 6.0 – Android 14+)**
  - Pure Android SDK Java — no Gradle, no Kotlin runtime, no AndroidX bloat. One library, for network shares. Baked Liquid Glass surfaces, lazy Classic view creation, in-place widget refreshes, zero-flash Home presses, and full compatibility from **Android 6.0 (API 23)** up to **Android 14+** TV firmwares.

---

## 🚀 Quick Start (Build & Install)

### Prerequisites
- **JDK 17+** (`javac`, `jar`)
- **Android SDK** with `build-tools;34.0.0` and `platforms;android-34`

### Build on Windows (PowerShell)
```powershell
powershell -ExecutionPolicy Bypass -File .\build.ps1
# Output APK -> build\4TreesTV.apk
```

### Build on macOS / Linux
```sh
./build.sh
# Output APK -> build/4TreesTV.apk
```

### 1-Click Windows TV Installer
Double-click [`tools/windows-installer/Install-4TreesTV.cmd`](tools/windows-installer/Install-4TreesTV.cmd) to auto-detect TVs on Wi-Fi (`5555` / `5070`), verify TV compatibility (Android 6.0+ / API 23+, TV form-factor, free storage), choose your TV IP/port and default setup options, install the APK, and set Home — or run [`Uninstall-4TreesTV.cmd`](tools/windows-installer/Uninstall-4TreesTV.cmd) to cleanly uninstall and restore your TV to its original state.

### Install via ADB
```sh
adb connect <tv-ip>:5555
adb install -r build/4TreesTV.apk
adb shell am start -n com.fourtrees.tv/.MainActivity
```

---

## 📚 Documentation

| Document | Description |
|---|---|
| **[Getting started](docs/getting-started.md)** | Install SDK tools, build from source, run on an Android TV or emulator |
| **[Features](docs/features.md)** | Detailed breakdown of launcher features |
| **[Install and set up](docs/install.md)** | Setting as default home screen, ADB permissions, and troubleshooting |
| **[Presentation mode](docs/presentation.md)** | Sending images, videos, and web pages from a browser |
| **[Architecture](docs/architecture.md)** | Code map, zero-dependency build pipeline, and performance design |
| **[Contributing](CONTRIBUTING.md)** | Workflow, code style, design and performance guidelines |

---

## 📋 Requirements

- **Android TV / Google TV 6.0+ (API 23+)**

---

## 🙌 Credits & Acknowledgements

Special thanks to the open-source projects that inspired and contributed to the original **tvOS Launcher**:

- **[Hume Launcher](https://github.com/petrobot-admin/hume-launcher)** by [@petrobot-admin](https://github.com/petrobot-admin) — Foundation for the zero-dependency Android TV Java architecture, Classic home layout, and system integrations.
- **[Couch TV](https://github.com/Seagey/couch-tv)** by [@Seagey](https://github.com/Seagey) — Design and inspiration for the Scenic depth wallpapers, giant glass clock, and glassmorphic Home Settings UI.
- **[CleanYourTV](https://github.com/Gathin23/cleanyourtv)** by [@Gathin23](https://github.com/Gathin23) — Community-curated Android TV / Google TV debloat profiles (`examples/`) and safety guidelines behind the original's debloater. 4TreesTV keeps only its launcher and ad-blocking parts.
- **Inter Typeface** (SIL Open Font License 1.1) & **Project Nayuki QR Code Generator** (MIT License).
- **[smbj](https://github.com/hierynomus/smbj)** with asn-one (Apache 2.0), **mbassador**, **SLF4J** and **Bouncy Castle** (MIT): network shares.
- Weather data powered by **Open-Meteo**, **MET Norway**, and **wttr.in**.

---

## 📄 License

Licensed under the **Apache License 2.0** — see [LICENSE](LICENSE) and [NOTICE](NOTICE) for details.
