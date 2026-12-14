/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.environment;

import java.awt.Point;

public interface Border {
    public boolean isOn(Point var1);

    public Point move(Point var1);
}
