/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.win.jna;

import com.group_finity.mascot.win.jna.BITMAPINFOHEADER;
import com.group_finity.mascot.win.jna.RECT;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.win32.StdCallLibrary;

public interface Gdi32
extends StdCallLibrary {
    public static final Gdi32 INSTANCE = Native.load("Gdi32", Gdi32.class);
    public static final int DIB_RGB_COLORS = 0;

    public Pointer CreateCompatibleDC(Pointer var1);

    public Pointer SelectObject(Pointer var1, Pointer var2);

    public int DeleteDC(Pointer var1);

    public Pointer CreateDIBSection(Pointer var1, BITMAPINFOHEADER var2, int var3, com.sun.jna.ptr.PointerByReference var4, Pointer var5, int var6);


    public int DeleteObject(Pointer var1);

    public Pointer CreateRectRgn(int var1, int var2, int var3, int var4);

    public int GetRgnBox(Pointer var1, RECT var2);
}
