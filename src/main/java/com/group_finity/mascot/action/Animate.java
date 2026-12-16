/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.action;

import com.group_finity.mascot.action.BorderedAction;
import com.group_finity.mascot.animation.Animation;
import com.group_finity.mascot.exception.LostGroundException;
import com.group_finity.mascot.exception.VariableException;
import com.group_finity.mascot.script.VariableMap;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Logger;

public class Animate
extends BorderedAction {
    private static final Logger log = Logger.getLogger(Animate.class.getName());
    private final boolean finishBeforeFollow;

    public Animate(ResourceBundle schema, List<Animation> animations, VariableMap context) {
        this(schema, animations, context, false);
    }

    public Animate(ResourceBundle schema, List<Animation> animations, VariableMap context, boolean finishBeforeFollow) {
        super(schema, animations, context);
        this.finishBeforeFollow = finishBeforeFollow;
    }

    @Override
    public boolean defersFollowMouse() throws VariableException {
        return finishBeforeFollow && hasNext();
    }

    @Override
    protected void tick() throws LostGroundException, VariableException {
        super.tick();
        if (this.getBorder() != null && !this.getBorder().isOn(this.getMascot().getAnchor())) {
            throw new LostGroundException();
        }
        this.getAnimation().next(this.getMascot(), this.getTime());
    }

    @Override
    public boolean hasNext() throws VariableException {
        boolean intime = this.getTime() < this.getAnimation().getDuration();
        return super.hasNext() && intime;
    }
}
