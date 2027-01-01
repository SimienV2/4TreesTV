# Features, Wish List and Parked Items

| List | Queued |
|---|---|
| [Features](#features) | 3 |
| [Wish List](#wish-list) | 0 |
| [Parked Items](#parked-items) | 1 |

A build includes every Feature marked **Ready**. See [CLAUDE.md](CLAUDE.md) for the process.

## Features

| # | Feature | Status |
|---|---|---|
| F1 | Remove Settings from the Dock. Home Settings and TV Settings both go in the folder, which is renamed from Other Apps to Apps | **Ready**. [Spec](DECISIONS.md#settings-access) |
| F2 | Simpler menus and navigation, so nothing is confusing | Needs an answer: agree the new layout first |
| F3 | User interface matches Plex Manager in style and iconography, in green and white with yellow-orange highlights | Needs an answer: a name for Night Scenes, and icons. The Home Screen keeps its look. [Spec](DECISIONS.md#look-and-style) |

## Wish List

Nothing yet.

## Parked Items

| # | Item | Waiting for |
|---|---|---|
| P1 | Live deploy: a new build reaches the TV without copying a file by hand | The owner's go-ahead. The app can already install updates from this repo's GitHub releases, but builds don't publish releases yet |

## Built

### Added or changed in 4TreesTV

| Version | Change |
|---|---|
| 1.0.0 | 4TreesTV name, tree icon and banner |
| 1.0.0 | Own application ID, so it installs beside the original |
| 1.0.0 | Prayer Times and Bible Verse widgets removed |
| 1.0.0 | Updates are checked on this repo, not the original author's |
| 1.0.0 | GitHub builds the APK |

### Came with the original launcher

Taken from the original project's documentation and the app's settings screens. Details are in [docs/features.md](docs/features.md) and the [README](README.md).

**Home**
- Two looks: Night Scenes (layered scenes with a large clock) and Classic (app grid)
- Dock with 1 to 3 rows, sizes from 50% to 150%, and optional app names
- Hold OK on an app to rename it, change its icon, move it, move it to Other Apps, or hide it
- Top Shelf and Continue Watching from installed streaming apps
- Wallpapers: single, several, a folder, or Reddit, with timed changes

**Widgets**
- Memory Cleanup, Now in Cinemas, Notes, Calendar, Football, Most Watched, Weather, Cricket, News, Top Movies and Series
- Hold OK on a widget to move it or turn it off

**Search**
- Apps, settings, inputs, movies and TV, with voice dictation
- Choose which apps are searched

**Overlays that open over any app**
- Control Panel with notifications and media controls
- Recent Apps, All Apps and TV Inputs

**Remote**
- Button Mapper: 1, 2 or 3 presses, apps or actions, and key codes
- Home button fix and three volume button fixes

**People and locks**
- Up to 3 profiles, each with its own layout, and an optional PIN
- App Lock with a PIN, and a lock screen

**System**
- Setup, permissions and local ADB connection
- Settings backup and restore
- Start at boot, Keep Alive and Caffeine
- CleanYourTV (beta): turn off unwanted TV apps and restore them
- Presentation mode, controlled from a browser
- 20 languages

### Settings screens today

The starting point for F2: Language, Weather, Look and scenes, Apps, Hidden apps, Profiles, Control Panel, Button Mapper, Quick and Home, Advanced, Updates, About.
