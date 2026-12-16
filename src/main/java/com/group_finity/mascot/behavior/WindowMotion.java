package com.group_finity.mascot.behavior;

import com.group_finity.mascot.Mascot;
import com.group_finity.mascot.config.Configuration;
import com.group_finity.mascot.exception.ActionInstantiationException;
import com.group_finity.mascot.exception.CantBeAliveException;
import com.group_finity.mascot.exception.LostGroundException;
import java.awt.Point;
import java.util.Map;

/** Join the moving window's ceiling, walls and walkable top using the pack's own actions. */
public final class WindowMotion {
    private WindowMotion() {}
    private static final String SIDE = "WindowSide";
    private static final String UNDER = "WindowUnderside";
    private static final String CRAWL = "WindowCrawl";

    static void release(Mascot pet, String behavior) {
        if (!UNDER.equals(behavior)) return;
        Point p = pet.getAnchor();
        var env = pet.getEnvironment();
        int feet = p.y + env.bodyHeight() - env.hangingInset();
        pet.setAnchor(new Point(p.x, Math.min(feet, env.groundAt(p.x, p.y))));
    }

    static boolean adjust(Mascot pet, Configuration config, Point from, String behavior)
            throws CantBeAliveException, LostGroundException {
        if (pet.isDragging()) return false;
        var env = pet.getEnvironment();
        var w = env.getActiveIE();
        if (!w.isVisible() || w.getWidth() <= 0 || w.getHeight() <= 0) return false;
        Point p = pet.getAnchor();
        int top = w.getTop(), bottom = w.getBottom();
        boolean left = p.x == w.getLeft(), right = p.x == w.getRight();
        boolean inside = p.x >= w.getLeft() && p.x <= w.getRight();
        try {
            if (p.y == top && inside && env.canStandAboveWindow(p.x)) {
                // Change the pose on the landing tick, before the tall frame can be drawn.
                if (env.needsWindowCrawl()) {
                    if (!CRAWL.equals(behavior) && (SIDE.equals(behavior) || !env.windowPoseFits())) {
                        if (left || right) pet.setLookRight(left);
                        pet.setImage(env.firstCrawlPose());
                        return start(pet, config, CRAWL, "Creep", "TargetX",
                                pet.isLookRight() ? "#{mascot.environment.activeIE.right + 1}"
                                                  : "#{mascot.environment.activeIE.left - 1}");
                    }
                } else if (SIDE.equals(behavior) || CRAWL.equals(behavior)) {
                    int advance = Math.min(w.getWidth() / 2, env.bodyHeight() / 2);
                    return start(pet, config, "WindowStep", "Walk", "TargetX",
                            Integer.toString(p.x + (pet.isLookRight() ? advance : -advance)));
                }
            }
            if (SIDE.equals(behavior)) {
                if (p.y <= env.getWorkArea().getTop() + env.bodyHeight() && !env.canStandAboveWindow(p.x)) {
                    return drop(pet, config, left ? -1 : 1);
                }
                return false;
            }
            if (from.y == top && p.y == top && w.getTopBorder().isOn(from) && !inside) {
                return drop(pet, config, p.x < w.getLeft() ? -1 : 1);
            }
            // A nearby floor (including a Dock) wins over the window's underside.
            if (p.y == env.groundAt(p.x, p.y) && p.y > bottom) return false;
            if ((left || right) && p.y > top && p.y <= bottom
                    && (UNDER.equals(behavior) || left == pet.isLookRight())) {
                int direction = left ? 1 : -1;
                if (p.y <= env.getWorkArea().getTop() + env.bodyHeight() && !env.canStandAboveWindow(p.x)) {
                    return drop(pet, config, -direction);
                }
                if (UNDER.equals(behavior)) env.startWindowTurn();
                return climbSide(pet, config);
            }
            // Meet the underside with the head, before the feet pass through it.
            boolean reached = from.y >= bottom && p.y < from.y && p.y - env.bodyHeight() <= bottom;
            if (inside && (reached || (from.y == bottom && p.y == bottom)) && env.canHangBelowWindow(p.x)
                    && !UNDER.equals(behavior) && !left && !right) {
                pet.setAnchor(new Point(p.x, bottom));
                return crawlUnder(pet, config);
            }
        } catch (ActionInstantiationException missingPose) {
            // No compatible climbing animation in a custom pack.
            throw new LostGroundException();
        }
        return false;
    }

    public static boolean climbSide(Mascot pet, Configuration config)
            throws CantBeAliveException, ActionInstantiationException {
        pet.setLookRight(pet.getAnchor().x == pet.getEnvironment().getActiveIE().getLeft());
        return start(pet, config, SIDE, "ClimbWall", "TargetY", "#{mascot.environment.activeIE.top}");
    }

    public static boolean crawlUnder(Mascot pet, Configuration config)
            throws CantBeAliveException, ActionInstantiationException {
        var w = pet.getEnvironment().getActiveIE();
        int x = pet.getAnchor().x;
        if (x == w.getLeft() || x == w.getRight()) return climbSide(pet, config);
        boolean goRight = x - w.getLeft() >= w.getRight() - x;
        pet.setLookRight(goRight);
        return start(pet, config, UNDER, "ClimbCeiling", "TargetX",
                goRight ? "#{mascot.environment.activeIE.right}" : "#{mascot.environment.activeIE.left}");
    }

    private static boolean drop(Mascot pet, Configuration config, int direction)
            throws CantBeAliveException, ActionInstantiationException {
        Point p = pet.getAnchor();
        pet.setLookRight(direction > 0);
        pet.setAnchor(new Point(p.x + direction, p.y));
        pet.setBehavior(new UserBehavior("WindowDrop", config.buildDrop(direction * 5), config, true));
        return true;
    }

    private static boolean start(Mascot pet, Configuration config, String name, String motion,
                                 String parameter, String value)
            throws CantBeAliveException, ActionInstantiationException {
        var action = config.buildAction(motion, Map.of(parameter, value));
        pet.setBehavior(new UserBehavior(name, action, config, true));
        return true;
    }
}
