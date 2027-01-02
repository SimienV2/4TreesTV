# The TV list: `tvs.json`

[push-to-tv.sh](push-to-tv.sh) reads this file to find a TV. It is in the same folder as the script on the home server, and never in this repo. Plex Manager will write it, so this page is the format to match. How to set up and use the script is in [docs/deploy.md](../../docs/deploy.md).

```json
{
  "tvs": [
    { "id": "living-room", "name": "Living Room", "address": "tv.example", "port": 5555 }
  ]
}
```

| Field | Needed | Rules |
|---|---|---|
| `id` | Yes | Small letters, digits and hyphens only. Used once in the list. Don't change it: the TV's job and log use it |
| `name` | No | The name people see. The script doesn't use it |
| `address` | To push | An IPv4 address or a host name: letters, digits, dots and hyphens. No port and no IPv6 |
| `port` | To push | The ADB port, as a number or as text holding only digits |

- The file is UTF-8 JSON with one object that holds `tvs`. An empty `address` means that pushes are off for this TV, or that it is not filled in yet. The push then stops.
- Other fields are ignored, so fields can be added without changing the script. That includes a field such as "pushes allowed": to switch pushes off, leave `address` empty.
- There is no version field yet.
- Write a new file in the same folder, then rename it over the old one, so a push never reads half a file.
- The folder and the file can be read and written only by root.

## Results
Each push replaces `log/<id>.log`. `--check`, `--backup` and `--restore` write in `log/other` instead. It is plain text for people. After a push, the last line starts with `DONE:` or `FAILED:`, and `Installed now:` gives the version on the TV.

Each push that reads the list also replaces `results/<id>.json`, which is meant for other programs:

```json
{ "tv": "living-room", "at": 1798848499, "version": "1.0.002", "ok": true, "text": "living-room has 1.0.002", "backup": "20270102-000819-1.0.001.json" }
```

`at` is in whole seconds since 1970 (UTC). `text` is the last line of the log without `DONE:` or `FAILED:`. `backup` is the settings backup in `backups/<id>` that was made first, or empty. Like the rest of the folder, it can be read only by root.
