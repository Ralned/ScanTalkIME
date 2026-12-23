# Changelog

## ScanTalk 1.0.0 — 2026-12-23

- Project and app renamed from ScanVoiceIME / 笔扫语音输入法 to **ScanTalk**.
  The Android label, setup title and brand strings are now `ScanTalk`.
- Version reset to `1.0.0` (versionName), with versionCode `10006` kept above
  the previous build so `adb install -r` still upgrades without uninstalling.
- Package name remains `com.huixia.scanime`; shared preferences, camera choice
  and IME enable/selection state are preserved.
- Includes the full feature set of the last pre-release iteration (formerly
  labelled v1.4.0): idle auto-stop and torch-off, editable results, dark
  iFlytek-style UI, larger fonts, simplified setup page, diagnostics, and no
  Scan/Voice shortcuts in the keyboard input bar.

## Pre-release history (before the ScanTalk rename)

These are internal iteration labels; the first public release is ScanTalk 1.0.0.

### 1.4.0 — 2026-12-23

- Auto-finish the scan after OCR text has been unchanged for ~2.2 s, or after
  5 s with no text; stop the JXW engine and force the torch off.
- Handle the legacy key code 141 stop key and keep manual stop / key-release
  paths.
- Dark iFlytek-style UI on the setup, scan and input-test screens; larger
  fonts and simplified instructions.
- Move device / screen / service / lens details to **Scan diagnostics**.
- Remove the extra Scan/Voice shortcuts from the keyboard header (original
  iFlytek header restored); keep the scanner entry in the keyboard menu.

### 1.3.0 — 2026-12-23

- Force the torch off when stopping, including engine-stop errors and
  disconnected services; re-apply flash-off and turn it off before camera
  release.
- Make the OCR result an editable field: tap to open the IME, keyboard
  backspace, a dedicated **Backspace** button, Clear and Insert.
- Move **Lens settings** and **Scan diagnostics** from the scan screen to the
  setup app; default to lens 01 (camera id 1); add one-time camera schema
  migration.
- Save a summary of the last scan for diagnostics.

### 1.2.0 — 2026-12-22

- Real-device fixes for VORMOR-X12 / Android 8.1 / 640×180.
- Use the front 128×128 camera (id 1) by default.
- Full-width 640 px keyboard panel, correct AutoSize handling for the setup
  and scan screens, all layout variants patched.
- Add the scanner entry to the keyboard switcher menu, filter Unicode blank
  OCR callbacks, and make pending-text hand-off survive IME rebinds.
- Add an input test screen; remove the temporary debug injection hooks.

### 1.1.0 / initial prototype (pre-release) — 2026-12-21/22

- Initial integration of the scanner screen with the iFlytek watch IME.
- First landscape UI passes and keyboard menu entry.
