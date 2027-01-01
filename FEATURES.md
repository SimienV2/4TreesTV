# Features, Wish List and Parked Items

| List | Queued |
|---|---|
| [Features](#features) | 2 |
| [Wish List](#wish-list) | 1 |
| [Parked Items](#parked-items) | 1 |

A build includes every Feature marked **Ready**. See [CLAUDE.md](CLAUDE.md) for the process.

## Features

| # | Feature | Status |
|---|---|---|
| F2 | Simpler menus and navigation, so nothing is confusing | Needs an answer: agree the new layout first |
| F4 | Live Home Screen: always pulling in new information from Plex Manager, news, sports and weather for several zip codes, with visible updates and transitions | Needs an answer: where the information goes on the screen, and how to reach Plex Manager. [Spec](DECISIONS.md#live-home-screen) |

## Wish List

| # | Item |
|---|---|
| W1 | Custom RSS feed on the Home Screen |

## Parked Items

| # | Item | Waiting for |
|---|---|---|
| P1 | Live deploy: a new build reaches the TV without copying a file by hand | The owner's go-ahead. The app can already install updates from this repo's GitHub releases, but builds don't publish releases yet |

## Built

### Added or changed in 4TreesTV

| Version | Change |
|---|---|
| 1.0.001 | **Settings access (F1).** Settings is no longer in the dock. Home Settings and TV Settings are always the last two items in the Apps folder |
| 1.0.001 | The Other Apps folder is now called Apps, and is always in the dock |
| 1.0.001 | **New look (F3).** Dark green settings, setup and pop-up dialogs, with the selected item in yellow-orange |
| 1.0.001 | Menus that open over Home or an app are dark green and 30% see-through |
| 1.0.001 | White line icons replace emoji in menus and settings |
| 1.0.001 | Night Scenes is now called Scenic, and Classic is now App Grid. Scenic is the default |
| 1.0.001 | The Home Screen keeps its landscape, clock and dock. Only the selection color and the app label changed |
| 1.0.001 | Search lists TV Settings once instead of twice |
| 1.0.001 | The original author is credited on the About screen and in NOTICE and README. Other references are removed |
| 1.0.001 | First version signed with the permanent key |
| 1.0.0 | 4TreesTV name, tree icon and banner |
| 1.0.0 | Own application ID, so it installs beside the original |
| 1.0.0 | Prayer Times and Bible Verse widgets removed |
| 1.0.0 | Updates are checked on this repo, not the original author's |
| 1.0.0 | GitHub builds the APK |

### Came with the original launcher

Taken from the original project's documentation and the app's settings screens. Details are in [docs/features.md](docs/features.md) and the [README](README.md).

**Home**
- Two looks: Scenic (layered scenes with a large clock) and App Grid
- Dock with 1 to 3 rows, sizes from 50% to 150%, and optional app names
- Hold OK on an app to rename it, change its icon, move it, move it to the Apps folder, or hide it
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
