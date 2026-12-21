#!/usr/bin/env bash
# Build docs/images/pcb-annotated.jpg from the top-side board photo (serial label blurred).
set -euo pipefail
cd "$(dirname "$0")/.."
SRC=${1:-"media/WhatsApp Image 2026-12-21 at 9.46.24 AM.jpeg"}
R=/usr/share/fonts/google-noto/NotoSans-Regular.ttf
B=/usr/share/fonts/google-noto/NotoSans-Bold.ttf


args=(
  \( -clone 0 -crop 70x210+272+245 -blur 0x12 \) -geometry +272+245 -composite
  -background '#0d1117' -gravity west -extent 1900x960 -gravity northwest
)
while IFS='|' read -r c r; do args+=(-stroke "$c" -fill none -strokewidth 3 -draw "rectangle $r"); done <<'EOF'
#ff5c5c|492,360 702,560
#ffb454|548,660 712,790
#ffb454|782,465 900,580
#7ee787|880,680 960,760
#79c0ff|905,375 980,440
#79c0ff|815,25 975,200
#79c0ff|560,35 790,225
#d2a8ff|852,300 922,336
#f778ba|472,25 560,95
#8b949e|230,480 300,620
EOF

# wires: UART (J5000 -> adapter), micro-USB -> peripherals
args+=(-fill none -strokewidth 4 -stroke '#d2a8ff'
  -draw "polyline 870,336 870,362 1380,362" -draw "polyline 884,336 884,350 1380,350" -draw "polyline 898,336 898,343 1380,343"
  -stroke '#f778ba' -draw "polyline 516,25 516,10 1340,10 1340,860 1380,860"
  -stroke none -fill '#161b22' -draw "roundrectangle 1380,300 1880,440 12,12" -draw "roundrectangle 1380,800 1880,920 12,12")

cards=(
  -fill '#d2a8ff' -font "$B" -pointsize 22 -annotate +1400+312 'USB-UART adapter (3.3 V)'
  -fill '#c9d1d9' -font "$R" -pointsize 17
  -annotate +1400+350 'Wire:  GND to GND  ·  TX to RX  ·  RX to TX'
  -annotate +1400+376 'Never connect VCC. Verify pins with a multimeter.'
  -annotate +1400+402 '$ picocom -b 115200 /dev/ttyUSB0'
  -fill '#f778ba' -font "$B" -pointsize 22 -annotate +1400+812 'micro-USB: power in (+ data?)'
  -fill '#c9d1d9' -font "$R" -pointsize 17
  -annotate +1400+850 'OTG Y-cable to ESP32 / USB-serial / webcam'
  -annotate +1400+876 'UNVERIFIED: FL8000 filter hints at data lines'
  -fill '#e6edf3' -font "$B" -pointsize 34 -annotate +1380+40 'M.O.N.I.C.A'
  -fill '#8b949e' -font "$R" -pointsize 18
  -annotate +1380+92 'ARRIS VIP7802 board · top side'
  -annotate +1380+118 'Confidence levels: see HARDWARE.md'
  -annotate +1380+144 'Serial label blurred'
)

labels=()
# dark outline first, then fill, so labels stay readable on the PCB
while IFS='|' read -r c x y t; do
  labels+=(-font "$B" -pointsize 17 -stroke '#0d1117' -strokewidth 5 -fill "$c" -annotate "+$x+$y" "$t"
           -stroke none -fill "$c" -annotate "+$x+$y" "$t")
done <<'EOF'
#ff5c5c|498|566|SoC · Broadcom BCM7218x
#ffb454|548|794|RAM · Samsung 4 GB LPDDR4X
#ffb454|760|584|eMMC · SanDisk 16 GB
#7ee787|860|764|PMIC · BCM59400
#79c0ff|985|398|Ethernet PHY · TI DP83826I
#79c0ff|985|170|RJ45
#79c0ff|610|228|HDMI out
#d2a8ff|930|290|J5000 · UART? (verify)
#c9d1d9|190|624|J9203 · front panel?
EOF

magick "$SRC" "${args[@]}" "${cards[@]}" "${labels[@]}" -quality 88 docs/images/pcb-annotated.jpg
echo docs/images/pcb-annotated.jpg
