package com.group_finity.mascot;

import com.group_finity.mascot.ai.AiState;
import com.group_finity.mascot.environment.DesktopLayout;
import com.group_finity.mascot.environment.Environment;
import com.group_finity.mascot.image.MascotImage;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Saved anchors are relative to a single monitor, independent of its origin
 * and of the window (if any) the pet happened to be climbing. */
final class PetPlacement {
    private final Map<String, Rectangle> screens;
    private final String primary;
    private final Rectangle window;
    private record Slot(int left, int right) {}
    private final Map<String, List<Slot>> used = new HashMap<>();

    PetPlacement(Environment desktop) {
        this(desktop.getLayout(), GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getIDstring(),
                desktop.getActiveIE().isVisible() ? desktop.getActiveIE().toRectangle() : new Rectangle());
    }

    PetPlacement(DesktopLayout layout, String primary, Rectangle window) {
        screens = layout == null ? DesktopLayout.physicalScreens().screens() : layout.screens();
        this.primary = screens.containsKey(primary) ? primary : screens.keySet().iterator().next();
        this.window = window;
    }

    static PetStore.Entry capture(Mascot pet, String character, DesktopLayout layout) {
        Point p = pet.getAnchor();
        String display = "";
        double x = .5;
        if (layout != null) {
            // Falling into a lower monitor can leave the entire sprite on the
            // upper one. Prefer the anchor, using visible pixels only at seams.
            Rectangle body = null;
            double best = Double.NEGATIVE_INFINITY;
            for (var item : layout.screens().entrySet()) {
                Rectangle r = item.getValue();
                if (r.contains(p) && p.x > r.x && p.y > r.y) {
                    display = item.getKey();
                    break;
                }
                double dx = Math.max(0, Math.max(r.x - p.x, p.x - r.getMaxX()));
                double dy = Math.max(0, Math.max(r.y - p.y, p.y - r.getMaxY()));
                double score = -dx * dx - dy * dy;
                if (score == 0 && pet.getImage() != null && layout.screens().size() > 1) {
                    if (body == null) {
                        body = pet.getBounds();
                        var padding = pet.getImage().getPadding();
                        body.translate(padding.left(), padding.top());
                        body.width -= padding.left() + padding.right();
                        body.height -= padding.top() + padding.bottom();
                    }
                    Rectangle overlap = body.intersection(r);
                    if (!overlap.isEmpty()) score = overlap.getWidth() * overlap.getHeight();
                }
                if (score > best) {
                    best = score;
                    display = item.getKey();
                }
            }
            Rectangle screen = layout.screens().get(display);
            if (screen != null) x = Math.max(0, Math.min(1, (p.x - screen.x) / (double) screen.width));
        }
        var ai = pet.ai();
        return new PetStore.Entry(character, pet.isGlass(), pet.opacity(false), pet.opacity(true),
                pet.isFollowingMouse(), ai.enabled(), ai.client(), ai.shows(AiState.WORKING),
                ai.shows(AiState.ASKING), ai.shows(AiState.UNREAD), display, x);
    }

    Point drop(PetStore.Entry pet, MascotImage pose) {
        String id = screens.containsKey(pet.display()) ? pet.display() : primary;
        var screen = screens.get(id);
        var slots = used.computeIfAbsent(id, ignored -> new ArrayList<>());
        int left = pose.getCenter().x - pose.getPadding().left();
        int right = pose.getSize().width - pose.getCenter().x - pose.getPadding().right();
        int min = screen.x + Math.max(1, left);
        int max = screen.x + screen.width - Math.max(1, right);
        int wanted = screen.x + (int)Math.round(pet.x() * screen.width);
        int x = min > max ? screen.x + screen.width / 2 : Math.max(min, Math.min(max, wanted));
        // Prefer the closest non-overlapping position. On crowded screens keep
        // as much clearance as possible instead of piling every copy at one edge.
        int best = x, clearance = Integer.MIN_VALUE;
        for (int candidate = min; candidate <= max; candidate++) {
            if (!window.isEmpty() && (candidate == window.x || candidate == window.x + window.width)) continue;
            int gap = 4;
            for (var slot : slots) {
                gap = Math.min(gap, Math.max(slot.left - candidate - right, candidate - left - slot.right));
            }
            if (gap > clearance || (gap == clearance && Math.abs(candidate - x) < Math.abs(best - x))) {
                best = candidate;
                clearance = gap;
            }
        }
        slots.add(new Slot(best - left, best + right));
        return new Point(best, screen.y + 1);
    }
}
