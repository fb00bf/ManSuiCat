/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.win;

import com.group_finity.mascot.image.NativeImage;
import com.group_finity.mascot.win.jna.BITMAPINFOHEADER;
import com.group_finity.mascot.win.jna.Gdi32;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.PointerByReference;
import java.awt.image.BufferedImage;
import java.lang.ref.Cleaner;

final class WindowsNativeImage implements NativeImage {
    private static final Cleaner CLEANER = Cleaner.create();
    private final Pointer handle;

    WindowsNativeImage(BufferedImage image) {
        // A top-down 32-bit DIB has the same row order and premultiplied BGRA
        // representation as TYPE_INT_ARGB_PRE on Windows. Copy it in one call.
        if (image.getType() != BufferedImage.TYPE_INT_ARGB_PRE) throw new IllegalArgumentException("Expected ARGB_PRE");
        int width = image.getWidth(), height = image.getHeight();
        var header = new BITMAPINFOHEADER();
        header.biSize = header.size();
        header.biWidth = width;
        header.biHeight = -height;
        header.biPlanes = 1;
        header.biBitCount = 32;
        var bits = new PointerByReference();
        Pointer bitmap = Gdi32.INSTANCE.CreateDIBSection(null, header, Gdi32.DIB_RGB_COLORS, bits, null, 0);
        if (bitmap == null) throw new IllegalStateException("Cannot allocate sprite bitmap");
        handle = bitmap;
        CLEANER.register(this, () -> Gdi32.INSTANCE.DeleteObject(bitmap));
        int[] pixels = (int[]) image.getRaster().getDataElements(0, 0, width, height, null);
        bits.getValue().write(0, pixels, 0, pixels.length);
    }

    Pointer getHandle() {
        return handle;
    }
}
