package com.group_finity.mascot.win.jna;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.win32.StdCallLibrary;

public interface Kernel32 extends StdCallLibrary {
    Kernel32 INSTANCE = Native.load("Kernel32", Kernel32.class);
    int PROCESS_QUERY_LIMITED_INFORMATION = 0x1000;

    Pointer OpenProcess(int access, boolean inheritHandle, int processId);
    boolean QueryFullProcessImageNameW(Pointer process, int flags, char[] path, IntByReference length);
    int GetPackageFamilyName(Pointer process, IntByReference length, char[] family);
    boolean CloseHandle(Pointer handle);
}
