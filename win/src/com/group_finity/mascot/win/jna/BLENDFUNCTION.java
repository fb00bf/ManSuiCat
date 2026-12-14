/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.win.jna;

import com.sun.jna.Structure;

@Structure.FieldOrder(value={"BlendOp", "BlendFlags", "SourceConstantAlpha", "AlphaFormat"})
public class BLENDFUNCTION
extends Structure {
    public static final byte AC_SRC_OVER = 0;
    public static final byte AC_SRC_ALPHA = 1;
    public byte BlendOp;
    public byte BlendFlags;
    public byte SourceConstantAlpha;
    public byte AlphaFormat;
}
