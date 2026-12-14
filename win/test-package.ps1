#Requires -Version 5.1
# Run on a fresh Windows desktop / CI worker. Do not touch existing installations.
param([string]$ReleaseDir = (Join-Path $PSScriptRoot '..\dist\release'))
$ErrorActionPreference = 'Stop'
$setup = @(Get-ChildItem -LiteralPath $ReleaseDir -Filter 'ManSuiCat-*-windows-x64-setup.exe')
$zip = @(Get-ChildItem -LiteralPath $ReleaseDir -Filter 'ManSuiCat-*-windows-x64-portable.zip')
if ($setup.Count -ne 1 -or $zip.Count -ne 1) { throw 'Expected one Windows setup and one ZIP.' }
$install = Join-Path $env:LOCALAPPDATA 'Programs\ManSuiCat'
$state = Join-Path $env:LOCALAPPDATA 'ManSuiCat'
$shortcut = Join-Path ([Environment]::GetFolderPath('Programs')) 'ManSuiCat.lnk'
$registry = 'HKCU:\Software\Microsoft\Windows\CurrentVersion\Uninstall\ManSuiCat'
foreach ($path in @($install, $state, $shortcut, $registry)) {
    if (Test-Path -LiteralPath $path) { throw "Use a clean test account. Already present: $path" }
}

# JWindow has no title, and a Java error dialog can also keep javaw running.
# Check the visible AWT window class and its owning process directly.
Add-Type -TypeDefinition @'
using System;
using System.Text;
using System.Runtime.InteropServices;
public static class PetWindows {
    [DllImport("kernel32.dll", CharSet=CharSet.Unicode, SetLastError=true)]
    private static extern int GetLongPathName(string path, StringBuilder dest, int len);
    [DllImport("kernel32.dll", CharSet=CharSet.Unicode, SetLastError=true)]
    private static extern int GetShortPathName(string path, StringBuilder dest, int len);
    public static string ShortPath(string path) {
        var result = new StringBuilder(32768);
        return GetShortPathName(path, result, result.Capacity) > 0 ? result.ToString() : path;
    }
    public static string LongPath(string path) {
        var result = new StringBuilder(32768);
        return GetLongPathName(path, result, result.Capacity) > 0 ? result.ToString() : path;
    }
    private delegate bool Visitor(IntPtr window, IntPtr arg);
    [DllImport("user32.dll")] static extern bool EnumWindows(Visitor callback, IntPtr arg);
    [DllImport("user32.dll")] static extern bool IsWindowVisible(IntPtr handle);
    [DllImport("user32.dll")] static extern uint GetWindowThreadProcessId(IntPtr handle, out uint id);
    [DllImport("user32.dll", CharSet = CharSet.Unicode)]
    static extern int GetClassName(IntPtr handle, StringBuilder name, int size);
    public static bool Visible(uint processId) {
        bool found = false;
        EnumWindows(delegate(IntPtr handle, IntPtr arg) {
            uint id;
            GetWindowThreadProcessId(handle, out id);
            if (id == processId && IsWindowVisible(handle)) {
                var name = new StringBuilder(128);
                GetClassName(handle, name, name.Capacity);
                found = name.ToString() == "SunAwtWindow";
            }
            return !found;
        }, IntPtr.Zero);
        return found;
    }
}
'@

function Get-PetProcess([string]$Root) {
    $binary = [PetWindows]::LongPath((Join-Path $Root 'runtime\bin\javaw.exe'))
    Get-Process -Name javaw -ErrorAction SilentlyContinue | Where-Object {
        if ($_.Path) {
            $actual = [PetWindows]::LongPath($_.Path)
            if ($actual -match '\\jre\\bin\\javaw.exe$') {
                $junction = (Get-Item -LiteralPath $_.Path).Directory.Parent
                $actual = [PetWindows]::LongPath((Join-Path $junction.Target 'bin\javaw.exe'))
            }
            $actual -eq $binary
        }
    }
}

function Start-PetLauncher([string]$Root) {
    $launcher = Start-Process -FilePath (Join-Path $Root 'ManSuiCat.exe') -PassThru
    if (!$launcher.WaitForExit(1500) -and $Root -match '[^\x00-\x7F]') { return $launcher }
    if (!$launcher.WaitForExit(15000)) {
        $launcher.Kill()
        throw 'The launcher did not finish.'
    }
    if ($launcher.ExitCode -ne 0) { throw "Launcher failed ($($launcher.ExitCode))" }
}

function Test-PetLauncher([string]$Root) {
    $oldPath = $env:PATH
    $oldJava = $env:JAVA_HOME
    try {
        $env:PATH = "$env:SystemRoot\System32;$env:SystemRoot"
        $env:JAVA_HOME = $null
        $first = Start-PetLauncher $Root
        $timeout = [DateTime]::UtcNow.AddSeconds(30)
        do {
            Start-Sleep -Milliseconds 250
            $processes = @(Get-PetProcess $Root)
            if ($processes.Count -eq 1 -and [PetWindows]::Visible($processes[0].Id)) { break }
            if ([DateTime]::UtcNow -gt $timeout) {
                Write-Host "Matching Java processes: $($processes.Count), lock file: $(Test-Path (Join-Path $state 'ManSuiCat.lock'))"
                foreach ($candidate in $processes) {
                    Write-Host "Window: $($candidate.MainWindowTitle) ($($candidate.Id))"
                }
                if ($env:GITHUB_ACTIONS -eq 'true') {
                    Get-Process -Name javaw -ErrorAction SilentlyContinue | Format-List Id,Path,MainWindowTitle | Out-Host
                    $testRoot = [PetWindows]::ShortPath($Root)
                    Write-Host "Testing runtime from $testRoot"
                    Push-Location (Join-Path $testRoot 'app\pack')
                    try {
                        $diagnostic = Start-Process -FilePath (Join-Path $testRoot 'runtime\bin\java.exe') -ArgumentList '-Djava.home=..\..\runtime -cp "..\ManSuiCat.jar;..\deps\*" com.group_finity.mascot.Main' -NoNewWindow -PassThru
                        if (!$diagnostic.WaitForExit(6000)) { $diagnostic.Kill() } else { Write-Host "Exit code $($diagnostic.ExitCode)" }
                    } finally { Pop-Location }
                }
                throw "No visible pet in $Root"
            }
        } while ($true)
        if (!(Test-Path (Join-Path $state 'ManSuiCat.lock'))) { throw 'Unexpected state directory.' }
        $second = Start-PetLauncher $Root
        Start-Sleep -Seconds 4
        $after = @(Get-PetProcess $Root)
        if ($after.Count -ne 1 -or $after[0].Id -ne $processes[0].Id -or
            ![PetWindows]::Visible($after[0].Id)) { throw 'Single-instance check failed.' }
        Write-Host "Verified desktop pet and single-instance launch in $Root"
    } finally {
        $env:PATH = $oldPath
        $env:JAVA_HOME = $oldJava
        foreach ($pet in (Get-PetProcess $Root)) {
            $pet.Kill()
            $pet.WaitForExit()
        }
        foreach ($launcher in @($first, $second)) { if ($launcher) { [void]$launcher.WaitForExit(6000) } }
    }
}

$temp = Join-Path $env:TEMP ("ManSuiCat Test " + [guid]::NewGuid())
$uninstall = Join-Path $install 'Uninstall.exe'
try {
    Expand-Archive -LiteralPath $zip[0].FullName -DestinationPath $temp
    Test-PetLauncher (Join-Path $temp 'ManSuiCat')
    $result = Start-Process -FilePath $setup[0].FullName -ArgumentList '/S' -Wait -PassThru
    if ($result.ExitCode -ne 0 -or !(Test-Path $registry) -or !(Test-Path $shortcut)) {
        throw 'Setup failed to register the application.'
    }
    Test-PetLauncher $install
    $chinese = Join-Path $temp ("ManSuiCat " + [char]0x6EE1 + [char]0x7A57)
    Rename-Item -LiteralPath (Join-Path $temp 'ManSuiCat') -NewName (Split-Path -Leaf $chinese)
    Test-PetLauncher $chinese
    if (!(Test-Path (Join-Path $chinese 'runtime\bin\javaw.exe'))) { throw 'Runtime disappeared.' }
} finally {
    if (Test-Path $uninstall) {
        $result = Start-Process -FilePath $uninstall -ArgumentList '/S' -Wait -PassThru
        if ($result.ExitCode -ne 0) { throw 'Uninstall failed.' }
    }
    if (Test-Path $temp) { Remove-Item -LiteralPath $temp -Recurse -Force }
}
if ((Test-Path $install) -or (Test-Path $registry) -or (Test-Path $shortcut)) {
    throw 'Files or registrations left after uninstall.'
}
if (!(Test-Path (Join-Path $state 'ManSuiCat.lock'))) { throw 'Uninstall removed user data.' }
Remove-Item -LiteralPath $state -Recurse -Force
Write-Host 'Windows package checks passed.'
