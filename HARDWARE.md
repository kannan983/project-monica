# VIP7802 board notes

From photos in `media/` (top side only, shield lids removed). Board `613445-001-B`, dated `07-OCT-2022`, label `MV2543FB08B1`.
Confidence: **confirmed** = readable marking matching ADB data; **likely** = marking + part-number lookup from memory, verify against datasheet; **guess** = inferred from layout.

## Chips

| Ref | Marking | Part | Confidence |
|---|---|---|---|
| U5000 | BROADCOM 7218xZB … | Broadcom BCM72180 SoC (2 dies on one substrate) | confirmed family (`7218`), exact suffix unreadable |
| U5700 | SEC 416 K4FBE3D4HM-MGCJ | Samsung LPDDR4X, 4 GB | likely (ADB reports 4 GB) |
| U5600 | SanDisk SDINBDG4-16G | SanDisk iNAND eMMC 5.1, 16 GB | likely |
| U400 | BROADCOM 59400DKMLGCOM | Broadcom PMIC (power management), surrounded by buck inductors L400–L407 | likely |
| U8401 | TI 826I | TI DP83826I 10/100 Ethernet PHY | likely |
| U8400 | U-TRON HSC-1607T-R | Ethernet magnetics (transformer) | confirmed |
| Y5000 | — | SoC main crystal | guess |
| TH400 | — | Thermistor next to eMMC/PMIC | guess |
| Wi-Fi/BT | not on top side | Probably on underside | unknown — need bottom photo |

## Connectors / pads

| Ref | What | Notes |
|---|---|---|
| **J5000** | 4-pin through-hole header, square pin 1, next to SoC | **Top UART candidate** (GND/TX/RX/VCC). Verify with multimeter before connecting |
| J9203 | 7-pad edge connector (left) | Likely front-panel / LED / IR flex — guess |
| J9202 | pad cluster + SW5000 switch + D5000 | SW5000 = reset/pairing button, D5000 = LED — guess |
| SK1 + U1/R1/R2/C12/WD1 | 3-hole footprint, mostly unpopulated | Possibly unpopulated IR receiver — guess |
| L1 / MD1 | large unpopulated pads | Optional power input variant — guess |
| Micro-USB | power input, FL8000 + D8702 next to it | FL8000 may be a USB data common-mode filter → data lines may be wired (OTG?) — guess, test |
| TP5028–TP5030, TP8703 | test points | Probe during boot |
| J8400 | RJ45 | Ethernet |
| — | big shielded connector | HDMI out |

## Plan
1. Bottom-side photos (Wi-Fi/BT module, more test points).
2. J5000 UART: multimeter (GND continuity to shield, VCC steady 3.3 V, TX flickers at boot) → USB-UART 3.3 V → `picocom -b 115200`.
3. Power: measure PMIC rails at L400–L407 outputs, USB power meter on input.
4. Micro-USB OTG test with OTG Y-cable (power + data).
5. Logic analyzer on J5000 / test points / J9203.
6. Do NOT: desolder/read eMMC, glitch SoC, short pads.
