<h1 align="center">ScanTalk</h1>
<h3 align="center">扫描 · 语音 · 输入法</h3>

<p align="center">
  A scanner-aware iFlytek input method for the <strong>VORMOR-X12</strong> reading pen.<br>
  把词典笔扫描取字与讯飞语音输入做进同一个输入法。
</p>

<p align="center">
  <img alt="version" src="https://img.shields.io/badge/version-1.0.0-2F7DF6">
  <img alt="Android" src="https://img.shields.io/badge/tested-Android%208.1-3DDC84">
  <img alt="display" src="https://img.shields.io/badge/display-640%20%C3%97%20180-555">
  <img alt="ABI" src="https://img.shields.io/badge/ABI-armeabi-555">
</p>

<p align="center"><a href="#简体中文">简体中文</a> · <a href="#english">English</a></p>

> **Unofficial project.** Not affiliated with iFlytek, Dosmono, VORMOR or the
> original scanner app. See [NOTICE.md](NOTICE.md) before publishing or
> redistributing anything built from this repository.

> **Version naming note:** the development iteration labels `v1.2.0`–`v1.4.0`
> in the verification table and in `docs/DEVICE_TEST_NOTES.md` predate the
> project rename. The release described here is **ScanTalk 1.0.0**.
> 本文档验证记录里的 `v1.2.0`–`v1.4.0` 是更名前内部迭代的版本标签；当前发布
> 版本是 **ScanTalk 1.0.0**。

## Screenshots · 截图

All screenshots are real captures from a VORMOR-X12 at 640×180 (Android 8.1),
taken while validating v1.0.0. UI text is Chinese.

**Setup / 设置页** — black iFlytek-style surface, larger type, a one-line
status, and a three-line quick guide.

![Setup screen](docs/screenshots/setup-v1.0.0.png)

**Scan / 扫描页** — big result text, `开始 / 退格 / 清空 / 插入`, and no
more camera/diagnostics controls on this screen.

![Scan screen](docs/screenshots/scan-v1.0.0.png)

**Editing / 编辑** — after scanning stops, tapping the result opens the IME.
The top ~36 px becomes the editor and the scan controls are hidden while the
keyboard is visible.

![Edit mode](docs/screenshots/edit-mode-v1.0.0.png)

**Input test / 输入测试** — a tiny built-in field for checking text hand-off.

![Input test](docs/screenshots/input-test-v1.0.0.png)

## Architecture · 架构

```mermaid
flowchart LR
    KB["iFlytek wear keyboard<br/>original FlyIME resources"] --> MENU["Keyboard switcher menu"]
    MENU -->|"扫描输入 / Scan input"| SCAN["ScanActivity<br/>scan · edit · insert"]
    SCAN -->|"NV21 preview · camera 1 · 128×128"| JXW["JXW / Dosmono OCR service<br/>(system app)"]
    JXW -->|"OcrCallback.onResult"| SCAN
    SCAN -->|"pending text"| IME["ScanFlyIME<br/>InputMethodService"]
    IME -->|"InputConnection.commitText"| FIELD["Focused text field"]
    MENU -->|"语音输入 / Voice input"| VOICE["Original iFlytek speech engine"]
    VOICE --> IME
```

## 简体中文

### 项目简介

**ScanTalk** 是一个针对 **VORMOR-X12 点读笔**（Android 8.1，640×180，
armeabi）做的输入法改造项目。它把词典笔的扫描取字/结果编辑接到讯飞输入法
手表版的键盘和语音能力上，并把扫描入口放进键盘切换菜单。

这不是官方项目，不是通用 Android 输入法，也没有重写讯飞语音引擎或 OCR
引擎。扫描控制协议来自 `词典笔AI_v54.apk`，键盘、词典、语音引擎和原生库
来自 `xfsrfsbb_42993.apk`。

### 功能

- **扫描取字**：键盘左下角切换键 →「扫描输入」打开扫描页；默认使用镜头 01
  （camera id 1，前置 128×128），接入系统里的 JXW / `com.dosmono.sdk1`
  OCR 服务。
- **扫描结果可编辑**：停止约 2.5 秒后点文字可唤出输入法键盘，顶部约 36 px
  成为编辑区；扫描中隐藏的标题、状态和按钮会在收起键盘后恢复。支持键盘退格、
  独立「退格」按钮、「清空」和「插入」。
- **手电筒关闭**：停止扫描时无条件 `torch(false)`；`SPOCREngineStop()` 异常、
  扫描服务断开、Activity 退出释放相机前都会关闭。v1.0.0 新增空闲自动结束：
  有文字后约 **2.2 秒**没有新的识别文字，或开始后 **5 秒**完全没有文字，
  会自动停引擎、关灯并进入可整理/编辑状态。
- **镜头与诊断**：设置页有「镜头设置」「扫描诊断」。默认镜头 01，可切镜头 00；
  诊断包含版本、设备、分辨率/密度、输入法状态、权限、扫描服务、JXW 版本、
  镜头列表和上次扫描摘要，可复制。
- **简化设置页**：主界面只保留一行状态和三句使用方法；设备/服务/屏幕等
  信息全部收进「扫描诊断」。黑底白字 + 蓝色主按钮，字体和按钮整体放大。
- **讯飞语音**：沿用原 APK 的语音输入面板与引擎，入口仍在键盘切换菜单中。
- **去掉多余快捷键**：恢复讯飞原版输入条，移除了此前加在输入条右侧的“扫描/语音”
  小按钮；左侧切换键菜单里的「扫描输入」「语音输入」仍保留。
- **640×180 横屏适配**：键盘面板 640×144 px，顶部留 36 px 给应用；设置页、
  扫描页、输入测试页均按真实 density 0.625 绘制。

### 已验证设备

| 项目 | 值 |
| --- | --- |
| 型号 | VORMOR-X12 (`VORMOR_X12`) |
| 系统 | Android 8.1.0 / API 27 |
| 屏幕 | 640×180 px，物理 160 dpi，系统 density 覆盖为 100 → 0.625 |
| ABI | `armeabi-v7a, armeabi`（APK 仅含 `armeabi`） |
| 扫描后端 | `com.dosmono.sdk1` / JXW `20230904.14`；本机没有 `com.spen` |
| 相机 | `镜头 00` = id 0 后置 176×144；`镜头 01` = id 1 前置 128×128（默认） |

### 构建

需要自行准备（仓库不包含第三方 SDK、原始 APK 或私人签名密钥）：

- Windows + PowerShell 5.1（已验证）；JDK 25（已验证，脚本用
  `javac --release 8`）；
- Android SDK Platform 35 的 `android.jar`；build-tools 35.0.0
  （d8、zipalign、apksigner、aapt、dexdump）；
- apktool 3.0.3；jadx 1.5.3 all-in-one jar（只使用其中的 baksmali）；
- 一个你合法持有的兼容讯飞输入法手表版 APK，开发时使用的是
  `xfsrfsbb_42993.apk`。本项目不是针对任意讯飞版本设计的，换版本可能需要
  重新调整资源 ID。

默认把依赖放在以下位置（均已被 `.gitignore` 忽略）：

```text
sdk/platforms/android.jar                         # 或 android-35/android.jar
sdk/build-tools/35.0.0/
jadx/lib/jadx-1.5.3-all.jar
tools/apktool_3.0.3.jar
input/xfsrfsbb_42993.apk
```

然后构建：

```powershell
# Windows PowerShell 5.1
powershell -NoProfile -ExecutionPolicy Bypass -File .\tools\prepare.ps1 `
  -InputApk .\input\xfsrfsbb_42993.apk
powershell -NoProfile -ExecutionPolicy Bypass -File .\tools\build.ps1 -Version v1.0.0
```

也可以用参数传入路径：`prepare.ps1 -ApktoolJar ...`，
`build.ps1 -Sdk ... -JadxJar ... -ApktoolJar ...`。构建输出是
`dist/ScanTalk-v1.0.0.apk`。`build.ps1` 在缺少密钥时会自动生成一个本地
调试用 P12 密钥（位于 `keystore/`，不提交）；请勿把它用于正式发布，可用
`-Keystore`、`-StorePass`、`-KeyAlias` 指定自己的密钥。

脚本会执行完整 `apktool b -f` 重编资源，并把项目 `app-src` 编译、d8 转 dex、
合并到原 APK 的 classes.dex；详细过程见 `tools/`。`tools/make_icon.py` 和
`tools/grab-scrcpy.ps1` 是可选开发辅助脚本。

### 安装与使用

```powershell
adb install -r .\dist\ScanTalk-v1.0.0.apk
```

1. 桌面打开「ScanTalk」→ 启用并选择输入法 → 授予麦克风/相机权限。
2. 首次运行会出现原讯飞的隐私/网络和存储提示，按原版逻辑确认即可。
3. 在输入框调出键盘 → 点左下角切换键 →「扫描输入」或「语音输入」。
4. 扫描页点「开始」（或用笔侧键），沿文字滑动；停止后约 2.5 秒可点文字修改，
   或点「退格」删字；「清空」重新取字；点「插入」发送到刚才的输入框。
5. 设置页的「镜头设置」「扫描诊断」「输入测试」可以分别调整默认镜头、查看
   环境/上次扫描摘要、打开内置测试输入框。

### 验证情况

详细日志、命令与原始记录见 [`docs/DEVICE_TEST_NOTES.md`](docs/DEVICE_TEST_NOTES.md)
和 [`docs/VERIFICATION.txt`](docs/VERIFICATION.txt)。

本文档对应的已验证构建为 `1.0.0` / versionCode `10006`，APK SHA-256：
`3856824AA49FFD8589241FE1C45A699115BA86D669D717609E67C69957A89332`。

| 检查 | 结果 |
| --- | --- |
| 构建、v1/v2/v3 签名、zipalign | 通过；最终 dex 2437 类 / 19807 method ids |
| `adb install -r` / 版本 | 通过：`1.0.0` / versionCode `10006` |
| JXW 服务 / 相机 / 引擎启动 | 通过：`Camera.open(1)`、128×128、`SPOCREngineStart` |
| OCR → 扫描页 →「插入」→ 输入法 | 通过：v1.2.0 用合成 NV21 帧识别“词典笔”并提交；真机扫描由测试者确认可用 |
| 镜头 00 / 01 切换 | 通过：`Camera.open(0)` 176×144 与 `Camera.open(1)` 128×128 |
| 编辑 / 键盘退格 /「退格」/清空 / 插入 | 通过：v1.3.0 真机回归（`abc → ab → a → acd`，最终输入框为 `acd`） |
| 手电筒关闭（手动停止） | v1.3.0 日志与 HAL flash-mode=off 通过；v1.0.0 自动停止路径仍为 off |
| 空闲自动停止 | v1.0.0 空帧分支通过：约 5.1 秒后自动停止、熄灯，2.5 秒后可编辑 |
| 有真实文字时的 2.2 秒自动停止 | **未用真实纸面文字复测** |
| 讯飞语音实际说话识别 / SPEN | 未测试（见下） |

**已知限制**

- 仅针对 VORMOR-X12 / Android 8.1 / 640×180 做过真机验证；不承诺其它设备。
- 仅 `armeabi`；需要设备已有 `com.dosmono.sdk1` 或 `com.spen` 扫描服务。
  SPEN 代码路径存在于源码中，但本机没有 SPEN，未验证。
- 自动结束基于“识别文字是否继续变化”，不是加速度/接近传感器；有文字时约
  2.2 秒无新文字才结束，若识别仍在持续变化则不会提前结束。
- 手电筒通过 camera HAL 的 `flash-mode=off` 日志确认，没有用肉眼观察灯珠；
  如果真实纸面上仍不熄灭，请抓取 `adb logcat -s ScanActivity`。
- 讯飞语音使用原 APK 的 appid/授权/在线服务；改了包名并重签后能否继续使用
  取决于讯飞服务端，未用真实说话复测。
- 摄像头被原扫描/搜题应用占用时，普通 APK 可能无法强制结束它；请手动关闭
  原应用。UI 仅中文；640×180 上编辑时键盘只留约 36 px 的编辑区。

### 仓库结构

```text
.
├── app-src/                  新增 Java 代码（ScanFlyIME, ScanActivity, SetupActivity 等）
├── app-src-stub/             仅编译用的 FlyIME / AutoSize 空壳（不进成品 dex）
├── overlay/                  相对原讯飞 APK 的 manifest 与资源覆盖层
├── tools/                    prepare.ps1, build.ps1, make_icon.py, grab-scrcpy.ps1
├── docs/
│   ├── screenshots/          README 使用的 v1.0.0 真机截图
│   ├── SCREENSHOTS.md        截图来源与说明
│   ├── DEVICE_TEST_NOTES.md  真机日志、命令、未验证项（中文）
│   └── VERIFICATION.txt      最终 APK 的静态与真机校验快照（中文）
├── CHANGELOG.md
├── NOTICE.md                 第三方权利、使用限制与免责声明
└── README.md
```

### 版权与免责声明

这不是讯飞、Dosmono、VORMOR 或原扫描 App 的官方项目。仓库不包含原始 APK、
可直接安装的 APK、私有签名密钥或第三方 SDK 二进制；讯飞输入法、JXW 服务、
词典笔 App 及其商标/代码归各自权利人所有。请只在你拥有或获授权的设备上
使用，并遵守适用法律和第三方条款。完整声明见 [NOTICE.md](NOTICE.md)。

## English

### What is this?

**ScanTalk** is a modified iFlytek watch input method for the
**VORMOR-X12 reading pen** (Android 8.1, 640×180, armeabi). It connects a
dictionary-pen scanner and an editable result screen to the original iFlytek
keyboard/speech stack. It is not an official product, a general-purpose
Android IME, or a rewrite of the speech/OCR engines.

The scanner control protocol is derived from `词典笔AI_v54.apk`; the keyboard,
dictionary, speech engine and native libraries are retained from
`xfsrfsbb_42993.apk` (iFlytek Input Method for wearables).

### Features

- **Scan input from the keyboard**: keyboard switcher (bottom-left) → **扫描输入**.
  The default lens is 01 (camera id 1, front-facing, 128×128), using the system
  JXW / `com.dosmono.sdk1` OCR service.
- **Editable scan results**: after stopping, wait ~2.5 s, then tap the text to
  open the IME. The top ~36 px becomes an editor; title/status/buttons hide
  while the keyboard is up and return when it closes. Keyboard backspace, a
  dedicated **退格** button, **清空** and **插入** are available.
- **Flashlight**: stopping always forces `torch(false)`, including when
  `SPOCREngineStop()` fails, the service disconnects, or the Activity releases
  the camera. v1.0.0 adds idle finish: after text exists, ~**2.2 s** without
  new OCR text; or **5 s** with no text at all → stop the engine and torch off,
  then unlock editing. Manual stop and key-release paths remain.
- **Lens and diagnostics**: setup has **镜头设置** and **扫描诊断**. Default is
  lens 01; lens 00 is selectable. Diagnostics reports version, device, display
  and density, IME state, permissions, scanner service, JXW version, camera
  list and the last scan summary, with a copy button.
- **Simplified setup**: one status line and a three-line usage guide. Device,
  screen and service details live only in diagnostics. Black surfaces, white
  type and a blue primary button, with larger fonts.
- **iFlytek voice**: original speech panel and engine, still reached through the
  keyboard switcher menu.
- **Shortcut cleanup**: the original iFlytek input bar is restored; the extra
  Scan/Voice buttons added to its right side were removed. The **扫描输入** and
  **语音输入** entries in the bottom-left keyboard menu remain.
- **640×180 landscape UI**: IME panel is 640×144 px, leaving 36 px for the app;
  setup, scanner and input-test screens use the real 0.625 density.

### Tested device

| Item | Value |
| --- | --- |
| Model | VORMOR-X12 (`VORMOR_X12`) |
| OS | Android 8.1.0 / API 27 |
| Display | 640×180 px, 160 dpi physical, system density override 100 → 0.625 |
| ABI | `armeabi-v7a, armeabi` (APK is `armeabi` only) |
| Scanner backend | `com.dosmono.sdk1` / JXW `20230904.14`; no `com.spen` on this unit |
| Cameras | Lens 00 = id 0 back 176×144; Lens 01 = id 1 front 128×128 (default) |

### Build

Bring your own copies of the following; none are bundled here:

- Windows + PowerShell 5.1 (tested), JDK 25 (tested; scripts use
  `javac --release 8`);
- Android SDK Platform 35 (`android.jar`), build-tools 35.0.0
  (d8, zipalign, apksigner, aapt, dexdump);
- apktool 3.0.3; jadx 1.5.3 all-in-one jar (used only for baksmali);
- a legally obtained, compatible iFlytek wearable input-method APK. Development
  used `xfsrfsbb_42993.apk`; the overlay is tied to that base, so another
  version may need resource-ID adjustments.

By default the scripts look for (all git-ignored):

```text
sdk/platforms/android.jar                         # or android-35/android.jar
sdk/build-tools/35.0.0/
jadx/lib/jadx-1.5.3-all.jar
tools/apktool_3.0.3.jar
input/xfsrfsbb_42993.apk
```

Build:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\tools\prepare.ps1 `
  -InputApk .\input\xfsrfsbb_42993.apk
powershell -NoProfile -ExecutionPolicy Bypass -File .\tools\build.ps1 -Version v1.0.0
```

You can also pass paths explicitly: `prepare.ps1 -ApktoolJar ...` and
`build.ps1 -Sdk ... -JadxJar ... -ApktoolJar ...`. The output is
`dist/ScanTalk-v1.0.0.apk`. If no keystore exists, `build.ps1` generates a
local debug P12 under `keystore/` (ignored); do not use that for a production
release. Pass `-Keystore`, `-StorePass`, `-KeyAlias` to use your own.

The build fully rebuilds resources with `apktool b -f`, compiles `app-src`,
converts it with d8 and merges the dex into the base APK. `tools/make_icon.py`
and `tools/grab-scrcpy.ps1` are optional development helpers.

### Install and use

```powershell
adb install -r .\dist\ScanTalk-v1.0.0.apk
```

1. Open **ScanTalk** from the launcher, enable it and select it; grant
   microphone and camera permissions.
2. The original iFlytek privacy/network/storage confirmation dialogs may appear
   on first run; answer them as in the original app.
3. In a text field, open the keyboard → bottom-left switcher → **扫描输入** or
   **语音输入**.
4. Scanner page: tap **开始** (or use the pen's side key) and slide over text.
   After stopping wait ~2.5 s, then edit by tapping the text or use **退格**,
   **清空**; **插入** commits the text to the focused field.
5. Setup buttons **镜头设置**, **扫描诊断** and **输入测试** are still present.

### Verification

Full logs, commands and notes are in
[`docs/DEVICE_TEST_NOTES.md`](docs/DEVICE_TEST_NOTES.md) and
[`docs/VERIFICATION.txt`](docs/VERIFICATION.txt) (Chinese).

The documented verified build is `1.0.0` / versionCode `10006`; APK
SHA-256: `3856824AA49FFD8589241FE1C45A699115BA86D669D717609E67C69957A89332`.

| Check | Result |
| --- | --- |
| Build, v1/v2/v3 signatures, zipalign | Passed; final dex 2437 classes / 19807 method ids |
| `adb install -r` / build ID | Passed: `1.0.0` / versionCode `10006` |
| JXW service / camera / engine | Passed: `Camera.open(1)`, 128×128, `SPOCREngineStart` |
| OCR → scan page → Insert → IME | Passed in v1.2.0 with a synthetic NV21 frame (“词典笔”); live scanning confirmed by the tester |
| Lens 00 / 01 switching | Passed: `Camera.open(0)` 176×144 and `Camera.open(1)` 128×128 |
| Edit / keyboard backspace / Backspace / Clear / Insert | Passed on device in v1.3.0 (`abc → ab → a → acd`; input field ended as `acd`) |
| Torch off on manual stop | v1.3.0 logs and HAL `flash-mode=off`; v1.0.0 auto-stop path also off |
| Idle auto-stop | Passed for the no-text path in v1.0.0: stops and turns the torch off after ~5.1 s; editable ~2.5 s later |
| 2.2 s text-idle auto-stop with printed text | **Not re-tested with real paper text** |
| iFlytek speech recognition / SPEN path | Not tested (see below) |

**Known limitations**

- Only VORMOR-X12 / Android 8.1 / 640×180 has been tested. No support claim is
  made for other devices.
- `armeabi` only. It requires an existing `com.dosmono.sdk1` or `com.spen`
  scanner service. SPEN code exists but was not available on this unit.
- Auto-finish is based on OCR text activity, not acceleration or proximity.
  With text present it waits ~2.2 s for a new distinct result; continuous text
  changes keep the scan alive.
- Torch-off was checked through camera HAL `flash-mode=off` logs; the LED was
  not visually inspected. If it stays on with real paper, capture
  `adb logcat -s ScanActivity`.
- iFlytek voice uses the original appid/authorization/online service. Whether
  it survives a package rename and re-signing depends on the iFlytek service;
  real spoken recognition was not re-tested.
- A scanner/tutor app holding the camera may prevent a normal APK from
  stopping it; close that app manually. UI is Chinese only. On a 640×180
  display, editing gets only the top ~36 px while the keyboard is open.
- The v1.0.0 idle-trigger branch after real printed text (2.2 s) is implemented
  and static-checked but only the empty/no-text branch was measured on device.

### Repository layout

```text
.
├── app-src/                  New Java code (ScanFlyIME, ScanActivity, SetupActivity, …)
├── app-src-stub/             Compile-time FlyIME / AutoSize stubs (not in final dex)
├── overlay/                  Manifest and resource overrides for the base iFlytek APK
├── tools/                    prepare.ps1, build.ps1, make_icon.py, grab-scrcpy.ps1
├── docs/
│   ├── screenshots/          Real v1.0.0 device captures used in this README
│   ├── SCREENSHOTS.md        Capture provenance and file map
│   ├── DEVICE_TEST_NOTES.md  Device logs, commands, open items (Chinese)
│   └── VERIFICATION.txt      Static + device verification snapshot (Chinese)
├── CHANGELOG.md
├── NOTICE.md                 Third-party rights, usage restrictions, disclaimer
└── README.md
```

### Rights and disclaimer

This is not an official iFlytek, Dosmono, VORMOR or original scanner-app
project. The repository does not contain an original APK, an installable built
APK, private signing keys or third-party SDK binaries. iFlytek Input Method,
the JXW service, the dictionary-pen app and their trademarks/code remain the
property of their respective owners. Use it only on hardware you own or are
authorized to modify, and comply with applicable law and third-party terms.
See [NOTICE.md](NOTICE.md) for the full notice.
