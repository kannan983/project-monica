# Project MONICA

Learning project: turn the ARRIS VIP7802 (operator box, Android TV 11, locked bootloader) into a home hub.

**MONICA — Modular Open Node for Integrated Control & Automation**

**Repo:** git.linhex.com/kannan/project-monica (code only, private). Not initialised yet — init once there is a working module.

## Current access
- ADB over network (USB debugging on, laptop authorised). `uid=shell`, no root.
- Laptop link: direct Ethernet, NM connection `tvbox-shared` → box at `10.42.0.15`.
- scrcpy v5.1 (`ADB=/usr/bin/adb scrcpy -s 10.42.0.15:5555`).
- Android TV Remote v2 paired (`tvremote.py`, `cert.pem`/`key.pem`).
- Remote: ruwido BLE. Box: BLE, Wi-Fi, Ethernet, HDMI-CEC, USB host (power port only, unverified).
- Research: `VIP7802-research.md`.

## Modules (in order)

| # | Module | What | Feasibility |
|---|---|---|---|
| 0 | **Debloat** | **Back up first** (pull operator/ARRIS APKs + package list to `backup/`), then reversible `pm disable-user` / `pm uninstall --user 0`; script + restore list | Yes. operator service may be removed — backup kept to explore later |
| 1 | **Molink** | Remote → box app (AccessibilityService key filter) → WebSocket → laptop daemon → input on Hyprland (`ydotool`/`wtype`/`hyprctl`). Toggle "laptop mode" with a custom key; one remote for box + laptop | Yes. Accessibility service enabled via ADB |
| 2 | **Room Hub** | BLE sensors (temp/humidity/motion/door) → TV dashboard + alerts | Yes. Needs ~$5 BLE sensors |
| 3 | **Net tools** | LAN discovery (mDNS/SSDP/TCP), latency/speed monitor, **Wake-on-LAN** sender | Yes. No raw packet capture on box (no root) |
| 4 | **Ad blocker** | Box-only: local-VPN DNS blocker. Network-wide: AdGuard Home on laptop/VPS, box shows stats | Box can't bind DNS port 53 without root → network-wide runs elsewhere |
| 5 | **Light & alarm** | Alarm on TV screen + sound + CEC TV wake; physical light via ESP32 + LED strip | Box LED **not accessible** (`/sys/class/leds` denied, no lights in HAL) |
| 6 | **Services** | Background service on box: HTTP/MQTT API that the modules share | Yes, as normal app foreground service |
| 8 | **Home AI gateway + guardrails** | All home AI requests go through MONICA: allow-listed tools, confirm risky actions, rate limits, audit log. Network side: box Wi-Fi AP for IoT; DNS/filtering on laptop/VPS | AI gateway: yes. Network gateway on box: only Wi-Fi hotspot (`cmd wifi start-softap`); no root → no iptables/DNS filtering on box |
| 9 | **Direct hardware** | UART J5000, ESP32 companion wired to board, logic analyzer on test points | Observation/UART yes; driving board GPIO from Android no (no root) |
| 10 | **Custom firmware (future)** | After official unlock: root, own kernel/launcher, full CEC/GPIO/LED | Official unlock in progress. Today: `vbmeta` locked, user build |
| 7 | **LLM assistant** | Ask/command via remote voice button or laptop: "turn on alarm", "what's the room temp", "wake my PC". LLM turns text into module actions (tool calls) | **Decided: on-box** — Ollama on Android or a custom runtime we build. Expect tiny models only (~0.5–1B) on 4 GB RAM, slow; benchmark first. Remote mic availability unverified |

## Hardware to get
- BLE sensors (Room Hub), ESP32 + LED strip (light/alarm), USB-UART 3.3V + logic analyzer (board study, optional)

## Decisions (2026-12-20)
- Name: Modular Open Node for Integrated Control & Automation.
- Operator service: can be removed, but back up APKs first; explore later.
- Android SDK: to be set up on laptop.
- Connection: direct Ethernet now for reliability; move to Wi-Fi later.
- LLM: on the box (Ollama on Android or custom solution).
- Repo: git.linhex.com, not initialised until a module works.
- Laptop daemon (Molink): **Go**.
- MONICA **replaces the operator home screen** (launcher). App rows (YouTube etc.) on MONICA home — decide later how much "apps" vs "hub".
- Messaging: **MQTT** (broker location TBD: on box vs laptop/VPS).

## Laptop dev setup (2026-12-21)
- Android SDK at `~/Android/Sdk`: cmdline-tools 24.0.0, platform-tools, platforms;android-36, build-tools;36.1.0.
- Run SDK tools with JDK 17: `mise exec java@temurin-17 -- ~/Android/Sdk/cmdline-tools/latest/bin/sdkmanager ...` (global java is 8).
- `ANDROID_HOME` not exported globally (dotfiles are chezmoi-managed); projects use `local.properties` `sdk.dir`.
- Board teardown notes: `HARDWARE.md`.

## Progress
- 2026-12-21 Phase 0: backup in `backup/2026-12-21/` (20 operator/ARRIS/CommScope/ruwido APKs, package list, settings, getprop; gitignored). Debloat: 12 packages disabled (`debloat-list.txt`, `./debloat.sh`, undo `./restore.sh`). Reboot test OK: boots ~49s, operator home up, no crashes, ADB + remote fine.
- The operator TV app is the only HOME app — keep until MONICA launcher exists.

## Next
1. Phase 0: init git.linhex.com repo (hello-world app done: `android/`, `com.linhex.monica`, AGP 9.5.3 / Gradle 9.9.4 / JDK 17, builds + runs on box).
2. Hardware side quest: bottom-side photos, verify J5000 UART.
