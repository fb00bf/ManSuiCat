/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.action;

import com.group_finity.mascot.Manager;
import com.group_finity.mascot.action.InstantAction;
import com.group_finity.mascot.exception.VariableException;
import com.group_finity.mascot.script.VariableMap;
import java.util.ResourceBundle;
import java.util.logging.Logger;

public class Offset
extends InstantAction {
    private static final Logger log = Logger.getLogger(Offset.class.getName());
    public static final String PARAMETER_OFFSETX = "X";
    private static final int DEFAULT_OFFSETX = 0;
    public static final String PARAMETER_OFFSETY = "Y";
    private static final int DEFAULT_OFFSETY = 0;

    public Offset(ResourceBundle schema, VariableMap context) {
        super(schema, context);
    }

    @Override
    protected void apply() throws VariableException {
        getMascot().moveByPose(getOffsetX(), getOffsetY());
    }

    private int getOffsetX() throws VariableException {
        return ((Number)this.eval(this.getSchema().getString(PARAMETER_OFFSETX), Number.class, 0)).intValue();
    }

    private int getOffsetY() throws VariableException {
        return ((Number)this.eval(this.getSchema().getString(PARAMETER_OFFSETY), Number.class, 0)).intValue();
    }
}
