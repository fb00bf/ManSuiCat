/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.win.jna;

import com.sun.jna.Structure;
import java.awt.Rectangle;

@Structure.FieldOrder({"left", "top", "right", "bottom"})
public class RECT extends Structure {
    public int left, top, right, bottom;

    public Rectangle bounds() {
        return new Rectangle(left, top, right - left, bottom - top);
    }
}
