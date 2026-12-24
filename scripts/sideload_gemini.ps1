param(
    [Parameter(Mandatory = $true)]
    [string]$ApkPath,

    [Parameter(Mandatory = $false)]
    [string]$WatchAddress,

    [string]$PackageName = "com.google.android.wearable.assistant"
)

$ErrorActionPreference = "Stop"
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"

if (-not (Test-Path $adb)) {
    throw "No se encontro adb.exe en $adb"
}
if (-not (Test-Path $ApkPath)) {
    throw "No se encontro el APK en $ApkPath"
}

if ($WatchAddress) {
    Write-Host "Conectando a $WatchAddress..." -ForegroundColor Cyan
    & $adb connect $WatchAddress
}

Write-Host "Instalando APK oficial de Gemini/Assistant..." -ForegroundColor Cyan
& $adb install -r -g $ApkPath

Write-Host "Aplicando permisos especiales (appops) para intentar evitar bucles..." -ForegroundColor Yellow
& $adb shell appops set $PackageName SYSTEM_ALERT_WINDOW allow
& $adb shell pm grant $PackageName android.permission.RECORD_AUDIO 2>$null
& $adb shell pm grant $PackageName android.permission.POST_NOTIFICATIONS 2>$null

Write-Host "Intentando iniciar $PackageName..." -ForegroundColor Cyan
& $adb shell monkey -p $PackageName -c android.intent.category.LAUNCHER 1

Write-Host "Si se bloquea o cierra, revisa las ultimas lineas de logcat:" -ForegroundColor Yellow
& $adb logcat -d -t 80 | Select-String -Pattern "assistant|gemini|SYSTEM_ALERT_WINDOW|Error|Exception"
