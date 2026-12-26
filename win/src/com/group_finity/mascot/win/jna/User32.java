/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.win.jna;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.win32.StdCallLibrary;

public interface User32 extends StdCallLibrary {
    User32 INSTANCE = Native.load("User32", User32.class);
    int GWL_EXSTYLE = -20;
    int GW_HWNDFIRST = 0;
    int GW_HWNDNEXT = 2;
    int WS_EX_TOPMOST = 0x0008;
    int WS_EX_TRANSPARENT = 0x0020;
    int WS_EX_LAYERED = 0x80000;
    int WS_EX_TOOLWINDOW = 0x80;
    int WS_EX_NOACTIVATE = 0x08000000;
    int SWP_NOSIZE = 0x0001;
    int SWP_NOMOVE = 0x0002;
    int SWP_NOZORDER = 0x0004;
    int SWP_NOACTIVATE = 0x0010;
    int SWP_NOOWNERZORDER = 0x0200;
    int SWP_ASYNCWINDOWPOS = 0x4000;
    int VK_LBUTTON = 1;

    Pointer GetForegroundWindow();
    Pointer GetWindow(Pointer window, int command);
    Pointer GetShellWindow();
    short GetAsyncKeyState(int key);
    int GetWindowThreadProcessId(Pointer window, IntByReference processId);
    int SetWindowLongW(Pointer window, int index, int value);
    int GetWindowLongW(Pointer window, int index);
    boolean IsWindowVisible(Pointer window);
    boolean IsIconic(Pointer window);
    boolean IsZoomed(Pointer window);
    int GetWindowTextW(Pointer window, char[] text, int length);
    boolean GetWindowRect(Pointer window, RECT rect);
    boolean SetWindowPos(Pointer window, Pointer after, int x, int y, int width, int height, int flags);
}
