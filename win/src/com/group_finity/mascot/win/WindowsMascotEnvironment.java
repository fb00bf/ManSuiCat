package com.group_finity.mascot.win;

import com.group_finity.mascot.Main;
import com.group_finity.mascot.Manager;
import com.group_finity.mascot.Mascot;
import com.group_finity.mascot.environment.Area;
import com.group_finity.mascot.environment.MascotEnvironment;
import java.awt.Point;

/** The screen belongs to one pet, not to the whole population. */
public final class WindowsMascotEnvironment extends MascotEnvironment {
    private final WindowsEnvironment desktop;
    private final Mascot pet;
    private final Area noWindow = new Area();
    private volatile Area screen;

    WindowsMascotEnvironment(Mascot pet, WindowsEnvironment desktop) {
        super(pet);
        this.pet = pet;
        this.desktop = desktop;
        noWindow.setVisible(false);
    }

    private static boolean multiple() {
        return Boolean.parseBoolean(Main.getInstance().getProperties().getProperty("Multiscreen", "true"));
    }

    private Area initialScreen() {
        if (!multiple()) return desktop.nearest(0, 0);
        // A split or automatic birth already has a valid anchor beside its parent.
        var anchor = pet.getAnchor();
        var area = desktop.nearest(anchor.x, anchor.y);
        return area.contains(anchor.x, anchor.y) ? area : desktop.nearest(getCursor().getX(), getCursor().getY());
    }

    @Override public Area getScreen() { return getWorkArea(); }

    @Override public Area getWorkArea(Boolean refresh) {
        if (screen == null) screen = initialScreen();
        if (refresh && pet.isDragging() && multiple()) screen = desktop.nearest(getCursor().getX(), getCursor().getY());
        return screen;
    }

    @Override public Area getActiveIE() {
        var active = desktop.getActiveIE();
        if (!active.isVisible()) return active;
        var area = getWorkArea();
        return active.getRight() > area.getLeft() && active.getLeft() < area.getRight()
                && active.getBottom() > area.getTop() && active.getTop() < area.getBottom() ? active : noWindow;
    }

    @Override public void finishDrag(Point cursor) {
        // Release can arrive one motion tick before the next MouseInfo sample.
        if (multiple()) screen = desktop.nearest(cursor.x, cursor.y);
        var area = getWorkArea();
        int x = Math.max(area.getLeft() + 1, Math.min(cursor.x, area.getRight() - 1));
        int y = Math.min(cursor.y + (int) Math.round(120 * Manager.scale()), area.getBottom());
        // A pet held by the head can straddle a low window even with the pointer
        // against the ceiling. Catch a placement here, before Falling starts below
        // the ledge. A fling of half a body or more per tick keeps its momentum.
        int top = getActiveIE().getTop();
        if (area.contains(cursor.x, cursor.y) && cursor.y <= top && y >= top
                && top - area.getTop() < bodyHeight() && canStandAboveWindow(x)
                && Math.hypot(getCursor().getDx(), getCursor().getDy()) < bodyHeight() / 2.0) {
            y = top;
            pet.setImage(firstCrawlPose());
        }
        pet.setAnchor(new Point(x, Math.max(area.getTop() + 1, y)));
    }

    @Override public boolean recoverDisplay() {
        if (screen == null) return false;
        boolean removed = !desktop.getScreens().contains(screen);
        if (!removed && screen.getDleft() == 0 && screen.getDtop() == 0
                && screen.getDright() == 0 && screen.getDbottom() == 0) return false;
        if (removed) screen = desktop.nearest(getCursor().getX(), getCursor().getY());
        var p = pet.getAnchor();
        if (!removed && screen.contains(p.x, p.y)) return false;
        pet.setAnchor(new Point(screen.getLeft() + screen.getWidth() / 2, screen.getBottom()));
        return true;
    }
}
