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
