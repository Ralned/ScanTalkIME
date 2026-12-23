param(
    [Parameter(Mandatory = $true)]
    [string]$InputApk,
    [string]$ApktoolJar = "",
    [string]$FrameworkDir = ""
)

$ErrorActionPreference = "Stop"
$Here = $PSScriptRoot
$Project = Split-Path $Here -Parent

if (-not (Test-Path -LiteralPath $InputApk)) {
    throw "Input APK not found: $InputApk"
}
if (-not $ApktoolJar) {
    $candidates = @(
        (Join-Path $Project "..\qe\tools\apktool_3.0.3.jar"),
        (Join-Path $Project "tools\apktool_3.0.3.jar")
    )
    foreach ($candidate in $candidates) {
        if (Test-Path -LiteralPath $candidate) {
            $ApktoolJar = (Resolve-Path -LiteralPath $candidate).Path
            break
        }
    }
}
if (-not $ApktoolJar -or -not (Test-Path -LiteralPath $ApktoolJar)) {
    throw "apktool jar not found. Pass -ApktoolJar <path-to-apktool_3.0.x.jar>."
}
if (-not $FrameworkDir) {
    $FrameworkDir = Join-Path $Project "framework"
}
New-Item -ItemType Directory -Force -Path $FrameworkDir | Out-Null

$Work = Join-Path $Project "work-ime"
if (Test-Path -LiteralPath $Work) {
    Remove-Item -LiteralPath $Work -Recurse -Force
}

$old = $ErrorActionPreference
$ErrorActionPreference = "Continue"
& java -jar $ApktoolJar d -f -p $FrameworkDir $InputApk -o $Work 2>&1 | Out-Host
$code = $LASTEXITCODE
$ErrorActionPreference = $old
if ($code -ne 0) {
    throw "apktool decode failed with exit code $code"
}

$Overlay = Join-Path $Project "overlay"
if (-not (Test-Path -LiteralPath $Overlay)) {
    throw "overlay directory not found: $Overlay"
}
Copy-Item -Path (Join-Path $Overlay "*") -Destination $Work -Recurse -Force
Write-Host "Prepared $Work from $InputApk and overlay."
Write-Host "Now run tools\build.ps1 to compile and sign."
