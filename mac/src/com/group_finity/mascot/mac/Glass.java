package com.group_finity.mascot.mac;

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.nio.file.Path;
import java.util.WeakHashMap;
import javax.swing.JWindow;

/** Optional native material. Keep SwiftUI out of the process on older systems. */
final class Glass {
    private static native boolean ready();
    private static native boolean display(JWindow owner, int[] pixels, int w, int h, int crop, int opacity, long id);
    static native void clear(JWindow owner);

    static final boolean AVAILABLE = load();

    // Only accessed by the event thread. Independent pets share immutable poses,
    // but never the window or its opacity. Resizing creates new raster images.
    private static final WeakHashMap<BufferedImage, Long> poses = new WeakHashMap<>();
    private static long serial;

    private static boolean load() {
        if (Boolean.getBoolean("mansui.noGlass")) return false;
        try {
            if (Integer.parseInt(System.getProperty("os.version").split("[.]")[0]) < 26) return false;
            String path = System.getProperty("mansui.dock.library");
            if (path == null) return false;
            System.load(Path.of(path).resolveSibling("libManSuiGlass.dylib").toString());
            return ready();
        } catch (LinkageError | RuntimeException error) {
            System.err.println("Liquid Glass unavailable: " + error);
            return false;
        }
    }

    static boolean show(JWindow owner, BufferedImage image, int crop, int opacity) {
        if (!AVAILABLE || !(image.getRaster().getDataBuffer() instanceof DataBufferInt pixels)) return false;
        long id = poses.computeIfAbsent(image, key -> ++serial);
        return display(owner, pixels.getData(), image.getWidth(), image.getHeight(), crop, opacity, id);
    }
}
