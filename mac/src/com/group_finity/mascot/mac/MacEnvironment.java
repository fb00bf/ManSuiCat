/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.mac;

import com.group_finity.mascot.environment.Area;
import com.group_finity.mascot.environment.DesktopLayout;
import com.group_finity.mascot.environment.Environment;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.HashSet;
import org.mansui.macos.DisplayWorkArea;
import org.mansui.macos.Geometry;

class MacEnvironment extends Environment {
    // At 25 fps, check a stationary window every 160 ms. A mouse press or
    // moving window restores full-rate sampling for the duration of the move.
    private static final int IDLE_INTERVAL = 4;
    private final int[] frame = new int[6]; // PID, window number, x, y, width, height
    private final Rectangle bounds = new Rectangle();
    private final HashSet<Integer> touchedProcesses = new HashSet<>();
    private volatile int visiblePid;
    private int currentPID, windowNumber, skip;
    private Area activeIE = new Area();

    MacEnvironment() {
        activeIE.setVisible(false);
    }

    @Override
    protected DesktopLayout captureLayout() {
        return DisplayWorkArea.capture();
    }

    private boolean usableWindow() {
        if (bounds.contains(DisplayWorkArea.windowBounds())) return false;
        for (Area area : getScreens()) {
            Rectangle screen = area.toRectangle();
            if (screen.intersects(bounds) && !bounds.contains(screen)) return true;
        }
        return false;
    }

    int sampleWindow(int[] result, boolean required) {
        return Geometry.AVAILABLE ? Geometry.frontWindow(result, required) : 0;
    }

    int visiblePid() { return visiblePid; }

    private void updateFrontmostWindow() {
        int status = sampleWindow(frame, skip == 0);
        if (status < 0) {
            skip--;
            // A displacement belongs to one tick only, even on a cached sample.
            if (activeIE.isVisible()) activeIE.set(bounds);
            return;
        }
        // Full screen windows can acknowledge a task even though pets cannot climb them.
        visiblePid = status == 0 ? 0 : frame[0];
        skip = IDLE_INTERVAL - 1;
        if (status != 0) bounds.setBounds(frame[2], frame[3], frame[4], frame[5]);
        if (status == 0 || !usableWindow()) {
            activeIE.setVisible(false);
            if (windowNumber != 0) activeIE.set(new Rectangle(-1, -1, 0, 0));
            currentPID = windowNumber = 0;
            return;
        }
        if (currentPID != frame[0] || windowNumber != frame[1] || !activeIE.isVisible()) {
            // Retire held borders and start the new window with zero displacement.
            activeIE.setVisible(false);
            currentPID = frame[0];
            windowNumber = frame[1];
            activeIE = new Area();
            activeIE.set(bounds);
            skip = 0;
        } else if (bounds.x != activeIE.getLeft() || bounds.y != activeIE.getTop()
                || bounds.width != activeIE.getWidth() || bounds.height != activeIE.getHeight()) {
            skip = 0;
        }
        activeIE.set(bounds);
    }

    @Override
    public void tick() {
        super.tick();
        updateFrontmostWindow();
    }

    @Override
    public synchronized void moveActiveIE(Point point) {
        if (!activeIE.isVisible() || currentPID == 0) return;
        Rectangle screen = DisplayWorkArea.windowBounds();
        int x = Math.max(screen.x - bounds.width, Math.min(point.x, screen.x + screen.width));
        int y = Math.max(screen.y, Math.min(point.y, screen.y + screen.height));
        if (Geometry.moveWindow(frame, x, y)) {
            touchedProcesses.add(currentPID);
            skip = 0;
        }
    }

    @Override
    public synchronized void restoreIE() {
        Rectangle screen = DisplayWorkArea.windowBounds();
        for (int pid : touchedProcesses) {
            Geometry.restoreWindows(pid, screen.x, screen.y, screen.width, screen.height);
        }
        touchedProcesses.clear();
    }

    @Override
    public Area getWorkArea() {
        return getScreen();
    }

    @Override
    public Area getActiveIE() {
        return activeIE;
    }

    @Override
    public String getActiveIETitle() {
        return null;
    }

    @Override
    public void refreshCache() {}

    @Override
    public void dispose() {}
}
