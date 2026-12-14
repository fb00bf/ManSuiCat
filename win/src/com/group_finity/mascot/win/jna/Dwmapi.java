/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.win.jna;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.win32.StdCallLibrary;

public interface Dwmapi extends StdCallLibrary {
    Dwmapi INSTANCE = Native.load("Dwmapi", Dwmapi.class);
    int DWMWA_EXTENDED_FRAME_BOUNDS = 9;
    int DWMWA_CLOAKED = 14;

    int DwmGetWindowAttribute(Pointer window, int attribute, IntByReference value, int size);
    int DwmGetWindowAttribute(Pointer window, int attribute, RECT value, int size);
}
