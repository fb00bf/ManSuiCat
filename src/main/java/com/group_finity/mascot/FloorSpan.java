package com.group_finity.mascot;

import com.group_finity.mascot.environment.FloorCeiling;
import java.awt.Point;

/** The continuous walkable section of a surface on a single display. */
record FloorSpan(int left, int right, int y, int headroom) {
    static FloorSpan at(Mascot pet) {
        var env = pet.getEnvironment();
        Point p = pet.getAnchor();
        if (!(env.getFloor() instanceof FloorCeiling floor) || !floor.isOn(p)) return null;
        var screen = env.getWorkArea();
        for (var area : env.getComplexScreen().getAreas()) {
            if (area.contains(p.x, p.y)) {
                screen = area;
                break;
            }
        }
        if (!screen.contains(p.x, p.y)) return null;
        int left = Math.max(screen.getLeft(), floor.getLeft());
        int right = Math.min(screen.getRight(), floor.getRight());
        // The Dock divides the bottom screen border into two separate paths.
        for (var dock : env.getPlatforms()) {
            if (!dock.isVisible() || p.y <= dock.getTop() || p.y > dock.getBottom()) continue;
            if (p.x < dock.getLeft()) right = Math.min(right, dock.getLeft() - 1);
            else if (p.x > dock.getRight()) left = Math.max(left, dock.getRight() + 1);
            else return null;
        }
        return new FloorSpan(left, right, p.y, p.y - screen.getTop());
    }
}
