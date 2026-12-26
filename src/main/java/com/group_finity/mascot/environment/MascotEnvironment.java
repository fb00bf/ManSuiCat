/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.environment;

import com.group_finity.mascot.Main;
import com.group_finity.mascot.Manager;
import com.group_finity.mascot.Mascot;
import com.group_finity.mascot.NativeFactory;
import com.group_finity.mascot.environment.Area;
import com.group_finity.mascot.environment.Border;
import com.group_finity.mascot.environment.ComplexArea;
import com.group_finity.mascot.environment.Environment;
import com.group_finity.mascot.environment.Location;
import com.group_finity.mascot.environment.NotOnBorder;
import com.group_finity.mascot.image.ImagePairs;
import com.group_finity.mascot.image.MascotImage;
import java.awt.Point;
import java.awt.Rectangle;

public class MascotEnvironment {
    private final Environment impl;
    private final Mascot mascot;
    private Area currentWorkArea;
    private Area cornerWindow;
    private int cornerStart;
    private int cornerInset;
    private static final int TURN_TICKS = 16;
    private static final int WINDOW_OVERLAP = 1;

    public MascotEnvironment(Mascot mascot) {
        this.mascot = mascot;
        this.impl = NativeFactory.getInstance().getEnvironment();
        this.impl.init();
    }

    public Area getWorkArea() {
        return this.getWorkArea(false);
    }

    public Area getWorkArea(Boolean ignoreSettings) {
        if (this.currentWorkArea != null) {
            if (ignoreSettings.booleanValue() || Boolean.parseBoolean(Main.getInstance().getProperties().getProperty("Multiscreen", "true"))) {
                if (this.currentWorkArea != this.impl.getWorkArea() && this.currentWorkArea.toRectangle().contains(this.impl.getWorkArea().toRectangle()) && this.impl.getWorkArea().contains(this.mascot.getAnchor().x, this.mascot.getAnchor().y)) {
                    this.currentWorkArea = this.impl.getWorkArea();
                    return this.currentWorkArea;
                }
                if (this.currentWorkArea.contains(this.mascot.getAnchor().x, this.mascot.getAnchor().y)) {
                    return this.currentWorkArea;
                }
            } else {
                return this.currentWorkArea;
            }
        }
        if (this.impl.getWorkArea().contains(this.mascot.getAnchor().x, this.mascot.getAnchor().y)) {
            this.currentWorkArea = this.impl.getWorkArea();
            return this.currentWorkArea;
        }
        for (Area area : this.impl.getScreens()) {
            if (!area.contains(this.mascot.getAnchor().x, this.mascot.getAnchor().y)) continue;
            this.currentWorkArea = area;
            return this.currentWorkArea;
        }
        this.currentWorkArea = this.impl.getWorkArea();
        return this.currentWorkArea;
    }

    public Area getActiveIE() {
        Area activeIE = this.impl.getActiveIE();
        if (this.currentWorkArea != null && !Boolean.parseBoolean(Main.getInstance().getProperties().getProperty("Multiscreen", "true")) && !this.currentWorkArea.toRectangle().intersects(activeIE.toRectangle())) {
            return new Area();
        }
        return activeIE;
    }

    public String getActiveIETitle() {
        return this.impl.getActiveIETitle();
    }

    public Border getCeiling() {
        return this.getCeiling(false);
    }

    public Border getCeiling(boolean ignoreSeparator) {
        if (this.getActiveIE().getBottomBorder().isOn(this.mascot.getAnchor()) && canHangBelowWindow(mascot.getAnchor().x)) {
            return this.getActiveIE().getBottomBorder();
        }
        if (this.getWorkArea().getTopBorder().isOn(this.mascot.getAnchor()) && (!ignoreSeparator || this.isScreenTopBottom())) {
            return this.getWorkArea().getTopBorder();
        }
        return NotOnBorder.INSTANCE;
    }

    public ComplexArea getComplexScreen() {
        return this.impl.getComplexScreen();
    }

    public Location getCursor() {
        return this.impl.getCursor();
    }

    public Border getFloor() {
        return this.getFloor(false);
    }

    public java.util.List<Area> getPlatforms() {
        return impl.getPlatforms();
    }

    public Border getFloor(boolean ignoreSeparator) {
        // Raised surfaces support the mascot, but are never movable application windows.
        for (Area platform : impl.getPlatforms()) {
            if (platform.getTopBorder().isOn(mascot.getAnchor())) return platform.getTopBorder();
        }
        if (this.getActiveIE().getTopBorder().isOn(this.mascot.getAnchor()) && canStandAboveWindow(mascot.getAnchor().x)) {
            return this.getActiveIE().getTopBorder();
        }
        if (this.getWorkArea().getBottomBorder().isOn(this.mascot.getAnchor()) && (!ignoreSeparator || this.isScreenTopBottom())) {
            return this.getWorkArea().getBottomBorder();
        }
        return NotOnBorder.INSTANCE;
    }

    public Area getScreen() {
        return this.impl.getScreen();
    }

    public int bodyHeight() {
        if (mascot.getImage() != null) return mascot.getImage().getSize().height;
        return (int) Math.round(128 * Manager.scale());
    }

    private Area screenAt(int x, int y) {
        for (Area screen : impl.getScreens()) {
            if (screen.contains(x, y)) return screen;
        }
        return getWorkArea();
    }

    public int groundAt(int x, int y) {
        int ground = screenAt(x, y).getBottom();
        for (Area p : impl.getPlatforms()) {
            if (p.isVisible() && x >= p.getLeft() && x <= p.getRight() && p.getBottom() == ground) {
                ground = p.getTop();
            }
        }
        return ground;
    }

    private int windowHeadroom(int x) {
        Area w = getActiveIE();
        if (!w.isVisible() || x < w.getLeft() || x > w.getRight()) return 0;
        return w.getTop() - screenAt(x, w.getTop()).getTop();
    }

    public MascotImage firstCrawlPose() {
        var crawl = Main.getInstance().getConfiguration(mascot.getImageSet()).motionPose("Creep", 0);
        return ImagePairs.getImage(crawl.getImageName(), mascot.isLookRight());
    }

    private static int visibleHeight(MascotImage frame) {
        return frame == null ? Integer.MAX_VALUE : frame.heightAboveLedge();
    }

    public boolean canStandAboveWindow(int x) {
        int space = windowHeadroom(x);
        if (space >= bodyHeight()) return true;
        // Intermediate poses can be taller than either end of a stride.
        return space > 0 && Main.getInstance().getConfiguration(mascot.getImageSet()).fitsAboveLedge("Creep", space);
    }

    public boolean needsWindowCrawl() {
        Point p = mascot.getAnchor();
        return getActiveIE().getTopBorder().isOn(p) && windowHeadroom(p.x) < bodyHeight()
                && canStandAboveWindow(p.x);
    }

    public boolean windowPoseFits() {
        return visibleHeight(mascot.getImage()) <= windowHeadroom(mascot.getAnchor().x);
    }

    public boolean canHangBelowWindow(int x) {
        Area w = getActiveIE();
        return w.isVisible() && x >= w.getLeft() && x <= w.getRight()
                && groundAt(x, w.getBottom()) - w.getBottom() >= bodyHeight();
    }

    public void startWindowTurn() {
        cornerWindow = getActiveIE();
        cornerStart = mascot.getTime();
        cornerInset = hangingInset();
    }

    public int hangingInset() {
        return mascot.getImage() == null ? 0 : mascot.getImage().getPadding().top() + WINDOW_OVERLAP;
    }

    /** Dock geometry exposes a rectangle. The rounded end scales with Dock height. */
    public static int platformRadius(Area platform) {
        return Math.min(platform.getWidth() / 2, platform.getHeight() / 3);
    }

    // Distance the leading canvas edge can extend past the wall at a given height.
    private static int platformInset(MascotImage pose, boolean right, int radius, int topRow) {
        int inset = pose.getSize().width;
        for (int row = Math.max(0, topRow); row < pose.getSize().height; row++) {
            int gap = pose.sideInset(row, right);
            if (gap >= inset) continue;
            int dy = Math.max(0, radius - (row - topRow + 1));
            int corner = radius - (int) Math.round(Math.sqrt(radius * radius - dy * dy));
            inset = Math.min(inset, gap + corner);
        }
        return inset;
    }

    public static int platformReach(MascotImage pose, Area platform, boolean right) {
        int center = right ? pose.getSize().width - pose.getCenter().x : pose.getCenter().x;
        int inset = platformInset(pose, right, platformRadius(platform), pose.getCenter().y - platform.getHeight());
        return Math.max(1, center - inset);
    }

    private void alignPlatformPose(Rectangle bounds, Area platform, boolean right) {
        var pose = mascot.getImage();
        int radius = platformRadius(platform);
        int bottom = bounds.height - pose.getPadding().bottom();
        int height = platform.getHeight();
        int remaining = mascot.getAnchor().y - platform.getTop();
        // Track x - y from first grip to the last visible row clearing the lip.
        // Measuring both axes avoids a large horizontal step at the top tangent.
        int start = platformInset(pose, right, radius, bottom - height) - height;
        int end = pose.sideInset(bottom - 1, right) + radius;
        int travel = end - (int) Math.round((end - start) * (double) remaining / height);

        // Slide the silhouette diagonally towards the Dock until its first contact.
        // Each leading pixel meets the wall, the top, or the quarter circle between.
        double depth = height;
        for (int row = bottom - 1; row >= Math.max(0, bottom - height); row--) {
            int inset = pose.sideInset(row, right);
            if (inset == bounds.width) continue;
            int rise = bottom - 1 - row;
            int d = travel - inset + rise;
            double y = d <= -radius ? -d : d >= radius ? 0
                    : radius - (d + Math.sqrt(2.0 * radius * radius - d * d)) / 2;
            depth = Math.min(depth, rise + y);
        }
        int y = (int) Math.round(depth);
        int x = travel + y;
        bounds.x = right ? platform.getLeft() + x - bounds.width : platform.getRight() - x;
        bounds.y = platform.getTop() + y - bottom;
    }

    private Rectangle keepOnScreen(Rectangle bounds) {
        var padding = mascot.getImage().getPadding();
        Area work = getWorkArea();
        // Leave the off-screen respawn and display-transition logic intact.
        if (!work.contains(mascot.getAnchor().x, mascot.getAnchor().y)) return bounds;
        // Move the visible contour; the XML wall action still needs its exact border anchor.
        bounds.x = Math.max(work.getLeft() - padding.left(),
                Math.min(bounds.x, work.getRight() - bounds.width + padding.right()));
        if (work.getTopBorder().isOn(mascot.getAnchor())) {
            bounds.y = work.getTop() - padding.top();
        } else if (bounds.y + bounds.height > work.getBottom() && getFloor().isOn(mascot.getAnchor())) {
            // Let legs swing over a ledge. Lift only enough to keep the feet on the display.
            bounds.y = Math.min(bounds.y, impl.displayBottom(work) - bounds.height + padding.bottom());
        }
        return bounds;
    }

    /** Logical anchors stay on the border even when a pose has a different image anchor. */
    public Rectangle alignWindowPose(Rectangle bounds) {
        Area w = getActiveIE();
        Point p = mascot.getAnchor();
        if (mascot.isDragging() || mascot.getImage() == null) return bounds;
        for (Area platform : impl.getPlatforms()) {
            boolean right = mascot.isLookRight();
            if (platform.isVisible() && p.x == (right ? platform.getLeft() : platform.getRight())
                    && p.y > platform.getTop() && p.y <= platform.getBottom()) {
                alignPlatformPose(bounds, platform, right);
                return keepOnScreen(bounds);
            }
        }
        if (!w.isVisible()) return keepOnScreen(bounds);
        // The pose is already anchored at the seat or feet on a window ledge.
        if (w.getTopBorder().isOn(p) && canStandAboveWindow(p.x)) return keepOnScreen(bounds);
        if (w.contains(p.x, p.y) && p.y != groundAt(p.x, p.y)) {
            var padding = mascot.getImage().getPadding();
            int direction = mascot.isLookRight() ? 1 : -1;
            if ((direction > 0 ? w.getLeftBorder() : w.getRightBorder()).isOn(p)) {
                int contact = direction > 0 ? bounds.x + bounds.width - padding.right() : bounds.x + padding.left();
                int offset = Math.min(direction * (contact - p.x) - WINDOW_OVERLAP, p.y - w.getTop());
                // Round the corner during the first wall pose.
                int elapsed = mascot.getTime() - cornerStart;
                if (cornerWindow == w && elapsed >= 0 && elapsed < TURN_TICKS) {
                    int progress = Math.max(0, elapsed - 1);
                    offset = offset * Math.min(4, progress) / 4;
                    bounds.y = p.y - cornerInset - (bounds.height - cornerInset) * progress / (TURN_TICKS - 1);
                }
                bounds.x -= direction * offset;
                // Hold the head below the menu bar until the wall pose folds onto a low roof.
                if (p.y - w.getTop() < bounds.height) {
                    bounds.y = Math.max(bounds.y, screenAt(p.x, p.y).getTop() - padding.top());
                }
            } else if (w.getBottomBorder().isOn(p) && canHangBelowWindow(p.x)) {
                bounds.y = w.getBottom() - hangingInset();
            }
        }
        return keepOnScreen(bounds);
    }

    public Border getWall() {
        return this.getWall(false);
    }

    public Border getWall(boolean ignoreSeparator) {
        if (this.mascot.isLookRight()) {
            if (this.getActiveIE().getLeftBorder().isOn(this.mascot.getAnchor())) {
                return this.getActiveIE().getLeftBorder();
            }
            if (this.getWorkArea().getRightBorder().isOn(this.mascot.getAnchor()) && (!ignoreSeparator || this.isScreenLeftRight())) {
                return this.getWorkArea().getRightBorder();
            }
        } else {
            if (this.getActiveIE().getRightBorder().isOn(this.mascot.getAnchor())) {
                return this.getActiveIE().getRightBorder();
            }
            if (this.getWorkArea().getLeftBorder().isOn(this.mascot.getAnchor()) && (!ignoreSeparator || this.isScreenLeftRight())) {
                return this.getWorkArea().getLeftBorder();
            }
        }
        return NotOnBorder.INSTANCE;
    }

    public void moveActiveIE(Point point) {
        this.impl.moveActiveIE(point);
    }

    public void restoreIE() {
        this.impl.restoreIE();
    }

    public void refreshWorkArea() {
        this.getWorkArea(true);
    }

    /** Platform hooks for desktops with independent monitor coordinate spaces. */
    public void finishDrag(Point cursor) {}

    public boolean recoverDisplay() { return false; }

    private boolean isScreenTopBottom() {
        return this.impl.isScreenTopBottom(this.mascot.getAnchor());
    }

    private boolean isScreenLeftRight() {
        return this.impl.isScreenLeftRight(this.mascot.getAnchor());
    }
}
