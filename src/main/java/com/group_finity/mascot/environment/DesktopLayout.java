package com.group_finity.mascot.environment;

import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Desktop coordinates are logical points with a top-left origin. */
public record DesktopLayout(Map<String, Rectangle> screens, List<Rectangle> platforms) {
    public DesktopLayout {
        screens = Map.copyOf(screens);
        platforms = List.copyOf(platforms);
    }

    public Rectangle bounds() {
        return screens.values().stream().reduce(Rectangle::union).map(Rectangle::new).orElseThrow();
    }

    public static DesktopLayout physicalScreens() {
        var screens = new HashMap<String, Rectangle>();
        for (var device : GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices()) {
            screens.put(device.getIDstring(), device.getDefaultConfiguration().getBounds());
        }
        return new DesktopLayout(screens, List.of());
    }
}
