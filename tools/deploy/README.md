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

- The file is UTF-8 JSON with one object that holds `tvs`. An empty `address` or `port` means "not filled in yet", and the push stops.
- Other fields are ignored, so fields can be added without changing the script. **That includes a field such as "pushes allowed": the script doesn't check one today.**
- There is no version field yet.
- Write a new file in the same folder, then rename it over the old one, so a push never reads half a file.
- The folder and the file can be read and written only by root.

## Results
Each run replaces `log/<id>.log`, and so does `--check`. It is plain text for people. After a push, the last line starts with `DONE:` or `FAILED:`, and `Installed now:` gives the version on the TV.

It has no date, no earlier runs and no form meant for another program. Plex Manager needs a better source before it can show the last push. Proposed, not built: the script also writes `results/<id>.json` with the time, the version and the outcome.
