param(
    [Parameter(Mandatory)][string]$GameDirectory,
    [Parameter(Mandatory)][string]$ZombieBuddyJar,
    [Parameter(Mandatory)][string]$RealWaterJar,
    [Parameter(Mandatory)][string]$JdkDirectory,
    [string]$AddonJar = "$PSScriptRoot/../Contents/mods/AcesRealWaterCompatibility/42/media/java/AcesRealWaterAircraft.jar"
)
$ErrorActionPreference = 'Stop'
$game = (Resolve-Path -LiteralPath $GameDirectory).Path
$bin = (Resolve-Path -LiteralPath "$JdkDirectory/bin").Path
$cp = (Resolve-Path -LiteralPath @($AddonJar,$ZombieBuddyJar,$RealWaterJar,"$game/projectzomboid.jar")).Path -join ';'
$tempRoot = [IO.Path]::GetTempPath()
$dir = Join-Path $tempRoot ("aces-rw-" + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $dir | Out-Null
Push-Location -LiteralPath $dir
try {
    Copy-Item -LiteralPath "$game/stdlib.lua" -Destination .
    & "$bin/javac.exe" -encoding UTF-8 -cp $cp -d . "$PSScriptRoot/RealWaterPatchCheck.java"
    if ($LASTEXITCODE) { throw 'Test compilation failed' }
    Set-Content manifest.mf -Encoding ascii -Value @('Premain-Class: RealWaterPatchCheck','Can-Redefine-Classes: true','')
    & "$bin/jar.exe" --create --file agent.jar --manifest manifest.mf RealWaterPatchCheck.class
    if ($LASTEXITCODE) { throw 'Test agent packaging failed' }
    & "$bin/java.exe" "-Duser.home=$dir" --enable-native-access=ALL-UNNAMED -javaagent:agent.jar -cp ".;$cp" RealWaterPatchCheck $game
    if ($LASTEXITCODE) { throw 'Real Water checks failed' }
} finally {
    Pop-Location
    $resolved = (Resolve-Path -LiteralPath $dir).Path
    if ($resolved -eq [IO.Path]::GetFullPath($dir) -and (Split-Path $resolved -Leaf) -match '^aces-rw-[0-9a-f]{32}$' -and
        !((Get-Item -LiteralPath $dir).Attributes -band [IO.FileAttributes]::ReparsePoint)) {
        Remove-Item -LiteralPath $resolved -Recurse -Force
    }
}
