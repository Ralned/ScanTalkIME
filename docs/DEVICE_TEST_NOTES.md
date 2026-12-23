# 真机调试记录（VORMOR-X12）

> 仓库说明：本文是原始开发工作区的真机调试记录，文中的 `docs/01…`、`docs/06…`、
> `v13-…`、`v14-…` 等路径指开发工作区文件，并非全部收入本 GitHub 仓库；本仓库
> 当前只在 `docs/screenshots/` 保留 main README 使用的四张 v1.0.0 截图。原始
> 日志与验证结论仍按原文保留。
> 版本说明：文中的 v1.2.0–v1.4.0 为更名前内部迭代标签；ScanTalk 1.0.0 将版本重置为 1.0.0（versionCode 10006），功能等同内部 v1.4.0，并包含 2026-12-23 的改名与版本回归。


日期：2026-12-22。设备由用户通过 USB/ADB 连接。

## 设备实测信息

| 项目 | 实测值 |
|---|---|
| 型号 | VORMOR-X12 |
| Android | 8.1.0 / API 27 |
| CPU ABI | `armeabi-v7a, armeabi` |
| 物理分辨率 | 640 × 180 px |
| 物理 density | 160 |
| 系统 density 覆盖 | 100 → `density=0.625`，约 1024×288 dp |
| 已启用的 IME | `com.iflytek.inputmethod.wear.xiaomi/.FlyIME`、`com.huixia.scanime/.ScanFlyIME`、AOSP PinyinIME |
| 当前 IME（调试时） | `com.huixia.scanime/.ScanFlyIME` |
| 扫描服务 | **`com.dosmono.sdk1`**，系统应用，versionName `20230904.14`，`codePath=/system/app/jxwsdb_ocr_xf_X80_aeetts` |
| `com.spen` | **未安装** |
| `com.jxw.souti` | 已安装，versionName 2.3 |
| 相机 | 2 个。id0 是后置（176×144），id1 是前置（128×128，笔的扫描相机） |

这台设备并不是普通手机比例：640×180、density 0.625，宽高比 3.56:1。旧版 iFlytek 的 160dp 手表 AutoSize 会把界面放大数倍；v1.1.0 的宽高比上限 1.88 又会把键盘挤在中间 211px 宽的区域，在这台机器上都不正确。

## 实际调试过程

1. 用 `adb install -r` 覆盖安装 v1.0.0 → v1.1.0/v1.1.1/v1.2.0，过程均成功。
2. 读取 `wm size`、`wm density`、`dumpsys display`、`dumpsys media.camera`、`dumpsys package com.dosmono.sdk1`、`dumpsys input_method`。
3. 旧版按键入口问题：原讯飞除基础 `layout/` 外，还有 `layout-v22/`、`layout-round-v23/` 的 `keyboard_header.xml`、`layout_launcher_settings.xml`。仅修改基础布局时 Android 8.1 会选择高版本变体，导致新增按钮/菜单项不生效。最终补丁覆盖全部 7 个相关变体，并通过 `aapt dump xmltree` 在成品 APK 中逐一确认。
4. 键盘内容宽高：v1.1.0 在 640×180 下窗口为 640×112，但内容宽只有 211px（1.88×窗口高），看起来像中间一条小键盘。v1.2.0 改为**全宽 640px**；短横屏窗口增高到 144px（顶部 36px 留给应用输入区）。
5. 设置页/扫描页：实现 `CancelAdapt` 并调用 `AutoSize.cancelAdapt`，不再被所有 Activity 的 160dp 全局 AutoSize 放大。设置页在 640×180 上实测两栏、6 个按钮、状态卡全部可见；扫描页、输入测试页也都完整可见。
6. 默认扫描相机：这台设备的 `Camera.open()` 默认选择后置 id0（176×144，预览在测试中全 0）；原词典笔 App 所需的 128×128 相机是前置 id1。v1.2.0 在无保存值时自动选择前置相机 id1，并把选择存入应用私有设置。清空应用数据后实测日志：
   ```
   Camera.open(1) ok on attempt 1
   client camera 128x128
   ```
7. 扫描服务：设备无 `com.spen`，自动回退到 `com.dosmono.sdk1/.ScanOcrService`；实测：
   ```
   JXW bound=true
   JXW 就绪=true
   initOcrSdk : true
   SPOCREngineStart : true
   ```
8. 输入法隐私首启：清空数据后，讯飞原代码会依次弹“讯飞输入法手表版声明”“网络及存储权限申请”两个全屏提示，需点“同意/是”。接受后默认进入原讯飞的“语音输入”面板。键盘左下角切换键 → 菜单第二项为“扫描输入”，点击可打开扫描页。
9. 部分键盘面板（例如手写/9 键）不会显示共享顶栏，所以**扫描入口以键盘菜单里的“扫描输入”为准**；`SetupActivity` 的说明已改为菜单路径。
10. OCR 回调摘要：`onResult len=1 raw=\u0020` 的空格回调曾把提示文字顶掉；v1.2.0 增加 Unicode 空白过滤（`\u0020`、全角空格、零宽字符等）。
11. 扫描文字回写：原实现只有在 `isInputViewShown()` 为真时提交，慢设备上 IME 窗口显示较慢会错过时机。v1.2.0 会始终把扫描文字写入 `ScanStore`，并在 `onStartInputView`/`onWindowShown`/重试中等待窗口可见后提交；成功后清掉暂存。

## OCR 与回写实测

因为调试时笔头前没有文字，无法直接扫出真实纸面内容；为验证“服务—回调—UI—回写”整链路，临时构建里加了一个只用于调试的广播入口，把人工生成的 128×128 NV21 测试帧（黑字“词典笔”白底）通过真实的相机预览回调喂给 JXW 引擎。**这个注入入口和测试帧没有进入最终交付 APK。**

实测结果：

```
I/ScanActivity: onResult len=3 raw=词典笔
I/ScanActivity: commit 3
I/ScanFlyIME: deliverText len=3
I/ScanFlyIME: commitPending call len=3
I/ScanFlyIME: commitPending result=true
```

- 扫描页显示“词典笔”；
- 点“插入”后，回到 `InputTestActivity`，其 EditText 中只显示一次“词典笔”；
- 清空应用数据后首次扫描默认打开相机 1；
- 再次执行上述流程，日志仅出现一次 `commitPending call`/`result=true`，输入测试框中的“词典笔”也只有一份。

## 目前仍需真机人工确认

- 把笔头放在真实纸面文字上方，点“开始”并沿文字滑动，确认真实 OCR 文字（这是唯一未自动验证的环节；相机、服务、引擎、回调、UI、回写均已分项验证）。
- 讯飞语音的实际识别（面板可正常进入，麦克风按钮和权限均存在；没有在无人说话/无声音输入的情况下验证识别结果）。
- 不同键盘模式（手写/9 键/英文）的目视效果；截图见 `docs/`。

## 相关截图

- `docs/01-setup-v1.2.0.png` — 640×180 的设置页
- `docs/02-menu-scan-input.png` — 菜单中的“扫描输入”
- `docs/03-synthetic-ocr-diancibi.png` — 调试注入帧得到“词典笔”
- `docs/04-inputtest-commit.png` — 输入测试框实际收到一次“词典笔”
- `docs/05-scan-ready.png` — 就绪状态的扫描页

---

# v1.3.0（用户确认真实扫描可用后）

用户在设备上确认“扫描功能正常了”，并提出三项新反馈：

1. 扫描结束后手电筒不会自动关闭；
2. 扫描取字无法退格和编辑；
3. 把镜头设置和诊断移到设置 App，默认采用镜头 01。

## 设备重连与最终回归（2026-12-23）

- 设备重新被 ADB 识别（`<device serial>`，VORMOR-X12）。最终 APK 用 `adb install -r` 安装成功，`dumpsys package` 为 `1.3.0-scan` / `10004`。
- 为测目标横屏，测试时临时关闭自动旋转并设 `user_rotation=0`；全部测试结束后已恢复 `accelerometer_rotation=1`、`user_rotation=0`。
- 以下运行时结果均为最终版（APK SHA-256 `0D52AB…9AC572`）的真机实测。

## v1.3.0 代码改动摘要

- 手电筒：停止扫描时无条件关灯、不受 `mTorch` 早退条件影响；`SPOCREngineStop` 用独立 try/catch/finally；500ms 后补关一次；服务断开、`onPause`、释放相机前都关灯并记录 HAL 返回的 flash mode。
- 编辑：扫描结果改为可编辑 `EditText`。停止并整理完成后才可编辑，扫描中/整理中锁定；点文字打开输入法，键盘出现时 `ScanActivity` 自动只保留顶部约 36px 编辑区（`adjustResize`，隐藏标题/状态/按钮），隐藏键盘后恢复。新增“退格”按钮；按钮变为 开始/停止、退格、清空、插入。编辑后的文字成为下一段扫描的基底。
- 设置：扫描页删除“镜头”“诊断”按钮；`SetupActivity` 新增“镜头设置”“扫描诊断”，状态卡显示默认镜头。镜头以两位数字 ID 显示；默认“镜头 01”（ID 1 前置 128×128）；一次性 schema=2 迁移清除旧扫描页选择，之后保存新选择。诊断提供版本、设备、权限、服务、镜头列表及上次扫描摘要，支持复制。
- 构建：`build.ps1` 改用 `jar` 打包类后一次性传入 d8，避免 Windows 命令行长度超限；后续重跑时发现固定文件名 `classes-new.jar` 可能被占用，改为 `classes-new-<guid>.jar` 唯一文件名；`prepare.ps1` 可重建。

## v1.3.0 静态检查（2026-12-23 最终版）

- 最终 APK：`dist/ScanTalk-v1.3.0.apk`
- 大小：13,752,126 字节
- SHA-256：`0D52AB0043AF96D8E53869BA2DD831DC3376E7E3C0ED4E33AAA92C533A9AC572`
- versionCode 10004 / versionName `1.3.0-scan`
- apksigner：v1/v2/v3 通过；证书 SHA-256 与之前相同；zipalign 通过
- dex：2436 类 / 19797 method id；包含修改后的 ScanActivity、SetupActivity、InputTestActivity
- 成品 manifest：ScanActivity `windowSoftInputMode=0x13`（stateAlwaysHidden + adjustResize）
- 7 个 layout/keyboard_header 与 layout_launcher_settings 变体中的扫描/语音入口仍通过 `aapt dump xmltree` 检查

## v1.3.0 真机回归结果

### 设置页、镜头设置、扫描诊断

- 640×180 横屏：设置页略需上下滚动；最终版已把 `镜头设置`、`扫描诊断` 调整到第三行（首屏可见，按钮 bounds `[10,162][151,180]`、`[155,162][296,180]`），点击正常。
- 镜头设置对话框标题“选择默认扫描镜头（默认 镜头01）”；`镜头 01（ID 1，前置） 当前默认` 被勾选。UI 树还列出 `镜头 00（ID 0，后置）`。
- 选择镜头 00 → 设置页状态“默认镜头：镜头 00（ID 0，后置）”；点击“测试扫描取字”，`ScanActivity` 日志 `Camera.open(0) ok` / `client camera 176x144`。
- 再选回镜头 01 → 设置页状态“默认镜头：镜头 01（ID 1，前置）”；再次测试扫描，日志 `Camera.open(1) ok` / `client camera 128x128`。安装/重进后默认仍为镜头 01。
- `扫描诊断` 对话框打开正常，显示 `版本：1.3.0-scan`、`VORMOR VORMOR-X12；Android 8.1.0 / API 27`、`640×180 px，density 0.625`、输入法已启用/已选中、麦克风/相机权限、`扫描服务：检测到 JXW`、`JXW 版本：20230904.14`、`相机数量：2`、默认镜头和镜头列表。
- 诊断框含“上次扫描摘要”（例如时间 12-23 11:36、后端 JXW、镜头 00、相机状态、回调/状态、字数），底部有“关闭”“复制诊断”按钮；再次进入可看到更新后的摘要。

### 手电筒

- 扫描页底部按钮实测为 `开始`、`退格`、`清空`、`插入` 四个；原“镜头”“诊断”已不在扫描页。
- 点开始（镜头 01）后日志：

  ```
  12-23 11:38:40.731 I/ScanActivity: SPOCREngineStart called
  12-23 11:38:40.765 I/ScanActivity: torch torch -> now=torch modes=[off, on, torch]
  ```

- 点停止后日志：

  ```
  12-23 11:38:44.070 I/ScanActivity: SPOCREngineStop called
  12-23 11:38:44.085 I/ScanActivity: torch off -> now=off modes=[off, on, torch]
  12-23 11:38:44.130 I/ScanActivity: torch off -> now=off modes=[off, on, torch]
  12-23 11:38:44.583 I/ScanActivity: torch off -> now=off modes=[off, on, torch]
  ```

- 同时 `dumpsys media.camera` 的 `flash-mode` 已回到 `off`（两路相机均为 off）。**未用肉眼直接观察灯珠**；验证依据是 camera 参数和 HAL dump。

### 文字编辑、退格、插入

本次测试时笔头前没有纸面文字，OCR 仅返回空格（`onResult len=1 raw=\u0020`）；进入“停止后可编辑”状态后，用 ADB 键盘事件验证输入/退格；这是同一个 `EditText` 状态。

1. 空帧扫描停止：11:38:44.070 状态“已停止，正在整理文字…”；11:38:46.577 状态变为“已停止。可点文字修改或「退格」；确认后点「插入」。”。
2. 点扫描页文字区域后：`dumpsys input_method` `mInputShown=true`、`mCurMethodId=com.huixia.scanime/.ScanFlyIME`；UI 树只剩 `android.widget.EditText`，`focused=true`，`bounds="[6,1][634,35]"`（顶部约 36px 的编辑区）；标题、状态、底部按钮在键盘显示时已隐藏。
3. `adb shell input text abc` → UI 树 EditText `text="abc"`；`adb shell input keyevent 67`（退格键）→ `text="ab"`。
4. 按系统返回键隐藏键盘（`mInputShown=false`）→ 标题/状态/底部按钮恢复，EditText 为 `ab`。
5. 点底部“退格”按钮（bounds `[215,152][351,175]`）→ EditText 变 `a`。
6. 再点文字出键盘，输入 `cd` → `acd`；返回键收键盘；点“插入”（bounds `[483,152][633,175]`）→ `ScanFlyIME: deliverText len=3`；`InputTestActivity` 的 EditText 文本正好是 `acd`，日志 `commitPending call len=3`、`commitPending result=true` 各一次。
7. 修改为 `xyz` 后再次“开始/停止”扫描，等待整理完成后文字仍为 `xyz`；点“清空”后恢复为空提示（EditText 显示 hint）。

### 未重复验证的部分

- 没有再次用真实纸面扫出文字并在同一轮中编辑结果（真实 OCR 回调在 v1.2.0 已用合成帧验证；v1.3.0 未改 OCR 引擎/回调协议）。编辑链路用输入法键盘输入的空帧状态验证。
- 没有用肉眼确认灯珠；仅 camera HAL flash-mode=off 和日志。
- 没有复测讯飞语音真实识别与各键盘模式长时间观感。

## v1.3.0 截图

- `docs/06-setup-v1.3.0-landscape.png` — 新设置页（镜头设置/扫描诊断在第三行）
- `docs/07-lens-settings-v1.3.0.png` — 镜头设置对话框（默认镜头 01）
- `docs/08-scan-page-v1.3.0.png` — 扫描页新底部按钮（开始/退格/清空/插入）
- `docs/09-scan-edit-v1.3.0.png` — 键盘编辑时顶部 36px 编辑区显示 `abc`
- `docs/10-scan-after-edit-v1.3.0.png` — 收键盘后显示 `ab` 和恢复的底部按钮
- `docs/11-diagnostics-v1.3.0.png` — 设置页扫描诊断对话框

---

# v1.4.0（抬起笔熄灯 + 讯飞风格 UI + 放大字体）

用户反馈（2026-12-23）：抬起点读笔时手电筒还是不关；将 UI 统一为讯飞输入法黑底样式、精简说明、设备信息只放扫描诊断、放大整体字体、去掉输入框上的“扫/读”快捷键。

## v1.4.0 修改摘要

- **抬笔自动熄灯**：扫描过程中如果 OCR 文字停止变化（或一直没有文字），自动结束引擎并关灯。新增 `mAutoStopWatch`：
  - 本次扫描已出现过非空文字：最后一次**文字内容变化**后约 2.2 秒无新内容；
  - 本次扫描从未出现文字：开始后约 5 秒。
  - 该动作走 `doStopScan(true)`：`SPOCREngineStop()`、`torch(false)`、等待 2.5 秒整理并解锁编辑。
  - 保留原手动“停止”、按侧键松开、F11(code 141) keydown、错误/断连时强制关灯。
  - SDK 的 `onResult(…, finished)` 在空帧时也是 `true`，不是可用的“提笔”信号，因此不拿它作为停止条件，只在日志中记录。
- **黑底讯飞风格**：
  - `SetupActivity`、`ScanActivity`、`InputTestActivity` 使用 #000000 背景、白色主文字、#9E9EA6 次级文字、#2F7DF6 主按钮；
  - 设置页标题 27sp、按钮 15.5sp、说明 15.5sp；扫描页结果 24sp、按钮 16sp、状态 14sp；输入测试编辑框 18sp；
  - 设置页状态只剩 1 行（输入法/权限）；屏幕密度、扫描服务、JXW 版本、镜头列表等只在「扫描诊断」。
  - 使用方法缩为 3 句（键盘切换 → 扫描/语音；扫描；改字后插入）。
- **去掉输入条快捷键**：把之前加进 `keyboard_header.xml` 的扫描/语音小按钮全部移除，`layout`、`layout-v22`、`layout-round-v23` 恢复原讯飞原版；不存在的 `layout-land/keyboard_header.xml` 同时删除。键盘菜单里的「扫描输入」仍保留。
- **构建**：版本升为 `1.4.0-scan` / `10005`，`build.ps1` 默认版本 v1.4.0，jar 使用唯一文件名。

## v1.4.0 真机验证（VORMOR-X12 / 640×180 横屏）

- 安装：`adb install -r dist\ScanTalk-v1.4.0.apk` 成功；`dumpsys package` 为 `1.4.0-scan` / `10005`。
- 设置页：640×180 截图确认黑底白字、字号放大；8 个按钮 4 行全部在首屏可见（标题 27sp，状态一行，说明 3 句）。
- 扫描页：截图确认黑底大字、四按钮与三行提示；UI 树按钮 bounds 约 `开始 [6,151][212,174]`、`退格 [215,150][351,176]`、`清空 [354,150][480,176]`、`插入 [483,150][633,176]`。
- 自动停止（空帧、无文字）实测：
  - 点开始后 OCR 只回调空格，日志 `onResult len=1 raw=\u0020 finished=true`；
  - 约 5.1 秒时：`auto stop: no new OCR text for 5119ms`；
  - 紧接着 `SPOCREngineStop called`、`status: 已自动结束扫描并关闭手电筒，正在整理文字…`；
  - `torch off -> now=off modes=[off, on, torch]`；`dumpsys media.camera` 中 flash-mode 为 off（与 v1.3.0 的停止路径一致）。
  - 等待约 2.5 秒后点文字，`mInputShown=true`，顶部 36px 编辑区正常出现键盘。
- 去掉输入条快捷键后重新进入：
  - 最终 APK 三个 `keyboard_header.xml` 已无“扫描/语音”文本；三个 `layout_launcher_settings.xml` 的“扫描输入”菜单项仍在。
  - 在 InputTestActivity 打开键盘 → 左下角切换 → 扫描输入，实际跳转到 `ScanActivity`。
- 输入测试页：新黑底样式确认，顶部 36px 内标签+编辑框完整显示。

## v1.4.0 仍需真机纸面确认

- 以上自动停止只在空帧（无文字）下验证了 **5 秒无文字** 分支；带文字时的 **2.2 秒无新文字** 分支按同一计时器逻辑实现，但本轮没有在纸面上扫出真实文字并抬笔复测。
- 手电筒仍由 HAL `flash-mode=off` 日志确认，没有肉眼观察灯珠。若真实纸面上仍不熄灭，需要记录最后一次 `onResult` 时间和 `auto stop` 日志（`adb logcat -s ScanActivity`）。
- 未复测讯飞语音真实识别与其它键盘模式。 

## v1.4.0 截图

- `docs/12-setup-v1.4.0.png` — 黑底新设置页
- `docs/13-scan-v1.4.0.png` — 黑底新扫描页
- `docs/14-inputtest-v1.4.0.png` — 输入测试页新样式
- `docs/15-edit-v1.4.0.png` — 自动停止后进入编辑模式

---

# ScanTalk 1.0.0（改名与版本重置）

- 项目名与应用显示名统一为 **ScanTalk**（中文旧名“笔扫语音输入法”不再作为应用名）。
- ersionName=1.0.0，ersionCode=10006（高于旧 10005，保证 db install -r 可升级）；
  包名仍为 com.huixia.scanime，不卸载即可保留已有设置。
- 应用 label（apt dump badging）：pplication-label:'ScanTalk'；设置页标题与竖屏选择按钮文案改为 ScanTalk。
- 最终 APK：dist/ScanTalk-v1.0.0.apk（13,752,045 bytes）；
  SHA-256：3856824AA49FFD8589241FE1C45A699115BA86D669D717609E67C69957A89332。
- db install -r 成功；dumpsys package 为 ersionName=1.0.0 / ersionCode=10006。
- v2/v3 签名与对齐保持通过；dex 2437 类 / 19807 method ids。
- 重新采集 4 张 1.0.0 真机截图（640×180）：scanTalk setup/scan/edit/input test；
  README 使用的版本位于 docs/screenshots/*-v1.0.0.png。
- 未改动扫描/OCR/语音链路，仅改品牌字符串、版本与构建输出名称；v1.4.0 之前的功能回归记录同样适用。
