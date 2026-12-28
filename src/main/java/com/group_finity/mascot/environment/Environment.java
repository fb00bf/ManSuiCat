/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.environment;

import java.awt.*;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class Environment {
    protected static Rectangle screenRect = new Rectangle(Toolkit.getDefaultToolkit().getScreenSize());
    private DesktopLayout layout;
    private List<Area> platforms = List.of();
    private CompletableFuture<DesktopLayout> pending;
    private long nextRefresh;

    public ComplexArea complexScreen = new ComplexArea();
    public Area screen = new Area();
    public Location cursor = new Location();

    protected abstract Area getWorkArea();

    /** Lower edge available to the visible parts of a pose hanging below the floor. */
    protected int displayBottom(Area work) {
        return work.getBottom();
    }

    public abstract Area getActiveIE();

    public abstract String getActiveIETitle();

    public abstract void moveActiveIE(Point var1);

    public abstract void restoreIE();

    public abstract void refreshCache();

    public abstract void dispose();

    protected DesktopLayout captureLayout() {
        return DesktopLayout.physicalScreens();
    }

    public List<Area> getPlatforms() {
        return platforms;
    }

    /** Last applied layout, in the same logical coordinates used for pet anchors. */
    public DesktopLayout getLayout() {
        return layout;
    }

    // Replace borders only after a geometry change. Actions hold onto them
    // across ticks and expect their identity and motion deltas to be stable.
    void applyLayout(DesktopLayout next) {
        if (next.screens().isEmpty() || next.equals(layout)) return;
        if (layout == null || !next.platforms().equals(layout.platforms())) {
            platforms.forEach(area -> area.setVisible(false));
            platforms = next.platforms().stream().map(rect -> {
                var area = new Area();
                area.set(rect);
                area.set(rect); // A new platform has zero displacement.
                return area;
            }).toList();
        }
        screenRect = next.bounds();
        layout = next;
    }

    private void refreshLayout() {
        long now = System.nanoTime();
        if (layout == null) {
            applyLayout(captureLayout());
            nextRefresh = now + 1_000_000_000L;
        }
        if (pending != null && pending.isDone()) {
            applyLayout(pending.join());
            pending = null;
        }
        if (pending == null && now - nextRefresh >= 0) {
            nextRefresh = now + 1_000_000_000L;
            DesktopLayout previous = layout;
            pending = CompletableFuture.supplyAsync(this::captureLayout).exceptionally(error -> {
                Logger.getLogger(Environment.class.getName()).log(Level.WARNING, "Desktop refresh failed", error);
                return previous;
            });
        }
    }

    protected static Rectangle getScreenRect() {
        return screenRect;
    }

    private Point getCursorPos() {
        PointerInfo info = MouseInfo.getPointerInfo();
        // A missing sample is not a drag to the top-left corner.
        return info != null ? info.getLocation() : new Point(cursor.getX(), cursor.getY());
    }

    public void init() {
        // A new pet must not replace the shared cursor and borders mid-frame.
        if (layout == null) this.tick();
    }

    public void tick() {
        refreshLayout();
        screen.set(screenRect);
        complexScreen.set(layout.screens());
        cursor.set(getCursorPos());
    }

    public Area getScreen() {
        return this.screen;
    }

    public Collection<Area> getScreens() {
        return this.complexScreen.getAreas();
    }

    public ComplexArea getComplexScreen() {
        return this.complexScreen;
    }

    public Location getCursor() {
        return this.cursor;
    }

    public boolean isScreenTopBottom(Point location) {
        int count = 0;
        for (Area area : this.getScreens()) {
            if (area.getTopBorder().isOn(location)) {
                ++count;
            }
            if (!area.getBottomBorder().isOn(location)) continue;
            ++count;
        }
        if (count == 0) {
            if (this.getWorkArea().getTopBorder().isOn(location)) {
                return true;
            }
            if (this.getWorkArea().getBottomBorder().isOn(location)) {
                return true;
            }
        }
        return count == 1;
    }

    public boolean isScreenLeftRight(Point location) {
        int count = 0;
        for (Area area : this.getScreens()) {
            if (area.getLeftBorder().isOn(location)) {
                ++count;
            }
            if (!area.getRightBorder().isOn(location)) continue;
            ++count;
        }
        if (count == 0) {
            if (this.getWorkArea().getLeftBorder().isOn(location)) {
                return true;
            }
            if (this.getWorkArea().getRightBorder().isOn(location)) {
                return true;
            }
        }
        return count == 1;
    }
}
