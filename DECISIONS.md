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
- Open: where the information goes, which Plex Manager information to show beyond the widget sources in F5, how the TV signs in to Plex Manager, and which teams, leagues, news sources and zip codes.

## Home Screen Widgets
Feature F5. Planned. Related to F4 (Live Home Screen), F6 and F7. The owner's words:
- "Updates to Widgets on the Home Screen"
- "transparency should be 20% and configurable as part of settings"
- "Widget Sources are going to include":
  - US News Headlines
  - US Sports Headlines
  - Entertainment News
  - Weather
  - Calendar
  - Plex Manager - Most Watched TV Shows
  - Plex Manager - Most Popular Movies
  - Plex Manager - Watching Now
  - Plex Manager - Unread Messages
- Open: whether 20% transparency means 20% see-through (80% solid) or 20% solid. Menus and panels are 30% see-through.
- Open: where the widgets go on the screen. Agree a mockup before coding.
- Open: how the TV reaches Plex Manager (same question as F4).

## Account Links
Feature F6. Planned. Related to F4 and F5. The owner's words:
- "need to be able to link a Plex Manager User to a 4TreesTV user"
- Open: how the TV reaches Plex Manager (same question as F4).
- Open: how the link is made with a TV remote, and whether a 4TreesTV user is one of the app's existing profiles (up to 3).

## Widget connections
Feature F7. Planned. Related to F4 and F5. The owner's words:
- "Widgets need to connect to a Google or Apple Calendar"
- "Need to be able to select from popular news and sports resources that are free to use and input"
- Open: how to sign in to a calendar with a TV remote.
- Open: which news and sports resources to offer, and whether "input" means the owner can also type in their own source. W1 (custom RSS feed) is related.

## Lists in the app
Feature F8. Planned. The owner's words:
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

Open and recommended:
- Open: whether the TV only shows the lists, or can also add and edit them.
- Recommended, not decided: the TV only shows them, and reads them from this public GitHub repo. Editing from the TV would need a GitHub key stored on it.
- Open: the layout. Agree a mockup before coding.
- For the build: the History table in FEATURES.md holds the dates. The Built table has no areas yet, so finished items need one before they can be grouped.

## Credits
- Decided: the original author is credited, and other references to him are removed.
- Keep: LICENSE, his copyright in NOTICE, the line in README, and Original project on the About screen. The license requires the first two.

## Builds
- Decided: ideas are queued, and a build starts only on "build it". One build takes every Ready Feature.
- How: GitHub builds only when `version.txt` changes on `main`, or when started by hand.
- Decided: live deploy comes later.

## Signing
- Decided: one permanent key, made on the owner's computer by `tools/signing/create-key.ps1` and stored as GitHub secrets.
- Why: new versions then install over the old one.
- Public fingerprint of the permanent key (safe to share): `52fddedb17245e49dccadfd40992c04694fa1917f8dc0b03f58334863e6696c6`. Every signed build must show it.
- Decided: the key folder, and any other file made for the owner, never goes in OneDrive.
- The key is made once, on one computer, and backed up. Other devices never need it, because GitHub signs the builds.

## Java package name
- `com.techgenius.tvoslauncher` became `com.fourtrees.tv` everywhere, so changes from the original project can't be merged automatically. Copy over the ones that are wanted.
