<#
.SYNOPSIS
    Menyalakan emulator Pixel_7 (ringan), mengatur resolusi, lalu install + buka aplikasi TernakKU.

.DESCRIPTION
    Script ini melakukan otomatis:
      1. Menemukan Android SDK (ANDROID_HOME / ANDROID_SDK_ROOT / %LOCALAPPDATA%\Android\Sdk)
      2. Menyalakan AVD jika belum jalan
      3. Menunggu sampai Android selesai boot
      4. Membangunkan layar dan membuka keyguard
      5. Mematikan animasi (lebih responsif)
      6. Build APK debug jika dipakai -Build
      7. Install APK debug (jika ada) lalu membuka aplikasinya
      8. Cek backend lokal http://localhost:3000/health

.CONTOH
    .\run-emulator.ps1
    .\run-emulator.ps1 -Build
    .\run-emulator.ps1 -Avd Pixel_7
    .\run-emulator.ps1 -SkipInstall
    # opsional: paksa resolusi tertentu
    .\run-emulator.ps1 -Width 720 -Height 1600 -Density 320
#>

[CmdletBinding()]
param(
    [string]$Avd       = "Pixel_7",
    [string]$Apk       = "",
    [int]$Width        = 0,
    [int]$Height       = 0,
    [int]$Density      = 0,
    [switch]$Build,
    [switch]$SkipInstall,
    [int]$BootTimeoutSec = 300
)

$ErrorActionPreference = "Stop"

# $PSScriptRoot belum tersedia saat binding parameter, jadi diselesaikan di sini.
$scriptDir = $PSScriptRoot
if (-not $scriptDir) { $scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path }
if (-not $Apk) { $Apk = Join-Path $scriptDir "app\build\outputs\apk\debug\app-debug.apk" }

function Write-Step([string]$Text) {
    Write-Host ""
    Write-Host "==> $Text" -ForegroundColor Cyan
}

function Write-Ok([string]$Text) {
    Write-Host "    [OK] $Text" -ForegroundColor Green
}

function Write-Warn([string]$Text) {
    Write-Host "    [!]  $Text" -ForegroundColor Yellow
}

# ---------------------------------------------------------------- SDK & tools
function Get-AndroidSdk {
    $candidates = @()
    if ($env:ANDROID_HOME)     { $candidates += $env:ANDROID_HOME }
    if ($env:ANDROID_SDK_ROOT) { $candidates += $env:ANDROID_SDK_ROOT }
    $candidates += (Join-Path $env:LOCALAPPDATA "Android\Sdk")

    foreach ($c in $candidates) {
        if ($c -and (Test-Path (Join-Path $c "platform-tools\adb.exe"))) { return $c }
    }
    throw "Android SDK tidak ditemukan. Set ANDROID_HOME atau install Android Studio."
}

$sdk = Get-AndroidSdk
$adb = Join-Path $sdk "platform-tools\adb.exe"
$emu = Join-Path $sdk "emulator\emulator.exe"

if (-not (Test-Path $emu)) { throw "Emulator tidak ditemukan di: $emu" }

Write-Step "Android SDK: $sdk"

# ------------------------------------------------------- sudah ada emulator?
function Get-OnlineDevice {
    $lines = & $adb devices 2>$null
    foreach ($line in $lines) {
        if ($line -match "^(emulator-\d+)\s+device\b") { return $matches[1] }
    }
    return $null
}

$serial = Get-OnlineDevice

if ($serial) {
    Write-Ok "Emulator sudah jalan: $serial (tidak menyalakan ulang)"
}
else {
    Write-Step "Menyalakan AVD '$Avd' (cold boot, GPU host)..."
    $emuArgs = @("-avd", $Avd, "-no-boot-anim", "-gpu", "host")
    Start-Process -FilePath $emu -ArgumentList $emuArgs | Out-Null

    Write-Host "    Menunggu emulator terhubung ke adb..." -ForegroundColor DarkGray
    $deadline = (Get-Date).AddSeconds(180)
    do {
        Start-Sleep -Seconds 3
        $serial = Get-OnlineDevice
    } while (-not $serial -and (Get-Date) -lt $deadline)

    if (-not $serial) { throw "Emulator tidak terhubung ke adb dalam 180 detik." }
    Write-Ok "Terhubung: $serial"
}

# ------------------------------------------------------------ tunggu boot
Write-Step "Menunggu Android selesai boot..."
$deadline = (Get-Date).AddSeconds($BootTimeoutSec)
$booted = $false
do {
    $boot = (& $adb -s $serial shell getprop sys.boot_completed 2>$null)
    if ($boot -and $boot.Trim() -eq "1") { $booted = $true; break }
    Start-Sleep -Seconds 5
} while ((Get-Date) -lt $deadline)

if (-not $booted) { throw "Android belum selesai boot setelah $BootTimeoutSec detik." }
Write-Ok "Boot selesai"

# ---------------------------------------------------- bangunkan layar
Write-Step "Membangunkan layar emulator"
& $adb -s $serial shell input keyevent 224    | Out-Null
& $adb -s $serial shell wm dismiss-keyguard   | Out-Null
& $adb -s $serial shell svc power stayon true | Out-Null
Write-Ok "Layar aktif (stay awake)"

# ------------------------------------------- resolusi (hanya jika diminta)
if ($Width -gt 0 -and $Height -gt 0) {
    Write-Step "Mengatur resolusi: ${Width}x${Height}"
    & $adb -s $serial shell wm size "${Width}x${Height}" | Out-Null
    if ($Density -gt 0) {
        & $adb -s $serial shell wm density $Density | Out-Null
    }
    Write-Ok "Resolusi diterapkan (kembali default setelah emulator restart)"
}
else {
    Write-Ok "Resolusi dibiarkan default"
}

Write-Step "Mematikan animasi sistem"
& $adb -s $serial shell settings put global window_animation_scale 0     | Out-Null
& $adb -s $serial shell settings put global transition_animation_scale 0 | Out-Null
& $adb -s $serial shell settings put global animator_duration_scale 0    | Out-Null
Write-Ok "Animasi dimatikan"

# ---------------------------------------------------------------- build
if ($Build) {
    Write-Step "Build APK debug (assembleDebug)"
    $gradlew = Join-Path $scriptDir "gradlew.bat"
    if (-not (Test-Path $gradlew)) { throw "gradlew.bat tidak ditemukan di $scriptDir" }

    $prevEap = $ErrorActionPreference
    $ErrorActionPreference = "Continue"
    $buildLog = & $gradlew assembleDebug --console=plain 2>&1
    $buildCode = $LASTEXITCODE
    $ErrorActionPreference = $prevEap

    if ($buildCode -ne 0) {
        $buildLog | Select-Object -Last 20 | ForEach-Object { Write-Host "    $_" -ForegroundColor DarkGray }
        throw "Build gagal (exit code $buildCode)."
    }
    Write-Ok "Build sukses"
}

# ---------------------------------------------------------------- install
if ($SkipInstall) {
    Write-Warn "Install dilewati (-SkipInstall)"
}
elseif (Test-Path $Apk) {
    Write-Step "Install APK: $Apk"
    $result = & $adb -s $serial install -r $Apk 2>&1
    if ($result -match "Success") {
        Write-Ok "APK terpasang"
    }
    else {
        Write-Warn "Install gagal: $result"
    }
}
else {
    Write-Warn "APK belum ada: $Apk"
    Write-Warn "Build dulu dengan: .\gradlew.bat assembleDebug"
}

# ---------------------------------------------------------------- launch
Write-Step "Membuka aplikasi TernakKU"
$prevEap = $ErrorActionPreference
$ErrorActionPreference = "Continue"
& $adb -s $serial shell am start -n "com.example.ternakku/.MainActivity" 2>&1 | Out-Null
$ErrorActionPreference = $prevEap
Write-Ok "Aplikasi dibuka"

# ---------------------------------------------------------------- backend
Write-Step "Cek backend http://localhost:3000"
try {
    $health = Invoke-RestMethod -Uri "http://localhost:3000/health" -TimeoutSec 5
    Write-Ok "Backend UP - database: $($health.database)"
}
catch {
    Write-Warn "Backend tidak merespon. Jalankan dulu:"
    Write-Host "        cd C:\Users\ACER\AppData\Local\Temp\opencode\ternak-be" -ForegroundColor DarkGray
    Write-Host "        npm start" -ForegroundColor DarkGray
}

Write-Host ""
Write-Host "Selesai. Login: gibran@example.com / password123" -ForegroundColor Green
Write-Host ""
exit 0
