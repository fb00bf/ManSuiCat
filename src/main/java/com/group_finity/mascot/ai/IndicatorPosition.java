package com.group_finity.mascot.ai;

import java.awt.Point;
import java.awt.Rectangle;
import java.util.List;

/** Follow translations immediately, but glide around the silhouette when changing sides. */
final class IndicatorPosition {
    enum Side { RIGHT, BELOW, LEFT, ABOVE }
    private static final long TURN_MS = 300;
    private Side target;
    private long started;
    private boolean turning;
    private double from, to;
    private double offsetX, offsetY;

    private double angle(long time) {
        double t = Math.min(1, Math.max(0, time - started) / (double) TURN_MS);
        return from + (to - from) * t * t * (3 - 2*t);
    }

    Rectangle place(Rectangle body, Point anchor, Rectangle screen, Side preferred,
                    List<Rectangle> occupied, double scale, long time) {
        int width = (int)Math.round(46*scale);
        int height = (int)Math.round(40*scale);
        double rx = (body.width + width) / 2.0 + 3*scale;
        double ry = (body.height + height) / 2.0 + 2*scale;
        // When airborne, hold the previous side until space runs out.
        if (preferred == null) preferred = target == null ? Side.ABOVE : target;
        Side best = preferred;
        double lowest = Double.POSITIVE_INFINITY;
        for (Side side : Side.values()) {
            double a = side.ordinal() * Math.PI/2;
            Rectangle box = box(body.getCenterX() + rx*Math.cos(a), body.getCenterY() + ry*Math.sin(a), width, height);
            double cost = side == preferred ? 0 : side == Side.ABOVE ? 4 : 6;
            if (side == target) cost -= 2;
            if (!screen.contains(box)) cost += 1000;
            for (var obstacle : occupied) if (box.intersects(obstacle)) cost += 20;
            if (cost < lowest) {
                lowest = cost;
                best = side;
            }
        }

        if (best != target) {
            double dest = best.ordinal()*Math.PI/2;
            from = target == null ? dest : angle(time);
            double delta = Math.IEEEremainder(dest - from, 2*Math.PI);
            // At a half-turn take the arc with more screen space.
            if (Math.abs(Math.abs(delta)-Math.PI) < .01) {
                double dx = screen.getCenterX() - body.getCenterX();
                double dy = screen.getCenterY() - body.getCenterY();
                delta = Math.copySign(Math.PI, dy*Math.cos(from) - dx*Math.sin(from));
            }
            to = from + delta;
            started = time;
            turning = target != null;
        }
        double a = angle(time), u = Math.cos(a), v = Math.sin(a);
        // A rounded rectangular orbit clears the head and ears at the corners.
        double r = Math.pow(Math.pow(u, 12) + Math.pow(v, 12), -1.0/12);
        // The orbit must clear at least one axis even on a long, wide pose.
        double clearX = (body.width + width + 1) / (2 * rx * Math.abs(u));
        double clearY = (body.height + height + 1) / (2 * ry * Math.abs(v));
        r = Math.max(r, Math.min(clearX, clearY));
        double x = body.getCenterX() - anchor.x + rx*u*r;
        double y = body.getCenterY() - anchor.y + ry*v*r;
        double blend = target == null || turning ? 1 : .42;
        if (time - started >= TURN_MS) turning = false;
        offsetX += (x-offsetX)*blend;
        offsetY += (y-offsetY)*blend;
        target = best;
        var result = box(anchor.x + offsetX, anchor.y + offsetY, width, height);
        result.x = Math.max(screen.x, Math.min(result.x, screen.x + screen.width - width));
        result.y = Math.max(screen.y, Math.min(result.y, screen.y + screen.height - height));
        return result;
    }

    private static Rectangle box(double x, double y, int width, int height) {
        return new Rectangle((int)Math.round(x - width/2.0), (int)Math.round(y - height/2.0), width, height);
    }
}
