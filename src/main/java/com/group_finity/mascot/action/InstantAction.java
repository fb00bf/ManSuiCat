/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.action;

import com.group_finity.mascot.Mascot;
import com.group_finity.mascot.action.ActionBase;
import com.group_finity.mascot.animation.Animation;
import com.group_finity.mascot.exception.VariableException;
import com.group_finity.mascot.script.VariableMap;
import java.util.ArrayList;
import java.util.ResourceBundle;
import java.util.logging.Logger;

public abstract class InstantAction
extends ActionBase {
    private static final Logger log = Logger.getLogger(InstantAction.class.getName());

    public InstantAction(ResourceBundle schema, VariableMap context) {
        super(schema, new ArrayList<Animation>(), context);
    }

    @Override
    public void init(Mascot mascot) throws VariableException {
        super.init(mascot);
        if (super.hasNext()) {
            this.apply();
        }
    }

    protected abstract void apply() throws VariableException;

    @Override
    public final boolean hasNext() throws VariableException {
        super.hasNext();
        return false;
    }

    @Override
    protected final void tick() {
    }
}
