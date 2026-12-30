#Requires -Version 5.1
# The full test needs a clean account. -PortableOnly isolates the ZIP's settings.
param(
    [string]$ReleaseDir = (Join-Path $PSScriptRoot '..\dist\release'),
    [switch]$PortableOnly
)
$ErrorActionPreference = 'Stop'
$zip = @(Get-ChildItem -LiteralPath $ReleaseDir -Filter 'ManSuiCat-*-windows-x64-portable.zip')
if ($zip.Count -ne 1) { throw 'Expected one Windows ZIP.' }
$temp = Join-Path $env:TEMP ("ManSuiCat Test " + [guid]::NewGuid())
if ($PortableOnly) {
    $state = Join-Path $temp 'profile\ManSuiCat'
} else {
    $setup = @(Get-ChildItem -LiteralPath $ReleaseDir -Filter 'ManSuiCat-*-windows-x64-setup.exe')
    if ($setup.Count -ne 1) { throw 'Expected one Windows setup.' }
    $install = Join-Path $env:LOCALAPPDATA 'Programs\ManSuiCat'
    $uninstall = Join-Path $install 'Uninstall.exe'
    $custom = Join-Path $temp ("Custom " + [char]0x6EE1 + [char]0x7A57)
    $customUninstall = Join-Path $custom 'Uninstall.exe'
    $state = Join-Path $env:LOCALAPPDATA 'ManSuiCat'
    $shortcut = Join-Path ([Environment]::GetFolderPath('Programs')) 'ManSuiCat.lnk'
    $registry = 'HKCU:\Software\Microsoft\Windows\CurrentVersion\Uninstall\ManSuiCat'
    foreach ($path in @($install, $state, $shortcut, $registry)) {
        if (Test-Path -LiteralPath $path) { throw "Use a clean test account. Already present: $path" }
    }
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
    [StructLayout(LayoutKind.Sequential)] struct Point { public int X, Y; }
    [StructLayout(LayoutKind.Sequential)] struct Rect { public int Left, Top, Right, Bottom; }
    [StructLayout(LayoutKind.Sequential)] struct MonitorInfo {
        public int Size;
        public Rect Screen, Work;
        public int Flags;
    }
    [DllImport("user32.dll")] static extern bool GetWindowRect(IntPtr handle, out Rect rect);
    [DllImport("user32.dll")] static extern IntPtr MonitorFromWindow(IntPtr handle, int flags);
    [DllImport("user32.dll", CharSet = CharSet.Unicode)]
    static extern bool GetMonitorInfo(IntPtr monitor, ref MonitorInfo info);
    [DllImport("user32.dll")] static extern IntPtr WindowFromPoint(Point point);
    [DllImport("user32.dll")] static extern IntPtr GetAncestor(IntPtr handle, int flags);
    public static string Sample { get; private set; }

    // WS_VISIBLE can describe a fully transparent window or one outside the desktop.
    // Windows hit-tests nonzero alpha pixels and passes through the transparent ones.
    static bool HasSprite(IntPtr handle) {
        Rect rect, after;
        if (!GetWindowRect(handle, out rect)) return false;
        int width = rect.Right - rect.Left, height = rect.Bottom - rect.Top;
        Sample = String.Format("bounds {0},{1} {2}x{3}", rect.Left, rect.Top, width, height);
        var monitor = MonitorFromWindow(handle, 0);
        var info = new MonitorInfo { Size = Marshal.SizeOf(typeof(MonitorInfo)) };
        if (monitor == IntPtr.Zero || !GetMonitorInfo(monitor, ref info)) return false;
        var work = info.Work;
        int hits = 0, through = 0;
        const int grid = 9;
        for (int row = 0; row < grid; row++) {
            for (int col = 0; col < grid; col++) {
                var p = new Point {
                    X = rect.Left + (2 * col + 1) * width / (2 * grid),
                    Y = rect.Top + (2 * row + 1) * height / (2 * grid)
                };
                if (p.X < work.Left || p.X >= work.Right || p.Y < work.Top || p.Y >= work.Bottom) continue;
                var target = WindowFromPoint(p);
                if (target == handle || GetAncestor(target, 2) == handle) hits++;
                else through++;
            }
        }
        Sample += String.Format(", sprite {0}, pass-through {1} of {2} points", hits, through, grid * grid);
        // Allow the transparent padding to extend beyond the work area. Discard
        // samples straddling a move so the old position cannot fake transparency.
        return hits + through >= grid * grid / 2 && hits >= 5 && through >= 5
            && GetWindowRect(handle, out after) && rect.Equals(after);
    }

    public static int Count(uint processId) {
        int count = 0;
        EnumWindows(delegate(IntPtr handle, IntPtr arg) {
            uint id;
            Rect bounds;
            GetWindowThreadProcessId(handle, out id);
            if (id == processId && IsWindowVisible(handle) && GetWindowRect(handle, out bounds)
                    && bounds.Right - bounds.Left >= 64 && bounds.Bottom - bounds.Top >= 64) {
                var name = new StringBuilder(128);
                GetClassName(handle, name, name.Capacity);
                if (name.ToString() == "SunAwtWindow") count++;
            }
            return true;
        }, IntPtr.Zero);
        return count;
    }

    public static bool Visible(uint processId) {
        Sample = "No visible AWT window";
        bool found = false;
        EnumWindows(delegate(IntPtr handle, IntPtr arg) {
            uint id;
            GetWindowThreadProcessId(handle, out id);
            if (id == processId && IsWindowVisible(handle)) {
                var name = new StringBuilder(128);
                GetClassName(handle, name, name.Capacity);
                found = name.ToString() == "SunAwtWindow" && HasSprite(handle);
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
                $junction = (Get-Item -LiteralPath $_.Path -ErrorAction SilentlyContinue).Directory.Parent
                if ($junction.Target) {
                    $actual = [PetWindows]::LongPath((Join-Path ([string]$junction.Target) 'bin\javaw.exe'))
                }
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

function Wait-PetWindow([string]$Root, [int]$ExpectedId = 0) {
    $timeout = [DateTime]::UtcNow.AddSeconds(30)
    do {
        Start-Sleep -Milliseconds 250
        $processes = @(Get-PetProcess $Root)
        if ($processes.Count -eq 1 -and [PetWindows]::Visible($processes[0].Id)) {
            if ($ExpectedId -and $ExpectedId -ne $processes[0].Id) { throw 'Second launch replaced the original pet.' }
            Write-Host "Pet window $($processes[0].Id) $([PetWindows]::Sample)"
            return $processes[0].Id
        }
    } while ([DateTime]::UtcNow -lt $timeout)
    Write-Host "Matching Java processes: $($processes.Count), lock file: $(Test-Path (Join-Path $state 'ManSuiCat.lock'))"
    foreach ($candidate in $processes) {
        Write-Host "Window: $($candidate.MainWindowTitle) ($($candidate.Id))"
    }
    if ($env:GITHUB_ACTIONS -eq 'true') {
        Get-Process -Name javaw -ErrorAction SilentlyContinue | Format-List Id,Path,MainWindowTitle | Out-Host
    }
    throw "Expected one visible pet with transparent padding in $Root. Last sample: $([PetWindows]::Sample)"
}

function Test-PetLauncher([string]$Root, [int]$ExpectedCount = 0) {
    $oldPath = $env:PATH
    $oldJava = $env:JAVA_HOME
    $oldLocal = $env:LOCALAPPDATA
    try {
        $env:PATH = "$env:SystemRoot\System32;$env:SystemRoot"
        $env:JAVA_HOME = $null
        if ($PortableOnly) { $env:LOCALAPPDATA = Split-Path -Parent $state }
        $first = Start-PetLauncher $Root
        $originalId = Wait-PetWindow $Root
        if (!(Test-Path (Join-Path $state 'ManSuiCat.lock'))) { throw 'Unexpected state directory.' }
        $second = Start-PetLauncher $Root
        Start-Sleep -Seconds 4
        [void](Wait-PetWindow $Root $originalId)
        if ($ExpectedCount) {
            $count = [PetWindows]::Count($originalId)
            if ($count -ne $ExpectedCount) { throw "Expected $ExpectedCount restored pets after a repeat launch, got $count" }
            Write-Host "Restored $count saved pet windows with the bundled runtime"
        }
        Write-Host "Verified desktop pet and single-instance launch in $Root"
    } finally {
        $env:PATH = $oldPath
        $env:JAVA_HOME = $oldJava
        $env:LOCALAPPDATA = $oldLocal
        foreach ($pet in (Get-PetProcess $Root)) {
            $pet.Kill()
            $pet.WaitForExit()
        }
        foreach ($launcher in @($first, $second)) { if ($launcher -and !$launcher.WaitForExit(6000)) { throw "Launcher did not clean up." } }
    }
}

function Invoke-PetSetup([string]$Destination, [switch]$ExpectFailure) {
    # NSIS requires /D= to be last and unquoted, even with spaces.
    $arguments = '/S'
    if ($Destination) { $arguments += " /D=$Destination" }
    $result = Start-Process -FilePath $setup[0].FullName -ArgumentList $arguments -WindowStyle Hidden -Wait -PassThru
    if (($result.ExitCode -ne 0) -ne [bool]$ExpectFailure) {
        throw "Unexpected setup exit code $($result.ExitCode) for $arguments"
    }
}

try {
    Expand-Archive -LiteralPath $zip[0].FullName -DestinationPath $temp
    Test-PetLauncher (Join-Path $temp 'ManSuiCat')
    if (!$PortableOnly) {
        Invoke-PetSetup
        if ((Get-ItemProperty $registry).InstallLocation -ne $install -or !(Test-Path $shortcut)) {
            throw 'Setup failed to register the application.'
        }
        Test-PetLauncher $install

        [void][IO.Directory]::CreateDirectory($custom)
        $collision = Join-Path $custom 'ManSuiCat.exe'
        [IO.File]::WriteAllText($collision, 'unrelated')
        Invoke-PetSetup $custom -ExpectFailure
        if ([IO.File]::ReadAllText($collision) -ne 'unrelated') { throw 'Setup overwrote an unrelated file.' }
        Remove-Item -LiteralPath $collision

        $lock = [IO.File]::Open((Join-Path $state 'ManSuiCat.lock'), 'Open', 'ReadWrite', 'None')
        try { Invoke-PetSetup $custom -ExpectFailure } finally { $lock.Dispose() }
        if (!(Test-Path $uninstall) -or (Test-Path $customUninstall)) { throw 'Setup ignored the instance lock.' }
        Invoke-PetSetup $custom
        if ((Test-Path $install) -or !(Test-Path $customUninstall) -or
            (Get-ItemProperty $registry).InstallLocation -ne $custom) { throw 'Moving the installation failed.' }
        $personal = Join-Path $custom 'app\personal.txt'
        [IO.File]::WriteAllText($personal, 'keep')
        Invoke-PetSetup
        if ((Get-ItemProperty $registry).InstallLocation -ne $custom) { throw 'Setup forgot the chosen folder.' }
        Test-PetLauncher $custom
    }
    $chinese = Join-Path $temp ("ManSuiCat " + [char]0x6EE1 + [char]0x7A57)
    Rename-Item -LiteralPath (Join-Path $temp 'ManSuiCat') -NewName (Split-Path -Leaf $chinese)
    # This test uses a temporary profile or a verified clean account. Exercise
    # the real launcher with all three characters and a duplicate in the same save.
    $conf = Join-Path $state 'conf'
    [void][IO.Directory]::CreateDirectory($conf)
    [IO.File]::WriteAllText((Join-Path $conf 'settings.properties'), "Breeding=false`nScaling=1.0`nMascotLimit=4`n")
    $pets = Join-Path $conf 'pets.json'
    $saved = '{"version":1,"pets":[{"character":"mansui","x":0.2},{"character":"lin-pianpian","x":0.4},{"character":"qionghua","x":0.6},{"character":"mansui","x":0.8,"normalOpacity":70}]}'
    [IO.File]::WriteAllText($pets, $saved)
    Test-PetLauncher $chinese 4
    if ([IO.File]::ReadAllText($pets) -ne $saved) { throw 'Duplicate launch changed the pet save.' }
    if (!(Test-Path (Join-Path $chinese 'runtime\bin\javaw.exe'))) { throw 'Runtime disappeared.' }
} finally {
    if (!$PortableOnly) {
        if (Test-Path $customUninstall) { $uninstall = $customUninstall }
        if (Test-Path $uninstall) {
            $result = Start-Process -FilePath $uninstall -ArgumentList '/S' -WindowStyle Hidden -Wait -PassThru
            if ($result.ExitCode -ne 0 -or (Test-Path $uninstall)) { throw 'Uninstall failed.' }
            if ($personal -and [IO.File]::ReadAllText($personal) -ne 'keep') { throw 'Uninstall altered an unrelated file.' }
        }
    }
    if (Test-Path $temp) { Remove-Item -LiteralPath $temp -Recurse -Force }
}
if ($PortableOnly) {
    Write-Host 'Windows portable checks passed.'
    return
}
if ((Test-Path $install) -or (Test-Path $registry) -or (Test-Path $shortcut)) {
    throw 'Files or registrations left after uninstall.'
}
if (!(Test-Path (Join-Path $state 'ManSuiCat.lock'))) { throw 'Uninstall removed user data.' }
Remove-Item -LiteralPath $state -Recurse -Force
Write-Host 'Windows package checks passed.'
