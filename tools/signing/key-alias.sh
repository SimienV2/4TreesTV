#!/bin/bash
# Prints the alias of the one private key in a PKCS12 file. Needs RELEASE_KEYSTORE_PASS.
set -euo pipefail
export LC_ALL=C
A="$(keytool -J-Duser.language=en -list -v -keystore "$1" -storetype PKCS12 -storepass:env RELEASE_KEYSTORE_PASS 2>/dev/null | sed -n 's/^Alias name: //p' || true)"
[ -n "$A" ] && [ "$(printf '%s\n' "$A" | wc -l)" = 1 ] || { echo "The key file did not open, or does not hold exactly one key." >&2; exit 1; }
printf '%s\n' "$A"
