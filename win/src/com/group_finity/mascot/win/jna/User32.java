/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.win.jna;

import com.group_finity.mascot.win.jna.BLENDFUNCTION;
import com.group_finity.mascot.win.jna.POINT;
import com.group_finity.mascot.win.jna.RECT;
import com.group_finity.mascot.win.jna.SIZE;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.win32.StdCallLibrary;

public interface User32
extends StdCallLibrary {
    public static final User32 INSTANCE = Native.load("User32", User32.class);
    public static final int SM_CXSCREEN = 0;
    public static final int SM_CYSCREEN = 1;
    public static final int SPI_GETWORKAREA = 48;
    public static final int GW_HWNDFIRST = 0;
    public static final int GW_HWNDNEXT = 2;
    public static final int GWL_STYLE = -16;
    public static final int GWL_EXSTYLE = -20;
    public static final int WS_MAXIMIZE = 0x1000000;
    public static final int WS_EX_LAYERED = 524288;
    public static final int ERROR = 0;
    public static final int ULW_ALPHA = 2;

    public int GetSystemMetrics(int var1);

    public int SystemParametersInfoW(int var1, int var2, RECT var3, int var4);

    public Pointer GetForegroundWindow();

    public Pointer GetWindow(Pointer var1, int var2);

    public int IsWindow(Pointer var1);

    public int IsWindowVisible(Pointer var1);

    public int GetWindowLongW(Pointer var1, int var2);

    public int SetWindowLongW(Pointer var1, int var2, int var3);

    public int IsIconic(Pointer var1);

    public int IsZoomed(Pointer var1);

    public int GetWindowTextW(Pointer var1, char[] var2, int var3);

    public int GetClassNameW(Pointer var1, char[] var2, int var3);

    public int GetWindowRect(Pointer var1, RECT var2);

    public int GetWindowRgn(Pointer var1, Pointer var2);

    public int MoveWindow(Pointer var1, int var2, int var3, int var4, int var5, int var6);

    public int BringWindowToTop(Pointer var1);

    public Pointer GetDC(Pointer var1);

    public int ReleaseDC(Pointer var1, Pointer var2);

    public int UpdateLayeredWindow(Pointer var1, Pointer var2, POINT var3, SIZE var4, Pointer var5, POINT var6, int var7, BLENDFUNCTION var8, int var9);

    public boolean EnumWindows(WNDENUMPROC var1, Pointer var2);

    public int SetProcessDPIAware();

    public static interface WNDENUMPROC
    extends StdCallLibrary.StdCallCallback {
        public boolean callback(Pointer var1, Pointer var2);
    }
}
