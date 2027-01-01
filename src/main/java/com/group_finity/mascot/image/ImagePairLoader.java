/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.image;

import com.group_finity.mascot.CharacterDefinition.FrameScale;
import com.group_finity.mascot.CharacterDefinition.ShadowTint;
import com.group_finity.mascot.Main;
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
        var source = new Source(read(name, center), rightName == null ? null : read(rightName, center),
                center.x, center.y, filter);
        ImagePairs.load(key, source, scale);
    }

    private record Artwork(BufferedImage image, FrameScale scale) {}

    private static Artwork read(String name, Point center) throws IOException {
        File file = new File("./img/" + name);
        BufferedImage image = ImageIO.read(file);
        if (image == null) throw new IOException("Cannot decode " + name);
        var character = Main.getInstance().getCharacters().byImageSet(file.getParentFile().getName());
        if (character == null) return new Artwork(image, FrameScale.ORIGINAL);
        var tint = character.shadowTint(file.getName());
        if (tint != null) image = tintShadows(image, tint);
        return new Artwork(image, character.frameScale(file.getName(), center.x, center.y));
    }

    // Apply once at decode time, before resampling or mirroring. Fade the
    // correction near black and above the shadows so highlights stay intact.
    private static BufferedImage tintShadows(BufferedImage source, ShadowTint tint) {
        int width = source.getWidth(), height = source.getHeight();
        var result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        int[] pixels = ((DataBufferInt) result.getRaster().getDataBuffer()).getData();
        source.getRGB(0, 0, width, height, pixels, 0, width);
        for (int i = 0; i < pixels.length; i++) {
            int pixel = pixels[i];
            int red = pixel >>> 16 & 255, green = pixel >>> 8 & 255, blue = pixel & 255;
            int darkest = Math.min(red, Math.min(green, blue));
            int brightest = Math.max(red, Math.max(green, blue));
            if (brightest >= 160 || pixel >>> 24 == 0) continue;
            double weight = Math.min(1, Math.min(darkest, 160 - brightest) / 64.0);
            red += (int) Math.round(weight * tint.red());
            green += (int) Math.round(weight * tint.green());
            blue += (int) Math.round(weight * tint.blue());
            pixels[i] = (pixel & 0xff000000) | (red << 16) | (green << 8) | blue;
        }
        return result;
    }

    // Decode once. Rasterize only when the pose is used, always from its original pixels.
    record Source(Artwork left, Artwork right, int x, int y, Filter filter) {
        ImagePair render(double scale) {
            int cx = (int) Math.round(x * scale), cy = (int) Math.round(y * scale);
            Dimension size = scaledSize(left.image(), scale);
            BufferedImage a = renderPixels(left, size, filter);
            Dimension other = right == null ? new Dimension(size) : scaledSize(right.image(), scale);
            BufferedImage b = right == null ? mirror(a) : renderPixels(right, other, filter);
            return new ImagePair(new MascotImage(a, new Point(cx, cy), size),
                    new MascotImage(b, new Point(other.width - cx, cy), other));
        }
    }

    private static Dimension scaledSize(BufferedImage src, double scale) {
        return new Dimension(Math.max(1, (int) Math.round(src.getWidth() * scale)),
                Math.max(1, (int) Math.round(src.getHeight() * scale)));
    }

    private static BufferedImage renderPixels(Artwork artwork, Dimension size, Filter filter) {
        BufferedImage source = artwork.image();
        int ratio = NativeFactory.getInstance().getSpritePixelRatio();
        int width = Math.max(size.width, Math.min(size.width * ratio, source.getWidth() * 5 / 2));
        int height = Math.max(size.height, Math.min(size.height * ratio, source.getHeight() * 5 / 2));
        var pixels = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB_PRE);
        var g = pixels.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, ratio > 1 || filter == Filter.BICUBIC
                    ? RenderingHints.VALUE_INTERPOLATION_BICUBIC : RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            // Correct the drawing inside the canvas, never the pose anchor or its motion.
            // Combine both scales in one draw so zoom changes always start from the original PNG.
            FrameScale correction = artwork.scale();
            if (correction.factor() != 1) {
                double dx = correction.pivotX() * (1 - correction.factor());
                double dy = correction.pivotY() * (1 - correction.factor());
                g.translate(dx * width / source.getWidth(), dy * height / source.getHeight());
                g.scale(correction.factor(), correction.factor());
            }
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
