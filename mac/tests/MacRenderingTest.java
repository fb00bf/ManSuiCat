package com.group_finity.mascot.mac;

import com.group_finity.mascot.Manager;
import com.group_finity.mascot.NativeFactory;
import com.group_finity.mascot.environment.DesktopLayout;
import com.group_finity.mascot.image.ImagePairLoader;
import com.group_finity.mascot.image.ImagePairs;
import com.group_finity.mascot.image.MascotImage;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.JWindow;
import org.mansui.macos.DisplayWorkArea;

/** Run from the isolated pack used by test-motion.sh. */
public final class MacRenderingTest {
    private static void check(boolean ok, String detail) {
        if (!ok) throw new AssertionError(detail);
    }

    private static MascotImage load(String name, double scale) throws Exception {
        ImagePairLoader.load(name, null, new Point(61, 128), scale, ImagePairLoader.Filter.NEAREST_NEIGHBOUR);
        return ImagePairs.getImage(name, false);
    }

    private static BufferedImage pixels(MascotImage image) {
        return ((MacTranslucentWindow.Sprite) image.getImage()).pixels();
    }

    private static void checkPack(String imageSet, int expected) throws Exception {
        int enhanced = 0;
        String capture = System.getenv("MANSUI_TEST_CAPTURE");
        Path output = capture == null ? null : Files.createDirectories(Path.of(capture, imageSet));
        try (var files = Files.list(Path.of("img", imageSet))) {
            for (Path file : files.filter(p -> p.toString().endsWith(".png")).toList()) {
                String name = "/" + imageSet + "/" + file.getFileName();
                String pose = file.getFileName().toString();
                check(pose.startsWith("shime") || pose.startsWith("run") || pose.equals("toss.png")
                        || (imageSet.equals("LinPianpian") && pose.startsWith("dance"))
                        || (imageSet.equals("Qionghua") && pose.startsWith("flower")), name);
                var left = load(name, 1);
                var right = ImagePairs.getImage(name, true);
                var a = pixels(left);
                var b = pixels(right);
                check(a.getWidth() == 256 && a.getHeight() == 256 && a.isAlphaPremultiplied(), name);
                check(left.getSize().equals(new Dimension(128, 128)) && left.getSize().equals(right.getSize()), name);
                check(left.getCenter().equals(new Point(61, 128)) && right.getCenter().equals(new Point(67, 128)), name);
                int solid = 0, blended = 0;
                for (int y = 0; y < 256; y++) {
                    for (int x = 0; x < 256; x++) {
                        int pixel = a.getRGB(x, y);
                        check(pixel == b.getRGB(255 - x, y), name);
                        int alpha = pixel >>> 24;
                        check(alpha == 0 || alpha > 8, name);
                        if (alpha == 255) solid++;
                        if (alpha > 0 && alpha < 255) blended++;
                    }
                }
                check(solid > 100 && blended > 100, "Missing content or soft edges in " + name);
                if (name.endsWith("/toss.png")) {
                    // Window-carry poses have a cutout where the hair should be.
                    int hair = 0;
                    for (int y = 72; y < 108; y++) {
                        for (int x = 72; x < 108; x++) {
                            if ((a.getRGB(x, y) >>> 24) >= 128) hair++;
                        }
                    }
                    check(hair > 36 * 36 / 2, "Incomplete toss pose in " + name);
                }
                if (output != null) {
                    // Snapshot the renderer's cache for visual inspection. Never overwrite a pack.
                    try (var out = Files.newOutputStream(output.resolve(file.getFileName()),
                            java.nio.file.StandardOpenOption.CREATE_NEW)) {
                        ImageIO.write(a, "png", out);
                    }
                }
                enhanced++;
            }
        }
        check(enhanced == expected, imageSet + ": unexpected sprite count " + enhanced);
        var small = load(imageSet + "/shime1.png", 0.7);
        check(small.getSize().width == 90 && pixels(small).getWidth() == 180, "Fractional scale " + imageSet);
        System.out.println(imageSet + " Retina rendering passed for " + enhanced + " poses and mirrors");
    }

    private static void checkManSuiOutline() {
        var standing = pixels(ImagePairs.getImage("/Neuron/shime1.png", false));
        check(standing.getRGB(50, 58) == 0 && standing.getRGB(20, 124) == 0
                && standing.getRGB(88, 252) == 0, "Standing pose has stray pixels");
        var climbing = pixels(ImagePairs.getImage("/Neuron/shime13.png", false));
        check(climbing.getRGB(209, 217) == 0, "Climbing pose has stray pixels");
    }

    private record PoseSample(int area, double red, double green, double blue) {}

    private static PoseSample sampleQionghua(String name) {
        var frame = pixels(ImagePairs.getImage("/Qionghua/" + name + ".png", false));
        int area = 0, count = 0;
        double red = 0, green = 0, blue = 0;
        // Sample opaque dark pixels around the head, excluding the skirt. The
        // ceiling poses are horizontal. Use the full silhouette for size only.
        boolean sideways = List.of("shime23", "shime24", "shime25").contains(name);
        for (int y = 0; y < frame.getHeight(); y++) {
            for (int x = 0; x < frame.getWidth(); x++) {
                int pixel = frame.getRGB(x, y);
                if ((pixel >>> 24) >= 128) area++;
                if ((pixel >>> 24) <= 230 || (sideways ? x >= 144 : y >= 176)) continue;
                int r = pixel >>> 16 & 255, g = pixel >>> 8 & 255, b = pixel & 255;
                if (Math.max(r, Math.max(g, b)) >= 135) continue;
                red += r;
                green += g;
                blue += b;
                count++;
            }
        }
        check(count > 1000, "Missing hair sample in " + name);
        return new PoseSample(area, red / count, green / count, blue / count);
    }

    private static void checkQionghua() {
        var standing = sampleQionghua("shime1");
        // Neither hair in motion nor the gap under the feet is a measure of body size.
        for (String name : List.of("shime1a", "shime2", "shime3", "run1", "run2", "run3", "run4")) {
            var pose = sampleQionghua(name);
            check(Math.abs(pose.area - standing.area) <= standing.area * 0.08, "Size jump in " + name);
        }
        for (String name : List.of("shime16", "shime23", "shime24", "shime25", "shime34", "shime35",
                "shime36", "toss", "shime40", "shime41")) {
            var pose = sampleQionghua(name);
            check(Math.abs(pose.red - standing.red) <= 6 && Math.abs(pose.green - standing.green) <= 6
                    && Math.abs(pose.blue - standing.blue) <= 6, "Hair color jump in " + name + ": " + pose);
        }
        var stand = pixels(ImagePairs.getImage("/Qionghua/shime1.png", false));
        int bottom = stand.getHeight() - 1;
        for (int i = 1; i <= 20; i++) {
            String name = String.format(java.util.Locale.ROOT, "/Qionghua/flower%02d.png", i);
            var flower = pixels(ImagePairs.getImage(name, false));
            for (int x = 0; x < stand.getWidth(); x++) {
                check((flower.getRGB(x, bottom) >>> 31) == (stand.getRGB(x, bottom) >>> 31),
                        "Flower pose moved a foot in " + name);
            }
        }
        System.out.println("Qionghua gait, shadow colors and flower foot positions passed");
    }

    private static void checkWindowPolling() {
        var env = new MacEnvironment() {
            final int[] frame = {100, 42, 100, 100, 480, 320};
            int scans;
            boolean dragging;

            @Override protected DesktopLayout captureLayout() {
                return new DesktopLayout(Map.of("screen", new Rectangle(0, 0, 1800, 1169)), List.of());
            }

            @Override int sampleWindow(int[] result, boolean required) {
                if (!required && !dragging) return -1;
                scans++;
                System.arraycopy(frame, 0, result, 0, frame.length);
                return frame[1] == 0 ? 0 : 1;
            }
        };
        env.tick();
        var first = env.getActiveIE();
        check(first.isVisible() && first.getDleft() == 0, "First window moved on discovery");
        for (int i = 0; i < 25; i++) env.tick();
        check(env.scans > 1 && env.scans <= 8, "Unexpected idle scan count " + env.scans);
        env.dragging = true;
        env.frame[2] += 12;
        env.tick();
        check(first == env.getActiveIE() && first.getDleft() == 12, "Drag did not bypass idle polling");
        env.dragging = false;
        env.frame[3] += 6;
        env.tick();
        check(first.getDleft() == 0 && first.getDtop() == 6, "Movement did not resume full-rate sampling");
        env.tick();
        env.tick();
        check(first.getDtop() == 0, "Idle cache replayed a movement");
        env.frame[1]++;
        for (int i = 0; i < 4; i++) env.tick();
        var second = env.getActiveIE();
        check(!first.isVisible() && second.isVisible() && second != first && second.getDtop() == 0,
                "Replacement window retained an old border");
        env.frame[1] = 0;
        for (int i = 0; i < 4; i++) env.tick();
        check(!second.isVisible() && second.getWidth() == 0, "Missing window remained active");
        System.out.println("Idle polling, drag sampling and window replacement passed");
    }

    private static void checkTopContact(MacTranslucentWindow view, JWindow window, String imageSet) throws Exception {
        DisplayWorkArea.capture();
        var screen = DisplayWorkArea.windowBounds();
        int physicalTop = window.getGraphicsConfiguration().getBounds().y;
        for (int percent : Manager.SCALE_PERCENTAGES) {
            ImagePairs.rescale(percent / 100.0, java.util.List.of());
            for (int id : new int[]{5, 20, 21, 23, 24, 25}) {
                var pose = ImagePairs.getImage("/" + imageSet + "/shime" + id + ".png", false);
                int size = pose.getSize().height;
                // A window 109 points below the menu bar overlapped the crawl by 19 points at 100%.
                boolean crawling = id == 20 || id == 21;
                int trim = crawling ? (int) Math.round(19 * percent / 100.0) : pose.getPadding().top();
                int x = screen.x + screen.width / 2;
                // With the cursor at the physical top, a 20% dragged frame fits inside the menu bar.
                int y = id == 5 ? physicalTop + (int) Math.round(120 * percent / 100.0) - size : screen.y - trim;
                var logical = new Rectangle(x, y, size, size);
                view.present(logical, pose.getImage());
                Thread.sleep(40);
                EventQueue.invokeAndWait(() -> {
                    var expected = new Rectangle(x, screen.y, size, size - trim);
                    check(window.getBounds().equals(expected) && window.getLocationOnScreen().equals(expected.getLocation()),
                            "Menu-bar displacement " + window.getBounds() + " instead of " + expected);
                    var pixels = pixels(pose);
                    var result = new BufferedImage(size * 2, expected.height * 2, BufferedImage.TYPE_INT_ARGB_PRE);
                    var g = result.createGraphics();
                    g.scale(2, 2);
                    window.paint(g);
                    g.dispose();
                    int edge = crawling ? result.getHeight() - 1 : 0;
                    int contact = 0;
                    for (int col = 0; col < result.getWidth(); col++) {
                        if ((result.getRGB(col, edge) >>> 24) >= 128) contact++;
                    }
                    check(contact > (crawling ? result.getWidth() / 2 : 0),
                            imageSet + " lost contact for pose " + id + " at " + percent + "%");
                    for (int row = 0; row < result.getHeight(); row++) {
                        for (int col = 0; col < result.getWidth(); col++) {
                            check(result.getRGB(col, row) == pixels.getRGB(col, row + trim * 2),
                                    "Clipped or stretched pose at menu bar");
                        }
                    }
                });
            }
        }
        System.out.println(imageSet + " live screen-top and window-top contact passed at all six scales");
    }

    private static void checkFrameHandoff(MacTranslucentWindow view, JWindow window) {
        // Use one buffer as both the old frame and the source of the next frame.
        // Any clear before the draw erases the source. Halving opacity on each
        // pass distinguishes an actual replacement from a skipped draw.
        var frame = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB_PRE);
        frame.setRGB(64, 64, 0xffffffff);
        view.setImage(new MacTranslucentWindow.Sprite(frame, 0));
        view.setAppearance(false, 50);
        var g = frame.createGraphics();
        try {
            window.paint(g);
            check((frame.getRGB(64, 64) >>> 24) == 128, "Window cleared before painting the next pose");
            window.update(g);
            check((frame.getRGB(64, 64) >>> 24) == 64, "Window cleared before updating the next pose");
        } finally {
            g.dispose();
            view.setAppearance(false, 100);
        }
    }

    private static int maxAlpha(BufferedImage image) {
        int max = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) max = Math.max(max, image.getRGB(x, y) >>> 24);
        }
        return max;
    }

    private static void checkLevels(int count) throws Exception {
        var probe = new ProcessBuilder("./WindowLevels", Long.toString(ProcessHandle.current().pid()),
                Integer.toString(count)).inheritIO().start();
        check(probe.waitFor() == 0, "Expected menu above pet and pet above Dock");
    }

    private static void checkOverlay(MacTranslucentWindow view, MascotImage sprite) throws Exception {
        var rect = new Rectangle(120, 160, 128, 128);
        view.present(rect, sprite.getImage());
        EventQueue.invokeAndWait(() -> {});
        checkLevels(1);
        var menu = new JWindow[1];
        try {
            EventQueue.invokeAndWait(() -> {
                menu[0] = new JWindow();
                menu[0].setFocusableWindowState(false);
                menu[0].setAlwaysOnTop(true);
                menu[0].setBounds(120, 160, 100, 100);
                NativeFactory.getInstance().showMenu(menu[0]);
            });
            checkLevels(2);
            view.present(null, null);
            EventQueue.invokeAndWait(() -> {});
            view.present(rect, sprite.getImage());
            EventQueue.invokeAndWait(() -> {});
            checkLevels(2);
        } finally {
            EventQueue.invokeAndWait(() -> { if (menu[0] != null) menu[0].dispose(); });
        }
        checkLevels(1);
    }

    private static void checkWindow() throws Exception {
        MacTranslucentWindow[] holder = new MacTranslucentWindow[1];
        EventQueue.invokeAndWait(() -> holder[0] = new MacTranslucentWindow());
        var view = holder[0];
        var window = (JWindow) view.asComponent();
        var frames = new ArrayList<MascotImage>();
        for (String set : List.of("Neuron", "LinPianpian", "Qionghua")) {
            for (String i : List.of("1", "2", "3", "12", "13", "14", "31", "32", "33", "32", "5", "5a", "5b")) {
                frames.add(ImagePairs.getImage("/" + set + "/shime" + i + ".png", false));
            }
            frames.add(ImagePairs.getImage("/" + set + "/toss.png", true));
        }
        for (int i = 1; i <= 18; i++) {
            frames.add(ImagePairs.getImage(String.format(java.util.Locale.ROOT, "/LinPianpian/dance%02d.png", i), false));
        }
        for (int i = 1; i <= 20; i++) {
            frames.add(ImagePairs.getImage(String.format(java.util.Locale.ROOT, "/Qionghua/flower%02d.png", i), false));
        }
        var target = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB_PRE);
        try {
            EventQueue.invokeAndWait(() -> {
                view.setAlwaysOnTop(true);
                check(!window.getFocusableWindowState(), "Sprite should not take focus");
                check(Boolean.FALSE.equals(window.getRootPane().getClientProperty("apple.awt.draggableWindowBackground")),
                        "Native dragging must be disabled");
                check(!window.isOpaque() && !window.getContentPane().isOpaque(), "Window is opaque");
                window.setSize(128, 128);
                window.getContentPane().setSize(128, 128);
                checkFrameHandoff(view, window);
                for (var frame : frames) {
                    view.setImage(frame.getImage());
                    var g = target.createGraphics();
                    g.scale(2, 2);
                    window.paint(g);
                    g.dispose();
                    var expected = pixels(frame);
                    for (int y = 0; y < 256; y++) {
                        for (int x = 0; x < 256; x++) {
                            check(target.getRGB(x, y) == expected.getRGB(x, y), "Stale pixels after frame change");
                        }
                    }
                }
            });
            if (Boolean.getBoolean("mansui.test.live")) {
                checkOverlay(view, frames.get(0));
                checkTopContact(view, window, "Neuron");
                checkTopContact(view, window, "LinPianpian");
                checkTopContact(view, window, "Qionghua");
                if (view.supportsGlass()) {
                    // Exercise the native overlay on a visible peer, then verify that
                    // the last flower frame survives the switch back to normal.
                    var bounds = new Rectangle(120, 160, 128, 128);
                    view.setAppearance(true, 80);
                    for (var frame : frames) {
                        view.present(bounds, frame.getImage());
                        Thread.sleep(40);
                    }
                    var last = frames.get(frames.size() - 1);
                    checkLevels(1);
                    EventQueue.invokeAndWait(() -> {
                        var g = target.createGraphics();
                        g.scale(2, 2);
                        try {
                            window.paint(g);
                            // The Java hit surface stays at 1% when AppKit draws the pose.
                            check(maxAlpha(target) == 3, "Liquid Glass overlay unavailable");
                            view.setAppearance(false, 100);
                            window.paint(g);
                            check(java.util.Arrays.equals(target.getRGB(0, 0, 256, 256, null, 0, 256),
                                    pixels(last).getRGB(0, 0, 256, 256, null, 0, 256)), "Flower pose lost after glass");
                        } finally {
                            g.dispose();
                        }
                    });
                    System.out.println("Live Liquid Glass and normal flower frame handoff passed");
                }
                for (int i = 0; i < 50; i++) {
                    var bounds = new Rectangle(80 + i * 3, 100 + i * 5, 128, 128);
                    var sprite = frames.get(i % frames.size()).getImage();
                    // A burst while the EDT is busy must commit only the latest location.
                    EventQueue.invokeAndWait(() -> {
                        view.present(new Rectangle(0, 0, 128, 128), sprite);
                        view.present(bounds, sprite);
                    });
                    Thread.sleep(40);
                    EventQueue.invokeAndWait(() -> check(window.isShowing() && window.getBounds().equals(bounds),
                            "Stale position " + window.getBounds() + " instead of " + bounds));
                }
                // A native relocation invalidates the duplicate-pose fast path.
                var resting = window.getBounds();
                var still = frames.get(49 % frames.size()).getImage();
                EventQueue.invokeAndWait(() -> window.setLocation(40, 100));
                Thread.sleep(40);
                view.present(resting, still);
                Thread.sleep(40);
                EventQueue.invokeAndWait(() -> check(window.getBounds().equals(resting),
                        "Static pose was not repaired after a native move: " + window.getBounds() + " vs " + resting));
                view.present(null, null);
                EventQueue.invokeAndWait(() -> check(!window.isVisible(), "Hidden pose not respected"));
                System.out.println("Live window position and visibility tests passed");
            }
        } finally {
            view.dispose();
            EventQueue.invokeAndWait(() -> check(!window.isDisplayable(), "Window not disposed"));
        }
        System.out.println("Transparent frame replacement passed");
    }

    public static void main(String[] args) throws Exception {
        if (Boolean.getBoolean("mansui.requireGlass") && Integer.parseInt(System.getProperty("os.version").split("[.]")[0]) >= 26) {
            check(Glass.AVAILABLE, "Packaged Liquid Glass library could not load");
            System.out.println("Liquid Glass library loaded on macOS " + System.getProperty("os.version"));
        }
        checkWindowPolling();
        checkPack("Neuron", 55);
        checkPack("LinPianpian", 68);
        checkPack("Qionghua", 70);
        checkManSuiOutline();
        checkQionghua();
        checkWindow();
    }
}
