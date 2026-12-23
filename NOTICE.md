# Notice / 声明

ScanTalk is an unofficial, non-commercial modification for interoperability
and personal study. It is **not affiliated with, endorsed by, or sponsored by**
iFlytek (科大讯飞), Dosmono (点读笔 / JXW), VORMOR, or the authors of the
reference scanner app.

## Third-party components

The project interoperates with and patches components that are the property of
their respective owners, including but not limited to:

- the iFlytek input method for wearables and its keyboards, speech engine,
  libraries, appid and online services;
- the `com.dosmono.sdk1` / JXW OCR and scanner service and its libraries;
- the original `词典笔AI_v54.apk` scanner app and its Android AIDL interface
  definitions.

Those components are **not** licensed by this repository. No ownership or
license is claimed for them. Names and trademarks belong to their owners.

## What is in this repository

- project-specific Java glue code and UI code;
- resource overrides needed to apply the patch;
- PowerShell build scripts, documentation and screenshots taken on a device
  owned by the tester;
- small compile-time AIDL/stub types needed by the project-specific code.

This repository **does not include** the original base APK, an installable built
APK, private signing keys, decompiled system libraries, or downloaded Android
SDK/JDK/third-party tools. Obtain any base APK and tools legally yourself.

Building an APK requires you to supply your own legally obtained copy of the
compatible iFlytek base APK. The built output contains substantial third-party
code and must not be redistributed unless you have the necessary rights.

## Use and warranty

Use this project only on hardware you own or are authorized to modify, and in
accordance with applicable law and third-party terms. The software is provided
**as is**, without warranty of any kind. The authors are not liable for damage,
data loss, device malfunction, account or warranty issues.

If you are a rights holder and want a file or link removed, open an issue or
contact the repository maintainer.
