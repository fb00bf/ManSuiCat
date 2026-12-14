Unicode true
RequestExecutionLevel user
Name "ManSuiCat"
VIProductVersion "${VERSION}.0"
VIAddVersionKey "ProductName" "ManSuiCat"
VIAddVersionKey "ProductVersion" "${VERSION}"
VIAddVersionKey "FileVersion" "${VERSION}"
VIAddVersionKey "LegalCopyright" "Man Sui Companion contributors"

!ifdef LAUNCHER

; A GUI executable with no dependency on PATH, JAVA_HOME, PowerShell or a console.
VIAddVersionKey "FileDescription" "ManSuiCat"
OutFile "ManSuiCat\ManSuiCat.exe"
Icon "ManSuiCat\app\ManSuiCat.ico"
SilentInstall silent
AutoCloseWindow true

Section
    IfFileExists "$EXEDIR\app\pack\conf\settings.properties" 0 failed
    IfFileExists "$EXEDIR\app\ManSuiCat.jar" 0 failed
    ; HotSpot 17 still uses the system code page to load some Windows DLLs.
    ; If this folder doesn't round-trip, expose the runtime under a temporary
    ; ASCII name for this process only. No extra JVM copy or administrator rights.
    System::Call 'kernel32::WideCharToMultiByte(i 0, i 0, w "$EXEDIR", i -1, m .r1, i ${NSIS_MAX_STRLEN}, p 0, p 0) i.r2'
    StrCmp $1 "$EXEDIR" normal
    InitPluginsDir
    System::Call 'kernel32::SetEnvironmentVariableW(w "MANSUI_RUNTIME", w "$EXEDIR\runtime")'
    SetOutPath "$PLUGINSDIR"
    nsExec::Exec '"$SYSDIR\cmd.exe" /D /V:OFF /C mklink /J jre "%MANSUI_RUNTIME%"'
    Pop $2
    StrCmp $2 "0" 0 failed
    SetOutPath "$EXEDIR\app\pack"
    ExecWait '"$PLUGINSDIR\jre\bin\javaw.exe" -cp "${CLASSPATH}" com.group_finity.mascot.Main' $2
    StrCpy $3 0
    IfErrors 0 +2
    StrCpy $3 1
    RMDir "$PLUGINSDIR\jre"
    StrCmp $3 1 failed
    SetErrorLevel $2
    Goto done
normal:
    SetOutPath "$EXEDIR\app\pack"
    IfErrors failed
    Exec '"$EXEDIR\runtime\bin\javaw.exe" -cp "${CLASSPATH}" com.group_finity.mascot.Main'
    IfErrors failed
    SetErrorLevel 0
    Goto done
failed:
    MessageBox MB_ICONSTOP "Cannot start ManSuiCat. Please extract the entire ZIP or reinstall the app."
    SetErrorLevel 1
done:
SectionEnd

!else

!include "MUI2.nsh"
!include "x64.nsh"
!define APPDIR "$LOCALAPPDATA\Programs\ManSuiCat"
!define KEY "Software\Microsoft\Windows\CurrentVersion\Uninstall\ManSuiCat"
!define RUN_KEY "Software\Microsoft\Windows\CurrentVersion\Run"
Var OldDir
VIAddVersionKey "FileDescription" "ManSuiCat Setup"
OutFile "ManSuiCatInstaller.exe"
InstallDir "${APPDIR}"
InstallDirRegKey HKCU "${KEY}" "InstallLocation"
AllowSkipFiles off
SetCompressor /SOLID zlib
!define MUI_ICON "ManSuiCat\app\ManSuiCat.ico"
!define MUI_UNICON "ManSuiCat\app\ManSuiCat.ico"
!insertmacro MUI_PAGE_WELCOME
!define MUI_PAGE_CUSTOMFUNCTION_LEAVE CheckDestination
!insertmacro MUI_PAGE_DIRECTORY
!insertmacro MUI_PAGE_INSTFILES
!define MUI_FINISHPAGE_RUN "$INSTDIR\ManSuiCat.exe"
!insertmacro MUI_PAGE_FINISH
!insertmacro MUI_UNPAGE_CONFIRM
!insertmacro MUI_UNPAGE_INSTFILES
!insertmacro MUI_LANGUAGE "English"
!insertmacro MUI_LANGUAGE "SimpChinese"
LangString CloseApp ${LANG_ENGLISH} "Please exit ManSuiCat and try again."
LangString CloseApp ${LANG_SIMPCHINESE} "请先退出 ManSuiCat，然后重试。"
LangString Conflict ${LANG_ENGLISH} "This folder contains conflicting files. Please choose a new folder for ManSuiCat."
LangString Conflict ${LANG_SIMPCHINESE} "此目录中存在同名文件或文件夹，请为 ManSuiCat 另选一个目录。"
LangString NotInstalled ${LANG_ENGLISH} "This folder does not match the registered ManSuiCat installation. No files were removed."
LangString NotInstalled ${LANG_SIMPCHINESE} "此目录与已登记的 ManSuiCat 安装不符，未删除任何文件。"

; Do not follow junctions in the installed tree during an update or removal.
!macro CheckDirectory Path
    System::Call 'kernel32::GetFileAttributesW(w "${Path}") i.r0'
    ${If} $0 != -1
        IntOp $0 $0 & 0x400
        IntCmp $0 0 +2
        Goto unknown
    ${EndIf}
!macroend

; Accept the original fixed-location package as well as custom installations.
; A stale registration alone never authorizes overwriting or removing files.
!macro ReadInstalledDirectory
    ReadRegStr $OldDir HKCU "${KEY}" "InstallLocation"
    StrCmp $OldDir "" unknown
    ReadRegStr $0 HKCU "${KEY}" "UninstallString"
    StrCmp $0 '"$OldDir\Uninstall.exe"' 0 unknown
    IfFileExists "$OldDir\Uninstall.exe" 0 unknown
    IfFileExists "$OldDir\ManSuiCat.exe" 0 unknown
    IfFileExists "$OldDir\app\ManSuiCat.jar" 0 unknown
    IfFileExists "$OldDir\runtime\bin\javaw.exe" 0 unknown
    !insertmacro CheckDirectory "$OldDir"
    !include "directories.nsh"
    Goto known
unknown:
    StrCpy $OldDir ""
known:
!macroend

Function CheckDestination
    !insertmacro ReadInstalledDirectory
    StrCmp $INSTDIR "" conflict
    StrCmp $INSTDIR $OldDir ok
    ; A new destination may contain unrelated files. Reserve only these names.
    IfFileExists "$INSTDIR\app" conflict
    IfFileExists "$INSTDIR\runtime" conflict
    IfFileExists "$INSTDIR\ManSuiCat.exe" conflict
    IfFileExists "$INSTDIR\Uninstall.exe" conflict
    Goto ok
conflict:
    MessageBox MB_OK|MB_ICONSTOP "$(Conflict)" /SD IDOK
    Abort
ok:
    ClearErrors
FunctionEnd

; Delete only names from the payload. Nonempty directories always survive.
!macro RemovePackage
    !include "remove.nsh"
    Delete "$OldDir\Uninstall.exe"
    RMDir "$OldDir"
!macroend

; The lock file persists after exit. An exclusive open distinguishes a live instance.
!macro RequireClosed
    IfFileExists "$LOCALAPPDATA\ManSuiCat\ManSuiCat.lock" 0 closed
    System::Call 'kernel32::CreateFileW(w "$LOCALAPPDATA\ManSuiCat\ManSuiCat.lock", i 0x80000000, i 0, p 0, i 3, i 0, p 0) p.r0'
    ${If} $0 == -1
        MessageBox MB_OK|MB_ICONSTOP "$(CloseApp)" /SD IDOK
        Abort
    ${EndIf}
    System::Call 'kernel32::CloseHandle(p r0)'
closed:
!macroend

Section
    ${IfNot} ${RunningX64}
        MessageBox MB_OK|MB_ICONSTOP "ManSuiCat requires 64-bit Windows." /SD IDOK
        Abort
    ${EndIf}
    !insertmacro RequireClosed
    ; Repeat validation for /S and /D=, which skip the directory page.
    Call CheckDestination
    SetOutPath "$INSTDIR"
    File /r "ManSuiCat\*"
    WriteUninstaller "$INSTDIR\Uninstall.exe"
    CreateShortcut "$SMPROGRAMS\ManSuiCat.lnk" "$INSTDIR\ManSuiCat.exe"
    WriteRegStr HKCU "${KEY}" "DisplayName" "ManSuiCat"
    WriteRegStr HKCU "${KEY}" "DisplayVersion" "${VERSION}"
    WriteRegStr HKCU "${KEY}" "DisplayIcon" "$INSTDIR\ManSuiCat.exe"
    WriteRegStr HKCU "${KEY}" "InstallLocation" "$INSTDIR"
    WriteRegStr HKCU "${KEY}" "UninstallString" '"$INSTDIR\Uninstall.exe"'
    WriteRegDWORD HKCU "${KEY}" "NoModify" 1
    WriteRegDWORD HKCU "${KEY}" "NoRepair" 1
    IfErrors failed
    ; Keep the previous installation intact until its replacement is ready.
    ${If} $OldDir != ""
    ${AndIf} $OldDir != $INSTDIR
        ; Preserve an existing opt-in when the user moves this installation.
        SetRegView 64
        ReadRegStr $0 HKCU "${RUN_KEY}" "ManSuiCat"
        ${If} $0 == '"$OldDir\ManSuiCat.exe"'
            WriteRegStr HKCU "${RUN_KEY}" "ManSuiCat" '"$INSTDIR\ManSuiCat.exe"'
        ${EndIf}
        SetRegView 32
        ClearErrors
        !insertmacro RemovePackage
    ${EndIf}
    Goto done
failed:
    Abort
done:
SectionEnd

Section "Uninstall"
    !insertmacro RequireClosed
    !insertmacro ReadInstalledDirectory
    ${If} $OldDir == ""
    ${OrIf} $OldDir != $INSTDIR
        MessageBox MB_OK|MB_ICONSTOP "$(NotInstalled)" /SD IDOK
        Abort
    ${EndIf}
    Delete "$SMPROGRAMS\ManSuiCat.lnk"
    ; A portable copy can have its own registration. Never remove that entry.
    SetRegView 64
    ReadRegStr $0 HKCU "${RUN_KEY}" "ManSuiCat"
    ${If} $0 == '"$OldDir\ManSuiCat.exe"'
        DeleteRegValue HKCU "${RUN_KEY}" "ManSuiCat"
    ${EndIf}
    SetRegView 32
    ClearErrors
    DeleteRegKey HKCU "${KEY}"
    !insertmacro RemovePackage
SectionEnd
!endif
