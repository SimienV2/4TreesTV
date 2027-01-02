# 4TreesTV: how we work

4TreesTV is an Android TV home screen: plain Java, no Gradle, one library (smbj, for network shares), `com.fourtrees.tv`. It is a fork of tvOS Launcher, and this repo is public.

## The one rule
**Don't build until the owner says "build it".** Until then, record ideas and answer briefly.

## The three lists (all in FEATURES.md)
- **Features**: wanted. Each is `Ready` (clear enough to build) or `Needs an answer` (the question is written beside it).
- **Wish List**: ideas that may become Features.
- **Parked Items**: on hold until the owner brings them back.

Only the owner moves an item between lists.

## Commands
| The owner says | Do this |
|---|---|
| "feature: ...", "wish: ..." or "park: ..." | Add it to that list in FEATURES.md and push. Reply in one or two lines. No code, no build. |
| "move ... to ..." | Move the item and push. |
| "list" | Show what is queued in each list, briefly. |
| "questions" | Ask everything that stops a Feature from being Ready, in one short list. |
| "build it" | Build every Ready Feature, using the steps below. |
| "version 1.1" (major.minor) | Set that number. The build part restarts at 001 on the next build. |

## "Build it": Active Build Mode
The owner is present during a build. Do each step in turn, in the same conversation. Nothing runs unattended: no timers, no watchers, no waiting for the TV to be idle.
1. The owner sends ideas. Record them, and don't build.
2. The owner says "build it". Ask every clarifying question first, all together. Don't start until they are answered.
3. Put the answers into FEATURES.md and DECISIONS.md. Leave out Features that are still not Ready and say which.
4. Build the current set on a branch. Read each item's entry in DECISIONS.md first.
5. Update the documents in the same change: FEATURES.md (move it to Built, with the version), CHANGELOG.md, DECISIONS.md, and docs/ if behaviour changed.
6. Add 1 to the build number in `version.txt` (major.minor.build, build is 3 digits). Never reuse a number.
7. Merge to `main` and push. GitHub builds the APK and publishes it as a release. **Only a change to `version.txt` starts the GitHub build**, so pushes that change only documents never build.
8. Check that the **Build APK** run passed and says "permanent key". If it failed, fix it before reporting.
9. Tell the home server to push the APK to the TV the owner means, and check the version it reports. The push saves a settings backup first. How: docs/deploy.md. Tell the owner just before, because a TV asks once to allow the server.
10. Report the version, what changed, the link to the run, and what to check on the TV. Nothing else.

## Coding standards
**Keep the documents and instructions up to date automatically. The owner should never have to remind you.** This applies to every chat and every device.
- A change isn't finished until the documents match it. Update them in the same change, test branches included.
- When the owner decides or agrees something in chat, such as a name, color or layout, record it right away, and remove the open question it answers.
- Where it goes: list items and their status in FEATURES.md, decisions in DECISIONS.md, what a build changed in CHANGELOG.md, behaviour and code structure in docs/ and README.md, and how we work in this file.
- Features, Wish List and Parked Items are a standard part of the project, and the owner wants to see them in the app under Settings, About (Feature F8). Keep them current in FEATURES.md on GitHub as work happens, not only at a build.
- Whenever an item is added, moved, changes status or is built, add a dated line to History in FEATURES.md and correct the counts at the top.
- The TV reads FEATURES.md (Settings, About), so keep its tables and column names. Every item needs a Name of a few words, and a built item needs an Area. Reuse the areas that are there.
- Before you report that work is done, check these files against what changed, and check that the update is pushed.

## Working with the owner
Aim for an intuitive, collaborative conversation. The owner describes ideas in two ways:
- **High level** (most features and wishes): add it to the list, say back in a line or two what you think is meant, and offer one recommendation if you have a good one. Don't ask for details until the item is close to being built.
- **Very detailed** (a specific screen, experience or workflow): treat it as the spec. Record every detail in DECISIONS.md in the owner's words, and build exactly that. If a detail won't work well with a TV remote, say so and suggest an alternative before building. Don't quietly change it.

For anything visual, show a simple mockup or step-by-step flow and agree it before coding.

## Working from several devices
The owner works from a phone, a Windows PC and Macs, often on the same day.
- GitHub is the only source of truth. Pull `main` before starting and push when done. Never leave work on one device.
- Builds run on GitHub, so no device needs the Android tools or the signing key.
- Never save anything to OneDrive. On Windows use the user's Downloads folder, because Documents and Desktop may be redirected to OneDrive.
- Give steps that work on the device the owner is using. Ask if it matters.
- The signing key is made once. Never run `tools/signing/create-key.ps1` on a second device: it would make a different key.

## Keeping cost down
- Start with this file, FEATURES.md and the one DECISIONS.md entry you need. Don't read the whole codebase or old threads.
- Code map: docs/architecture.md. `MainActivity`, `SettingsActivity`, `HomeDashboard` and `PowerService` are very large: search them, then read only the lines you need.
- Queue ideas and answer questions without starting extra threads. Use one thread per build, unless two parts are truly separate.
- Group Ready Features into one build rather than several small ones.
- Ask when something is unclear. A question costs less than a wrong build.
- Recommendations are welcome: one or two lines, with the reason.

## Rules
- Menus must be easy to follow. Agree the layout with the owner before changing navigation.
- Everything must work with a TV remote: no dead ends, and Back always goes back.
- Visible text lives in `res/values/strings.xml` and 19 translations. Add new text to the English file at least.
- Keep the settings backup format and existing preference names, so the owner's setup survives updates.
- Never put keys, passwords, host names, IP addresses or personal details in this repo.
- Never change the signing key or the application ID. Either one forces an uninstall.
- Keep LICENSE, NOTICE and the credit to the original author in them and in README.md. The About screen doesn't show it (F16).
