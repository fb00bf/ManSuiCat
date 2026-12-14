/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.win.jna;

import com.sun.jna.Structure;

@Structure.FieldOrder(value={"left", "top", "right", "bottom"})
public class RECT
extends Structure {
    public int left;
    public int top;
    public int right;
    public int bottom;

    public int Width() {
        return this.right - this.left;
    }

    public int Height() {
        return this.bottom - this.top;
    }

    public void OffsetRect(int dx, int dy) {
        this.left += dx;
        this.right += dx;
        this.top += dy;
        this.bottom += dy;
    }
}
