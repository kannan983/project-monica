#!/usr/bin/env bash
# Disable packages in debloat-list.txt (reversible: ./restore.sh)
export ANDROID_SERIAL=${ANDROID_SERIAL:-10.42.0.15:5555}
cd "$(dirname "$0")"
cat debloat-list.txt debloat-local.txt 2>/dev/null | grep -v '^#' | grep . | while read -r pkg; do
  printf '%-45s ' "$pkg"
  adb shell pm disable-user --user 0 "$pkg" </dev/null 2>&1 | tr -d '\r'
done
