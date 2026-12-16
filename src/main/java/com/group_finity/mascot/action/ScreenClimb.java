package com.group_finity.mascot.action;

import com.group_finity.mascot.Mascot;
import com.group_finity.mascot.config.Configuration;
import com.group_finity.mascot.exception.ActionInstantiationException;
import com.group_finity.mascot.exception.LostGroundException;
import com.group_finity.mascot.exception.VariableException;
import java.awt.Point;
import java.util.Map;

/** The original XML mixes a fixed 64-point target with a scaled 64-pixel offset.
 * Turn as soon as the visible pose touches the top at the current scale. */
public final class ScreenClimb implements Action {
    private final Action up, across;
    private Mascot pet;
    private boolean turned;

    public ScreenClimb(Configuration config) throws ActionInstantiationException {
        up = config.buildAction("ClimbWall", Map.of("TargetY", "#{mascot.environment.workArea.top}"));
        across = config.buildAction("ClimbCeiling", Map.of("TargetX",
                "${mascot.environment.workArea.left + mascot.environment.workArea.width * (0.2 + Math.random() * 0.6)}"));
    }

    @Override public void init(Mascot pet) throws VariableException {
        this.pet = pet;
        turned = false;
        up.init(pet);
    }

    @Override public boolean hasNext() throws VariableException {
        return !turned || across.hasNext();
    }

    @Override public void next() throws LostGroundException, VariableException {
        if (!turned) {
            if (up.hasNext()) up.next();
            var p = pet.getAnchor();
            int top = pet.getEnvironment().getWorkArea().getTop();
            var frame = pet.getImage();
            if (p.y - frame.getCenter().y + frame.getPadding().top() > top) return;
            pet.setAnchor(new Point(p.x, top));
            turned = true;
            across.init(pet);
        }
        across.next();
    }
}
