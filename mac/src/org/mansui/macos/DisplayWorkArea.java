package org.mansui.macos;

import com.group_finity.mascot.environment.DesktopLayout;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Logger;

public final class DisplayWorkArea {
    private static final Logger LOG = Logger.getLogger(DisplayWorkArea.class.getName());
    private static String lastReading;
    private static volatile Rectangle windowArea;
    private record Display(Rectangle bounds, int usableTop) {}
    private static volatile List<Display> displays = List.of();

    /** Use the same per-display menu-bar edge as the simulation, without querying AppKit per frame. */
    public static int topOverlap(Rectangle bounds) {
        // A small dragged pet can fit entirely within the menu bar. Find the
        // physical display first, then use its work-area edge for placement.
        for (Display display : displays) {
            if (display.bounds.contains(bounds.x + bounds.width / 2, bounds.y + bounds.height - 1)) {
                return Math.max(0, display.usableTop - bounds.y);
            }
        }
        return 0;
    }

    public static Rectangle windowBounds() {
        var area = windowArea;
        return area == null ? new Rectangle(Toolkit.getDefaultToolkit().getScreenSize()) : new Rectangle(area);
    }

    public static DesktopLayout capture() {
        var toolkit = Toolkit.getDefaultToolkit();
        var screens = new HashMap<String, Rectangle>();
        var detected = new ArrayList<Display>();
        var platforms = new ArrayList<Rectangle>();
        var environment = GraphicsEnvironment.getLocalGraphicsEnvironment();
        for (var device : environment.getScreenDevices()) {
            var config = device.getDefaultConfiguration();
            Rectangle screen = config.getBounds();
            Insets insets = toolkit.getScreenInsets(config);
            if (device.equals(environment.getDefaultScreenDevice())) {
                windowArea = new Rectangle(screen.x + insets.left, screen.y + insets.top,
                        screen.width - insets.left - insets.right, screen.height - insets.top - insets.bottom);
            }
            int[] span = new int[2];
            int source = 0;
            if (insets.bottom > 3 && Geometry.AVAILABLE) {
                source = Geometry.dockSpan(screen.x, screen.y, screen.width, screen.height,
                        insets.bottom, span);
            }
            Rectangle usable = usableBounds(screen, insets, span[0], span[1], platforms);
            screens.put(device.getIDstring(), usable);
            detected.add(new Display(screen, usable.y));
            if (insets.bottom > 3) {
                String reading = "Dock " + (source == 2 ? "measured" : source == 1 ? "estimated" : "inset only")
                        + " x=" + span[0] + ".." + span[1]
                        + " top=" + (screen.y + screen.height - insets.bottom)
                        + " floor=" + (screen.y + screen.height);
                if (!reading.equals(lastReading)) LOG.info(reading);
                lastReading = reading;
            }
        }
        displays = List.copyOf(detected);
        return new DesktopLayout(screens, platforms);
    }

    static Rectangle usableBounds(Rectangle screen, Insets insets, int left, int right, List<Rectangle> platforms) {
        int x = screen.x + Math.max(0, insets.left);
        int y = screen.y + Math.max(0, insets.top);
        int width = screen.width - Math.max(0, insets.left) - Math.max(0, insets.right);
        int height = screen.height - Math.max(0, insets.top);
        int bottom = Math.max(0, insets.bottom);
        if (width <= 0 || height <= bottom) return new Rectangle(screen);
        left = Math.max(left, x);
        right = Math.min(right, x + width);
        if (bottom > 3 && left < right) {
            platforms.add(new Rectangle(left, y + height - bottom, right - left, bottom));
        } else if (bottom > 3) {
            // Unknown geometry: keep the previous safe floor rather than clipping through the Dock.
            height -= bottom;
        }
        return new Rectangle(x, y, width, height);
    }
}
