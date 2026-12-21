# M.O.N.I.C.A

**M**odular **O**pen **N**ode for **I**ntegrated **C**ontrol & **A**utomation

A home hub built on a recycled operator Android TV box (ARRIS VIP7802). One box, one remote — it runs the TV, watches the room, talks to the laptop, and (eventually) thinks with an on-device LLM.

> Learning project: Android TV app development, embedded hardware, networking and home automation on real, locked-down consumer hardware.

---

## What it acts as

| Role | What it does |
|---|---|
| **Home screen** | Replaces the operator launcher: wallpaper, clock, info on demand, app row |
| **Remote brain** | The box's BLE remote becomes the remote for *everything* — box, laptop, lights, alarms |
| **Sensor hub** | Reads BLE sensors (temperature, humidity, motion, door) and shows them on the TV |
| **Laptop link (Molink)** | Remote controls the laptop; laptop notifications show on the TV |
| **Network node** | Wake-on-LAN, LAN device discovery, uptime/latency monitor, ad-block stats |
| **Automation core** | MQTT messaging between the box, ESP32 nodes and the laptop |
| **Assistant** | On-box LLM that turns "set an alarm at 7" into module actions |

## Architecture

```
 BLE remote ──BLE──►  ┌──────────── VIP7802 · M.O.N.I.C.A app ────────────┐
                      │  Core service (starts on boot)                    │
 BLE sensors ─BLE───► │   ├─ Remote engine   custom keys → actions        │
                      │   ├─ Modules         Room Hub · Molink · Network  │
 ESP32 nodes ◄─MQTT─► │   │                  Alarm · Brain                │
                      │   ├─ MQTT            hub messaging                │
                      │   └─ TV UI           ambient home + panel         │
                      └──────────────────────────┬────────────────────────┘
                                                 │ Ethernet (Wi-Fi later)
                      Laptop: Molink daemon (Go) · Wake-on-LAN target
                      Laptop/VPS: AdGuard Home (network ad blocking)
```

## Hardware

ARRIS VIP7802 (sold by CommScope, deployed by TV operators). Android TV 11, verified boot locked, no root — everything here works through normal app + ADB access.

![Annotated PCB](docs/images/pcb-annotated.jpg)

| Part | Chip | Confidence |
|---|---|---|
| SoC | Broadcom BCM7218x (quad-core ARM) | marking + ADB |
| RAM | Samsung LPDDR4X, 4 GB | marking + ADB |
| Storage | SanDisk iNAND eMMC, 16 GB | marking |
| Power | Broadcom BCM59400 PMIC | marking |
| Ethernet | TI DP83826I PHY + U-TRON magnetics | marking |
| Wireless | Wi-Fi 6 + Bluetooth 5 LE (module on underside, not yet photographed) | datasheet |
| I/O | HDMI out (CEC), RJ45, micro-USB (power) | board |

Details and confidence notes: [HARDWARE.md](HARDWARE.md) · Research: [VIP7802-research.md](VIP7802-research.md)

<details>
<summary>Close-ups</summary>

| SoC | eMMC | PMIC |
|---|---|---|
| ![SoC](docs/images/soc-closeup.jpg) | ![eMMC](docs/images/emmc-closeup.jpg) | ![PMIC](docs/images/pmic-closeup.jpg) |
| **Ethernet PHY** | **micro-USB** | **Board detail** |
| ![PHY](docs/images/ethernet-phy-closeup.jpg) | ![micro-USB](docs/images/micro-usb-closeup.jpg) | ![Detail](docs/images/board-detail.jpg) |

</details>

### Wiring (planned, not yet verified)

**UART debug console (J5000)** — 4-pin header next to the SoC, the most likely serial console.

| J5000 pin | USB-UART adapter (3.3 V) | How to identify |
|---|---|---|
| GND | GND | continuity to the metal shield |
| TX | RX | voltage flickers during boot |
| RX | TX | sits high (~3.3 V) |
| VCC | **not connected** | steady 3.3 V |

```sh
picocom -b 115200 /dev/ttyUSB0   # watch bootloader + kernel logs
```

**Peripherals**
- **ESP32 nodes (recommended):** talk to the box over Wi-Fi/MQTT or BLE — LED strips, relays, buttons, sensors. No board modification.
- **micro-USB OTG (unverified):** the micro-USB is the power input, but an FL8000 filter next to it hints the data lines are wired. A powered OTG Y-cable *might* allow USB-serial (ESP32/Arduino), webcam or storage.
- **Not doing:** reading/replacing the eMMC, glitching the SoC, bypassing secure boot.

## Home screen

M.O.N.I.C.A 💃 Calm by default, information only when needed.

| Ambient (default) | Panel (press OK on the remote) |
|---|---|
| ![Ambient home screen](docs/images/ui-ambient.jpg) | ![Info panel](docs/images/ui-panel.jpg) |

- **Ambient:** full-screen wallpaper with a slow Ken Burns zoom and crossfade, clock, date and the M.O.N.I.C.A wordmark.
- **Panel:** any remote key slides up Apps, System, Modules and Settings; Back or 15 s idle hides it.
- **Launcher:** M.O.N.I.C.A is the HOME screen — first thing after boot, Home button returns here, Back never exits.
- **Wallpaper settings:** Rotate / Fixed, interval 1 · 5 · 15 · 60 min, Next. Saved across reboots.
- **Wallpapers** live on the box (`/sdcard/Monica/wallpapers`), not in the app or repo — swap them without rebuilding.

## Features

| Module | Status |
|---|---|
| Ambient home screen (wallpapers, Ken Burns, crossfade) | ✅ done |
| Info panel on demand (remote OK, auto-hide) | ✅ done |
| Wallpaper settings (rotate/fixed, interval, next) | ✅ done |
| Debloat (reversible) + operator app backup | ✅ done |
| Core service (start on boot) + status API `:8765/status` | ✅ done |
| M.O.N.I.C.A as default launcher + Apps row | ✅ done |
| Remote engine (custom keys, modes) | ⏳ planned |
| MQTT | ⏳ planned |
| Molink (Go laptop daemon) | ⏳ planned |
| Network tools (WoL, discovery, monitor) | ⏳ planned |
| Room Hub (BLE sensors) | ⏳ planned |
| Light & alarm (ESP32 + LED) | ⏳ planned |
| Brain (on-box LLM) | ⏳ planned |
| Home AI gateway with guardrails | 🔬 research |
| Direct hardware links to the board | 🔬 research |
| Custom firmware | 🔮 future (after official unlock) |

## TO-DO

**Phase 0 — Foundation**
- [x] ADB over network, scrcpy, Android TV Remote pairing
- [x] Back up operator apps, debloat with restore script
- [x] Android SDK + Compose for TV app builds and runs on the box
- [x] Fix box internet/clock via laptop NAT

**Phase 1 — Core**
- [x] Foreground service that starts on boot + `GET :8765/status`
- [x] Default HOME launcher + Apps row (launch any TV app)
- [ ] MQTT broker location (box vs laptop/VPS) + status topic

**Phase 2 — Remote engine**
- [ ] Capture remote keys (accessibility service), key-map config
- [ ] TV mode / M.O.N.I.C.A mode toggle

**Phase 3 — Molink**
- [ ] Go daemon on laptop: remote → Hyprland input
- [ ] Laptop notifications → TV

**Phase 4 — Network**
- [ ] Wake-on-LAN, LAN discovery, latency/uptime monitor
- [ ] AdGuard Home stats

**Phase 5–6 — Room Hub, Light & Alarm**
- [ ] BLE sensor dashboard + alerts
- [ ] ESP32 LED node, alarms, CEC TV wake

**Phase 7 — Brain**
- [ ] Benchmark on-box LLM, text commands → module tools, voice

**Hardware side quests**
- [ ] Photograph underside (Wi-Fi/BT module)
- [ ] Verify J5000 UART, capture boot log
- [ ] Measure power rails / consumption
- [ ] Test micro-USB OTG

**Phase 8 — Home AI gateway with guardrails**
- [ ] M.O.N.I.C.A as the single gateway for every AI request in the home (laptop, phone, ESP32 nodes)
- [ ] Guardrails: allow-listed tools/actions, confirm-before-act for risky actions, rate limits, audit log on the TV
- [ ] Network side: box as Wi-Fi access point (tethering is supported) for an IoT network; filtering/DNS guardrails run on laptop/VPS (AdGuard Home), M.O.N.I.C.A is the control panel
- [ ] Parental / time-based rules controlled from the remote

**Phase 9 — Direct hardware**
- [ ] UART console on J5000: boot log, bootloader messages
- [ ] ESP32 wired to UART/test points as a hardware companion (sensors, relays, IR blaster)
- [ ] Map GPIO / I2C test points with a logic analyzer

**Future — Custom firmware & hardware changes**
- [ ] Official bootloader unlock (in progress — current state: `vbmeta` locked, user build)
- [ ] Custom firmware once unlocked: root, own kernel/launcher, full CEC/GPIO/LED access
- [ ] Document the boot chain from the UART log
- [ ] Hardware revisions as the board/setup changes

## Getting started

Requirements: Android SDK (`~/Android/Sdk`), JDK 17, `adb`, the box on the network with USB debugging enabled.

```sh
cd android
./gradlew assembleDebug
adb connect <box-ip>:5555
adb install -r app/build/outputs/apk/debug/app-debug.apk

# wallpapers live on the box, not in the repo
adb shell mkdir -p /sdcard/Monica/wallpapers
adb push my-wallpapers/. /sdcard/Monica/wallpapers/
adb shell pm grant com.linhex.monica android.permission.READ_EXTERNAL_STORAGE
```

| Path | What |
|---|---|
| `android/` | M.O.N.I.C.A Android TV app (Kotlin, Compose for TV) |
| `debloat.sh` / `restore.sh` / `debloat-list.txt` | reversible debloat |
| `tvremote.py` | Android TV Remote v2 pairing + key sender |
| `scripts/` | PCB annotation, NetworkManager forward rule |
| `PLAN.md` · `HARDWARE.md` | plan, decisions, board notes |

## What M.O.N.I.C.A becomes

A full open-source ecosystem that lives under your TV: one box, one remote, running your home locally with a guardrailed AI at its core. Licensed under GPL-3.0, so every improvement stays open for the next box that would otherwise become e-waste.

## Disclaimer

Personal learning project. Not affiliated with ARRIS, CommScope, Vantiva, any TV operator or Google. The box is used through standard Android developer access only — no firmware modification, no DRM or security bypass. Operator firmware and apps are not included in this repos
