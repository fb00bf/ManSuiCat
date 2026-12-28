package com.group_finity.mascot.environment;

import java.awt.Rectangle;
import java.util.List;
import java.util.Map;

public final class LayoutFixture {
    public static void set(Environment env, Rectangle platform) {
        Rectangle screen = new Rectangle(0, 39, 1800, 1130);
        set(env, new DesktopLayout(Map.of("Test", screen), List.of(platform)));
    }

    public static void set(Environment env, DesktopLayout layout) {
        Rectangle screen = layout.bounds();
        env.applyLayout(layout);
        env.getScreen().set(screen);
        env.getScreen().set(screen);
        env.getComplexScreen().set(layout.screens());
        env.getActiveIE().setVisible(false);
    }
}
