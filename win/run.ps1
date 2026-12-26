#Requires -Version 5.1
param(
    [string]$LegacyDir = (Join-Path $PSScriptRoot '..\src\embedded'),
    [string]$JdkHome = $env:JAVA_HOME,
    [switch]$BuildOnly
)

$ErrorActionPreference = 'Stop'
$project = Split-Path -Parent $PSScriptRoot
$work = Join-Path $project '.local\win'
$deps = Join-Path $project '.local\deps'
$engine = Join-Path $work 'ManSuiCat.jar'
$legacy = (Resolve-Path -LiteralPath $LegacyDir).ProviderPath

foreach ($file in @(
    'conf\language.properties', 'conf\schema.properties',
    'characters\catalog.properties', 'characters\common\conf\actions.xml',
    'characters\common\conf\behaviors.xml'
)) {
    if (-not (Test-Path -LiteralPath (Join-Path $legacy $file) -PathType Leaf)) {
        throw "Missing $file in $legacy. Pass the embedded resource folder with -LegacyDir."
    }
}

if ($JdkHome) {
    $bin = Join-Path (Resolve-Path -LiteralPath $JdkHome).ProviderPath 'bin'
} else {
    $bin = Split-Path -Parent (Get-Command javac.exe -CommandType Application).Source
}
$javac = Join-Path $bin 'javac.exe'
$java = Join-Path $bin 'java.exe'
$version = & $javac -version
if ($LASTEXITCODE -ne 0 -or $version -notmatch '^javac 17(\D|$)') {
    throw 'Use -JdkHome to point to a Java 17 JDK.'
}

[void][IO.Directory]::CreateDirectory($deps)
$manifests = @((Join-Path $project 'src\dependencies.sha256'), (Join-Path $PSScriptRoot 'jna.sha256'))
$jars = foreach ($line in Get-Content -LiteralPath $manifests) {
    if (-not $line.Trim()) { continue }
    if ($line -notmatch '^([a-f0-9]{64})\s+((asm(?:-[a-z]+)?|nashorn-core|jackson-core|aircompressor|jna)-(\d+(?:\.\d+)+)\.jar)$') {
        throw "Invalid dependency entry: $line"
    }
    $hash, $file, $artifact, $release = $Matches[1], $Matches[2], $Matches[3], $Matches[4]
    $group = switch ($artifact) {
        'nashorn-core' { 'org/openjdk/nashorn' }
        'jackson-core' { 'com/fasterxml/jackson/core' }
        'aircompressor' { 'io/airlift' }
        'jna' { 'net/java/dev/jna' }
        default { 'org/ow2/asm' }
    }
    $jar = Join-Path $deps $file
    if (!(Test-Path -LiteralPath $jar) -or (Get-FileHash -LiteralPath $jar -Algorithm SHA256).Hash -ne $hash) {
        $url = "https://repo.maven.apache.org/maven2/$group/$artifact/$release/$file"
        Write-Host "Downloading $file"
        Invoke-WebRequest -UseBasicParsing -Uri $url -OutFile $jar
        if ((Get-FileHash -LiteralPath $jar -Algorithm SHA256).Hash -ne $hash) {
            throw "SHA-256 mismatch: $file"
        }
    }
    $jar
}

& $java '-Dfile.encoding=UTF-8' (Join-Path $project 'src\build\Build.java') $project 'win' $legacy $deps $work
if ($LASTEXITCODE -ne 0 -or !(Test-Path -LiteralPath $engine -PathType Leaf)) {
    throw 'Windows engine build failed.'
}

& $java '-Dfile.encoding=UTF-8' -cp $engine (Join-Path $project 'src\build\Pack.java') $project $legacy $work
if ($LASTEXITCODE -ne 0) { throw 'ManSuiCat resource build failed.' }
& $java '-Djava.awt.headless=true' (Join-Path $project 'src\build\Icons.java') (Join-Path $project 'assets\ManSuiCat.jpg') $work 'win'
if ($LASTEXITCODE -ne 0) { throw 'ManSuiCat icon build failed.' }
if ($BuildOnly) { Write-Host "Built ManSuiCat in $work"; return }

# Keep settings outside the replaceable build output.
$state = Join-Path $env:LOCALAPPDATA 'ManSuiCat'
$conf = Join-Path $state 'conf'
[void][IO.Directory]::CreateDirectory($conf)
$previous = Join-Path $work 'state\conf\settings.properties'
if ((Test-Path -LiteralPath $previous -PathType Leaf) -and !(Test-Path -LiteralPath (Join-Path $conf 'settings.properties'))) {
    Copy-Item -LiteralPath $previous -Destination $conf
}
$classpath = (@($engine) + $jars) -join ';'
Push-Location -LiteralPath (Join-Path $work 'pack')
try {
    & $java -cp $classpath com.group_finity.mascot.Main
    if ($LASTEXITCODE -ne 0) { throw "ManSuiCat exited with code $LASTEXITCODE." }
} finally {
    Pop-Location
}
