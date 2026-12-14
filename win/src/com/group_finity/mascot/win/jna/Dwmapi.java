/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.win.jna;

import com.sun.jna.Native;
import com.sun.jna.NativeLong;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.LongByReference;
import com.sun.jna.win32.StdCallLibrary;

public interface Dwmapi
extends StdCallLibrary {
    public static final Dwmapi INSTANCE = Native.load("Dwmapi", Dwmapi.class);
    public static final int DWMWA_CLOAKED = 14;

    public NativeLong DwmGetWindowAttribute(Pointer var1, int var2, LongByReference var3, int var4);
}
