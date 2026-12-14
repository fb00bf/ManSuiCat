/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.win;

import com.group_finity.mascot.Main;
import com.group_finity.mascot.environment.Area;
import com.group_finity.mascot.environment.Environment;
import com.group_finity.mascot.win.jna.Dwmapi;
import com.group_finity.mascot.win.jna.Gdi32;
import com.group_finity.mascot.win.jna.RECT;
import com.group_finity.mascot.win.jna.User32;
import com.sun.jna.NativeLong;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.LongByReference;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.logging.Logger;

class WindowsEnvironment
extends Environment {
    private static HashMap<Pointer, Boolean> ieCache = new LinkedHashMap<Pointer, Boolean>();
    public static Area workArea = new Area();
    public static Area activeIE = new Area();
    private static Pointer activeIEobject = null;
    private static String[] windowTitles = null;
    private static final Logger log = Logger.getLogger(WindowsEnvironment.class.getName());

    WindowsEnvironment() {
    }

    private static boolean isIE(Pointer ie) {
        Boolean cachedValue = ieCache.get(ie);
        if (cachedValue != null) {
            return cachedValue;
        }
        char[] title = new char[1024];
        int titleLength = User32.INSTANCE.GetWindowTextW(ie, title, 1024);
        String ieTitle = new String(title, 0, titleLength);
        if (ieTitle.isEmpty() || ieTitle.equals("Program Manager")) {
            ieCache.put(ie, false);
            return false;
        }
        if (windowTitles == null) {
            windowTitles = Main.getInstance().getProperties().getProperty("InteractiveWindows", "").split("/");
        }
        for (String windowTitle : windowTitles) {
            if (windowTitle.trim().isEmpty() || !ieTitle.contains(windowTitle)) continue;
            ieCache.put(ie, true);
            return true;
        }
        ieCache.put(ie, false);
        return false;
    }

    private static IEResult isViableIE(Pointer ie) {
        if (User32.INSTANCE.IsWindowVisible(ie) != 0) {
            LongByReference flagsRef = new LongByReference();
            NativeLong result = Dwmapi.INSTANCE.DwmGetWindowAttribute(ie, 14, flagsRef, 8);
            if (result.longValue() != -2147024809L && (result.longValue() != 0L || flagsRef.getValue() != 0L)) {
                return IEResult.NOT_IE;
            }
            if (User32.INSTANCE.IsZoomed(ie) != 0) {
                return IEResult.INVALID;
            }
            if (WindowsEnvironment.isIE(ie) && User32.INSTANCE.IsIconic(ie) == 0) {
                Rectangle ieRect = WindowsEnvironment.getIERect(ie);
                if (ieRect.intersects(WindowsEnvironment.getScreenRect())) {
                    return IEResult.IE;
                }
                return IEResult.IE_OUT_OF_BOUNDS;
            }
        }
        return IEResult.NOT_IE;
    }

    private static Pointer findActiveIE() {
        activeIEobject = null;
        User32.INSTANCE.EnumWindows((ie, data) -> {
            switch (WindowsEnvironment.isViableIE(ie)) {
                case IE: {
                    activeIEobject = ie;
                    return false;
                }
                case IE_OUT_OF_BOUNDS:
                case NOT_IE: {
                    return true;
                }
            }
            activeIEobject = null;
            return false;
        }, null);
        return activeIEobject;
    }

    private static Rectangle getIERect(Pointer ie) {
        RECT out = new RECT();
        User32.INSTANCE.GetWindowRect(ie, out);
        RECT in = new RECT();
        if (WindowsEnvironment.getWindowRgnBox(ie, in) == 0) {
            in.left = 0;
            in.top = 0;
            in.right = out.right - out.left;
            in.bottom = out.bottom - out.top;
        }
        return new Rectangle(out.left + in.left, out.top + in.top, in.Width(), in.Height());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static int getWindowRgnBox(Pointer window, RECT rect) {
        Pointer hRgn = Gdi32.INSTANCE.CreateRectRgn(0, 0, 0, 0);
        try {
            if (User32.INSTANCE.GetWindowRgn(window, hRgn) == 0) {
                int n = 0;
                return n;
            }
            Gdi32.INSTANCE.GetRgnBox(hRgn, rect);
            int n = 1;
            return n;
        }
        finally {
            Gdi32.INSTANCE.DeleteObject(hRgn);
        }
    }

    private static boolean moveIE(Pointer ie, Rectangle rect) {
        if (ie == null) {
            return false;
        }
        RECT out = new RECT();
        User32.INSTANCE.GetWindowRect(ie, out);
        RECT in = new RECT();
        if (WindowsEnvironment.getWindowRgnBox(ie, in) == 0) {
            in.left = 0;
            in.top = 0;
            in.right = out.right - out.left;
            in.bottom = out.bottom - out.top;
        }
        User32.INSTANCE.MoveWindow(ie, rect.x - in.left, rect.y - in.top, rect.width + out.Width() - in.Width(), rect.height + out.Height() - in.Height(), 1);
        return true;
    }

    private static void restoreAllIEs() {
        User32.INSTANCE.EnumWindows(new User32.WNDENUMPROC(){
            int offset = 25;

            @Override
            public boolean callback(Pointer ie, Pointer data) {
                IEResult result = WindowsEnvironment.isViableIE(ie);
                if (result == IEResult.IE_OUT_OF_BOUNDS) {
                    RECT workArea = new RECT();
                    User32.INSTANCE.SystemParametersInfoW(48, 0, workArea, 0);
                    RECT rect = new RECT();
                    User32.INSTANCE.GetWindowRect(ie, rect);
                    rect.OffsetRect(workArea.left + this.offset - rect.left, workArea.top + this.offset - rect.top);
                    User32.INSTANCE.MoveWindow(ie, rect.left, rect.top, rect.Width(), rect.Height(), 1);
                    User32.INSTANCE.BringWindowToTop(ie);
                    this.offset += 25;
                }
                return true;
            }
        }, null);
    }

    @Override
    public void tick() {
        super.tick();
        workArea.set(WindowsEnvironment.getWorkAreaRect());
        Rectangle ieRect = WindowsEnvironment.getIERect(WindowsEnvironment.findActiveIE());
        activeIE.setVisible(ieRect.intersects(this.getScreen().toRectangle()));
        activeIE.set(ieRect);
    }

    @Override
    public void dispose() {
    }

    @Override
    public void moveActiveIE(Point point) {
        WindowsEnvironment.moveIE(WindowsEnvironment.findActiveIE(), new Rectangle(point.x, point.y, activeIE.getWidth(), activeIE.getHeight()));
    }

    @Override
    public void restoreIE() {
        WindowsEnvironment.restoreAllIEs();
    }

    @Override
    public Area getWorkArea() {
        return workArea;
    }

    @Override
    public Area getActiveIE() {
        return activeIE;
    }

    @Override
    public String getActiveIETitle() {
        Pointer ie = WindowsEnvironment.findActiveIE();
        char[] title = new char[1024];
        int titleLength = User32.INSTANCE.GetWindowTextW(ie, title, 1024);
        return new String(title, 0, titleLength);
    }

    private static Rectangle getWorkAreaRect() {
        RECT rect = new RECT();
        User32.INSTANCE.SystemParametersInfoW(48, 0, rect, 0);
        return new Rectangle(rect.left, rect.top, rect.right - rect.left, rect.bottom - rect.top);
    }

    @Override
    public void refreshCache() {
        ieCache.clear();
        windowTitles = null;
    }

    private static enum IEResult {
        INVALID,
        NOT_IE,
        IE_OUT_OF_BOUNDS,
        IE;

    }
}
