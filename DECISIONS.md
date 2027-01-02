# Decisions

What the owner decided, and why. Read the entry before changing something, and update it in the same build.

## Name
- Decided: the app is called 4TreesTV.
- Why: tvOS is Apple's trademark.
- The GitHub repo is called 4TreesTV too. The app checks it for updates, so if it is ever renamed again, update `AppUpdater.java`, `tools/`, the text in `res/values*` and the documents.

## Religious widgets
- Decided: Prayer Times and Bible Verse are removed completely, not just turned off.

## Menus
- Decided: the interface and menu navigation must not be confusing.
- Agree the layout with the owner before writing code.

Simpler menus, feature F2. Built in 1.0.003. The owner's words on the pictures (2027-01-02): "menu updates - good", "this TV - good".
- Decided: Home Settings goes from 11 menus to 7, in this order. Pictures: [today and simpler](docs/images/mockups/menus-today-and-simpler.jpg), [Widgets](docs/images/mockups/menu-widgets.jpg), [This TV](docs/images/mockups/menu-this-tv.jpg).

| New menu | What is in it | Comes from |
|---|---|---|
| Home Screen | Scenes, clock, dock, wallpaper | Appearance and scenes |
| Widgets | See-through amount, what to show, weather and location, calendar | Weather and location, and the widget settings in Appearance and scenes |
| Apps | Hidden apps, App Lock, search, Continue Watching | Apps |
| People | Profiles, PINs, Unknown User | People |
| Remote and Control Panel | Button mapper, Control Panel, volume fixes, click sounds | Control Panel, Button mapper, and click sounds from Quick settings |
| This TV | Room name, language, start when the TV turns on, go blank when idle, presentation mode, backup and restore, permissions and connection, first-time setup, reset | Quick settings, Language, Advanced, and backup and reset from About |
| About | Version, updates, the three lists (F8) | Updates, About |

- Build note: every setting that exists today must still be there. List them all before moving any, including the ones the pictures don't show, such as Plex Manager, Keep Alive, Caffeine, the ADB settings, Disable system launchers, Ad-blocking Private DNS, network backup and Uninstall.
- Build note: some settings are in two places today, such as backup (Quick settings and About) and the weather and search shortcuts. Each gets one place.
- Build note: update messages and documents that name a menu path, such as "Settings › Advanced › ADB operating mode".
- Build note: a row in the Widgets picture for a source that isn't built yet (F22, F24) is added with that source, not before.

## Settings access
Feature F1. Built in 1.0.001.
- Decided: Settings access is removed from the Dock.
- Decided: the names are **Home Settings** (the launcher's own) and **TV Settings** (the device's), everywhere.
- Why: they are more user friendly than "Launcher Settings".
- Decided: the folder called Other Apps is renamed **Apps**, including in messages and menus such as "Move to Other Apps".
- Decided: Home Settings and TV Settings can both be found in the Apps folder.
- Applies to both Home looks, Scenic and App Grid.
- Decided: keep the small settings icon on the notifications page for now. It shows both options, Home Settings and TV Settings. Keep that for now too.
- The Apps folder is always in the dock, because it is the way to Settings from Home.
- Code: `settingsEntries`, `homeSettingsEntry()` and `settingsArt()` in `MainActivity`. `SceneHome` puts the Apps folder in the dock and the two Settings last in `showOtherAppsSheet()`. App Grid adds them in `buildGrid()`.

## Look and style
Feature F3. Built in 1.0.001.
- Decided: the interface matches Plex Manager in style and iconography.
- Decided: the color scheme is green and white, matching the app icon.
- Decided: buttons, highlights and callouts are the yellow-orange color, exactly like Plex Manager.
- Decided: input is by TV remote for now.
- Colors. From the icon: dark green `#12352B`, light green `#7FC8A0`, white. From Plex Manager: yellow-orange `#F0B429` with dark text `#1B1503`, good `#4CD471`, problem `#FF7A6B`.
- Plex Manager's shapes: flat panels, thin borders, 8 to 12 px corners. Only the main button and the selected item are yellow-orange. Other buttons are dark.
- Decided: the background is dark green, `#12352B`.
- Decided: only the main button and the selected item are yellow-orange. Other buttons are dark green.
- Decided: Night Scenes, now Scenic, is the default Home style, 100%.
- Decided: the Classic app grid, now App Grid, stays as an alternative the owner can select.
- Decided: menus and panels are 30% transparent (70% solid), not fully solid.
- Decided: **the Home Screen keeps its look.** Don't change the open landscape, the large clock, the greeting and date, or the dock's shape and place.
- Decided: for now the UI updates cover the font, the color scheme, the menu overlays, the settings and setup screens, and the renaming of objects.
- On Home itself, only these change: Settings leaves the dock (F1), the folder is called Apps, and the selected item's outline and label use the new colors.
- Font: the app already uses Inter. Plex Manager uses the device's own font. The large clock keeps its own fonts.
- Decided: Night Scenes is called **Scenic**, and Classic is called **App Grid**. Other languages keep their own words for now.
- Decided: the font is Inter for everything except the large clock.
- Decided: white line icons replace emoji. Apps keep their own icons, and people keep their emoji avatars.
- Where two buttons are side by side, yellow-orange marks the one the remote is on, so there is never any doubt about what OK will do.
- The large clock's default font is Bahnschrift Condensed. It belongs to Microsoft and came with the original project. **Open:** whether to replace it with a free font that looks close.
- Code: every shared color is in `Look.java`. `Look.icons()` draws line icons in place of emoji, and new icons go in `Glyphs.java`. Dialogs use the `TreesDialog` style. Home widgets still have their original colors, because the owner is sending separate ideas for them. In App Grid, the Apps tile and the selected app also keep their original look.

## Live Home Screen
Feature F4. Planned. The owner's words:
- "The Home Screen is live and is constantly pulling information from Plex Manager, News Headlines, Sports News, Local Weather (multiple zip codes)."
- "The Home Screen should feel like its constantly checking and receiving new information."
- "We can fine tune how often as we see it in action, but I want to see transitions and updates real time, with the constantly and frequently updating backgrounds and wallpapers."
- "As the clock moves around the screen based on its rotation and layout, this will feel like its live and in constant updates."
- A custom RSS feed may come later. It is on the Wish List.
- Keep: the Home Screen's open landscape and large clock, as decided in Look and style.
- Open: where the information goes, which Plex Manager information to show beyond the widget sources in F24, and which teams, leagues, news sources and zip codes.

## Connection to Plex Manager
Used by F4, F6, F9, F22 and F24.
- Largely settled: 4TreesTV uses Plex Manager's own TV connection, a two-way API with pairing. The Plex Manager project reported it live on 2027-01-01. 4TreesTV pairs with it and keeps its own entry up to date since 1.0.002.
- Still missing: the data for the widgets. The API was asked to leave room for it, and adding it is work for the Plex Manager project.
- Asked for on 2027-01-02, as a feature the owner can paste into the Plex Manager project: most watched, recently added, watching now and unread messages, as read-only calls, and linking a 4TreesTV profile to a Plex Manager user with a code that the user types in Plex Manager. Posters come through Plex Manager. Watching now works only for a profile linked to an Admin.
- Check the API's current guide, in the Plex Manager project, before building.

## Home Screen Widgets
Feature F5. Built in 1.0.003. Related to F4 (Live Home Screen), F7, F17 and F24. The Plex Manager sources in this list were split off as F24 ("Yes, Split the widgets", 2027-01-02): see [Plex Manager widgets](#plex-manager-widgets). The owner's words:
- "Updates to Widgets on the Home Screen"
- "transparency should be 20% and configurable as part of settings"
- "Widget Sources are going to include":
  - US News Headlines
  - World News Headlines (added 2027-01-02)
  - US Sports Headlines
  - Entertainment News
  - Weather
  - Calendar
  - Plex Manager - Most Watched TV Shows
  - Plex Manager - Most Popular Movies
  - Plex Manager - Watching Now
  - Plex Manager - Unread Messages

The owner's words on the pictures (2027-01-02):
- "mostly transparent widget transparency is good for now"
- "I want to add an accurate icon for the news sources and a cloud for weather and a calendar for calendar"
- "row moved along - good"

- Decided, for now: 20% means mostly see-through, 80% see-through and 20% solid, in dark green. It can be changed in Settings. [Picture](docs/images/mockups/widgets-mostly-see-through.jpg).
- Build note: name the setting so it can't be misread, because "20%" was. The number on the screen must match what the label says.
- Decided: the widgets stay in the one row they have today, above the dock. Left and Right move along it. [Picture](docs/images/mockups/widgets-row-moved-along.jpg).
- Decided: each headline shows its source's own real icon. Weather has a cloud, and the calendar has a calendar, beside the widget's name.
- Decided (2027-01-02): each profile has its own widgets, including its notes and calendar. The owner's words: "Yes, each profile has their own widgets".
- Build note: today they are stored once per TV. Keep what is already there when this is built, so no one's notes or widget choices are lost in the update.

Sources. The owner's words (2027-01-02): "Remove FOX News", "Sports is good", "Entertainment is good", "please add all five" (AP, Reuters, Sky News, BBC News and Al Jazeera), and "For international News, I actually want headlines from international sources about international News; not international sources for U. S. News." All are free feeds that need no account, and each returned current headlines when checked, except where noted.

| Widget | Source | Feed | Status |
|---|---|---|---|
| News | NPR | `https://feeds.npr.org/1001/rss.xml` | Decided |
| News | CBS News | `https://www.cbsnews.com/latest/rss/main` | Decided |
| News | NBC News | `https://feeds.nbcnews.com/nbcnews/public/news` | Decided |
| News | ABC News | `https://abcnews.com/abcnews/topstories` | Decided |
| News | PBS News | `https://www.pbs.org/newshour/feeds/rss/headlines` | Decided |
| Sports | ESPN | `https://www.espn.com/espn/rss/news` | Decided |
| Sports | CBS Sports | `https://www.cbssports.com/rss/headlines/` | Decided |
| Sports | MLB | `https://www.mlb.com/feeds/news/rss.xml` | Decided |
| Entertainment | TMZ | `https://www.tmz.com/rss.xml` | Decided |
| Entertainment | Collider | `https://collider.com/feed/` | Decided |
| Entertainment | CBS Entertainment | `https://www.cbsnews.com/latest/rss/entertainment` | Decided |
| News | AP | `https://flipboard.com/@associatedpress/top-stories-u7govdf1z.rss` | Decided. AP has no feed of its own now. This is its Flipboard page |
| News | Reuters | `https://news.google.com/rss/search?q=when:24h+site:reuters.com&ceid=US:en&hl=en-US&gl=US` | Decided, not checked. Reuters has no feed of its own now. This is Google News showing only Reuters |
| World News | Sky News | `https://feeds.skynews.com/feeds/rss/world.xml` | Decided |
| World News | BBC News | `https://feeds.bbci.co.uk/news/world/rss.xml` | Decided, not checked |
| World News | Al Jazeera | `https://www.aljazeera.com/xml/rss/all.xml` | Decided |

- Decided: no Fox News.
- Decided (2027-01-02, "Agreed for default start up widgets"): a new profile and the Unknown User start with Weather, US News, World News and US Sports. The sources on at the start are NPR, CBS News and AP; BBC News, Sky News and Al Jazeera; ESPN and CBS Sports. Everyone can change theirs.
- Decided (2027-01-02, "Yes clicking on a headline did exactly that"): OK on a headline widget opens its list of headlines. Choosing one shows a short summary and a code to scan, which opens the full story on a phone.
- Decided (2027-01-02, "you can drop Indian sources for now"): the Home Screen recommendations stop using the Indian news sources, and use the US and world sources above. Asian News sources are on the Wish List (W7).
- Build note: try every feed from a TV before the build is finished, and leave out any that doesn't work. ESPN's terms ask for unchanged headlines, a credit to ESPN, a link to its article and no ads. The BBC's ask for unchanged headlines, a credit and a link.

Picking widgets, decided 2027-01-02. The owner's words: "they select from the split widgets the ones they want on the home screen".
- Each profile turns widgets on or off in Settings, Widgets, for its own Home Screen. [Picture](docs/images/mockups/pick-your-widgets.jpg).
- Build note: opening a headline widget's row also lets the person choose its sources.

## Remove Memory Cleanup
Feature F25. Built in 1.0.003. The owner's words (2027-01-02): "Add to feature list - remove memory cleanup".
- The Memory Cleanup widget goes from the Home Screen and from the widget choices in Settings.
- Decided (2027-01-02, "I'm not going to have any clean features"): the Memory button in Control Panel, which force-closes recent apps, goes too. Its place becomes Recent Apps, which was behind a long press on it. Closing an app from Recent Apps stays.
- Build note: a TV that has it switched on, and a settings backup that includes it, must still load without an error or a gap.

## Cinema and Plex widgets
Feature F26. Built in 1.0.003. Related to F5, F22 and F24. The owner's words (2027-01-02): "Change menu name to Cinema and Plex widgets" and "Keep them turned off for now".
- Most Watched, Top Movies & Series and Now in Cinemas are under this heading in the Widgets menu.
- All three are off at the start, for every profile and the Unknown User. Each can be turned on.
- The Plex Manager widgets (F22, F24) go under the same heading when they are built.

## Plex Manager widgets
Feature F24. Planned. Split from F5 on 2027-01-02. Related to F6 and F22.
- Most Watched TV Shows, Most Popular Movies, Watching Now and Unread Messages.
- The look, the place on the screen and the choice per profile are the same as in [Home Screen Widgets](#home-screen-widgets).
- Open: the widget data from Plex Manager. See [Connection to Plex Manager](#connection-to-plex-manager).
- Open: each title's Plex ID and its server's ID are probably needed from Plex Manager too, for F27.

Opening Plex, feature F27. The owner's words (2027-01-02): "Clicking on a Plex widget launches the Plex app".
- Decided (2027-01-02, "Yes, I would like that, if possible"): OK on a movie or show opens that title in Plex where the app allows it, and otherwise opens Plex.
- It is built together with the Plex widgets (F22, F24).

## Plex Manager library widgets
Feature F22. Planned. Extends F24. Related to F6, F7 and F17. The owner's words:
- "add Plex Manager library information as a 4TreesTV widget"
  - "most watched TV Shows"
  - "most Watch Movies"
  - "recently added TV Shows and Movies"
  - "currently streaming widget that shows the User who is actively watching and what is being watch; include the physical location (closest town) of the user"

How it fits with F24, so nothing is built twice:

| This Feature | Already in F24 as |
|---|---|
| Most watched TV Shows | Most Watched TV Shows. The same widget |
| Most watched Movies | Most Popular Movies. Build one widget, unless the owner wants both |
| Recently added TV Shows and Movies | New |
| Currently streaming | Watching Now. The same widget, with the user and the closest town added |

- Decided: "Plex Manager Location - if its unknown, please leave it blank". The widget shows no town when the location is unknown.
- The closest town comes from a location lookup in Plex Manager. The owner is adding it there now (2027-01-01: "I'll add the feature now to Plex Manager"). The widget includes the town once that is live. The other parts of the widget don't depend on it.
- A town worked out from an internet address is approximate. It can show a nearby city, or be wrong on a mobile connection or a VPN.
- Decided (2027-01-02): the streaming widget, with the town, shows only on the Admin profile. Who is watching, and where they are, is personal. Other profiles and Unknown User never see it.
- Build note: the app has no Admin profile today, so a profile has to be marked as the Admin. See Account Links.
- Open: the widget data from Plex Manager. See [Connection to Plex Manager](#connection-to-plex-manager).

## Account Links
Feature F6. Planned. Related to F4 and F5. The owner's words:
- "need to be able to link a Plex Manager User to a 4TreesTV user"
- How the TV reaches Plex Manager: see [Connection to Plex Manager](#connection-to-plex-manager).
- "we need to figure out how to link this content to a user, but we'll add that later on". For later: said about the widget content and the room name (F10, F11), which don't wait for it.
- Open: how the link is made with a TV remote, and whether the app's existing profiles become those profiles.

Users and TVs, the end goal. Not part of the next build. The owner's words:
- "the relationship between Plex Manager User and TVs will be a many to many relationship"
- "a User can have a profile to many TVs"
- "a TV will be shared by many Users"

Where it starts. The owner's words:
- "today, there is an Admin user"
- "that Admin User has many TVs"
- Recommended first step, not decided: link every TV to the Admin now, stored in Plex Manager as a link between a user and a TV. More users can then be added later without redoing it. The push to a TV doesn't read these links.

Recommended, not decided:
- Plex Manager holds the links between users and TVs.
- Some settings belong to the TV (room name, address, version). Others belong to the user's profile (calendar, news choices, unread messages) and follow the user to each TV.
- Personal data needs that user's own approval on the TV, not just the TV's key.

Checked against the next build. Nothing has to change first:
- F9: the list of TVs stores nothing about users. Links go in a separate list later, never as one user on a TV's entry.
- F11: the room name belongs to the TV, so it stays as designed.
- F12: a backup covers the whole TV, with every profile on it. Restoring one replaces the settings of everyone who uses that TV. Later, a restore for one user needs the profile settings kept apart from the TV settings.

To change when this is built, and to keep in mind for F5 and F7:
- The app allows 3 profiles on a TV today. F13 raises that to 4.
- Widget choices, notes and calendar settings are stored once per TV today, so every profile shares them. Decided 2027-01-02: each profile has its own. See [Home Screen Widgets](#home-screen-widgets).

## Widget connections
Feature F7. Planned. Related to F4 and F5. The owner's words:
- "Widgets need to connect to a Google or Apple Calendar"
- "Need to be able to select from popular news and sports resources that are free to use and input"
- Open: how to sign in to a calendar with a TV remote.
- Decided: the resources to offer are the ones listed under [Home Screen Widgets](#home-screen-widgets).
- Open: whether "input" means the owner can also type in their own source. W1 (custom RSS feed) is related.

## Remove Football and Cricket
Feature F10. Built in 1.0.002. Related to F5. The owner's words:
- "Remove Football Matches, Cricket from Widget content"
- Build note: both widgets go from the Home Screen and from the widget choices in Settings. The other widgets stay. US Sports Headlines (F5) is a separate source and is still wanted.
- Build note: a TV that already has them switched on, and a settings backup that includes them, must still load without an error or a gap on the Home Screen.

## Room name
Feature F11. Built in 1.0.002. Related to F9 (the shared list of TVs). The owner's words:
- "when installing 4TreesTV you need to get the name of the Room the TV is going into"
- "this is displayed on the Home Screen, but that we'll change later on"
- What the app does today: first-time setup asks for a profile name and avatar, not a room. The name in the Home Screen greeting ("Good evening, ...") is that profile name, so the room name is a new, separate setting.
- Build note: a TV that is already set up doesn't run setup again, so the app must ask for the room name once after the update.
- Build note: the room name belongs to the TV, not to a profile. Restoring one TV's backup on another TV must not give both the same room name without asking.
- Decided: for now, the room name is on its own small line above the greeting on Home.
- Build note: the greeting can be switched off in Settings. The room name still shows in the same place.
- Built: it can be changed in Settings, Quick and Home, This TV. On a TV that is connected to Plex Manager, both sides use the same name, and the newest change wins. A restored backup never changes the name of a TV that has one.

## Lists in the app
Feature F8. Built in 1.0.003. The owner's words:
- "the Features, Wish List and Parked Item appear in the about menu option in settings"
- "keep this as a standard concept in all projects"
- "I want this constantly updated as the project is developed"
- "this is constantly fed into GitHub"

Reference: the Features & Ideas page in Plex Manager, from the owner's screenshots.
- Three lists side by side, each with its count.
- Unfinished items come first, each with its status beside it. Finished items are grouped by area, with a count for each area.
- Everything is closed to one line at first. Opening an item shows its full text, its status, and a dated history: when it was added, moved or changed status, and which version it was built in.
- Plex Manager can also add, edit, move and delete items on that page.
- The list names here stay Features, Wish List and Parked Items.

The owner's words on the pictures (2027-01-02): "features list in about - good".
- Decided: the TV only shows the lists. It doesn't add or edit items.
- Decided: one row in About, Features, Wish List and Parked Items, opens a full-screen page with the three lists side by side. OK opens and closes an item, Left and Right change list, and Back goes back. Pictures: [About](docs/images/mockups/about-menu.jpg), [the three lists](docs/images/mockups/about-three-lists.jpg), [an item open](docs/images/mockups/about-item-open.jpg).
- Recommended: read the lists from this public GitHub repo, so they stay current between builds, and keep the last copy for when there is no internet. Editing from the TV would have needed a GitHub key stored on it.
- Built: the page reads the tables in FEATURES.md by their column names. Every item has a Name of a few words, which is the line on the TV, and every finished item has an Area. The History table holds the dates.
- Built: a copy of FEATURES.md is in the APK, for a TV that has never reached GitHub.

## Live deploy
Feature F9, was P1. Built in 1.0.002. The owner's words:
- "the next major update is the auto deploy feature"
- "after the current build has been created and you have an APK the next deploy needs to be able to auto deploy straight to the TV"
- "this can be done via ADB as I can push an APK to it today from atvtools"
- "later we will have an auto update feature that you can enable/disable in settings"

The owner's workflow, called Active Build Mode:
1. "I send you ideas for features"
2. "you build these features when I say 'build it'"
3. "you ask me all your clarifying questions before a build can be made"
4. "I send you the answers"
5. "you incorporate them into the features"
6. "you build the current set of features"
7. "you tell github to make an aplk"
8. "when the apk is done" Claude tells the home server "to push to the respective TV"

Settled:
- Decided: F9 is the next build after 1.0.001 has an APK.
- Decided: **nothing is unattended.** Claude starts each push, in the same conversation, once the APK is done. No timer, nothing that watches GitHub, and no waiting for the TV to be idle.
- Decided: the home server pushes over ADB. There can be more than one TV, and each build goes to the one the owner means. The first is the TV where ADB already works from another device.
- Decided: this is temporary. Later, an auto update feature with an on/off switch in Settings replaces it. That is not a list item yet. The app already has an Automatic updates switch in Settings, Updates, but it only controls a popup, and someone still has to press Install.

Design. It copies how Plex Manager is deployed:
- One on-demand job per TV on the home server. It is switched off in the schedule, so it runs only when Claude starts it.
- The job downloads the APK of the newest release, checks the file against the SHA-256 that GitHub lists for it, installs it over ADB, opens Home, and prints the version now on the TV. Claude compares that with the version just built and reports it.
- The permanent key is checked twice: the GitHub build checks the fingerprint (see Signing) before it publishes, and Android refuses an update signed with a different key. So the server needs no Java or signing tools.
- Don't use a self-hosted GitHub runner: this repo is public, and a pull request from a stranger could run code on the server.
- Claude can only start the job while the owner's computer, which has the connection to the home server, is on and connected.

One-time setup on the home server. The owner said to add the job:
- The `adb` package.
- One folder, not shared on the network, with the script, one list of TVs (`tvs.json`), the server's ADB key, and the last APK and log.
- One on-demand job for each TV, so the TV is always an explicit choice. The job holds only the TV's id. Its address and port come from the list.
- It adds no service that keeps running, no open port and no GitHub key.
- The script is `tools/deploy/push-to-tv.sh`, and the steps are in docs/deploy.md. Names, addresses and keys stay on the server.

One-time setup on each TV:
- 1.0.0 was signed with a one-time key, so 1.0.001 can't install over it. Uninstall 1.0.0 first. Every later build installs in place.
- The settings backup goes to the TV's Download folder and survives the uninstall. It doesn't include custom icon and wallpaper files, or the app's own ADB key. After restoring it, use Pair / Repair, because the backup says paired when the new install is not.
- ADB operating mode must be Persistent. The default, Secure, closes ADB after setup, which also cuts off the home server. Persistent leaves the ADB port open on the home network.
- Approve "Allow USB debugging?" once for the home server, with "Always allow".
- Recommended, not decided: turn off Automatic updates in Settings, Updates. Otherwise the app's own popup can appear for the same release before the push. Pressing Install there does no harm. Restoring a settings backup can turn it on again.

One shared list of TVs. The owner's words:
- "we need to centrally store the TVs (could be multiple TVs) where we want to connect and push installs"
- "this should be in Plex Manager and the projects need to be able to share this information between them"
- "updates can come from both sides; Plex Manager and 4TreesTV"
- What that means: Plex Manager holds the one list, the push reads from it, and both Plex Manager and 4TreesTV can add and update TVs.
- Update, 2027-01-01: the Plex Manager project reports that its TVs list and the pairing below are live. Check what it offers against this entry before building. See [Connection to Plex Manager](#connection-to-plex-manager).
- Written before that: Plex Manager has no such list yet, so `tvs.json` in the home server's private folder holds it, for Plex Manager to take over later. Nothing about a TV is written in the script or the job.
- The Plex Manager side is work for the Plex Manager project.
- The format of `tvs.json` is in tools/deploy/README.md. Plex Manager is built to match it, so change both together.

How the two share the list. Built in 1.0.002, the way Plex Manager offers it:
- Pairing: the TV shows a short code, the owner approves it in Plex Manager, and Plex Manager gives that TV its own key.
- A small API in Plex Manager, with a version number, on the home network only. Each TV can read its own entry and update its own name, address, ADB port, installed version and last-seen time. It can't change another TV, or whether pushes are allowed.
- Plex Manager rewrites `tvs.json` on the home server.
- For the app, this means a pairing screen in Settings, a private place for the key, and an update to Plex Manager when something changes. Keep the key out of the settings backup, which is a plain file in the TV's Download folder and copies every stored setting.
- Built: Settings, Quick and Home, This TV, Plex Manager. The TV shows a code, and sends its name, address, ADB port and version when they change. The newest name wins. The key is stored encrypted on the TV and is never in a backup.
- When pushes are off for a TV, Plex Manager leaves its address empty in `tvs.json`, so the script can't reach it. The script records each push in `log/<id>.log`, which Plex Manager reads today, and in `results/<id>.json`.

Built: each build on `main` publishes a release with the signed APK, and only when it has the permanent key. The repo is public, so each APK is a public download. The app's own update check finds the same release.

## Backup before an update
Feature F12. Built in 1.0.002. Related to F9 (Live deploy). The owner's words:
- "when deploying a new update, we need to make sure there is a backup created beforehand"
- "backups and settings stored in JSON will be stored" on the home server, and "pushed from" it "when required"
- "maybe not everytime there is a build but a centrally located backup would be help"

What the app does today:
- Settings has Backup and Restore. The backup is one JSON file in the TV's Download folder.
- It copies every stored setting, including private ones in plain text: the TMDB token, the Stremio and Nuvio sign-ins, notes, the weather location, profile names and the scrambled (hashed) PINs.
- It leaves out everything the app keeps as a file: custom icons, custom wallpapers, each profile's Continue Watching list, and the app's own ADB key.
- The home server can't start a backup or a restore. Both need someone to press the row in Settings. The app gives ADB no command for it, Android's own backup is switched off for the app, and a release build doesn't let ADB read its private files.

Built:
- In the app: a backup command and a restore command that work over ADB with nobody at the TV. Only ADB may use them, not other apps on the TV, because the backup holds sign-ins.
- Keep the backup format, so older backups still restore.
- In the push script: back up, check that the file is complete, and only then install. The same script restores a chosen backup.
- After a restore, the ADB pairing state must match the TV and not the backup. Today a restored backup can say paired when the app is not.
- The version on the TV needs these commands before the server can use them. So before the first update that adds them, the owner makes the backup by hand in Settings.

Decided: back up before every push, and keep the last 5 for each TV.

Built this way:
- The push stops if the backup fails.
- A restore runs only when the owner asks, and first saves what is on the TV now.
- Backups stay in the private folder on the home server, one set per TV, and never go in this repo.

Not in this build: custom icons and wallpapers stay out of the backup, as today. They aren't settings, and they make it bigger.

## Four profiles
Feature F13. Built in 1.0.002. Related to F6. The owner's words:
- "up that to 4 profiles per TV"
- Build note: the limit is `MAX` in `Profiles.java`.
- Build note: the profile picker already shows four items today (3 profiles and Add User), so 4 profiles take the same width and the remote moves along them in the same way. Settings, Profiles is a list and needs no layout change.
- Build note: the name bar at the top right of Home shows every profile's name side by side and has no length limit. Test it with four long names, and shorten long names if they crowd the screen.
- Build note: first-time setup says "Up to three people can have one". Change it in the English text and the 19 translations, and change "3" in README.md, docs/README.md, docs/features.md and docs/architecture.md.
- The existing 3 profiles and older backups keep working.
- Built: four long names covered the greeting and the date on Home. When the names don't fit beside them, only the current profile shows its name and the others show their icon.

## Remove CleanYourTV
Feature F14. Built in 1.0.002. Related to F2. The owner's words:
- "Feature Removal - Advanced-CleanYourTV"
- "remove all the menu options to CleanYourTV"
- "keep disable system launchers and ad-blocking private DNS"

| Option in Settings, Advanced, CleanYourTV (Beta) | What happens |
|---|---|
| Download CleanYourTV | Goes |
| Choose TV model, with its scan and full model list | Goes |
| Debloat status | Goes |
| Debloat TV… | Goes |
| Disable system launchers… | **Stays** |
| Manual debloat (All system apps)… | Goes |
| Disabled apps backup | Goes |
| Restore debloated apps… | Goes |
| Ad-blocking Private DNS (AdGuard) | **Stays** |
| The CleanYourTV note under the list | Goes |

What depends on what:
- Neither option that stays needs the CleanYourTV download or a TV model. Both need the app's ADB connection, as they do today.
- Ad-blocking Private DNS stands alone, and the same row turns it off again.
- Disable system launchers shares code with the parts that go: the list of apps turned off, and the turn off and turn on commands. Keep those. Its own screen turns launchers back on, one at a time or all together.
- The launcher screen also opens from the Default Home screen, first-time setup and the permission prompts. Those stay.
- Uninstall 4TreesTV offers to turn apps and launchers back on first. That stays.

The gap: apps turned off with Debloat TV or Manual debloat can't be turned back on from the app once the restore rows go, except by uninstalling 4TreesTV.
- Decided: one row, "Turn apps back on", shown only on a TV where the app's list still holds such apps. It disappears when they are all back on.
- The app's list is lost when the app is uninstalled, unless a settings backup is restored. Apps turned off before that can only be turned on in Android's own settings or over ADB.

Decided layout. The last section of Advanced gets a plain name and two rows:

```
SYSTEM LAUNCHERS & AD BLOCKING
  Disable system launchers…             All disabled (2)
  Ad-blocking Private DNS (AdGuard)     On
```

- Build note: the launcher screen shares messages such as "Debloating TV". Reword them, and the Uninstall row's "Restore debloated apps".
- Build note: when the last app is turned back on, the saved list is read again from an older file, so apps can look turned off when they are on. Clear that file too.
- Build note: keep the preference names, so older backups still restore. Keep the CleanYourTV credit in NOTICE.
- Build note: "Turn apps back on" goes under these two rows when it shows.

## Network backup
Feature F15. Built in 1.0.002. Related to F12. The owner's words:
- "Backup Settings - add an option to save to an SMB location"
- "Restore Settings - add an option to save to an SMB location". Read as: restore from an SMB location.

What the app does today: backup saves to the TV's Download folder, and restore picks a file from a folder on the TV. Both rows appear in two places in Settings, including About. The app has no SMB support.

How it relates to F12: F12 is started by the home server over ADB, before an update. F15 is started by the owner on the TV. Both can use the same file format and the same share.

Decided layout. The same rows in both places:

```
BACKUP & RESTORE
  Back up settings to Download
  Back up settings to network share
  Restore settings from folder…
  Restore settings from network share…
  Network share                          Not set up
```

Built this way:
- Enter the share once (address, folder, user name, password) and use it for both. If it isn't set up, either row opens that screen first.
- Put the room name (F11) and the date in the file name, so TVs don't overwrite each other.
- Store the password encrypted on the TV. Never write it into a backup. Today's backup copies every stored setting, so it has to be left out on purpose, and a restore must not clear the share that is set up.
- A backup holds sign-ins as readable text (see F12), so use a share that only the owner can open.

Decided: add a ready-made SMB library to the app. Android has no built-in way to save to an SMB share.
- Build note: this is the project's first library. smbj 0.14.0 (Apache 2.0), with asn-one, mbassador, SLF4J and Bouncy Castle. All are credited in NOTICE. The build downloads them from Maven Central and checks each file, so the repo holds no library files. It speaks SMB 2 and 3, not the old SMB 1. Not tested on Android 6.0.

## Browse for the network share folder
Feature F23. Built in 1.0.003. Changes the Network share screen from F15. The owner's words (2027-01-02):
- "For the folder location on the network share, I want to be able to browser the server and then save a folder location"
- "Can you change the workflow"

What the app does today: the folder is typed, as the share name and then the folders, such as `backups/tv`. It sits above the user name and password.

Decided: this flow. The owner's word on the pictures (2027-01-02): "Perfect".
1. Enter the server, user name and password. [Picture](docs/images/mockups/share-1-sign-in-then-browse.jpg)
2. Open Folder. The TV signs in and lists the shares on the server. [Picture](docs/images/mockups/share-2-shares-on-the-server.jpg)
3. Open folders with OK, and go up one with Back. "Use this folder" saves the one that is open. [Picture](docs/images/mockups/share-3-use-this-folder.jpg)
4. Back on Network share, the folder is filled in and the connection is tested. [Picture](docs/images/mockups/share-4-folder-saved.jpg)

- "New folder…" in step 3 makes a folder inside the one that is open, then opens it. It was recommended together with the pictures the owner approved, and drawn in afterwards.
- The pictures show the simpler menus (F2), where this screen is under This TV. Names in them are made up.
- Build note: the note about sign-ins in a backup, and Forget this share, stay on the screen.
- Build note: a share that is already set up keeps working, with the same stored settings.
- Built: smbj lists folders inside a share, but not the shares on a server. The app asks for those itself with one small request (`ShareList.java`), so no library was added.
- Build note: a server can refuse to list its shares. "Type a share name…" is there for that, so it is never a dead end.
- Build note: if the sign-in fails, show the reason and stay on the Network share screen. An empty folder says so and can still be used.

## About text
Feature F16. Built in 1.0.002. The owner's words:
- "under About menu option update the Original Project text to tvOS by Apple, INC."
- "remove reference to techgenius; include reference to Apple, INC"

Decided: on the About screen, the line Original project, "tvOS Launcher by techgenius", goes. In its place: Inspired by, "tvOS by Apple Inc."
- It says "Inspired by" and not "Original project", because the code comes from tvOS Launcher and not from Apple.

What stays, because the license (Apache 2.0, section 4) requires it when the app is shared:
- A copy of the license.
- The original copyright and credits from NOTICE: "tvOS Launcher, Copyright 2026 techgenius", and the projects listed there.
- A notice that the files were changed.
- None of this has to be on the About screen, as long as the files go with the app.

Built: LICENSE and NOTICE are files inside the APK. Keep both in the repo.

## Room awareness
Wish List item W2. Parts 2 and 4 moved to Features as F17 and F18: see Two modes and profile PIN. Parts 1 and 3 are not planned for a build yet. Related to W3 (notification hub), F4, F5, F6 and F13. The owner's words, with the profile name replaced by [name] because this repo is public:

> Room Awareness
> two real modes - Unknown User and Known User
>
> Default Mode is Unknown User
> when an Unknown User access the TV via the Home Launcher
> then the Home Launcher provides access to any anonymous features
> all apps and displayed anonymous information via like weather and news
>
> Then Everything else is Known User
> this will present via the Home Launcher User specific information
>
> - text messages
> - Plex Manager Messages
> - cell Phone calls
> - google meet calls
> - AI Summary of email inboxes
> - upcoming google calendar events
>
> the User Story is
> TV is on, screen is off or blank
> a User walks in the room and the TV either hears the user or sees the user
> the TV screen is turned on and non user specific information is displayed
>
> - see the home screen desktop which shows the current time
> - and widgets that show weather and news
>
> the user picks up the remote or presses a button
> the home screen makes the user select a user profile
>
> - or keep in anonymous mode and interact with apps
>
> OR (Wish List Item)
> the user tells the TV to use the '[name]' profile ("TV, use the [name] profile")
> and the home screen launcher selects the profile for [name] and enables all the User specific information
>
> so, multiple things here
> anonymous person recognition or awareness
> user profile selection when using the remote
> user profile selection by speaking to the TV (not voice recognition)
> and continued anonymous usage if the issue warrants

Four parts, which can be built at different times:
1. Noticing that someone is in the room, and turning the screen on with the time, weather and news.
2. Choosing a profile with the remote.
3. Choosing a profile by speaking. This is a spoken command. It doesn't recognize whose voice it is.
4. Carrying on anonymously, with all apps.

What the app does today:
- Profiles: a "Who's watching" screen, opened from the name bar on Home. It can also open when the TV wakes, if that is switched on and there are two or more profiles.
- PIN: each profile can have its own 4-digit PIN, asked when switching to it and after a restart. It isn't asked when the TV wakes on the same profile.
- Unknown User: there is no guest or anonymous mode. One profile is always active, and the TV wakes on the last one used.
- Screen: see Always awake and blank screen.
- Senses: the app doesn't use a microphone or a camera.

What senses the person. The owner's words:
- "awareness will be via someone pressing a button on the remote". This one is built, in F17.
- "awareness can be via a motion sensor in the room (easiest)"
- "is there a way we can add a USB camera to the TV and the home launcher can pick up any motion via the USB camera plugged into the TV"
- "is there a way we can add a USB microphone to the TV and the home launcher can pick up any sounds via the USB microphone plugged into the TV"

Open:
- Which of the three later ones to use: motion sensor, USB camera or USB microphone.

## Always awake and blank screen
Features F19, F20 and F21. Also applies to W2 and F17. The owner's words:
- "we want 4TreesTV to constantly be awake and on screen"
- "the home screen launcher needs to include a blank screen or screen off option"
- "add these to features"
- F19: "go blank after N minutes with no button pressed and nothing playing"
- F20: "Shift the clock slightly now and then, because nothing protects against burn-in today"
- F21: "add a blank screen option in the notifications menu options; it can enabled there"

What the app does today:

| | What it does | Where it is | What brings the picture back | Does the app keep running |
|---|---|---|---|---|
| Screen off | Shows a full black picture and pauses what is playing. The TV stays on, so it is not standby. Only if that fails, it asks Android to sleep | Control Center, Power Off. Also the Sleep Timer and a remapped remote button | Any button on the remote | Yes, so it could receive a sensor signal |
| Caffeine | Keeps the TV awake and blocks Android's own screensaver and sleep. Off by default | Settings, Advanced, Startup & keep alive | Not needed | Yes |
| The TV's own standby | The TV is off, or nearly off | The power button on the remote | The remote | Don't count on it. Some TVs also leave the network |

- So always awake plus a black picture suits W2: the app keeps running, and can remove the black picture itself when it gets a signal. Nothing in the app listens for a sensor today.
- A black picture is not the same as off. On many TVs the backlight stays on, so the room may still see a faint glow, and the TV uses more power than in standby.
- Burn-in: nothing in the app is made to prevent it. Caffeine also blocks Android's screensaver, so the clock, dock and widgets would stay in one place for hours.

F19, go blank after N minutes:
- Built in 1.0.002. N is a setting: 15 minutes unless it is changed, with choices Off, 5, 10, 15, 30 and 60.
- It uses the same black picture as Screen off, so any button brings the picture back.
- Build note: Android reports whether sound is playing. A silent video or a photo slideshow counts as nothing playing.
- Build note: Settings can already open the Lock Screen after some idle minutes. Going blank must still work from the Lock Screen.
- Decided: only while 4TreesTV is on screen, so it never covers another app.

F20, shift the clock. Built in 1.0.002: one small step every 3 minutes.
- Build note: move the clock, and the date and greeting with it, a few pixels every few minutes, slowly enough not to be noticed. Do it on Home and on the Lock Screen.
- The dock and widgets stay where they are. F19 covers them, by going blank.

F21, Blank screen in the notifications menu. The Notifications panel opens from Home together with Control Center, and sits on the left. Built in 1.0.002, with this layout:

```
Notifications (3)  [gear]            Clear All
  Blank screen now
  Go blank when idle             After 15 min
  ------------------------------------------
  (notifications, as today)
```

- "Blank screen now" shows the black picture right away. "Go blank when idle" steps through Off and the minutes (F19).
- Build note: both rows show even with no notifications, or without notification access.
- Build note: Power Off in Control Center keeps its own Screen off, as today. The Notifications panel can be hidden in Settings, and these rows go with it, so "Go blank when idle" is also in Settings, Quick and Home.
- Decided: as in the picture shown to the owner on 2027-01-01, where each new row is its own card above the notifications.

## MultiView
Wish List item W5. Related to F4, F5 and F22. The owner's words:

> MultiView with Multiple Apps
> I want to be able to show multiple open apps and have them playing at the same time. With picture in picture modes setup a multiview option at the app layer or have multiple miniplayers running at the same time
>
> For example, my IPTV app is called Tivimate, my youtube player is called YouTube and Amazon, and whatever ...
> I want to display up to 2 running apps at the same time
> there are a couple of layouts I want to try and this is about taking advantage of the live information being fed into the Home Screen layout
>
> In multi-one, the picture in picture object is top left, so the user still has access to see all the widgets
> with Multi-two the picture in picture objects are across the bottom of the screen
>
> - time display is smaller
> - user information is smaller
> - the widget row is right above the mini-players

Note, not yet tested on the owner's TVs: Android normally allows one picture-in-picture window at a time, each app has to support it, and a home screen app can't place another app's video itself.

## Two modes and profile PIN
Features F17 and F18. Built in 1.0.003. They come from W2 (see Room awareness for the full story). Related to F5, F6, F13 and W3. The owner's words:
- "Move to Features - the Two Modes and Picking a Profile"
- "add a Security Pin to the User Profile"
- "awareness will be via someone pressing a button on the remote"
- "for this User Privacy is a multi-tiered aspect": "a Pin will be added to the User Profile", and "don't setup messaging at all for that user"

The sign-in flow, decided 2027-01-02. The owner's words:

> - Unknown and Known User modes: go back to Unknown User when the screen goes blank - Yes
> - Profile PIN: ask every time a profile opens - No, only when enabled for that user
>   - a screen goes blank
>   - the user presses a button on the remote
>   - the profile page is show
>   - if the user selects the anonymous option or a user without a pin setup
>   - the user is allowed in without a pin as the selected profile
>   - or
>   - if the user selected a profile with a pin setup, the user must correctly match that pin to logon as that user profile

Pictures, shown to the owner on 2027-01-01: [Home as Unknown User](docs/images/mockups/home-unknown-user.jpg), [Home as a known user](docs/images/mockups/home-known-user.jpg), [choosing a profile](docs/images/mockups/choose-a-profile.jpg), [entering the PIN](docs/images/mockups/enter-pin.jpg). In them, widgets are drawn less see-through than was decided later in F5.

F17, what it does:
- The default is Unknown User: all apps, and anonymous information such as the time, weather and news.
- Pressing a button on the remote asks the person to select a profile, or to stay anonymous and use the apps.
- Known User shows that person's own information. What that is comes with F5, F6, F7 and W3.

F18, privacy in tiers:
- A profile can have a PIN.
- A profile can have messaging not set up at all, so there is nothing private to show.
- What the app does today: each profile can already have a 4-digit PIN. It is asked when switching to the profile and after a restart, but not when the TV wakes on the same profile. F18 closes that gap: with F17 the TV starts as Unknown User, so opening a profile with a PIN asks for it. A profile without a PIN never asks.

The 4 profiles, decided 2027-01-02. The owner's words:
- "One of the 4 profiles is modified", "And they select from the split widgets the ones they want on the home screen"
- "If a profile is not setup or edited, then it should not be selectable when a TV is woken up from sleep or when powered on."

Read as: every TV has 4 places for a profile. A person sets one up, and only then does it show on "Who's Watching?". Pictures: [the 4 profiles in Settings, People](docs/images/mockups/people-four-profiles.jpg), [only the ones set up can be picked](docs/images/mockups/only-set-up-profiles.jpg).
- "Who's Watching?" also shows when the TV is turned on, not only when it wakes.
- Decided: every profile has a name, shown under its icon. The owner's words: "Each profile setup includes a name", "That helps the user decide quickly which profile to select for who's watching."
- Build note: ask for the name first, and don't save a profile without one. A profile counts as set up once it has a name. The app's own first profile, "Person 1", doesn't count until it is edited. Keep its layout and settings.

A TV that is always anonymous, decided 2027-01-02. The owner's words: "We need to add an option if anonymous is used all the time", "Profiles are only involved only if one or more profiles are setup", "Otherwise anonymous features are displayed".
- There is no separate switch. While no profile is set up, the TV stays Unknown User: no "Who's Watching?", no PIN, and no profile button on Home. Settings opens directly, and its Widgets menu sets the Unknown User's widgets.
- Setting up the first profile, in Settings, People, turns the profile steps on. Removing the last one turns them off again.
- Build note: the app doesn't allow the last profile to be removed today. That has to change.
- Build note: after the update, a TV whose only profile is still the unedited "Person 1" becomes anonymous, so Calendar, Notes and Continue Watching are hidden until a profile is set up. Keep their content, and say so in the release notes.

- Build note: Unknown User has its own widget choices, in Settings, People. It never offers Calendar or Notes.

Settings, decided 2027-01-02. The owner's words: "PIN is required to enter settings if PIN is enabled for the User logged into the system."
- Decided ("Yes, pick a profile works better"): opening Settings as an Unknown User shows "Who's Watching?" first. A profile with a PIN asks for it, once, and Settings then opens.
- Build note: changing or removing a profile's PIN, and removing a profile that has one, already ask for that PIN today. Keep that.

- Build note: Unknown User is not one of the 4 profiles in F13. In the pictures it uses the same Home Screen, apps and wallpaper, with no name in the greeting. The button at the top right opens the profile page at any time.
- Build note: as Unknown User, hide what belongs to a person today: the Calendar and Notes widgets and Continue Watching.
- Build note: Back on the PIN page returns to the profiles, and Back on the profile page keeps the TV anonymous, so there is no dead end.
- Build note: apps such as streaming apps keep their own sign-ins, so an Unknown User sees whatever account is signed in there. App Lock can already put a PIN on an app.

Profile pictures. The owner's words (2027-01-02): "I like the user icons, nice touch", "I'll need to find a more adult way to do this", "we also have a feature option in Plex Manager for Photos", "icons for now is fine".
- Decided: the emoji icons stay for now.
- Decided: using people's photos from Plex Manager is on the Wish List, as W6.

## Credits
- Decided: the original author is credited, and other references to him are removed.
- Keep: LICENSE, his copyright in NOTICE, and the line in README. The license requires the first two, in the repo and with every APK.
- Changed: the About screen no longer names the original project since 1.0.002. See About text.

## Builds
- Decided: ideas are queued, and a build starts only on "build it". One build takes every Ready Feature.
- Decided: builds follow Active Build Mode, where the owner is present and Claude does each step in turn. See Live deploy for the owner's words.
- How: GitHub builds only when `version.txt` changes on `main`, or when started by hand.
- Each build on `main` also publishes a release with the APK. See Live deploy.

## Signing
- Decided: one permanent key, made on the owner's computer by `tools/signing/create-key.ps1` and stored as GitHub secrets.
- Why: new versions then install over the old one.
- Public fingerprint of the permanent key (safe to share): `52fddedb17245e49dccadfd40992c04694fa1917f8dc0b03f58334863e6696c6`. Every signed build must show it.
- Decided: the key folder, and any other file made for the owner, never goes in OneDrive.
- The key is made once, on one computer, and backed up. Other devices never need it, because GitHub signs the builds.

## Java package name
- `com.techgenius.tvoslauncher` became `com.fourtrees.tv` everywhere, so changes from the original project can't be merged automatically. Copy over the ones that are wanted.
