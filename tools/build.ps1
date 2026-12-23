param(
    [string]$Sdk = "",
    [string]$BuildTools = "",
    [string]$JadxJar = "",
    [string]$ApktoolJar = "",
    [string]$Keystore = "",
    [string]$StorePass = "scanime123456",
    [string]$KeyAlias = "scanime",
    [string]$Version = "v1.0.0",
    [switch]$SkipVerify
)

$ErrorActionPreference = "Stop"
$Here = $PSScriptRoot
$Project = Split-Path $Here -Parent
if (-not $Sdk) { $Sdk = Join-Path $Project "sdk" }
if (-not $JadxJar) { $JadxJar = Join-Path $Project "jadx\lib\jadx-1.5.3-all.jar" }
if (-not $Keystore) { $Keystore = Join-Path $Project "keystore\scanime-local.p12" }

$androidJarCandidates = @(
    (Join-Path $Sdk "platforms\android-35\android.jar"),
    (Join-Path $Sdk "platforms\android.jar")
)
$androidJar = $androidJarCandidates | Where-Object { Test-Path -LiteralPath $_ } | Select-Object -First 1
if (-not $androidJar) {
    throw "android.jar not found under $Sdk\platforms (expected Android 35)."
}
if (-not $BuildTools) {
    $candidate = Join-Path $Sdk "build-tools\35.0.0"
    if (Test-Path -LiteralPath $candidate) { $BuildTools = $candidate }
    else {
        $candidate = Get-ChildItem -LiteralPath (Join-Path $Sdk "build-tools") -Directory |
            Sort-Object Name -Descending | Select-Object -First 1
        if ($candidate) { $BuildTools = $candidate.FullName }
    }
}
if (-not $BuildTools -or -not (Test-Path -LiteralPath (Join-Path $BuildTools "d8.bat"))) {
    throw "Android build-tools not found. Pass -BuildTools <path-to-build-tools>."
}
if (-not $ApktoolJar) {
    $candidates = @(
        (Join-Path $Project "..\qe\tools\apktool_3.0.3.jar"),
        (Join-Path $Project "tools\apktool_3.0.3.jar")
    )
    foreach ($c in $candidates) {
        if (Test-Path -LiteralPath $c) {
            $ApktoolJar = (Resolve-Path -LiteralPath $c).Path
            break
        }
    }
}
if (-not $ApktoolJar -or -not (Test-Path -LiteralPath $ApktoolJar)) {
    throw "apktool_3.0.x jar not found. Pass -ApktoolJar <path>."
}
if (-not (Test-Path -LiteralPath $JadxJar)) {
    throw "jadx jar not found (needed for baksmali): $JadxJar"
}

$Work = Join-Path $Project "work-ime"
$Out = Join-Path $Project "dist"
$Build = Join-Path $Project "build"
$Classes = Join-Path $Build "classes"
$Stub = Join-Path $Build "stub"
$DexOut = Join-Path $Build "dex"
$NewSmali = Join-Path $Build "smali-new"
if (-not (Test-Path -LiteralPath (Join-Path $Work "apktool.yml"))) {
    throw "work-ime is not prepared. Run tools\prepare.ps1 -InputApk <xfsrfsbb APK> first."
}
New-Item -ItemType Directory -Force -Path $Out, $Build, $Classes, $Stub, $DexOut, $NewSmali | Out-Null

function Invoke-Checked {
    param([string]$Label, [string]$Exe, [string[]]$ArgList, [string]$LogFile)
    $old = $ErrorActionPreference
    $ErrorActionPreference = "Continue"
    & $Exe @ArgList *> $LogFile
    $code = $LASTEXITCODE
    $ErrorActionPreference = $old
    if ($code -ne 0) {
        Write-Host "---- $Label failed (exit $code) ----"
        Get-Content -LiteralPath $LogFile -Tail 40 | Out-Host
        throw "$Label failed"
    }
}

# 1. Compile the new Java sources. The stub only supplies FlyIME's type for
#    javac/d8; it is never put into the final dex.
$stubSources = Get-ChildItem -LiteralPath (Join-Path $Project "app-src-stub") -Recurse -Filter *.java |
    ForEach-Object { $_.FullName }
$appSources = Get-ChildItem -LiteralPath (Join-Path $Project "app-src") -Recurse -Filter *.java |
    ForEach-Object { $_.FullName }
$javac = (Get-Command javac -ErrorAction Stop).Source
Remove-Item -LiteralPath $Classes, $Stub, $DexOut, $NewSmali -Recurse -Force -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path $Classes, $Stub, $DexOut, $NewSmali | Out-Null
$stubArgs = @(
    "--release", "8", "-Xlint:-options", "-encoding", "UTF-8",
    "-classpath", $androidJar, "-d", $Stub
) + $stubSources
Invoke-Checked -Label "stub javac" -Exe $javac -ArgList $stubArgs `
    -LogFile (Join-Path $Build "javac-stub.log")
$appArgs = @(
    "--release", "8", "-Xlint:-options", "-encoding", "UTF-8",
    "-classpath", ($androidJar + [IO.Path]::PathSeparator + $Stub),
    "-d", $Classes
) + $appSources
Invoke-Checked -Label "app javac" -Exe $javac -ArgList $appArgs `
    -LogFile (Join-Path $Build "javac-app.log")

# 2. Convert only the new classes to dex. Pass one jar rather than every
#    individual class file: Windows limits a process command line to ~32k,
#    which is easy to exceed as the Setup/Scan activities grow.
$classJar = Join-Path $Build ("classes-new-" + [Guid]::NewGuid().ToString("N") + ".jar")
$jarTool = (Get-Command jar -ErrorAction Stop).Source
Invoke-Checked -Label "classes jar" -Exe $jarTool `
    -ArgList @("cf", $classJar, "-C", $Classes, ".") `
    -LogFile (Join-Path $Build "jar-classes.log")
$d8Args = @(
    "--release", "--min-api", "19", "--lib", $androidJar, "--classpath", $Stub,
    "--output", $DexOut, $classJar
)
Invoke-Checked -Label "d8" -Exe (Join-Path $BuildTools "d8.bat") -ArgList $d8Args `
    -LogFile (Join-Path $Build "d8.log")

# 3. Disassemble the new dex and merge its classes into the IME's primary dex.
$java = (Get-Command java -ErrorAction Stop).Source
$bakArgs = @(
    "-cp", $JadxJar, "com.android.tools.smali.baksmali.Main", "d",
    "-o", $NewSmali, (Join-Path $DexOut "classes.dex")
)
Invoke-Checked -Label "baksmali" -Exe $java -ArgList $bakArgs `
    -LogFile (Join-Path $Build "baksmali.log")
foreach ($pkg in @("huixia", "spen", "jxw")) {
    $oldPkg = Join-Path $Work "smali\com\$pkg"
    if (Test-Path -LiteralPath $oldPkg) { Remove-Item -LiteralPath $oldPkg -Recurse -Force }
}
Copy-Item -Path (Join-Path $NewSmali "com\*") -Destination (Join-Path $Work "smali\com") -Recurse -Force

# 4. Build resources and dex together, then align and sign.
    $unsigned = Join-Path $Out "ScanTalk-unsigned.apk"
$apktoolArgs = @(
    "-jar", $ApktoolJar, "b", "-f", $Work, "-p", (Join-Path $Project "framework"),
    "-o", $unsigned
)
Invoke-Checked -Label "apktool build" -Exe $java -ArgList $apktoolArgs `
    -LogFile (Join-Path $Build "apktool-build.log")
    $aligned = Join-Path $Out "ScanTalk-aligned.apk"
$alignArgs = @(
    "-f", "-p", "4", $unsigned, $aligned
)
Invoke-Checked -Label "zipalign" -Exe (Join-Path $BuildTools "zipalign.exe") `
    -ArgList $alignArgs -LogFile (Join-Path $Build "zipalign.log")

if (-not (Test-Path -LiteralPath $Keystore)) {
    New-Item -ItemType Directory -Force -Path (Split-Path $Keystore -Parent) | Out-Null
    $old = $ErrorActionPreference
    $ErrorActionPreference = "Continue"
    & keytool -genkeypair -keystore $Keystore -storetype PKCS12 `
        -storepass $StorePass -keypass $StorePass -alias $KeyAlias `
        -keyalg RSA -keysize 2048 -validity 10000 `
    -dname "CN=ScanTalk, OU=Local, O=Local, L=Local, ST=Local, C=CN" *> (Join-Path $Build "keytool.log")
    $keyCode = $LASTEXITCODE
    $ErrorActionPreference = $old
    if ($keyCode -ne 0) {
        Get-Content -LiteralPath (Join-Path $Build "keytool.log") -Tail 30 | Out-Host
        throw "keytool failed"
    }
}

    $final = Join-Path $Out "ScanTalk-$Version.apk"
$signArgs = @(
    "sign", "--ks", $Keystore, "--ks-key-alias", $KeyAlias,
    "--ks-pass", "pass:$StorePass", "--key-pass", "pass:$StorePass",
    "--v1-signing-enabled", "true", "--v2-signing-enabled", "true",
    "--v3-signing-enabled", "true", "--out", $final, $aligned
)
Invoke-Checked -Label "apksigner" -Exe (Join-Path $BuildTools "apksigner.bat") `
    -ArgList $signArgs -LogFile (Join-Path $Build "apksigner-sign.log")

if (-not $SkipVerify) {
    $verifyArgs = @(
        "verify", "--verbose", "--print-certs", $final
    )
    Invoke-Checked -Label "apksigner verify" -Exe (Join-Path $BuildTools "apksigner.bat") `
        -ArgList $verifyArgs -LogFile (Join-Path $Build "apksigner-verify.log")
    $alignVerifyArgs = @(
        "-c", "-p", "4", $final
    )
    Invoke-Checked -Label "zipalign verify" -Exe (Join-Path $BuildTools "zipalign.exe") `
        -ArgList $alignVerifyArgs -LogFile (Join-Path $Build "zipalign-verify.log")
}

$item = Get-Item -LiteralPath $final
$hash = (Get-FileHash -LiteralPath $final -Algorithm SHA256).Hash
Write-Host ("Built {0} ({1} bytes)" -f $item.FullName, $item.Length)
Write-Host ("SHA256 {0}" -f $hash)
Write-Host ("Package: com.huixia.scanime; version: {0}" -f $Version)
