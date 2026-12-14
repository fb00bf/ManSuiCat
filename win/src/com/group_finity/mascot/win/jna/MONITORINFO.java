/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.win.jna;

import com.group_finity.mascot.win.jna.RECT;
import com.sun.jna.NativeLong;
import com.sun.jna.Structure;

public class MONITORINFO
extends Structure {
    public NativeLong cbSize;
    public RECT rcMonitor;
    public RECT rcWork;
    public NativeLong dwFlags;
}
