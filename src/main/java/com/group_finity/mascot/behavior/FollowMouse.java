package com.group_finity.mascot.behavior;

import com.group_finity.mascot.Mascot;
import com.group_finity.mascot.action.Action;
import com.group_finity.mascot.config.Configuration;
import com.group_finity.mascot.exception.ActionInstantiationException;
import com.group_finity.mascot.exception.CantBeAliveException;
import com.group_finity.mascot.exception.LostGroundException;
import com.group_finity.mascot.exception.VariableException;
import java.awt.Point;
import java.util.Map;

/** A persistent intent, interrupted by the usual drag, flight and terrain actions. */
final class FollowMouse implements Action {
    private final Action run, walk, watch, creep, sprawl;
    private Mascot pet;
    private Action motion;

    private FollowMouse(Configuration config) throws ActionInstantiationException {
        run = config.buildAction("Dash", Map.of());
        walk = config.buildAction("Walk", Map.of());
        watch = config.buildAction("SitAndLookAtMouse", Map.of());
        creep = config.buildAction("Creep", Map.of());
        sprawl = config.buildAction("Sprawl", Map.of());
    }

    static boolean begin(Mascot pet, Configuration config, String previous)
            throws CantBeAliveException, LostGroundException {
        if (pet.isDragging() || pet.isHotspotClicked() || "Dragged".equals(previous)
                || "PlatformClimb".equals(previous)) return false;
        var env = pet.getEnvironment();
        Point p = pet.getAnchor();
        if (env.getFloor().isOn(p)) {
            try {
                pet.setBehavior(new UserBehavior("FollowMouse", new FollowMouse(config), config, true));
                return true;
            } catch (ActionInstantiationException missingMotion) {
                pet.setFollowingMouse(false);
                return false;
            }
        }
        // Detach from a wall or ceiling. Resume pursuit when the normal fall lands.
        if (env.getWall().isOn(p)) {
            pet.setAnchor(new Point(p.x + (pet.isLookRight() ? -1 : 1), p.y));
            throw new LostGroundException();
        }
        if (env.getCeiling().isOn(p)) {
            pet.setAnchor(new Point(p.x, p.y + 1));
            throw new LostGroundException();
        }
        return false;
    }

    @Override public void init(Mascot pet) {
        this.pet = pet;
    }

    @Override public boolean hasNext() {
        return pet.isFollowingMouse();
    }

    private int targetX(int cursor, int width) {
        var manager = pet.getManager();
        int index = manager == null ? 0 : manager.followIndex(pet);
        var area = pet.getEnvironment().getWorkArea();
        int left = area.getLeft() + width / 2;
        int right = area.getRight() - width / 2;
        // Alternate parking spots, skipping those beyond the screen edge.
        int spacing = Math.max(1, width * 3 / 4);
        for (int gap = width / 2; gap <= Math.max(cursor - left, right - cursor); gap += spacing) {
            if (cursor - gap >= left && cursor - gap <= right && index-- == 0) return cursor - gap;
            if (cursor + gap <= right && cursor + gap >= left && index-- == 0) return cursor + gap;
        }
        return cursor - left > right - cursor ? left : right;
    }

    @Override public void next() throws LostGroundException, VariableException {
        var env = pet.getEnvironment();
        int cursor = env.getCursor().getX();
        int width = env.bodyHeight();
        int target = targetX(cursor, width);
        int x = pet.getAnchor().x;
        int distance = Math.abs(target - x);
        // Stop within one stride and use a wider threshold for restarting.
        int rest = Math.max(2, width / (motion == watch || motion == sprawl ? 10 : 32));
        boolean hovering = pet.getBounds().contains(cursor, env.getCursor().getY());
        boolean idle = hovering || distance <= rest;
        Action next = idle ? watch : distance > width ? run : walk;
        if (env.needsWindowCrawl()) next = idle ? sprawl : creep;
        if (motion != next) {
            motion = next;
            motion.init(pet);
        }
        pet.setLookRight((idle ? cursor : target) > x);
        motion.next();
    }
}
