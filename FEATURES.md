# Features, Wish List and Parked Items

| List | Queued |
|---|---|
| [Features](#features) | 6 |
| [Wish List](#wish-list) | 7 |
| [Parked Items](#parked-items) | 0 |

A build includes every Feature marked **Ready**. See [CLAUDE.md](CLAUDE.md) for the process.

## Features

| # | Name | Feature | Status |
|---|---|---|---|
| F4 | Live Home Screen | Live Home Screen: always pulling in new information from Plex Manager, news, sports and weather for several zip codes, with visible updates and transitions | Needs an answer: where the information goes on the screen, and the Plex Manager data, which its TV connection doesn't offer yet. [Spec](DECISIONS.md#live-home-screen) |
| F6 | Account Links | Account Links: link a Plex Manager user to a 4TreesTV user. End goal: a user can have a profile on many TVs, and a TV is shared by many users. Related to F4 and F5 | Needs an answer: how the link is made with a remote. [Spec](DECISIONS.md#account-links) |
| F7 | Widget connections | Widget connections: connect to a Google or Apple Calendar, and choose from popular news and sports resources that are free to use. Related to F4 and F5 | Needs an answer: how to sign in to a calendar with a TV remote, and whether the owner can also type in their own source. The sources are listed in F5. [Spec](DECISIONS.md#widget-connections) |
| F22 | Plex library widgets | Plex Manager library widgets: most watched TV Shows, most watched Movies, recently added TV Shows and Movies, and a currently streaming widget that shows who is watching, what, and their closest town (blank when unknown). Extends the Plex Manager widgets in F24. Related to F6 and F17 | Needs an answer: the widget data, which Plex Manager's TV connection doesn't offer yet. The streaming widget shows only on the Admin profile. [Spec](DECISIONS.md#plex-manager-library-widgets) |
| F24 | Plex Manager widgets | Plex Manager widgets: Most Watched TV Shows, Most Popular Movies, Watching Now and Unread Messages, picked per profile like the widgets in F5. Split from F5. Related to F6 and F22 | Needs an answer: the widget data, which Plex Manager's TV connection doesn't offer yet. [Spec](DECISIONS.md#plex-manager-widgets) |
| F27 | Open Plex from a widget | Clicking on a Plex widget launches the Plex app. On a movie or show, it opens that title in Plex if possible, and otherwise just Plex. Related to F22 and F24 | Needs an answer: the widget data from F24, with each title's Plex ID and its server's ID. [Spec](DECISIONS.md#plex-manager-widgets) |

## Wish List

| # | Name | Item |
|---|---|---|
| W1 | Custom RSS feed | Custom RSS feed on the Home Screen |
| W2 | Room Awareness | Room Awareness: the home is aware when someone comes into the room, and a profile can be chosen by speaking to the TV. The two modes moved to F17, and the PIN to F18. 4TreesTV stays awake and on screen, so noticing someone only has to bring the picture back. Related to W3, F4, F5, F6 and F13. [Spec](DECISIONS.md#room-awareness) |
| W3 | Notification hub | The home app is a notification hub for the User: text messages, Plex Manager Messages, cell Phone calls, google meet calls, AI Summary of email inboxes, and upcoming google calendar events. Overlaps F5 (calendar), F24 (Plex Manager unread messages), F6 (linking content to a user) and F7 (calendar sign-in). Note: on a shared TV, private notifications should show only for the person they belong to |
| W4 | Plex Manager Hub | Plex Manager Hub: messages, requests, library, user admin. Read as: a place in 4TreesTV to use Plex Manager from the TV. Related to F6 (Account Links) and W3 (Plex Manager Messages). Note: user admin should be for the Admin only |
| W5 | MultiView | MultiView with Multiple Apps: up to 2 running apps playing at the same time as mini players, with the Home Screen and its widgets still showing. Two layouts to try. Related to F4, F5 and F22. [Spec](DECISIONS.md#multiview) |
| W6 | Profile photos | Profile photos: use people's photos from Plex Manager as their profile pictures, for a more adult look than the emoji icons. Related to F6, F13 and F17. [Spec](DECISIONS.md#two-modes-and-profile-pin) |
| W7 | Asian News sources | Asian News sources, for the news widgets and the Home Screen recommendations. Related to F5 and F7 |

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
| 2027-01-02 10:47 | F2 | Built in version 1.0.003 |
| 2027-01-02 10:47 | F5 | Built in version 1.0.003 |
| 2027-01-02 10:47 | F8 | Built in version 1.0.003 |
| 2027-01-02 10:47 | F17 | Built in version 1.0.003 |
| 2027-01-02 10:47 | F18 | Built in version 1.0.003 |
| 2027-01-02 10:47 | F23 | Built in version 1.0.003 |
| 2027-01-02 10:47 | F25 | Built in version 1.0.003 |
| 2027-01-02 10:47 | F26 | Built in version 1.0.003 |

## Built

### Added or changed in 4TreesTV

| Version | # | Name | Area | Change |
|---|---|---|---|---|
| 1.0.003 | F2 | Simpler menus | Menus and settings | **7 menus in Settings.** Home Screen, Widgets, Apps, People, Remote and Control Panel, This TV, and About. Every setting has one place |
| 1.0.003 | F17 | Unknown and Known User | People | **Two modes.** The TV starts as the Unknown User, and "Who's Watching?" lists only the profiles that are set up. A TV with none set up stays anonymous and never asks |
| 1.0.003 | F18 | Profile PIN | People | The PIN is asked when a profile that has one is opened, and before Settings |
| 1.0.003 | F5 | Home Screen Widgets | Widgets | **Headline widgets.** US News, World News, US Sports and Entertainment, with each source's own icon, a short summary and a QR code for the full story. Cards are 80% see-through, and that can be changed. Each profile has its own widgets, notes and calendar |
| 1.0.003 | F26 | Cinema and Plex widgets | Widgets | Most Watched, Top Movies & Series and Now in Cinemas have their own heading and are off at the start |
| 1.0.003 | F25 | Remove Memory Cleanup | Widgets | The Memory Cleanup widget and the Memory button are gone. Recent Apps has the button's place in Control Panel |
| 1.0.003 | F8 | Lists in the app | Project | **Features, Wish List and Parked Items on the TV.** Settings, About, read from GitHub, with the last copy kept for when there is no internet |
| 1.0.003 | F23 | Browse for the share folder | Backup | Choose the folder for network backups by opening the shares and folders on the server |
| 1.0.003 |  | Home news without Indian sources | Widgets | News in the Home Screen recommendations comes from the US and World News sources |
| 1.0.002 | F9 | Live deploy | Updates | **Live deploy.** Each build is published as a release, and Claude tells the home server to push it to the chosen TV. Settings, This TV, Plex Manager connects the TV to its entry there with a code |
| 1.0.002 | F10 | Football and Cricket removed | Widgets | Football Matches and Cricket are removed |
| 1.0.002 | F11 | Room name | Home Screen | **Room name.** Asked at setup, and once after this update. It shows above the greeting on Home and can be changed in Settings |
| 1.0.002 | F12 | Backup before an update | Backup | **Backup before an update.** The home server saves the settings before every push, keeps the last 5 for each TV, and can put one back |
| 1.0.002 | F13 | 4 profiles on each TV | People | 4 profiles on each TV. When the names don't fit beside the clock on Home, the others show only their icon |
| 1.0.002 | F14 | CleanYourTV removed | Menus and settings | CleanYourTV is removed from Advanced. Disable system launchers and Ad-blocking Private DNS stay |
| 1.0.002 | F15 | Network backup | Backup | **Network backup.** Back up settings to a network share, and restore from one |
| 1.0.002 | F16 | About text | Project | About says "Inspired by: tvOS by Apple Inc.", and the license and credits are in the APK |
| 1.0.002 | F19 | Go blank when idle | Home Screen | **Go blank when idle.** After 15 minutes with no button pressed and nothing playing, only while 4TreesTV is on screen. Off, 5, 10, 15, 30 or 60 |
| 1.0.002 | F20 | Clock moves against burn-in | Home Screen | The clock moves a few pixels every 3 minutes, against burn-in |
| 1.0.002 | F21 | Blank screen in notifications | Home Screen | Blank screen now and Go blank when idle are in the notifications menu |
| 1.0.001 | F1 | Settings in the Apps folder | Menus and settings | **Settings access.** Settings is no longer in the dock. Home Settings and TV Settings are always the last two items in the Apps folder |
| 1.0.001 |  | Apps folder in the dock | Home Screen | The Other Apps folder is now called Apps, and is always in the dock |
| 1.0.001 | F3 | New look | Look | **New look.** Dark green settings, setup and pop-up dialogs, with the selected item in yellow-orange |
| 1.0.001 |  | See-through menus | Look | Menus that open over Home or an app are dark green and 30% see-through |
| 1.0.001 |  | Line icons | Look | White line icons replace emoji in menus and settings |
| 1.0.001 |  | Scenic and App Grid | Look | Night Scenes is now called Scenic, and Classic is now App Grid. Scenic is the default |
| 1.0.001 |  | Home Screen colors | Look | The Home Screen keeps its landscape, clock and dock. Only the selection color and the app label changed |
| 1.0.001 |  | TV Settings once in Search | Menus and settings | Search lists TV Settings once instead of twice |
| 1.0.001 |  | Credits | Project | The original author is credited on the About screen and in NOTICE and README. Other references are removed |
| 1.0.001 |  | Permanent key | Updates | First version signed with the permanent key |
| 1.0.0 |  | 4TreesTV name and icon | Project | 4TreesTV name, tree icon and banner |
| 1.0.0 |  | Own application ID | Project | Own application ID, so it installs beside the original |
| 1.0.0 |  | Prayer and Bible widgets removed | Widgets | Prayer Times and Bible Verse widgets removed |
| 1.0.0 |  | Updates from this repo | Updates | Updates are checked on this repo, not the original author's |
| 1.0.0 |  | APK built by GitHub | Updates | GitHub builds the APK |

### Came with the original launcher

Taken from the original project's documentation and the app's settings screens. Details are in [docs/features.md](docs/features.md) and the [README](README.md).

**Home**
- Two looks: Scenic (layered scenes with a large clock) and App Grid
- Dock with 1 to 3 rows, sizes from 50% to 150%, and optional app names
- Hold OK on an app to rename it, change its icon, move it, move it to the Apps folder, or hide it
- Top Shelf and Continue Watching from installed streaming apps
- Wallpapers: single, several, a folder, or Reddit, with timed changes

**Widgets**
- Now in Cinemas, Notes, Calendar, Most Watched, Weather, Top Movies and Series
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

Home Screen, Widgets, Apps, People, Remote and Control Panel, This TV, About.
