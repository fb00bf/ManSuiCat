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
    ; Java 17's Windows launcher resolves java.dll using the active ANSI code
    ; page. A short path also works with CJK folders on an English Windows host.
    GetFullPathName /SHORT $0 "$EXEDIR"
    StrCmp $0 "" 0 +2
    StrCpy $0 "$EXEDIR"
    ClearErrors
    SetOutPath "$0\app\pack"
    IfErrors failed
    Exec '"$0\runtime\bin\javaw.exe" "-Djava.home=$0\runtime" -cp "${CLASSPATH}" com.group_finity.mascot.Main'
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
VIAddVersionKey "FileDescription" "ManSuiCat Setup"
OutFile "ManSuiCatInstaller.exe"
InstallDir "${APPDIR}"
SetCompressor /SOLID zlib
!define MUI_ICON "ManSuiCat\app\ManSuiCat.ico"
!define MUI_UNICON "ManSuiCat\app\ManSuiCat.ico"
!insertmacro MUI_PAGE_WELCOME
!insertmacro MUI_PAGE_INSTFILES
!define MUI_FINISHPAGE_RUN "$INSTDIR\ManSuiCat.exe"
!insertmacro MUI_PAGE_FINISH
!insertmacro MUI_UNPAGE_CONFIRM
!insertmacro MUI_UNPAGE_INSTFILES
!insertmacro MUI_LANGUAGE "English"
!insertmacro MUI_LANGUAGE "SimpChinese"
LangString CloseApp ${LANG_ENGLISH} "Please exit ManSuiCat and try again."
LangString CloseApp ${LANG_SIMPCHINESE} "请先退出 ManSuiCat，然后重试。"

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
    StrCpy $INSTDIR "${APPDIR}"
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
SectionEnd

Section "Uninstall"
    !insertmacro RequireClosed
    StrCpy $INSTDIR "${APPDIR}"
    Delete "$SMPROGRAMS\ManSuiCat.lnk"
    DeleteRegKey HKCU "${KEY}"
    !include "remove.nsh"
    Delete "$INSTDIR\Uninstall.exe"
    RMDir "$INSTDIR"
SectionEnd
!endif
