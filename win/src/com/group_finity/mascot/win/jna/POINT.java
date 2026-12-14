/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.win.jna;

import com.sun.jna.Structure;

@Structure.FieldOrder(value={"x", "y"})
public class POINT
extends Structure {
    public int x;
    public int y;
}
