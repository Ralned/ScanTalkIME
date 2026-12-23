param(
    [string]$Out = "ime-scan\device-live.png",
    [double]$Scale = 2
)
Add-Type -AssemblyName System.Drawing
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class ScanDebugRect {
    [StructLayout(LayoutKind.Sequential)] public struct RECT { public int L, T, R, B; }
    [StructLayout(LayoutKind.Sequential)] public struct POINT { public int X, Y; }
    [DllImport("user32.dll")] public static extern bool GetClientRect(IntPtr h, out RECT r);
    [DllImport("user32.dll")] public static extern bool ClientToScreen(IntPtr h, ref POINT p);
}
"@
$p = Get-Process -Name scrcpy -ErrorAction SilentlyContinue | Select-Object -First 1
if (-not $p) { throw "scrcpy window is not running" }
$h = $p.MainWindowHandle
$r = New-Object ScanDebugRect+RECT
[ScanDebugRect]::GetClientRect($h, [ref]$r) | Out-Null
$pt = New-Object ScanDebugRect+POINT
[ScanDebugRect]::ClientToScreen($h, [ref]$pt) | Out-Null
$w = $r.R
$hh = $r.B
$src = New-Object System.Drawing.Bitmap $w, $hh
$g = [System.Drawing.Graphics]::FromImage($src)
$g.CopyFromScreen($pt.X, $pt.Y, 0, 0, (New-Object System.Drawing.Size $w, $hh))
$g.Dispose()
if ($Scale -ne 1) {
    $ow = [int]($w * $Scale)
    $oh = [int]($hh * $Scale)
    $dst = New-Object System.Drawing.Bitmap $ow, $oh
    $g2 = [System.Drawing.Graphics]::FromImage($dst)
    $g2.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g2.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
    $g2.DrawImage($src, 0, 0, $ow, $oh)
    $g2.Dispose()
    $src.Dispose()
    $src = $dst
}
$dir = Split-Path -Parent $Out
if ($dir) { New-Item -ItemType Directory -Force -Path $dir | Out-Null }
$src.Save($Out, [System.Drawing.Imaging.ImageFormat]::Png)
$src.Dispose()
Write-Output "saved $Out ($([int]($w * $Scale))x$([int]($hh * $Scale))) client=$w x $hh at $($pt.X),$($pt.Y)"
