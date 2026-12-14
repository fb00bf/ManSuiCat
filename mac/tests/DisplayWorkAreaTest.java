package org.mansui.macos;

import java.awt.Insets;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

public final class DisplayWorkAreaTest {
    public static void main(String[] args) {
        if (System.getProperty("mansui.dock.library") != null) {
            check(Geometry.AVAILABLE, true);
            int[] frame = new int[6];
            int status = Geometry.frontWindow(frame, true);
            check(status == 0 || status == 1 && frame[0] > 0 && frame[1] > 0 && frame[4] > 0 && frame[5] > 0, true);
            check(Geometry.dockSpan(0, 0, 100, 100, 0, new int[2]), 0);
            // Verify both native symbols without touching any application windows.
            check(Geometry.moveWindow(new int[0], 0, 0), false);
            Geometry.restoreWindows(0, 0, 0, 0, 0);
        }
        var screen = new Rectangle(0, 0, 1800, 1169);
        var platforms = new ArrayList<Rectangle>();
        var inset = new Insets(39, 0, 89, 0);
        check(DisplayWorkArea.usableBounds(screen, inset, 158, 1642, platforms), new Rectangle(0, 39, 1800, 1130));
        check(platforms, List.of(new Rectangle(158, 1080, 1484, 89)));
        platforms.clear();
        check(DisplayWorkArea.usableBounds(screen, inset, 0, 0, platforms), new Rectangle(0, 39, 1800, 1041));
        check(DisplayWorkArea.usableBounds(screen, new Insets(39, 90, 0, 0), 0, 0, platforms),
                new Rectangle(90, 39, 1710, 1130));
        check(DisplayWorkArea.usableBounds(screen, new Insets(39, 0, 0, 90), 0, 0, platforms),
                new Rectangle(0, 39, 1710, 1130));
        check(DisplayWorkArea.usableBounds(screen, new Insets(39, 0, 2, 0), 158, 1642, platforms),
                new Rectangle(0, 39, 1800, 1130));
        check(platforms, List.of());
        check(DisplayWorkArea.usableBounds(new Rectangle(-1000, -100, 1000, 900), inset, -950, -50, platforms),
                new Rectangle(-1000, -61, 1000, 861));
        check(platforms, List.of(new Rectangle(-950, 711, 900, 89)));
    }

    private static void check(Object actual, Object expected) {
        if (!actual.equals(expected)) throw new AssertionError("Expected " + expected + " but got " + actual);
    }
}
