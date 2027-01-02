# Pushing a build to a TV

In Active Build Mode, Claude starts a job on the owner's home server once the APK is done. The job runs [push-to-tv.sh](../tools/deploy/push-to-tv.sh), which installs the newest GitHub release on one TV over ADB. Nothing runs by itself.

## What it does
1. Finds the newest release and downloads its APK.
2. Checks the file against the SHA-256 that GitHub lists.
3. Connects to the TV and saves a settings backup on the server. If that fails, it stops and changes nothing. The last 5 backups of each TV are kept.
4. Installs over the current version, and opens Home.
5. Prints the version that was on the TV and the one there now. It says `DONE` only if they match the release.

It never uninstalls anything. If the TV has a version signed with a different key, it stops and says so.

## On the home server, once
- Install the Debian package `adb`. The script also needs `jq` and `wget`.
- Make a private folder that only root can read, and put the script in it.
- Add the TV list, `tvs.json`, to the same folder. It stays on the server, never in this repo. The full format is in [tools/deploy/README.md](../tools/deploy/README.md):
  `{"tvs": [{"id": "living-room", "name": "Living Room", "address": "", "port": ""}]}`
- Add one job per TV that runs `push-to-tv.sh <id>`. The job holds only the id, and everything else comes from the list. Leave it switched off in the schedule, so it runs only when it is started.
- Run `push-to-tv.sh <id> --check` to test the setup without contacting the TV.

The server's ADB key is in `.android` in the same folder. The last push for each TV is in `log` and `results`, and the backups are in `backups`.

## Backups
- 1.0.002 and later give their settings over ADB, so nobody has to be at the TV.
- 1.0.000 and 1.0.001 can't. For those, make a backup in Settings, About, Back up settings to Download, at most a week before the push. The script takes that file.
- `push-to-tv.sh <id> --backup` saves a backup without an update.
- `push-to-tv.sh <id> --restore` puts the newest backup back on the TV, and `--restore <file>` an older one from `backups/<id>`. It first saves the settings that are on the TV now. Only do this when the owner asks.
- A backup holds sign-ins as readable text. It stays in the private folder on the server, and never goes in this repo.
- The room name, the network share, the Plex Manager connection and the ADB pairing belong to the TV, so a restore leaves them as they are.
- Custom icon and wallpaper files are not in a backup.

## On each TV, once
- Install a version signed with the permanent key. 1.0.0 was not, so uninstall it first.
- In Home Settings, This TV, Permissions and connection, set ADB operating mode to Persistent.
- At the first push, choose Always allow when the TV asks about debugging.
