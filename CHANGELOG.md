# Build history

Newest first. Versions are major.minor.build. The build number goes up by 1 with every build, and the owner sets major and minor.

## 1.0.003 (2027-01-02)

Installs over 1.0.002 and keeps the settings.

**After this update the TV starts as the Unknown User.** Calendar, Notes and Continue Watching stay hidden until a person is set up. Nothing is deleted: give the first place in Settings, People a name, and what was there comes back.

**People**
- Two modes. The Unknown User sees all apps, time, weather and news. Who's Watching? opens when the TV wakes, and lists only the profiles that are set up
- The TV goes back to the Unknown User when the screen goes blank
- With no profile set up, the TV stays anonymous: no question, no PIN and no profile button
- The PIN is asked when a profile that has one is opened, and before Settings
- Each profile has its own widgets, notes and calendar. The Unknown User has its own widgets

**Widgets**
- US News, World News, US Sports and Entertainment, with each source's own icon. OK opens the list, then a short summary and a QR code for the full story
- Weather, US News, World News and US Sports are on at the start. Sources can be turned on and off for each one
- Cards are 80% see-through. See-through amount in Settings, Widgets changes it
- Most Watched, Top Movies & Series and Now in Cinemas are under Cinema and Plex widgets, and are off at the start
- Memory Cleanup is removed. In Control Panel, Recent Apps has the place of the Memory button
- The news in the Home Screen recommendations has no Indian sources

**Settings**
- 7 menus: Home Screen, Widgets, Apps, People, Remote and Control Panel, This TV, About
- About shows Features, Wish List and Parked Items, read from GitHub
- Choose the network backup folder by browsing the server
- A search result or button that opens one page of Settings opens that page, also when Settings wasn't open yet

## 1.0.002 (2027-01-02)

Installs over 1.0.001 and keeps the settings.

**This TV** (Settings, Quick and Home)
- Room name, above the greeting on Home. Asked at setup, and once after this update
- Go blank when idle: a black picture after 15 minutes with no button pressed and nothing playing, only while 4TreesTV is on screen. Off, 5, 10, 15, 30 or 60
- Plex Manager: connect the TV with a code. Both sides then keep its name, address and version the same

**Home**
- Blank screen now and Go blank when idle are in the notifications menu
- The clock moves a few pixels every 3 minutes, against burn-in
- Football Matches and Cricket are removed
- Four profiles on each TV. When the names don't fit beside the clock, the others show only their icon

**Settings**
- Back up settings to a network share, and restore from one
- CleanYourTV is removed from Advanced. Disable system launchers and Ad-blocking Private DNS stay
- About says "Inspired by: tvOS by Apple Inc."

**Updates**
- Each build is published as a release. The home server can push it to a TV, and saves the settings first
- Settings can be backed up and restored over ADB
- The license and credits are in the APK

## 1.0.001 (2027-01-01)

Signed with the permanent key. Moving to it from 1.0.0 takes one last uninstall, so back up the settings first.

**Settings access**
- Settings is no longer in the dock
- Home Settings and TV Settings are always the last two items in the Apps folder
- The Other Apps folder is now called Apps, and is always in the dock. The dock has room for one more app
- The small settings icon on the notifications page is unchanged
- Search lists TV Settings once instead of twice

**New look**
- Settings, setup and dialogs are dark green, with the selected item in yellow-orange
- Menus that open over Home or an app are dark green and 30% see-through
- White line icons replace emoji in menus and settings
- Night Scenes is now Scenic, and Classic is now App Grid
- The Home Screen keeps its landscape, clock and dock

**Credits**
- The original author is credited on the About screen and in NOTICE and README. The setup screen line, the Turkish readme and the old screenshots are removed

## 1.0.0 (2027-01-01)

First version, based on tvOS Launcher 2.5.0. Tested on a TV and accepted by the owner.

- 4TreesTV name, tree icon and banner, and its own application ID
- Prayer Times and Bible Verse widgets removed, with their settings
- Updates are checked on this repo
- GitHub builds the APK

Signed with a one-time key. The next build is the first that can use the permanent key, which needs one last uninstall.
