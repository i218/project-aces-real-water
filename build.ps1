param(
    [Parameter(Mandatory)][string]$GameDirectory,
    [Parameter(Mandatory)][string]$ZombieBuddyJar,
    [Parameter(Mandatory)][string]$JdkDirectory
)
$ErrorActionPreference='Stop'
$build=Join-Path $PSScriptRoot 'build'
$classes=Join-Path $build ([Guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $classes -Force | Out-Null
$mod=Join-Path $PSScriptRoot 'Contents/mods/AcesRealWaterCompatibility'
$jar=Join-Path $mod '42/media/java/AcesRealWaterAircraft.jar'
New-Item -ItemType Directory -Path (Split-Path $jar) -Force | Out-Null
$sources=Get-ChildItem (Join-Path $PSScriptRoot 'src/aces/realwater') -Filter '*.java' -File | Sort-Object Name
$classpath=(Join-Path $GameDirectory 'projectzomboid.jar')+';'+$ZombieBuddyJar
& (Join-Path $JdkDirectory 'bin/javac.exe') --release 17 -cp $classpath -d $classes $sources.FullName
if($LASTEXITCODE -ne 0){throw 'Aircraft compatibility compilation failed.'}
& (Join-Path $JdkDirectory 'bin/jar.exe') --create --file $jar --date=2000-01-01T00:00:00Z -C $classes aces
if($LASTEXITCODE -ne 0){throw 'Aircraft compatibility packaging failed.'}
Get-FileHash -LiteralPath $jar
