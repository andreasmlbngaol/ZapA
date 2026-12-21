# Build ZapA for Windows (x86_64) as an installer/app-image with bundled Rust engine.
param(
    [string]$RustDir = "$env:USERPROFILE\Code\rust\zap-m3",
    [string]$Version = "0.1.0",
    [ValidateSet("msi", "exe", "app-image")]
    [string]$PackageType = "msi",
    [switch]$SkipRustBuild
)

$ErrorActionPreference = "Stop"
$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$ZapADir = Resolve-Path (Join-Path $ScriptDir "..")
$OutDir = Join-Path $ZapADir "dist\windows-x64"
$InputDir = Join-Path $OutDir "jpackage-input"

if (-not $SkipRustBuild) {
    Write-Host "==> Building native Rust engine (release) in $RustDir"
    cargo build --manifest-path (Join-Path $RustDir "Cargo.toml") -p zapa-bridge --lib --release
}

Write-Host "==> Packaging ZapA release executable JAR with Amper"
Push-Location $ZapADir
.\kotlin.bat package -m desktopApp -v release -f executable-jar
Pop-Location

Write-Host "==> Preparing jpackage input directory"
if (Test-Path $OutDir) { Remove-Item -Recurse -Force $OutDir }
New-Item -ItemType Directory -Force -Path (Join-Path $InputDir "native") | Out-Null

$JarPath = Join-Path $ZapADir "build\tasks\_desktopApp_executableJarJvm\desktopApp-jvm-executable.jar"
if (-not (Test-Path $JarPath)) {
    $JarFile = Get-ChildItem -Path (Join-Path $ZapADir "build") -Recurse -Filter "*executable*.jar" | Select-Object -First 1
    if (-not $JarFile) {
        throw "Could not locate desktopApp executable JAR under $ZapADir\build"
    }
    $JarPath = $JarFile.FullName
}

Write-Host "==> Extracting flat classpath JARs for fast native startup"
$ExtractDir = Join-Path $OutDir "extract"
New-Item -ItemType Directory -Force -Path $ExtractDir | Out-Null
$ZipTemp = Join-Path $OutDir "zapa-executable.zip"
Copy-Item $JarPath $ZipTemp
Expand-Archive -Path $ZipTemp -DestinationPath $ExtractDir -Force
Get-ChildItem -Path (Join-Path $ExtractDir "BOOT-INF\lib") -Filter "*.jar" | Copy-Item -Destination $InputDir
Remove-Item -Recurse -Force $ExtractDir, $ZipTemp

Copy-Item (Join-Path $RustDir "target\release\zapa_bridge.dll") (Join-Path $InputDir "native\zapa_bridge.dll")

$IconPath = Join-Path $ZapADir "desktopApp\resources\zapa_app_icon.ico"
$ExtraArgs = @()
if (Test-Path $IconPath) {
    $ExtraArgs += @("--icon", $IconPath)
}

Write-Host "==> Packaging $PackageType via jpackage"
jpackage `
    --type $PackageType `
    --name ZapA `
    --app-version $Version `
    --vendor "ZapA" `
    --description "Native WhatsApp desktop client powered by ZapFast Rust engine and Compose M3 Expressive UI" `
    @ExtraArgs `
    --input $InputDir `
    --main-jar desktopApp-jvm.jar `
    --main-class id.andreasmlbngaol.zap_a.MainKt `
    --java-options '-Dzapa.native.path=$APPDIR\native\zapa_bridge.dll' `
    --java-options '--enable-native-access=ALL-UNNAMED' `
    --java-options '-XX:+UseG1GC' `
    --java-options '-XX:MaxGCPauseMillis=100' `
    --win-shortcut `
    --win-menu `
    --dest $OutDir

Write-Host "==> Done! Output in $OutDir"
