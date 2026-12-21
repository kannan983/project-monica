# ARRIS / CommScope VIP7802 — research notes

Date: 2026-12-20. Labels: **[primary]** = manufacturer, regulator, Google or operator source. **[secondary]** = trade press or third-party spec site. **[community/unverified]** = forum posts. **[unverified]** = no source found.

## TL;DR

- The VIP7802 is an ARRIS/CommScope UHD IP set-top box: quad-core CPU, Wi-Fi 6, BT 5 LE, HDMI 2.1, RJ45 Ethernet. It can run Android TV, RDK 4.0 or other software, and du (UAE) and Bell Fibe (Canada) ship it with Android TV.
- **Its micro-USB port is the DC power input, not a data port.** That is why `lsusb` shows nothing when it is plugged into the laptop. Plugging it into the laptop only powers it, and possibly not with enough current. ADB over USB is therefore not available out of the box. **Use the network (Ethernet or Wi-Fi).**

## 1. Manufacturer and background

| Item | Finding | Source |
|---|---|---|
| Original maker | ARRIS (FCC grantee "ARRIS", Horsham PA, grantee code ACQ) | [primary] https://fccid.io/ACQ-VIP7802 |
| ARRIS → CommScope | CommScope sold the box under its own brand from 2019 (it bought ARRIS in 2019) | [primary, datasheet branding] https://www.slideshare.net/slideshow/vip7802-product-specifications-1pdf/263478482 (the CommScope-hosted PDF https://www.commscope.com/globalassets/digizuite/535351-p360-vip7802-external.pdf returned 404 on 2026-12-20). The 2019 acquisition date is from memory, **[unverified here]** |
| CommScope → Vantiva | CommScope sold its Home Networks business (STBs, modems, gateways) to Vantiva; the deal closed 2024-01-09 | [primary] https://ir.commscope.com/news-releases/news-release-details/commscope-completes-divestiture-home-networks-business-vantiva |
| FCC grant | ACQ-VIP7802, "WiFi Set Top Box", granted 2021-05-06 | [primary] https://fccid.io/ACQ-VIP7802 |
| Related FCC ID | ACQ-VIP7802ATSC (2022 filing). Its relationship to the base model was not checked | [primary, not read] https://fcc.report/FCC-ID/ACQ-VIP7802ATSC/5741892.pdf |
| Era | Pre-integrated into MediaKind "Mediaroom Play" (Android TV, Release 10) in December 2020 | [secondary] https://www.lightreading.com/cable-technology/mediakind-launches-android-tv-program-for-mediaroom |
| Family | Sibling CommScope IP STB datasheets exist: VIP5202W, VIP6102W, VIP4402W. No source was found for a "VIP7200/7202" | https://www.commscope.com/globalassets/digizuite/62416-vip5202w.pdf, https://ru.commscope.com/globalassets/digizuite/62423-vip6102w.pdf, https://www.commscope.com/globalassets/digizuite/62414-vip4402w.pdf |

## 2. Hardware

From the CommScope datasheet [primary] (https://www.slideshare.net/slideshow/vip7802-product-specifications-1pdf/263478482) unless noted:

| Spec | Value |
|---|---|
| SoC | Broadcom BCM72180 ([secondary] https://www.lightreading.com/cable-technology/mediakind-launches-android-tv-program-for-mediaroom ; https://www.androidtv-guide.com/?p=14404). The datasheet itself only says "quad-core" |
| CPU | Quad-core, 24,000 DMIPS |
| GPU | OpenGL ES 3.2 + Vulkan |
| RAM | 2 GB LPDDR4 (4 GB option). The du and Bell builds are listed with 4 GB ([secondary] https://www.androidtv-guide.com/?p=14404 , https://tvsfaq.com/en/streaming-device/bell-canada-fibe-tv-vip7802w-vip7802-bell) |
| Storage | 16 GB eMMC (32 GB option) |
| Video out | HDMI 2.1, 4K UHD with HDR |
| Rear ports | **HDMI 2.1, "Micro USB for DC input (optional 2.0 Type A adapter)", RJ45** |
| Ethernet speed | Not stated in the datasheet **[unverified]** |
| Wi-Fi | Wi-Fi 6 (802.11ax), 2x2, dual band selectable. The FCC grant confirms 2.4 GHz and 5 GHz UNII-1/2/2e/3 bands (https://fccid.io/ACQ-VIP7802) |
| Bluetooth | BT 5 LE (2402–2480 MHz in the FCC grant), optional IR |
| Power | 5 V over micro-USB from the included supply. The FCC user manual says "MICRO USB for connection to the power supply (included)" ([primary] https://fcc.report/FCC-ID/ACQ-VIP7802/5232626.pdf ; quoted via search, the PDF is behind Cloudflare). A forum post says the input is 2 A ([community/unverified] https://forum.bell.ca/t5/TV/Anybody-using-a-power-bank-as-a-UPS-for-VIP7802/td-p/34986) |
| CA/DRM | CommScope Titanium CA; PlayReady, Widevine and SecureMedia. du adds Verimatrix (https://www.digitaltvnews.net/?p=41020). Widevine L1 ([secondary] https://www.androidtv-guide.com/?p=14404) |
| FCC internal photos | Yes. The Internal Photos exhibit was public from 2021-11-02: https://fccid.io/ACQ-VIP7802/Internal-Photos/Internal-Photos-5232624 . The block diagram, schematics, operational description and software security info are **confidential** (https://fccid.io/ACQ-VIP7802). The photos were not reviewed because the site returned 403 to automated fetches |

**USB role:** the only USB connector is micro-USB **DC input**. The datasheet does not say whether the "optional 2.0 Type A adapter" gives a USB host or data path. **[unverified]** No source describes a USB device/OTG (ADB) mode on this port.

## 3. Operating system

- Android TV (Operator Tier) is one supported platform, alongside RDK 4.0 and third-party stacks ([primary] datasheet link above).
- Versions seen:
  - Launch: Android TV 10 (Mediaroom Play, Dec 2020, [secondary] Light Reading above; Bell build "Android TV 10", [secondary] https://tvsfaq.com/en/streaming-device/bell-canada-fibe-tv-vip7802w-vip7802-bell).
  - du build: Android TV 11 ([secondary] https://www.androidtv-guide.com/?p=14404).
  - Later Bell updates: Android 12, then Android 14 ([community/unverified] https://forum.bell.ca/t5/TV/VIP7802-always-has-Dolby-Vision-on/td-p/7739/page/8 , https://forum.bell.ca/t5/tv-streaming/vip7802-android-14-channel-navigation-guide-not-responding-after/m-p/111406).
  - **Check the real version on your unit:** Settings > Device Preferences > About.
- Operator Tier: this is Google's Android TV certification for operator-managed devices, which lets the operator customise the launcher and manage apps. No source.android.com or android.com page for it was found. Secondary sources: https://9to5google.com/2018/12/28/android-tv-operator-tier/ , https://medium.com/@wetek/all-you-need-to-know-about-android-tv-operator-tier-8efc27c4b574

## 4. Operators

| Operator | Country | Source |
|---|---|---|
| du (EITC) — "du TV" | UAE | [primary, CommScope press release] https://zawya.com/en/press-release/companies-news/commscope-collaborates-with-du-to-launch-its-next-generation-set-top-box-solution-fn93pmed ; https://www.digitaltvnews.net/?p=41020 (2024-01-09) |
| Bell Fibe TV ("Fibe TV box", Cloud PVR) | Canada | [community] https://forum.bell.ca/t5/TV-Streaming/Getting-a-4K-whole-home-PVR-on-new-account/m-p/98499 ; [secondary] https://tvsfaq.com/en/streaming-device/bell-canada-fibe-tv-vip7802w-vip7802-bell |
| MediaKind Mediaroom Play operators (pre-integrated) | various | [secondary] Light Reading link above |

## 5. Developer access (ADB)

Generic Android TV procedure from Google docs [primary] (https://developers.google.com/cast/docs/android_tv_receiver/debugging):
1. Settings > Device Preferences > About > click **Build** repeatedly until you see "You are now a developer".
2. Settings > Device Preferences > **Developer options** > **USB debugging** = On.
3. Over the network: retail devices normally need `adb tcpip 5555` sent over USB first, then `adb connect <ip>:5555`. Developer-issue devices listen on 4321.
4. On first connect, accept the RSA prompt on the TV and tick "Always allow from this computer".

Wireless debugging with pairing (`adb pair ip:port`, no USB needed) requires **Android 13+ on TV** ([primary] https://developer.android.com/tools/adb , section "Connect to a device over Wi-Fi"). The du build (Android 11) would not have it. A unit updated to Android 14 (Bell) would, if the operator left it enabled.

VIP7802-specific points:
- There is no USB data port, so the `adb tcpip 5555` bootstrap over USB is **not possible** (inferred from the port list in section 2).
- Many Android TV boxes keep adbd listening on TCP 5555 once "USB debugging" is turned on. **[unverified for VIP7802]** This is the thing to test.
- Operator Tier firmware can hide Developer options, block the Build-tap, or disable adbd. No source confirms what du or Bell do. **[unverified]**
- No official du or Bell procedure for developer access was found.

## 6. Sideloading and unknown sources

- Android 8+ uses a per-app "Install unknown apps" permission rather than a global toggle (Android platform behaviour; no dedicated citation fetched). **[unverified on this firmware]**
- With ADB working, `adb install app.apk` is the normal way to sideload ([primary] https://developer.android.com/tools/adb).
- Bell documents installing apps from Google Play on the box ([primary, operator] https://forum.bell.ca/t5/TV-How-To-s/How-to-install-apps-with-Bell-Fibe-TV/ta-p/70323). Whether du's build exposes Play Store or sideloading was not verified.

## 7. Security, root and ownership

- Verified Boot has been strictly enforced since Android 7.0, with a chain of trust from hardware through the bootloader to the system partitions ([primary] https://source.android.com/docs/security/features/verifiedboot). A GMS-certified Android TV 10+ box is expected to ship AVB with a locked bootloader. **[unverified for this device]**
- Widevine L1, PlayReady and Titanium CA imply a hardware-backed secure boot or TEE on the Broadcom SoC. **[inferred, unverified]** No public root, unlock or custom-ROM method for the VIP7802 was found.
- The FCC "Software Security Info" exhibit is confidential (https://fccid.io/ACQ-VIP7802).
- Ownership: operator boxes are usually leased or rented and tied to the subscriber account. Rooting, flashing or opening the box may breach the operator agreement and break DRM and service. Get written permission from the company or operator before doing anything invasive. No du terms of service were fetched. **[unverified]**

## 8. What a developer can realistically do

If ADB connects:
- Install and test Android TV apps (`adb install`), read `logcat`, and get basic `dumpsys` and `pm list packages` output.
- Simulate the remote: `adb shell input keyevent KEYCODE_HOME` / `KEYCODE_DPAD_*` / `KEYCODE_ENTER`.
- Take screenshots: `adb exec-out screencap -p > s.png`. DRM-protected video planes will likely appear black.
- `adb shell getprop ro.build.version.release`, `ro.product.model` and `ro.build.fingerprint` show the exact firmware.

Limits:
- No root: you cannot change system apps, the operator launcher or secure partitions.
- Protected content cannot be captured.
- The operator may push OTA updates that reset settings or disable ADB.

Without ADB, Android TV app development and testing is still possible on the Android Studio TV emulator or a retail Google TV device. Only operator-specific behaviour needs the real box.

## Current status (this laptop, 2026-12-20)

- `lsusb` shows nothing new with the box on laptop USB-A. **This is expected**: the box's micro-USB is DC power input only (section 2), so there is no USB data function.
- Laptop USB-A ports may not supply the ~2 A the box expects ([community/unverified] power-bank thread above). Use the original power supply.
- `adb` is installed at `/usr/bin/adb` (android-tools 37.0.1, Fedora 44). `adb devices` is empty, which is consistent with having no USB data link.
- Laptop Wi-Fi is on 192.168.1.0/24. A scan found no host with TCP 5555 open. Either the box is not on that Wi-Fi, or Developer options / USB debugging is off, or the operator firmware disables network ADB.
- Ethernet port `enp0s31f6` is free. Plan: connect a cable directly to the box and use NetworkManager shared mode.

## Practical next steps to connect via ADB

1. **Power the box from its own adapter**, not from the laptop.
2. **Connect HDMI to a TV or monitor.** You need the screen to enable Developer options and accept the ADB RSA prompt.
3. On the box, go to Settings > Device Preferences > About:
   - Note the **Android version** and **build**.
   - Click **Build** about 7 times.
   - If "You are now a developer" never appears, the operator has locked it. Stop there and ask du or the company for a dev or engineering build.
4. Go to Developer options and enable **USB debugging** (on Android 13+, also enable **Wireless debugging** if it is listed).
5. Network path A, direct cable:
   ```sh
   nmcli con add type ethernet ifname enp0s31f6 con-name box-share ipv4.method shared
   nmcli con up box-share
   # box gets 10.42.0.x via NM's dnsmasq; find it:
   ip neigh show dev enp0s31f6
   nmap -p 5555 --open 10.42.0.0/24
   adb connect 10.42.0.X:5555
   ```
   Alternatively, read the box's IP under Settings > Network & Internet. Fedora firewalld puts shared connections in the `nm-shared` zone. Outbound `adb connect` from the laptop is not blocked by that.
6. Network path B, Wi-Fi: join the box to the same Wi-Fi as the laptop, read its IP in Settings, then run `adb connect <ip>:5555`.
7. Android 13+ only: Wireless debugging > "Pair device with pairing code" gives a pairing port and a separate connect port. Run `adb pair <ip>:<pairport>`, then `adb connect <ip>:<port>`.
8. Accept the "Allow USB debugging?" prompt on the TV and tick "Always allow".
9. Verify the connection:
   ```sh
   adb devices
   adb shell getprop ro.build.fingerprint
   ```
10. If port 5555 stays closed after USB debugging is on, the firmware does not expose network ADB. The remaining options require the operator's cooperation: an engineering build, or a USB-data adapter (the datasheet's "optional 2.0 Type A adapter" is undocumented).

Note: the operator UI may complain without du's network, but Settings and ADB do not depend on it. **[unverified]**
