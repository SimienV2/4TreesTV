# Features, Wish List and Parked Items

| List | Queued |
|---|---|
| [Features](#features) | 14 |
| [Wish List](#wish-list) | 7 |
| [Parked Items](#parked-items) | 0 |

A build includes every Feature marked **Ready**. See [CLAUDE.md](CLAUDE.md) for the process.

## Features

| # | Feature | Status |
|---|---|---|
| F2 | Simpler menus and navigation, so nothing is confusing | Ready. [Spec](DECISIONS.md#menus) |
| F4 | Live Home Screen: always pulling in new information from Plex Manager, news, sports and weather for several zip codes, with visible updates and transitions | Needs an answer: where the information goes on the screen, and the Plex Manager data, which its TV connection doesn't offer yet. [Spec](DECISIONS.md#live-home-screen) |
| F5 | Home Screen Widgets: US News, World News, US Sports and Entertainment headlines, Weather and Calendar, with 20% transparency that can be changed in Settings. Each profile picks the widgets it wants on its Home Screen. Related to F4, F7, F17 and F24 | Ready. Calendar shows the calendar the app has today until F7 is built. [Spec](DECISIONS.md#home-screen-widgets) |
| F6 | Account Links: link a Plex Manager user to a 4TreesTV user. End goal: a user can have a profile on many TVs, and a TV is shared by many users. Related to F4 and F5 | Needs an answer: how the link is made with a remote. [Spec](DECISIONS.md#account-links) |
| F7 | Widget connections: connect to a Google or Apple Calendar, and choose from popular news and sports resources that are free to use. Related to F4 and F5 | Needs an answer: how to sign in to a calendar with a TV remote, and whether the owner can also type in their own source. The sources are listed in F5. [Spec](DECISIONS.md#widget-connections) |
| F8 | Lists in the app: Features, Wish List and Parked Items appear under Settings, About, and stay current as the project develops | Ready. View-only on the TV. [Spec](DECISIONS.md#lists-in-the-app) |
| F17 | Unknown User and Known User modes, and picking a profile with the remote. The TV starts as Unknown User, with apps and anonymous information only, and 4TreesTV stays awake and on screen. Only profiles that are set up can be picked, and a TV with none set up stays anonymous all the time. From W2. Related to F5, F6, F13 and F18 | Ready. Build together with F18. [Spec](DECISIONS.md#two-modes-and-profile-pin) |
| F18 | Security PIN on the User Profile, asked when a profile that has a PIN set up is opened from Unknown User. Profiles without a PIN open right away. Settings asks for the PIN too, when the profile in use has one, and an Unknown User picks a profile first. From W2. Related to F17 | Ready. Build together with F17. [Spec](DECISIONS.md#two-modes-and-profile-pin) |
| F22 | Plex Manager library widgets: most watched TV Shows, most watched Movies, recently added TV Shows and Movies, and a currently streaming widget that shows who is watching, what, and their closest town (blank when unknown). Extends the Plex Manager widgets in F24. Related to F6 and F17 | Needs an answer: the widget data, which Plex Manager's TV connection doesn't offer yet. The streaming widget shows only on the Admin profile. [Spec](DECISIONS.md#plex-manager-library-widgets) |
| F23 | Browse the server to choose the network share folder, instead of typing it, and save that location. Changes F15 | Ready. [Spec](DECISIONS.md#browse-for-the-network-share-folder) |
| F24 | Plex Manager widgets: Most Watched TV Shows, Most Popular Movies, Watching Now and Unread Messages, picked per profile like the widgets in F5. Split from F5. Related to F6 and F22 | Needs an answer: the widget data, which Plex Manager's TV connection doesn't offer yet. [Spec](DECISIONS.md#plex-manager-widgets) |
| F25 | Remove Memory Cleanup from the widgets, and the Memory button from Control Panel | Ready. [Spec](DECISIONS.md#remove-memory-cleanup) |
| F26 | A "Cinema and Plex widgets" heading in the Widgets menu, for Most Watched, Top Movies & Series and Now in Cinemas. They are off at the start, and the Plex Manager widgets join them later. Related to F5, F22 and F24 | Ready. [Spec](DECISIONS.md#cinema-and-plex-widgets) |
| F27 | Clicking on a Plex widget launches the Plex app. On a movie or show, it opens that title in Plex if possible, and otherwise just Plex. Related to F22 and F24 | Needs an answer: the widget data from F24, with each title's Plex ID and its server's ID. [Spec](DECISIONS.md#plex-manager-widgets) |

## Wish List

| # | Item |
|---|---|
| W1 | Custom RSS feed on the Home Screen |
| W2 | Room Awareness: the home is aware when someone comes into the room, and a profile can be chosen by speaking to the TV. The two modes moved to F17, and the PIN to F18. 4TreesTV stays awake and on screen, so noticing someone only has to bring the picture back. Related to W3, F4, F5, F6 and F13. [Spec](DECISIONS.md#room-awareness) |
| W3 | The home app is a notification hub for the User: text messages, Plex Manager Messages, cell Phone calls, google meet calls, AI Summary of email inboxes, and upcoming google calendar events. Overlaps F5 (calendar), F24 (Plex Manager unread messages), F6 (linking content to a user) and F7 (calendar sign-in). Note: on a shared TV, private notifications should show only for the person they belong to |
| W4 | Plex Manager Hub: messages, requests, library, user admin. Read as: a place in 4TreesTV to use Plex Manager from the TV. Related to F6 (Account Links) and W3 (Plex Manager Messages). Note: user admin should be for the Admin only |
| W5 | MultiView with Multiple Apps: up to 2 running apps playing at the same time as mini players, with the Home Screen and its widgets still showing. Two layouts to try. Related to F4, F5 and F22. [Spec](DECISIONS.md#multiview) |
| W6 | Profile photos: use people's photos from Plex Manager as their profile pictures, for a more adult look than the emoji icons. Related to F6, F13 and F17. [Spec](DECISIONS.md#two-modes-and-profile-pin) |
| W7 | Asian News sources, for the news widgets and the Home Screen recommendations. Related to F5 and F7 |

## Parked Items

Nothing parked.

## History

Oldest first. Add a line whenever an item is added, moved, changes status or is built. Times are UTC. The lines before F8 come from the Git history, so they show when GitHub got the change.

| When | # | What happened |
|---|---|---|
| 2027-01-01 16:56 | F1 | Added to Features |
| 2027-01-01 16:56 | F2 | Added to Features |
| 2027-01-01 16:56 | P1 | Added to Parked Items |
| 2027-01-01 17:55 | F3 | Added to Features |
| 2027-01-01 17:57 | F1 | Changed from Needs an answer to Ready |
| 2027-01-01 18:34 | F1 | Built in version 1.0.001 |
| 2027-01-01 18:34 | F3 | Built in version 1.0.001 |
| 2027-01-01 18:34 | F4 | Added to Features |
| 2027-01-01 18:34 | W1 | Added to Wish List |
| 2027-01-01 18:44 | F5 | Added to Features |
| 2027-01-01 18:44 | F6 | Added to Features |
| 2027-01-01 18:44 | F7 | Added to Features |
| 2027-01-01 18:47 | F8 | Added to Features |
| 2027-01-01 18:52 | P1 | Moved from Parked Items to Features as F9, the next major update |
| 2027-01-01 18:53 | F9 | Spec added: the next build after 1.0.001, over ADB to one TV |
| 2027-01-01 18:54 | F9 | Decided: for now, a home server pushes each build to the TV |
| 2027-01-01 18:58 | F9 | Changed: Claude starts each push in Active Build Mode, nothing runs unattended |
| 2027-01-01 19:07 | F9 | Spec added: one shared list of TVs, kept in Plex Manager |
| 2027-01-01 19:17 | F9 | Proposed: how 4TreesTV and Plex Manager pair and share the TV list |
| 2027-01-01 22:11 | F10 | Added to Features |
| 2027-01-01 22:11 | F11 | Added to Features |
| 2027-01-01 22:11 | F6 | Note added: linking content to a user comes later |
| 2027-01-01 22:12 | F12 | Added to Features |
| 2027-01-01 22:15 | F6 | Decision added: users and TVs are many to many |
| 2027-01-01 22:15 | F6 | Starting point added: one Admin user with many TVs |
| 2027-01-01 22:39 | F13 | Added to Features |
| 2027-01-01 22:50 | F14 | Added to Features |
| 2027-01-01 22:52 | F15 | Added to Features |
| 2027-01-01 22:52 | F16 | Added to Features |
| 2027-01-01 22:56 | F11 | Changed from Needs an answer to Ready |
| 2027-01-01 22:56 | F12 | Changed from Needs an answer to Ready |
| 2027-01-01 22:56 | F14 | Changed from Needs an answer to Ready |
| 2027-01-01 22:56 | F15 | Changed from Needs an answer to Ready |
| 2027-01-01 22:56 | F16 | Changed from Needs an answer to Ready |
| 2027-01-01 23:00 | W2 | Added to Wish List |
| 2027-01-01 23:00 | W3 | Added to Wish List |
| 2027-01-01 23:01 | W4 | Added to Wish List |
| 2027-01-01 23:15 | W2 | Spec added: Room Awareness |
| 2027-01-01 23:22 | F17 | Moved from Wish List (part of W2) to Features |
| 2027-01-01 23:22 | F18 | Moved from Wish List (part of W2) to Features |
| 2027-01-01 23:22 | W2 | Sensing and choosing a profile by speaking stay on the Wish List |
| 2027-01-01 23:24 | W2, F17 | Decision added: 4TreesTV stays awake and on screen |
| 2027-01-01 23:27 | F19 | Added to Features |
| 2027-01-01 23:27 | F20 | Added to Features |
| 2027-01-01 23:27 | F21 | Added to Features |
| 2027-01-01 23:32 | F22 | Added to Features |
| 2027-01-01 23:33 | F4, F5, F6, F22 | How the TV reaches Plex Manager is largely settled: its new TV connection. The widget data is still missing |
| 2027-01-01 23:42 | F22 | Decided: the town stays blank when the location is unknown. The owner is adding the location lookup to Plex Manager |
| 2027-01-02 00:06 | F2 | Decided: the 7 menus and the This TV page, as in the pictures. Changed from Needs an answer to Ready |
| 2027-01-02 00:06 | F5 | Decided: mostly see-through, one row that moves sideways, and an icon for each news source, weather and calendar |
| 2027-01-02 00:06 | F8 | Decided: view-only, as in the pictures. Changed from Needs an answer to Ready |
| 2027-01-02 00:11 | F19 | Decided: 15 minutes unless it is changed, and only while 4TreesTV is on screen |
| 2027-01-02 00:11 | F21 | Decided: the layout in the picture |
| 2027-01-02 00:11 | F9 | Built in version 1.0.002 |
| 2027-01-02 00:11 | F10 | Built in version 1.0.002 |
| 2027-01-02 00:11 | F11 | Built in version 1.0.002 |
| 2027-01-02 00:11 | F12 | Built in version 1.0.002 |
| 2027-01-02 00:11 | F13 | Built in version 1.0.002 |
| 2027-01-02 00:11 | F14 | Built in version 1.0.002 |
| 2027-01-02 00:11 | F15 | Built in version 1.0.002 |
| 2027-01-02 00:11 | F16 | Built in version 1.0.002 |
| 2027-01-02 00:11 | F19 | Built in version 1.0.002 |
| 2027-01-02 00:11 | F20 | Built in version 1.0.002 |
| 2027-01-02 00:11 | F21 | Built in version 1.0.002 |
| 2027-01-02 00:15 | F17 | Decided: the sign-in flow, and back to Unknown User when the screen goes blank. Changed from Needs an answer to Ready |
| 2027-01-02 00:15 | F18 | Decided: the PIN is asked only for a profile that has one. Changed from Needs an answer to Ready |
| 2027-01-02 00:25 | W5 | Added to Wish List |
| 2027-01-02 04:13 | F22 | Decided: the streaming widget shows only on the Admin profile |
| 2027-01-02 04:13 | W6 | Added to Wish List |
| 2027-01-02 08:41 | F23 | Added to Features |
| 2027-01-02 08:45 | F23 | Decided: the flow in the pictures. Changed from Needs an answer to Ready |
| 2027-01-02 08:59 | F5, F7 | Decided: the sports and entertainment sources, and the news sources without Fox News. AP, Reuters and international sources proposed |
| 2027-01-02 08:59 | F5, F17 | Decided: each profile has its own widgets |
| 2027-01-02 08:59 | F18 | Decided: Settings asks for the PIN when the profile in use has one |
| 2027-01-02 09:05 | F5 | Added: World News Headlines, from international sources |
| 2027-01-02 09:05 | F5, F7 | Decided: AP, Reuters, Sky News, BBC News and Al Jazeera are added |
| 2027-01-02 09:05 | F18 | Decided: an Unknown User who opens Settings picks a profile first |
| 2027-01-02 09:11 | F5 | Split: the Plex Manager widgets are now F24. The rest changed from Needs an answer to Ready |
| 2027-01-02 09:11 | F24 | Added to Features, split from F5 |
| 2027-01-02 09:11 | F5 | Decided: each profile picks the widgets it wants on its Home Screen |
| 2027-01-02 09:11 | F17 | Decided: a profile that isn't set up can't be picked when the TV wakes or is turned on |
| 2027-01-02 09:15 | F17 | Decided: a TV with no profile set up stays anonymous all the time |
| 2027-01-02 09:18 | F17 | Decided: setting up a profile always includes a name |
| 2027-01-02 09:26 | F25 | Added to Features, Ready |
| 2027-01-02 09:26 | F26 | Added to Features, Ready |
| 2027-01-02 09:26 | W7 | Added to Wish List |
| 2027-01-02 09:26 | F5 | Decided: the widgets and sources that are on at the start, what OK does on a headline, and no Indian news sources for now |
| 2027-01-02 09:30 | F25 | Decided: no clean features at all, so the Memory button in Control Panel goes too |
| 2027-01-02 09:38 | F27 | Added to Features. It comes with the Plex widgets, after 1.0.003 |
| 2027-01-02 09:39 | F27 | Decided: open the chosen title in Plex if possible, otherwise open Plex |

## Built

### Added or changed in 4TreesTV

| Version | Change |
|---|---|
| 1.0.002 | **Live deploy (F9).** Each build is published as a release, and Claude tells the home server to push it to the chosen TV. Settings, This TV, Plex Manager connects the TV to its entry there with a code |
| 1.0.002 | Football Matches and Cricket are removed (F10) |
| 1.0.002 | **Room name (F11).** Asked at setup, and once after this update. It shows above the greeting on Home and can be changed in Settings |
| 1.0.002 | **Backup before an update (F12).** The home server saves the settings before every push, keeps the last 5 for each TV, and can put one back |
| 1.0.002 | 4 profiles on each TV (F13). When the names don't fit beside the clock on Home, the others show only their icon |
| 1.0.002 | CleanYourTV is removed from Advanced (F14). Disable system launchers and Ad-blocking Private DNS stay |
| 1.0.002 | **Network backup (F15).** Back up settings to a network share, and restore from one |
| 1.0.002 | About says "Inspired by: tvOS by Apple Inc." (F16), and the license and credits are in the APK |
| 1.0.002 | **Go blank when idle (F19).** After 15 minutes with no button pressed and nothing playing, only while 4TreesTV is on screen. Off, 5, 10, 15, 30 or 60 |
| 1.0.002 | The clock moves a few pixels every 3 minutes, against burn-in (F20) |
| 1.0.002 | Blank screen now and Go blank when idle are in the notifications menu (F21) |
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
- Memory Cleanup, Now in Cinemas, Notes, Calendar, Most Watched, Weather, News, Top Movies and Series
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
- Profiles, each with its own layout, and an optional PIN
- App Lock with a PIN, and a lock screen

**System**
- Setup, permissions and local ADB connection
- Settings backup and restore
- Start at boot, Keep Alive and Caffeine
- Turn off system launchers and turn them back on, and Ad-blocking Private DNS
- Presentation mode, controlled from a browser
- 20 languages

### Settings screens today

The starting point for F2: Language, Weather, Look and scenes, Apps, Hidden apps, Profiles, Control Panel, Button Mapper, Quick and Home, Advanced, Updates, About.
