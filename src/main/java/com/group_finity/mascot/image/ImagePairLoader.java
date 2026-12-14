/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.image;

import com.group_finity.mascot.NativeFactory;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public final class ImagePairLoader {
    public enum Filter { NEAREST_NEIGHBOUR, BICUBIC }

    public static void load(String name, String rightName, Point center, double scale, Filter filter) throws IOException {
        String key = name + (rightName == null ? "" : rightName);
        if (ImagePairs.contains(key)) return;
        var source = new Source(read(name), rightName == null ? null : read(rightName), center.x, center.y, filter);
        ImagePairs.load(key, source, scale);
    }

    private static BufferedImage read(String name) throws IOException {
        BufferedImage image = ImageIO.read(new File("./img/" + name));
        if (image == null) throw new IOException("Cannot decode " + name);
        return image;
    }

    // Decode once. Rasterize only when the pose is used, always from its original pixels.
    record Source(BufferedImage left, BufferedImage right, int x, int y, Filter filter) {
        ImagePair render(double scale) {
            int cx = (int) Math.round(x * scale), cy = (int) Math.round(y * scale);
            Dimension size = scaledSize(left, scale);
            BufferedImage a = renderPixels(left, size, filter);
            Dimension other = right == null ? new Dimension(size) : scaledSize(right, scale);
            BufferedImage b = right == null ? mirror(a) : renderPixels(right, other, filter);
            return new ImagePair(new MascotImage(a, new Point(cx, cy), size),
                    new MascotImage(b, new Point(other.width - cx, cy), other));
        }
    }

    private static Dimension scaledSize(BufferedImage src, double scale) {
        return new Dimension(Math.max(1, (int) Math.round(src.getWidth() * scale)),
                Math.max(1, (int) Math.round(src.getHeight() * scale)));
    }

    private static BufferedImage renderPixels(BufferedImage source, Dimension size, Filter filter) {
        int ratio = NativeFactory.getInstance().getSpritePixelRatio();
        int width = Math.max(size.width, Math.min(size.width * ratio, source.getWidth() * 5 / 2));
        int height = Math.max(size.height, Math.min(size.height * ratio, source.getHeight() * 5 / 2));
        var pixels = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB_PRE);
        var g = pixels.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, ratio > 1 || filter == Filter.BICUBIC
                    ? RenderingHints.VALUE_INTERPOLATION_BICUBIC : RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(source, 0, 0, width, height, null);
        } finally {
            g.dispose();
        }
        if (ratio > 1) {
            // Remove faint detached pixels after interpolation, preserving the soft contour.
            int[] samples = ((DataBufferInt) pixels.getRaster().getDataBuffer()).getData();
            for (int i = 0; i < samples.length; i++) if ((samples[i] >>> 24) <= 8) samples[i] = 0;
        }
        return pixels;
    }

    private static BufferedImage mirror(BufferedImage source) {
        int width = source.getWidth(), height = source.getHeight();
        var result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB_PRE);
        int[] from = ((DataBufferInt) source.getRaster().getDataBuffer()).getData();
        int[] to = ((DataBufferInt) result.getRaster().getDataBuffer()).getData();
        for (int row = 0; row < from.length; row += width) {
            for (int x = 0; x < width; x++) to[row + width - 1 - x] = from[row + x];
        }
        return result;
    }
}
