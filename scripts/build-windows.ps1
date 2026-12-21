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

Write-Host "==> Verifying bundled JDK supports all JAR bytecode versions"
$JdkHome = if ($env:JAVA_HOME) { $env:JAVA_HOME } else { Split-Path -Parent (Split-Path -Parent (Get-Command java).Source) }
$ReleaseFile = Join-Path $JdkHome "release"
if (-not (Test-Path $ReleaseFile)) {
    throw "Could not locate JDK release file at $ReleaseFile"
}
$ReleaseText = Get-Content -Raw $ReleaseFile
if ($ReleaseText -notmatch '(?m)^JAVA_VERSION="(\d+)') {
    throw "Could not parse JAVA_VERSION from $ReleaseFile"
}
$RuntimeMajor = [int]$Matches[1]
$MaxAllowed = $RuntimeMajor + 44
Add-Type -AssemblyName System.IO.Compression.FileSystem
$MaxFound = 0
$Offender = ""
$Buf = New-Object byte[] 8
foreach ($Jar in Get-ChildItem -Path $InputDir -Filter "*.jar") {
    $Zip = [System.IO.Compression.ZipFile]::OpenRead($Jar.FullName)
    try {
        foreach ($Entry in $Zip.Entries) {
            if ($Entry.FullName.EndsWith(".class") -and -not $Entry.FullName.StartsWith("META-INF/versions/")) {
                $Stream = $Entry.Open()
                try {
                    if ($Stream.Read($Buf, 0, 8) -eq 8) {
                        $Major = ([int]$Buf[6] -shl 8) -bor [int]$Buf[7]
                        if ($Major -gt $MaxFound) {
                            $MaxFound = $Major
                            $Offender = "$($Jar.Name):$($Entry.FullName)"
                        }
                    }
                } finally {
                    $Stream.Dispose()
                }
            }
        }
    } finally {
        $Zip.Dispose()
    }
}
if ($MaxFound -gt $MaxAllowed) {
    throw "Bytecode major $MaxFound ($Offender) exceeds JDK $RuntimeMajor limit ($MaxAllowed)"
}
Write-Host "    OK: max bytecode major $MaxFound <= JDK $RuntimeMajor ($MaxAllowed)"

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
