/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.image;

import com.group_finity.mascot.NativeFactory;
import com.group_finity.mascot.image.NativeImage;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.image.BufferedImage;

public class MascotImage {
    private final NativeImage image;
    private final Point center;
    private final Dimension size;
    private final Padding padding;
    private final int[] leftInset, rightInset;

    public record Padding(int left, int right, int top, int bottom) {
        private static Padding measure(BufferedImage pixels, Dimension size, int[] leftInset, int[] rightInset) {
            int w = pixels.getWidth(), h = pixels.getHeight();
            int left = w, right = w, top = h, bottom = 0;
            java.util.Arrays.fill(leftInset, size.width);
            java.util.Arrays.fill(rightInset, size.width);
            // Ignore faint interpolation fringes. Each mirrored frame has its own contour.
            for (int y = 0; y < h; y++) {
                int first = w, last = -1;
                for (int x = 0; x < w; x++) {
                    if ((pixels.getRGB(x, y) >>> 24) < 128) continue;
                    first = Math.min(first, x);
                    last = x;
                }
                if (last < 0) continue;
                left = Math.min(left, first);
                right = Math.min(right, w - last - 1);
                top = Math.min(top, y);
                bottom = h - y - 1;
                int row = y * size.height / h;
                leftInset[row] = Math.min(leftInset[row], first * size.width / w);
                rightInset[row] = Math.min(rightInset[row], (w - last - 1) * size.width / w);
            }
            if (top == h) return new Padding(0, 0, 0, 0);
            // Logical points can differ from raster pixels on a Retina display.
            return new Padding((int) Math.ceil(left * (double) size.width / w),
                    (int) Math.ceil(right * (double) size.width / w),
                    (int) Math.ceil(top * (double) size.height / h),
                    bottom * size.height / h);
        }
    }

    public MascotImage(NativeImage image, Point center, Dimension size) {
        this(image, center, size, null);
    }

    private MascotImage(NativeImage image, Point center, Dimension size, BufferedImage pixels) {
        this.center = center;
        this.size = size;
        leftInset = new int[size.height];
        rightInset = new int[size.height];
        this.padding = pixels == null ? new Padding(0, 0, 0, 0)
                : Padding.measure(pixels, size, leftInset, rightInset);
        this.image = pixels == null ? image : NativeFactory.getInstance().newNativeImage(pixels, padding.top());
    }

    MascotImage(BufferedImage pixels, Point center, Dimension size) {
        this(null, center, size, pixels);
    }

    /** Transparent margin at one logical row, or the full width for an empty row. */
    public int sideInset(int row, boolean right) {
        return (right ? rightInset : leftInset)[row];
    }

    public MascotImage(BufferedImage image, Point center) {
        this(image, center, new Dimension(image.getWidth(), image.getHeight()));
    }

    public Padding getPadding() {
        return padding;
    }

    /** The XML anchor is the seat for dangling poses and the feet for standing poses. */
    public int heightAboveLedge() {
        return center.y - padding.top();
    }

    public NativeImage getImage() {
        return this.image;
    }

    public Point getCenter() {
        return this.center;
    }

    public Dimension getSize() {
        return this.size;
    }
}
