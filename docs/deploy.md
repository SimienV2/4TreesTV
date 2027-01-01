# Pushing a build to a TV

In Active Build Mode, Claude starts a job on the owner's home server once the APK is done. The job runs [push-to-tv.sh](../tools/deploy/push-to-tv.sh), which installs the newest GitHub release on one TV over ADB. Nothing runs by itself.

## What it does
1. Finds the newest release and downloads its APK.
2. Checks the file against the SHA-256 that GitHub lists.
3. Connects to the TV, installs over the current version, and opens Home.
4. Prints the version that was on the TV and the one there now. It says `DONE` only if they match the release.

It never uninstalls anything. If the TV has a version signed with a different key, it stops and says so.

## On the home server, once
- Install the Debian package `adb`. The script also needs `jq` and `wget`.
- Make a private folder that only root can read, and put the script in it.
- Add the TV list, `tvs.json`, to the same folder. It stays on the server, never in this repo. The full format is in [tools/deploy/README.md](../tools/deploy/README.md):
  `{"tvs": [{"id": "living-room", "name": "Living Room", "address": "", "port": ""}]}`
- Add one job per TV that runs `push-to-tv.sh <id>`. The job holds only the id, and everything else comes from the list. Leave it switched off in the schedule, so it runs only when it is started.
- Run `push-to-tv.sh <id> --check` to test the setup without contacting the TV.

The server's ADB key is in `.android` in the same folder. The last result for each TV is in `log`.

## On each TV, once
- Install a version signed with the permanent key. 1.0.0 was not, so uninstall it first.
- In Home Settings, Advanced, set ADB operating mode to Persistent.
- At the first push, choose Always allow when the TV asks about debugging.
