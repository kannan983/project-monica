#!/usr/bin/env bash
# Re-enable everything debloat.sh disabled
export ANDROID_SERIAL=${ANDROID_SERIAL:-10.42.0.15:5555}
cd "$(dirname "$0")"
grep -v '^#' debloat-list.txt | grep . | while read -r pkg; do
  printf '%-45s ' "$pkg"
  adb shell pm enable --user 0 "$pkg" </dev/null 2>&1 | tr -d '\r'
done
