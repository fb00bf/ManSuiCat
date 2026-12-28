#Requires -Version 5.1
# Run after run.ps1 -BuildOnly. Keep both the pack and preferences isolated.
param([switch]$Live)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$work = Join-Path $root '.local\win'
$temp = Join-Path $work ('test-' + [guid]::NewGuid())
$classpath = "$temp;$work\ManSuiCat.jar;$root\.local\deps\*"
$tests = @(
    'NashornCompatibility',
    'com.group_finity.mascot.PlatformTraversalTest',
    'com.group_finity.mascot.PopulationTest',
    'com.group_finity.mascot.PetStoreTest',
    'com.group_finity.mascot.PetSessionTest',
    'com.group_finity.mascot.ai.CodexSourceTest',
    'com.group_finity.mascot.ai.DeepSeekSourceTest',
    'com.group_finity.mascot.ai.AiLinkTest',
    'com.group_finity.mascot.settings.LoginItemTest',
    'com.group_finity.mascot.settings.ReleaseClientTest',
    'com.group_finity.mascot.FollowMouseTest',
    'com.group_finity.mascot.CompanionActionsTest',
    'com.group_finity.mascot.PetActionTest',
    'com.group_finity.mascot.PetMenuTest',
    'com.group_finity.mascot.WindowsScreensTest',
    'com.group_finity.mascot.win.WindowsRenderingTest'
)
if (!(Test-Path -LiteralPath "$work\ManSuiCat.jar")) { throw 'Run win\run.ps1 -BuildOnly first.' }
Copy-Item -LiteralPath "$work\pack" -Destination $temp -Recurse
Push-Location -LiteralPath $temp
try {
    $sources = (Get-ChildItem -Path "$root\src\test\java\*.java", "$root\win\tests\*.java").FullName
    & javac --release 17 -encoding UTF-8 -cp $classpath -d . $sources
    if ($LASTEXITCODE) { throw 'Test compilation failed.' }
    foreach ($test in $tests) {
        Write-Host "Running $test"
        $output = & java '-Dmansui.data.dir=.' '-Djava.util.logging.config.file=conf/logging.properties' "-Dmansui.test.live=$($Live.IsPresent)" -cp $classpath $test 2>&1
        $output | Out-Host
        if ($LASTEXITCODE) {
            $detail = $output | Select-String -Pattern 'Exception|Error|Caused by' | Select-Object -First 4
            if ($env:GITHUB_ACTIONS -eq 'true') { Write-Host "::error title=${test}::$($detail -join ' ')" }
            throw "Failed $test"
        }
    }
} finally {
    Pop-Location
    Remove-Item -LiteralPath $temp -Recurse -Force
}
