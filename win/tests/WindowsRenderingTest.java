package com.group_finity.mascot.win;

import com.group_finity.mascot.Mascot;
import com.group_finity.mascot.ai.AiClient;
import com.group_finity.mascot.image.ImagePairLoader;
import com.group_finity.mascot.image.ImagePairs;
import com.group_finity.mascot.win.WindowsTranslucentWindow.Sprite;
import com.group_finity.mascot.win.jna.User32;
import com.sun.jna.Native;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.BooleanSupplier;
import javax.swing.JDialog;
import javax.swing.JWindow;

/** Run from an isolated copy of the bundled Windows pack. */
public final class WindowsRenderingTest {
    private static void check(boolean ok, String detail) {
        if (!ok) throw new AssertionError(detail);
    }

    private static void clients() {
        String family = "OpenAI.Codex_2p2nqsd0c76g0";
        String store = "C:\\Program Files\\WindowsApps\\OpenAI.Codex_26.930.3930.0_x64__2p2nqsd0c76g0\\app\\ChatGPT.exe";
        for (var owner : new WindowsClient[]{
                new WindowsClient("D:\\应用\\Codex.EXE", ""),
                new WindowsClient("ChatGPT.exe", family.toUpperCase(java.util.Locale.ROOT)),
                new WindowsClient("", family),
                new WindowsClient(store, "")}) {
            check(owner.client() == AiClient.CODEX, "Missed Codex " + owner);
        }
        for (String name : new String[]{"DeepSeek Harness.exe", "deepseekharness.exe", "DeepSeek-Harness.EXE"}) {
            check(new WindowsClient(name, "").client() == AiClient.DEEPSEEK, name);
        }
        for (var owner : new WindowsClient[]{
                new WindowsClient("", ""), new WindowsClient("chatgpt.exe", ""),
                new WindowsClient("ChatGPT.exe", "OpenAI.ChatGPT-Desktop_2p2nqsd0c76g0"),
                new WindowsClient(store, "Other.App_2p2nqsd0c76g0"),
                new WindowsClient(store.replace("OpenAI.Codex_", "Other.Codex_"), ""),
                new WindowsClient("C:\\Codex\\WindowsTerminal.exe", ""),
                new WindowsClient("powershell.exe", family),
                new WindowsClient("MyCodex.exe", ""), new WindowsClient("msedge.exe", "")}) {
            check(owner.client() == null, "Unrelated window cleared unread " + owner);
        }
    }

    private static void coordinates() {
        for (int origin : new int[]{-2560, 0, 2560}) {
            for (int percent : new int[]{100, 125, 150, 175, 200}) {
                double scale = percent / 100.0;
                var screen = new Rectangle(origin, -200, 2560, 1440);
                var display = new WindowsEnvironment.Display(screen, new Rectangle(), scale, scale);
                var logical = new Rectangle(origin + 100, -100, 400, 200);
                var physical = new Rectangle(origin + percent, -200 + percent, 4 * percent, 2 * percent);
                check(display.logical(physical).equals(logical), "Frame conversion at " + percent + "% on " + screen);
                check(display.physical(logical.getLocation()).equals(physical.getLocation()),
                        "Move conversion at " + percent + "% on " + screen);
            }
        }
    }

    private static Sprite sprite(String key, boolean right) {
        return (Sprite) ImagePairs.getImage(key, right).getImage();
    }

    private static void pack(String imageSet, int expected) throws Exception {
        try (var files = Files.list(Path.of("img", imageSet))) {
            var poses = files.filter(p -> p.toString().endsWith(".png")).toList();
            check(poses.size() == expected, imageSet + ": expected " + expected + " frames, found " + poses.size());
            for (var path : poses) {
                var key = "/" + imageSet + "/" + path.getFileName();
                ImagePairLoader.load(key, null, new Point(61, 128), 1, ImagePairLoader.Filter.NEAREST_NEIGHBOUR);
                var left = sprite(key, false).pixels();
                var right = sprite(key, true).pixels();
                check(ImagePairs.getImage(key, false).getSize().equals(new Dimension(128, 128)), key);
                check(left.getWidth() == 256 && left.getHeight() == 256 && left.isAlphaPremultiplied(), key);
                int solid = 0, soft = 0;
                for (int y = 0; y < 256; y++) {
                    for (int x = 0; x < 256; x++) {
                        int pixel = left.getRGB(x, y);
                        check(pixel == right.getRGB(255 - x, y), key);
                        int alpha = pixel >>> 24;
                        if (alpha == 255) solid++;
                        else if (alpha > 0) soft++;
                    }
                }
                check(solid > 100 && soft > 100, "Missing content or soft edges in " + key);
                if (key.endsWith("/toss.png")) {
                    // The 2x sprite must have hair in the corner cut out of the window poses.
                    int hair = 0;
                    for (int y = 72; y < 108; y++) {
                        for (int x = 72; x < 108; x++) {
                            if ((left.getRGB(x, y) >>> 24) >= 128) hair++;
                        }
                    }
                    check(hair > 36 * 36 / 2, "Missing upper-left corner in " + key);
                }
                if (key.endsWith("/shime20.png") || key.endsWith("/shime21.png")) {
                    // A few stray pixels at the anchor can leave the crawling body floating.
                    int contact = 0;
                    for (int x = 0; x < left.getWidth(); x++) {
                        if ((left.getRGB(x, left.getHeight() - 1) >>> 24) >= 128) contact++;
                    }
                    check(contact > left.getWidth() / 2, "Crawl lost floor contact in " + key);
                }
            }
        }
    }

    // Exercise the Windows draw path on the EDT without depending on screen capture.
    private static void opacity() {
        var pet = new Mascot("Neuron");
        var other = new Mascot("LinPianpian");
        var view = new WindowsTranslucentWindow();
        try {
            check(!pet.supportsGlass() && !pet.isGlass(), "Glass unavailable on Windows");
            pet.setPaused(true);
            pet.setAppearance(false, -10);
            check(pet.opacity(false) == 10 && other.opacity(false) == 100, "Minimum and independent opacity");
            pet.setAppearance(true, 50);
            check(!pet.isGlass() && pet.opacity(false) == 10 && pet.opacity(true) == 80, "Unsupported glass");
            pet.setAppearance(false, 120);
            check(pet.opacity(false) == 100, "Maximum opacity");

            var pixels = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB_PRE);
            var ink = pixels.createGraphics();
            ink.setColor(Color.ORANGE);
            ink.fillRect(64, 0, 96, 256);
            ink.setColor(new Color(255, 0, 0, 128));
            ink.fillRect(160, 0, 96, 256);
            ink.dispose();
            view.setImage(new Sprite(pixels));
            var surface = ((JWindow) view.asComponent()).getContentPane();
            surface.setSize(128, 128);
            for (int percent : new int[]{100, 125, 150, 175, 200}) {
                double scale = percent / 100.0;
                int edge = (int) (128 * scale);
                var frame = new BufferedImage(edge, edge, BufferedImage.TYPE_INT_ARGB_PRE);
                var g = frame.createGraphics();
                g.setColor(Color.CYAN);
                g.fillRect(0, 0, edge, edge);
                g.scale(scale, scale);
                for (int value : new int[]{100, 50, 10, 85, 100}) {
                    view.setAppearance(false, value);
                    surface.paint(g);
                    check(frame.getRGB(0, 0) == 0, "Previous frame survived");
                    int center = frame.getRGB(edge / 2, edge / 2) >>> 24;
                    int soft = frame.getRGB(3 * edge / 4, edge / 2) >>> 24;
                    check(Math.abs(center - value * 2.55) <= 1 && Math.abs(soft - value * 1.28) <= 1,
                            "Opacity " + value + " at " + percent + "% DPI: " + center + " / " + soft);
                }
                g.dispose();
            }
            check(pixels.getRGB(128, 128) == Color.ORANGE.getRGB(), "Shared sprite changed");
        } finally {
            view.dispose();
            pet.dispose();
            other.dispose();
        }
        System.out.println("Stationary Windows opacity and per-pet limits passed at five DPI scales");
    }

    // Compare only the test window with a known background. Allow for antialiasing
    // near the outline and a one-pixel difference in monitor scaling.
    private static boolean matches(BufferedImage actual, Sprite pose) {
        int mismatches = 0;
        for (int y = 0; y < 128; y++) {
            for (int x = 0; x < 128; x++) {
                int alpha = pose == null ? 0 : pose.pixels().getRGB(2 * x, 2 * y) >>> 24;
                int rgb = actual.getRGB(x, y);
                boolean cyan = (rgb >> 16 & 255) < 50 && (rgb >> 8 & 255) > 200 && (rgb & 255) > 200;
                if ((alpha == 255 && cyan) || (alpha == 0 && !cyan)) mismatches++;
            }
        }
        return mismatches < 300;
    }

    private static boolean above(Pointer front, Pointer back) {
        var api = User32.INSTANCE;
        var window = api.GetWindow(back, User32.GW_HWNDFIRST);
        for (int i = 0; window != null && i < 128; i++, window = api.GetWindow(window, User32.GW_HWNDNEXT)) {
            if (window.equals(front)) return true;
            if (window.equals(back)) return false;
        }
        return false;
    }

    private static void await(BooleanSupplier condition, String detail) throws InterruptedException {
        long end = System.nanoTime() + 2_000_000_000L;
        while (!condition.getAsBoolean()) {
            check(System.nanoTime() < end, detail);
            Thread.sleep(20);
        }
    }

    // No capture or pointer movement required. Cover a stationary pet with a
    // second topmost window, just as a non-activating toolbar can do.
    private static void stacking(Rectangle work) throws Exception {
        var api = User32.INSTANCE;
        var bounds = new Rectangle(work.x + 8, work.y + 8, 24, 24);
        var view = new WindowsTranslucentWindow();
        var pet = (JWindow) view.asComponent();
        var cover = new JWindow();
        var menu = new JDialog();
        try {
            EventQueue.invokeAndWait(() -> view.setAlwaysOnTop(true));
            view.present(bounds, sprite("/Neuron/shime1.png", false));
            EventQueue.invokeAndWait(() -> {
                cover.setFocusableWindowState(false);
                cover.setBounds(bounds);
                cover.setVisible(true);
                cover.setAlwaysOnTop(true);
            });
            var petHandle = Native.getWindowPointer(pet);
            var coverHandle = Native.getWindowPointer(cover);
            var owner = WindowsClient.owner(coverHandle);
            check(Path.of(owner.image()).getFileName().toString().equalsIgnoreCase("java.exe")
                    && owner.client() == null, "Native foreground owner lookup failed " + owner);
            await(() -> above(coverHandle, petHandle), "Cannot cover pet with a topmost window");
            EventQueue.invokeAndWait(() -> {
                menu.setUndecorated(true);
                menu.setFocusableWindowState(false);
                menu.setBounds(bounds);
                menu.setAlwaysOnTop(true);
                menu.setVisible(true);
                WindowsPetWindow.restoreOrder();
            });
            var menuHandle = Native.getWindowPointer(menu);
            await(() -> above(menuHandle, petHandle), "Pet obscures its menu");
            EventQueue.invokeAndWait(() -> {
                menu.dispose();
                WindowsPetWindow.restoreOrder();
            });
            await(() -> above(petHandle, coverHandle), "Pet did not recover above topmost window");
            check(!petHandle.equals(api.GetForegroundWindow()), "Pet stole foreground focus");
            EventQueue.invokeAndWait(() -> check(pet.getBounds().equals(bounds), "Z order moved or resized pet"));
        } finally {
            view.dispose();
            EventQueue.invokeAndWait(() -> {
                cover.dispose();
                menu.dispose();
            });
        }
        System.out.println("Windows pet stacking, menu priority and non-activation passed");
    }

    private static void live(GraphicsDevice device, Rectangle work) throws Exception {
        var bounds = new Rectangle(work.x + (work.width - 128) / 2, work.y + (work.height - 128) / 2, 128, 128);
        var robot = new Robot(device);
        var background = new JWindow(device.getDefaultConfiguration());
        var view = new WindowsTranslucentWindow();
        var window = (JWindow) view.asComponent();
        try {
            EventQueue.invokeAndWait(() -> {
                background.setFocusableWindowState(false);
                background.setAlwaysOnTop(true);
                background.getContentPane().setBackground(Color.CYAN);
                background.setBounds(bounds);
                background.setVisible(true);
                view.setAlwaysOnTop(true);
            });
            // The crawl must clear the standing pose's head. A hidden pose
            // must then reveal the entire background without disposing the pet.
            for (var pose : new Sprite[]{sprite("/Neuron/shime1.png", false), sprite("/Neuron/shime20.png", true),
                    sprite("/Neuron/toss.png", false), sprite("/LinPianpian/dance06.png", false),
                    sprite("/LinPianpian/shime20.png", true), sprite("/LinPianpian/shime21.png", true),
                    sprite("/LinPianpian/shime12.png", false), sprite("/LinPianpian/toss.png", true),
                    sprite("/Qionghua/shime1.png", false), sprite("/Qionghua/shime20.png", true),
                    sprite("/Qionghua/flower06.png", false), sprite("/Qionghua/shime21.png", false),
                    sprite("/Qionghua/flower14.png", true), sprite("/Qionghua/shime12.png", false),
                    sprite("/Qionghua/toss.png", true), null}) {
                view.present(pose == null ? null : bounds, pose);
                EventQueue.invokeAndWait(() -> {
                    check(window.isShowing() == (pose != null), "Visibility on " + device.getIDstring());
                    check(window.getBounds().equals(bounds), "Expected " + bounds + ", got " + window.getBounds());
                });
                long end = System.nanoTime() + 2_000_000_000L;
                while (!matches(robot.createScreenCapture(bounds), pose)) {
                    check(System.nanoTime() < end, "Unexpected visible pixels on " + device.getIDstring() + " for " + pose);
                    Thread.sleep(40);
                }
            }
        } finally {
            view.dispose();
            EventQueue.invokeAndWait(background::dispose);
        }
        System.out.println("Live sprite replacement and hide passed on " + device.getIDstring());
    }

    public static void main(String[] args) throws Exception {
        clients();
        coordinates();
        pack("Neuron", 55);
        pack("LinPianpian", 68);
        pack("Qionghua", 70);
        EventQueue.invokeAndWait(WindowsRenderingTest::opacity);
        var desktop = GraphicsEnvironment.getLocalGraphicsEnvironment();
        var env = new WindowsEnvironment();
        env.init();
        check(env.getWorkArea().toRectangle().equals(desktop.getMaximumWindowBounds()), "Primary work area");
        if (Platform.isWindows()) stacking(desktop.getMaximumWindowBounds());
        var screens = env.captureLayout().screens();
        for (var device : desktop.getScreenDevices()) {
            var config = device.getDefaultConfiguration();
            var work = config.getBounds();
            var insets = Toolkit.getDefaultToolkit().getScreenInsets(config);
            work.setBounds(work.x + insets.left, work.y + insets.top,
                    work.width - insets.left - insets.right, work.height - insets.top - insets.bottom);
            check(work.equals(screens.get(device.getIDstring())), "Taskbar mismatch on " + device.getIDstring());
            check(env.displayBottom(env.nearest(work.x, work.y)) == work.y + work.height + insets.bottom,
                    "Missing space for legs over taskbar on " + device.getIDstring());
            if (Boolean.getBoolean("mansui.test.live")) live(device, work);
        }
        System.out.println("Windows coordinates, work areas, all three characters' poses and mirrors passed");
    }
}
