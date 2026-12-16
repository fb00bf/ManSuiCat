package com.group_finity.mascot.behavior;

import com.group_finity.mascot.Mascot;
import com.group_finity.mascot.action.Action;
import com.group_finity.mascot.config.Configuration;
import com.group_finity.mascot.environment.Area;
import com.group_finity.mascot.environment.MascotEnvironment;
import com.group_finity.mascot.exception.*;
import java.awt.Point;
import java.util.Map;

/** Handles changes of level in desktop coordinates, independently of the window system. */
final class PlatformMotion {
    enum Contact { NONE, CLIMB_RIGHT, CLIMB_LEFT, DROP_LEFT, DROP_RIGHT, LAND }

    static boolean climbing(Action action) {
        return action instanceof Climb climb && !climb.onTop && climb.platform.isVisible();
    }

    static Contact contact(Area p, Point from, Point to, int reach) {
        int left = p.getLeft(), right = p.getRight(), top = p.getTop();
        if (from.y == top && to.y == top && from.x >= left && from.x <= right) {
            if (to.x < left) return Contact.DROP_LEFT;
            if (to.x > right) return Contact.DROP_RIGHT;
        }
        if (to.y <= top || to.y > p.getBottom()) return Contact.NONE;
        // Sweep the whole stride, including fast runs that overshoot the wall.
        if (from.y > top && from.x < left && to.x > from.x && to.x >= left - reach) {
            return Contact.CLIMB_RIGHT;
        }
        if (from.y > top && from.x > right && to.x < from.x && to.x <= right + reach) {
            return Contact.CLIMB_LEFT;
        }
        // A growing platform or a release from dragging can put feet inside it.
        if (to.x >= left && to.x <= right) return Contact.LAND;
        return Contact.NONE;
    }

    static boolean adjust(Mascot mascot, Configuration config, Point from, Action action)
            throws CantBeAliveException {
        if (mascot.isDragging()) return false;
        if (action instanceof Climb climb) return !climb.onTop;
        var platforms = mascot.getEnvironment().getPlatforms();
        if (platforms.isEmpty()) return false;
        Point to = mascot.getAnchor();
        // Enter the climb within reach. The current pose's contour sets the exact grip.
        int reach = Math.max(1, mascot.getBounds().width / 8);
        for (Area p : platforms) {
            Contact hit = contact(p, from, to, reach);
            if (hit == Contact.NONE) continue;
            try {
                switch (hit) {
                    case CLIMB_LEFT, CLIMB_RIGHT -> {
                        int direction = hit == Contact.CLIMB_RIGHT ? 1 : -1;
                        int edge = direction > 0 ? p.getLeft() : p.getRight();
                        var climb = new Climb(config, p, edge, direction);
                        mascot.setLookRight(direction > 0);
                        // Keep this last stride outside. Its pose may reach much farther than a hand.
                        if ((to.x - edge) * direction >= 0) mascot.setAnchor(new Point(edge - direction, to.y));
                        mascot.setBehavior(new UserBehavior("PlatformClimb", climb, config, true));
                    }
                    case DROP_LEFT, DROP_RIGHT -> {
                        // Carry enough lateral momentum for the body to clear the side.
                        int vx = hit == Contact.DROP_LEFT ? -5 : 5;
                        var fall = config.buildAction("Falling", Map.of("InitialVX", Integer.toString(vx)));
                        mascot.setBehavior(new UserBehavior("PlatformDrop", fall, config, true));
                    }
                    case LAND -> {
                        mascot.setAnchor(new Point(to.x, p.getTop()));
                        mascot.setBehavior(config.buildBehavior(config.getSchema().getString("Fall")));
                    }
                    default -> throw new AssertionError(hit);
                }
            } catch (ActionInstantiationException missingAnimation) {
                // A custom character pack may omit ClimbWall or Falling.
                mascot.setAnchor(new Point(from));
                mascot.setLookRight(!mascot.isLookRight());
                try {
                    mascot.setBehavior(config.buildBehavior(config.getSchema().getString("Fall")));
                } catch (BehaviorInstantiationException error) {
                    throw new CantBeAliveException("Missing Fall behavior", error);
                }
            } catch (BehaviorInstantiationException error) {
                throw new CantBeAliveException("Cannot land on platform", error);
            }
            return true;
        }
        return false;
    }

    /** Reuse each pack's own wall animation, then take a few steps onto the top. */
    private static final class Climb implements Action {
        private final Area platform;
        private final int edge, direction;
        private final Action climb, walk;
        private Mascot mascot;
        private boolean onTop;

        Climb(Configuration config, Area platform, int edge, int direction)
                throws ActionInstantiationException {
            this.platform = platform;
            this.edge = edge;
            this.direction = direction;
            // This temporary wall is outside the ordinary window-border system.
            climb = config.buildAction("ClimbWall", Map.of("BorderType", "None",
                    "TargetY", Integer.toString(platform.getTop())));
            walk = config.buildAction("Walk", Map.of());
        }

        public void init(Mascot mascot) throws VariableException {
            this.mascot = mascot;
            climb.init(mascot);
        }

        public boolean hasNext() throws VariableException {
            if (!onTop) return true;
            int target = Math.min(platform.getWidth() / 2,
                    MascotEnvironment.platformRadius(platform) + mascot.getEnvironment().bodyHeight() / 2);
            return (mascot.getAnchor().x - edge) * direction < target && walk.hasNext();
        }

        public void next() throws LostGroundException, VariableException {
            if (!platform.isVisible()) throw new LostGroundException();
            if (onTop) {
                walk.next();
                return;
            }
            if (climb.hasNext()) climb.next();
            if (mascot.getAnchor().y > platform.getTop()) {
                mascot.setAnchor(new Point(edge, mascot.getAnchor().y));
            } else {
                onTop = true;
                mascot.setAnchor(new Point(edge + direction * MascotEnvironment.platformRadius(platform),
                        platform.getTop()));
                walk.init(mascot);
                if (walk.hasNext()) walk.next();
            }
        }
    }
}
