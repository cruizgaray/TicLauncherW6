param(
    [Parameter(Mandatory = $false)]
    [string]$WatchAddress,

    [Parameter(Mandatory = $false)]
    [string]$GeminiApiKey,

    [switch]$SetAsHome
)

$ErrorActionPreference = "Stop"
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
$apk = Join-Path $PSScriptRoot "..\app\build\outputs\apk\debug\app-debug.apk"

if (-not (Test-Path $adb)) {
    throw "No se encontro adb.exe en $adb"
}
if (-not (Test-Path $apk)) {
    throw "No se encontro el APK compilado en $apk. Compila primero con Gradle."
}

if ($WatchAddress) {
    Write-Host "Conectando a $WatchAddress..." -ForegroundColor Cyan
    & $adb connect $WatchAddress
}

Write-Host "Instalando TicLauncher W6..." -ForegroundColor Cyan
& $adb install -r -g $apk

Write-Host "Otorgando permiso de microfono..." -ForegroundColor Cyan
& $adb shell pm grant com.ticwatch.w6launcher android.permission.RECORD_AUDIO

if ($GeminiApiKey) {
    Write-Host "Configurando GEMINI_API_KEY en el reloj..." -ForegroundColor Cyan
    & $adb shell am start -n com.ticwatch.w6launcher/.MainActivity --es gemini_api_key "$GeminiApiKey"
} else {
    Write-Host "Abriendo TicLauncher W6..." -ForegroundColor Cyan
    & $adb shell am start -n com.ticwatch.w6launcher/.MainActivity
}

if ($SetAsHome) {
    Write-Host "Intentando establecer TicLauncher W6 como HOME..." -ForegroundColor Yellow
    & $adb shell cmd package set-home-activity com.ticwatch.w6launcher/.MainActivity
}

Write-Host "Listo." -ForegroundColor Green
