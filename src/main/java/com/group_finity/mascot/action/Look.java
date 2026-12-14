/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.action;

import com.group_finity.mascot.action.InstantAction;
import com.group_finity.mascot.exception.VariableException;
import com.group_finity.mascot.script.VariableMap;
import java.util.ResourceBundle;
import java.util.logging.Logger;

public class Look
extends InstantAction {
    private static final Logger log = Logger.getLogger(Look.class.getName());
    public static final String PARAMETER_LOOKRIGHT = "LookRight";

    public Look(ResourceBundle schema, VariableMap context) {
        super(schema, context);
    }

    @Override
    protected void apply() throws VariableException {
        this.getMascot().setLookRight(this.isLookRight());
    }

    private Boolean isLookRight() throws VariableException {
        return this.eval(this.getSchema().getString(PARAMETER_LOOKRIGHT), Boolean.class, !this.getMascot().isLookRight());
    }
}
