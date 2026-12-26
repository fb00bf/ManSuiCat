package org.mansui.macos;

import java.util.logging.Logger;

/** All native geometry uses AWT screen points, including on Retina displays. */
public final class Geometry {
    private Geometry() {}

    public static final boolean AVAILABLE = load();

    private static boolean load() {
        try {
            String path = System.getProperty("mansui.dock.library");
            if (path == null) System.loadLibrary("DockGeometry");
            else System.load(path);
            return true;
        } catch (LinkageError error) {
            Logger.getLogger(Geometry.class.getName()).warning(
                    "Native geometry unavailable, using screen insets: " + error.getMessage());
            return false;
        }
    }

    static native int dockSpan(int x, int y, int width, int height, int inset, int[] span);

    private static native void setOverlayLevel(java.awt.Window window, boolean menu);

    private static boolean overlayAvailable = AVAILABLE;

    /** Called on the AWT event thread once the peer has been shown. */
    public static void aboveDock(java.awt.Window window, boolean menu) {
        if (!overlayAvailable) return;
        try {
            setOverlayLevel(window, menu);
        } catch (LinkageError unavailable) {
            overlayAvailable = false;
            Logger.getLogger(Geometry.class.getName()).warning("Using AWT window level: " + unavailable);
        }
    }

    /** Returns 1 for a valid frame, 0 when absent, -1 when reusing an idle sample. */
    public static native int frontWindow(int[] frame, boolean required);

    public static native boolean passThrough(java.awt.Window window);

    public static native String foregroundBundle(int visiblePid);

    public static native boolean moveWindow(int[] frame, int x, int y);

    public static native void restoreWindows(int pid, int x, int y, int width, int height);
}
