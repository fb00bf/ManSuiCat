import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

/** Build tray PNG and PNG-backed Windows ICO sizes from the same square as the macOS icon. */
public final class Icons {
    public static void main(String[] args) throws Exception {
        var source = ImageIO.read(Path.of(args[0]).toFile());
        if (source == null || source.getWidth() != source.getHeight()) throw new IllegalArgumentException("Square icon required");
        var dest = Path.of(args[1]);
        var tray = Files.createDirectories(dest.resolve("pack/img")).resolve("icon.png");
        int[] sizes = args[2].equals("win") ? new int[]{16, 24, 32, 48, 64, 128, 256} : new int[]{128};
        var entries = ByteBuffer.allocate(6 + sizes.length * 16).order(ByteOrder.LITTLE_ENDIAN);
        entries.putShort((short) 0).putShort((short) 1).putShort((short) sizes.length);
        var pngs = new ByteArrayOutputStream();
        for (int size : sizes) {
            // Downsample in steps to keep fine strokes readable at tray size.
            BufferedImage pixels = source;
            do {
                int side = Math.max(size, pixels.getWidth() / 2);
                var next = new BufferedImage(side, side, BufferedImage.TYPE_INT_ARGB);
                var g = next.createGraphics();
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g.drawImage(pixels, 0, 0, side, side, null);
                g.dispose();
                pixels = next;
            } while (pixels.getWidth() > size);
            if (size == 128) ImageIO.write(pixels, "png", tray.toFile());
            if (sizes.length == 1) return;
            int start = pngs.size();
            ImageIO.write(pixels, "png", pngs);
            entries.put((byte) size).put((byte) size).putShort((short) 0);
            entries.putShort((short) 1).putShort((short) 32);
            entries.putInt(pngs.size() - start).putInt(entries.capacity() + start);
        }
        try (var out = Files.newOutputStream(dest.resolve("ManSuiCat.ico"))) {
            out.write(entries.array());
            pngs.writeTo(out);
        }
    }
}
