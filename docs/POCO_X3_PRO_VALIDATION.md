# POCO X3 Pro (Android 12 / MIUI) Physical-Device Validation Guide

> **Honest status:** None of the physical-device checks below have been executed in CI/sandbox (no hardware, no `adb`, no emulator/KVM available). Run every step on a real unrooted **POCO X3 Pro (Android 12 / MIUI, 8 GB RAM)** before approving production release.

---

## 1. Debug vs. Release Package Identity (READ FIRST)

| Build | Package Name | App Label | Signing | Upgrade Behavior |
|---|---|---|---|---|
| **CI Debug APK** (`OpenPhoneUse-debug.apk`) | `com.phoneuse.skydive` | `OpenPhoneUse Dev` | CI runner Android debug key (APK Signature Scheme v2) | **Installs side-by-side** with `com.phoneuse`. Does **not** upgrade or share data with release. |
| **Release APK** (signed externally) | `com.phoneuse` | `OpenPhoneUse` | Maintainer release keystore (`RELEASE_*` / `~/.openphoneuse/keystore.properties`) | Upgrades existing `com.phoneuse` in place while preserving data, **only** when signed with the same release key. |

**Never** attempt to overwrite `com.phoneuse` with a debug-signed APK or an APK signed with a different key.

---

## 2. Download, Integrity & Signing Verification

```bash
# After downloading and unzipping the OpenPhoneUse-debug-apk artifact from GitHub Actions:
sha256sum -c OpenPhoneUse-debug.apk.sha256
cat apk-metadata.txt
apksigner verify --verbose --print-certs OpenPhoneUse-debug.apk
```

Confirm:
- `sha256sum -c` reports `OK`.
- `package: name='com.phoneuse.skydive'` (`versionCode='14'`, `versionName='1.0.0-beta.1'`).
- `Verified using v2 scheme (APK Signature Scheme v2): true`.

---

## 3. Install & Verify Side-by-Side Coexistence

```bash
adb devices -l
adb shell getprop ro.product.model
adb shell getprop ro.build.version.release
adb shell getprop ro.miui.ui.version.name
adb install -r OpenPhoneUse-debug.apk
# Confirm both packages remain distinct if release is already installed:
adb shell pm list packages com.phoneuse
```

*(If updating from a debug APK built on a different machine/CI runner, run `adb uninstall com.phoneuse.skydive` first — data in the debug app will be wiped, `com.phoneuse` is unaffected.)*

---

## 4. Cold/Warm Startup & Memory/CPU Baseline

```bash
# Cold start timing (run 3 times after force-stop):
adb shell am force-stop com.phoneuse.skydive
adb shell am start -W -n com.phoneuse.skydive/com.phoneuse.ui.MainActivity

# Memory footprint (idle, during active agent loop, after 20+ screenshots):
adb shell dumpsys meminfo com.phoneuse.skydive

# CPU & frame/jank check:
adb shell dumpsys gfxinfo com.phoneuse.skydive reset
# ...interact for 60s...
adb shell dumpsys gfxinfo com.phoneuse.skydive

# Battery stats after 15 min idle + 5 min active automation:
adb shell dumpsys batterystats --charged com.phoneuse.skydive
```

Record: `TotalTime`, `TOTAL PSS`, `Native Heap`, `Graphics`/`GL mtrack` (verify no unbounded growth across screenshots), and janky frame percentage.

---

## 5. Android 12 / MIUI Persistence & Recovery Checklist

Note: Android/MIUI restrictions are strictly **user-controlled**; the app guides the user and cannot bypass them.

- [ ] **Accessibility activation:** Settings → Additional settings → Accessibility → Downloaded apps → `OpenPhoneUse Dev` → Allow.
  - Check via: `adb shell settings get secure enabled_accessibility_services`
- [ ] **MIUI Autostart:** App info → Autostart → ON.
- [ ] **MIUI Battery saver:** App info → Battery saver → **No restrictions**.
- [ ] **Lock in Recents:** Swipe up to Recents → long-press `OpenPhoneUse Dev` → Lock icon.
- [ ] **Service recovery:** Toggle Accessibility OFF then ON rapidly; verify overlay windows recover without `BadTokenException` or stale-service crashes.
- [ ] **Process recreation / background survival:** Press Home, open heavy apps (Camera, Chrome, Telegram), wait 10 minutes, return to app — verify Accessibility remains connected or Permissions screen accurately prompts re-enable.
- [ ] **Rapid app switching:** Switch rapidly between 5+ apps while capturing screenshots; check Logcat for crashes/ANRs/node recycling exceptions:
  ```bash
  adb logcat -c
  adb logcat -v time AndroidRuntime:E PhoneUse:V *:S
  ```
- [ ] **Overlay & handoff:** Verify floating bar respects system bars, keyboard IME, and touch pass-through without getting stuck blocking touches.
- [ ] **Screenshot & bitmap ownership (API 31/32):** Run 30 consecutive Skydive/agent captures on Android 12 and confirm `dumpsys meminfo` native/graphics heap stays flat and no `OutOfMemoryError` or `recycled bitmap` crash occurs.

---

## 6. Persian Localization (`fa`) Visual Checklist

- [ ] Switch device language to **Persian (فارسی)** and relaunch app.
- [ ] Verify **RTL mirroring**, alignment, and no clipped/overlapping text on Home, Chat, Model Sheet, Permissions, Settings (all subpages), Routines (AI draft + manual + templates), Connectors, MCP, Usage, Memory, and Skydive/Live sheets.
- [ ] Verify **Persian digits & dates** in chat timestamps, calendar event cards, usage day labels, token counts, step counters, and countdowns.
- [ ] Verify **mixed Persian/English & URLs** (`https://...`, `OpenPhoneUse`, `ChatGPT`, `chatgpt.com/settings/usage`, `com.phoneuse`, model IDs) do not scramble word order or bidi punctuation.
- [ ] Verify **TalkBack / accessibility descriptions** read naturally in Persian (`↑`/`↓` panel move controls, Send, Clear search, Back, etc.).
- [ ] Verify **voice input/TTS** behavior and graceful fallback when Persian voice pack is unavailable.

---

## 7. Security & API Error Verification Checklist

- [ ] Send test SMS/notifications containing:
  - `کد تایید شما: ۱۲۳۴۵۶، تا ۲ دقیقه معتبر است` → code masked `●●●●●●`, trailing comma does not leak OTP.
  - `رمز‌پویا: ۷۴۸۲۹۱ مبلغ ۱٬۲۳۴٬۵۶۷ ریال مانده ۵۰۰،۰۰۰ تومان` → OTP masked, formatted prices preserved.
  - `كد تاييد: ١٢٣٤٥٦` (Arabic keyboard letters + digits) → masked.
- [ ] Attempt to save in Memory:
  - Valid card number in Persian/mixed digits, valid Iranian Shaba (`IR82...`), valid Iranian National ID (`۰۰۸۴۵۷۵۹۴۸`), `sk-...` API key, `Bearer ...` token → **refused**.
  - Crypto mention (`رمز‌ارز`), invalid National ID placeholder (`1111111111`), invalid Shaba tracking code (`IR00...`) → **allowed**.
- [ ] Verify API error handling against OpenAI-compatible server:
  - `401` invalid key / `403` forbidden → stops immediately (no infinite retry), never displays the API key.
  - `404` wrong model or missing `/v1` → clear hint, stops immediately.
  - `429` with `Retry-After` → honors backoff within retry cap.
  - HTML error page from `listModels()` → clean `BAD_RESPONSE` error.
  - Mid-stream SSE error (`invalid_api_key` / `context_length_exceeded`) → non-retryable, redacted.

---

## 8. Reproducible Release Build (Maintainer Only)

No signing credentials exist in this repository or CI. On the maintainer's secure machine:

```bash
# Option A: ~/.openphoneuse/keystore.properties with storeFile, storePassword, keyAlias, keyPassword
# Option B: export RELEASE_STORE_FILE, RELEASE_STORE_PASSWORD, RELEASE_KEY_ALIAS, RELEASE_KEY_PASSWORD
./gradlew testDebugUnitTest lintDebug lintRelease assembleRelease --console=plain
sha256sum app/build/outputs/apk/release/app-release.apk
apksigner verify --verbose --print-certs app/build/outputs/apk/release/app-release.apk
```

Confirm the certificate SHA-256 matches the previously released `com.phoneuse` signing key before distributing as an upgrade.
