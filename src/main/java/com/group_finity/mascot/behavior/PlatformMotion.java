package com.group_finity.mascot.behavior;

import com.group_finity.mascot.Mascot;
import com.group_finity.mascot.action.Action;
import com.group_finity.mascot.config.Configuration;
import com.group_finity.mascot.environment.Area;
import com.group_finity.mascot.environment.MascotEnvironment;
import com.group_finity.mascot.exception.*;
import com.group_finity.mascot.image.ImagePairs;
import com.group_finity.mascot.image.MascotImage;
import java.awt.Point;
import java.util.Map;

/** Handles changes of level in desktop coordinates, independently of the window system. */
final class PlatformMotion {
    enum Contact { NONE, CLIMB_RIGHT, CLIMB_LEFT, DROP_LEFT, DROP_RIGHT, LAND }

    static boolean climbing(Action action) {
        return action instanceof Climb climb && !climb.onTop && climb.platform.isVisible();
    }

    static boolean hopping(Action action) {
        return action instanceof Climb climb && climb.hopTick > 0 && !climb.onTop;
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
        private final String jumpFrame;
        private boolean onTop;
        private int hopTick, hopDuration;
        private int startX, startY;

        Climb(Configuration config, Area platform, int edge, int direction)
                throws ActionInstantiationException {
            this.platform = platform;
            this.edge = edge;
            this.direction = direction;
            // This temporary wall is outside the ordinary window-border system.
            climb = config.buildAction("ClimbWall", Map.of("BorderType", "None",
                    "TargetY", Integer.toString(platform.getTop())));
            walk = config.buildAction("Walk", Map.of());
            jumpFrame = config.platformJumpFrame();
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

        // Find the lowest leading pixel ahead of the body anchor. Both
        // characters raise a front foot while the tail hangs well below it.
        private boolean readyToHop() {
            var pose = mascot.getImage();
            int bottom = pose.getSize().height - pose.getPadding().bottom();
            int front = direction > 0 ? pose.getSize().width - pose.getCenter().x : pose.getCenter().x;
            int foot = bottom;
            while (foot > pose.getPadding().top() && pose.sideInset(foot - 1, direction > 0) >= front) foot--;
            // When the raised foot is within one short step (about a
            // quarter of the visible body), the hands have reached the lip.
            int reach = (bottom - pose.getPadding().top()) / 4;
            if (mascot.getAnchor().y - (bottom - foot) <= platform.getTop() + reach) return true;
            // At small scales a large corner can carry the whole body past
            // the vertical side before the foot reaches the usual height.
            var bounds = mascot.getBounds();
            var pad = pose.getPadding();
            double center = bounds.getCenterX() + (pad.left() - pad.right()) / 2.0;
            return (center - edge) * direction >= 0;
        }

        private void hop() throws LostGroundException, VariableException {
            int radius = MascotEnvironment.platformRadius(platform);
            if (++hopTick >= hopDuration) {
                onTop = true;
                var landing = new Point(edge + direction * radius, platform.getTop());
                mascot.setAnchor(landing);
                walk.init(mascot);
                if (walk.hasNext()) walk.next();
                mascot.setAnchor(landing);
                return;
            }
            // Move the visible center across the corner while the feet clear
            // the lip. Use the current scaled frame even if resized in flight.
            var pose = mascot.getImage();
            var pad = pose.getPadding();
            double t = (double) hopTick / hopDuration;
            double x = startX + (radius - startX) * t * t * (3 - 2 * t);
            // Clear the lip by the midpoint even when a small pet rounds
            // a tall corner. Otherwise the wall can hold it back until landing.
            double lift = Math.max(startY / 4.0, (pose.getSize().height - pad.top() - pad.bottom()) / 10.0);
            double y = startY * (1 - t) * (1 - t) - 4 * lift * t * (1 - t);
            int cx = (pose.getSize().width + pad.left() - pad.right()) / 2;
            int ax = edge + direction * (int) Math.round(x) + pose.getCenter().x - cx;
            int ay = platform.getTop() + (int) Math.round(y) + pose.getCenter().y - pose.getSize().height + pad.bottom();
            ax = MascotEnvironment.limitPlatformApproach(pose, platform, direction > 0, ax, ay);
            mascot.setAnchor(new Point(ax, ay));
        }

        public void next() throws LostGroundException, VariableException {
            if (!platform.isVisible()) throw new LostGroundException();
            if (onTop) {
                walk.next();
                return;
            }
            if (hopTick == 0) {
                // Launch from the last frame actually drawn, even for a low
                // Dock that the pet can clear directly from its last stride.
                var bounds = mascot.getBounds();
                var pad = mascot.getImage().getPadding();
                if (climb.hasNext()) climb.next();
                mascot.setAnchor(new Point(edge, mascot.getAnchor().y));
                if (!readyToHop()) return;
                int center = bounds.x + (bounds.width + pad.left() - pad.right()) / 2;
                startX = (center - edge) * direction;
                startY = bounds.y + bounds.height - pad.bottom() - platform.getTop();
                int travel = MascotEnvironment.platformRadius(platform) - startX;
                // Smoothstep peaks at 1.5 times the mean horizontal speed.
                // Keep the peak near six points per tick even on a tall Dock.
                hopDuration = Math.max(7, (travel + 3) / 4);
                mascot.setImage(ImagePairs.getImage(jumpFrame, direction > 0));
            }
            hop();
        }
    }
}
