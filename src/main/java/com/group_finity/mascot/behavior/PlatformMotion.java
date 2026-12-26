package com.group_finity.mascot.behavior;

import com.group_finity.mascot.Mascot;
import com.group_finity.mascot.action.Action;
import com.group_finity.mascot.config.Configuration;
import com.group_finity.mascot.environment.Area;
import com.group_finity.mascot.environment.MascotEnvironment;
import com.group_finity.mascot.exception.*;
import com.group_finity.mascot.image.MascotImage;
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
        for (Area p : platforms) {
            int reach = 1;
            var pose = mascot.getImage();
            if (pose != null && from.y == p.getBottom() && to.y == from.y && from.x != to.x) {
                int gap = to.x > from.x ? p.getLeft() - to.x : to.x - p.getRight();
                if (Math.abs(gap) <= pose.getSize().width) {
                    reach = MascotEnvironment.platformReach(pose, p, to.x > from.x);
                }
            }
            Contact hit = contact(p, from, to, reach);
            if (hit == Contact.NONE) continue;
            try {
                switch (hit) {
                    case CLIMB_LEFT, CLIMB_RIGHT -> {
                        int direction = hit == Contact.CLIMB_RIGHT ? 1 : -1;
                        int edge = direction > 0 ? p.getLeft() : p.getRight();
                        var climb = new Climb(config, p, edge, direction);
                        mascot.setLookRight(direction > 0);
                        // Stop the last stride at its visible contour without backing up.
                        int gap = Math.min(reach, (edge - from.x) * direction);
                        mascot.setAnchor(new Point(edge - direction * gap, to.y));
                        mascot.setBehavior(new UserBehavior("PlatformClimb", climb, config, true));
                    }
                    case DROP_LEFT, DROP_RIGHT -> {
                        // Carry enough lateral momentum for the body to clear the side.
                        int vx = hit == Contact.DROP_LEFT ? -5 : 5;
                        var fall = config.buildDrop(vx);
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
                    MascotEnvironment.platformRadius(platform) + visibleWidth(mascot.getImage()) / 2);
            return (mascot.getAnchor().x - edge) * direction < target && walk.hasNext();
        }

        private static int visibleWidth(MascotImage pose) {
            return pose.getSize().width - pose.getPadding().left() - pose.getPadding().right();
        }

        private int centerInset(MascotImage pose) {
            return (direction > 0 ? pose.getPadding().right() : pose.getPadding().left()) + visibleWidth(pose) / 2;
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
                // Keep the visible center steady as the climbing pose changes into a walking pose.
                var pose = mascot.getImage();
                int bottom = pose.getSize().height - pose.getPadding().bottom() - 1;
                int radius = MascotEnvironment.platformRadius(platform);
                int center = radius + pose.sideInset(bottom, direction > 0) - centerInset(pose);
                mascot.setAnchor(new Point(edge + direction * radius, platform.getTop()));
                walk.init(mascot);
                if (walk.hasNext()) walk.next();
                var step = mascot.getImage();
                int anchor = direction > 0 ? step.getSize().width - step.getCenter().x : step.getCenter().x;
                int landing = Math.min(platform.getWidth() / 2, Math.max(radius, center + centerInset(step) - anchor));
                mascot.setAnchor(new Point(edge + direction * landing, platform.getTop()));
            }
        }
    }
}
