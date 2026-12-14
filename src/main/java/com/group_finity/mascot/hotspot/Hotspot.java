/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.hotspot;

import com.group_finity.mascot.Mascot;
import com.group_finity.mascot.Manager;
import java.awt.Point;
import java.awt.Shape;

public class Hotspot {
    private final String behaviour;
    private final Shape shape;

    public Hotspot(String behaviour, Shape shape) {
        this.behaviour = behaviour;
        this.shape = shape;
    }

    public boolean contains(Mascot mascot, Point point) {
        if (mascot.isLookRight()) {
            point = new Point(mascot.getBounds().width - point.x, point.y);
        }
        double scale = Manager.scale();
        return this.shape.contains(point.x / scale, point.y / scale);
    }

    public String getBehaviour() {
        return this.behaviour;
    }

    public Shape getShape() {
        return this.shape;
    }
}
