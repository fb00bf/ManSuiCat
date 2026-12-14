/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.action;

import com.group_finity.mascot.Mascot;
import com.group_finity.mascot.action.ActionBase;
import com.group_finity.mascot.animation.Animation;
import com.group_finity.mascot.environment.Border;
import com.group_finity.mascot.exception.LostGroundException;
import com.group_finity.mascot.exception.VariableException;
import com.group_finity.mascot.script.VariableMap;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Logger;

public abstract class BorderedAction
extends ActionBase {
    private static final Logger log = Logger.getLogger(BorderedAction.class.getName());
    private static final String PARAMETER_BORDERTYPE = "BorderType";
    public static final String DEFAULT_BORDERTYPE = null;
    public static final String BORDERTYPE_CEILING = "Ceiling";
    public static final String BORDERTYPE_WALL = "Wall";
    public static final String BORDERTYPE_FLOOR = "Floor";
    private Border border;

    public BorderedAction(ResourceBundle schema, List<Animation> animations, VariableMap context) {
        super(schema, animations, context);
    }

    @Override
    public void init(Mascot mascot) throws VariableException {
        super.init(mascot);
        String borderType = this.getBorderType();
        if (this.getSchema().getString(BORDERTYPE_CEILING).equals(borderType)) {
            this.setBorder(this.getEnvironment().getCeiling());
        } else if (this.getSchema().getString(BORDERTYPE_WALL).equals(borderType)) {
            this.setBorder(this.getEnvironment().getWall());
        } else if (this.getSchema().getString(BORDERTYPE_FLOOR).equals(borderType)) {
            this.setBorder(this.getEnvironment().getFloor());
        }
    }

    @Override
    protected void tick() throws LostGroundException, VariableException {
        if (this.getBorder() != null) {
            this.getMascot().setAnchor(this.getBorder().move(this.getMascot().getAnchor()));
            var env = getEnvironment();
            var window = env.getActiveIE();
            int x = getMascot().getAnchor().x;
            if ((border == window.getTopBorder() && !env.canStandAboveWindow(x))
                    || (border == window.getBottomBorder() && !env.canHangBelowWindow(x))) {
                throw new LostGroundException();
            }
        }
    }

    private String getBorderType() throws VariableException {
        return this.eval(this.getSchema().getString(PARAMETER_BORDERTYPE), String.class, DEFAULT_BORDERTYPE);
    }

    private void setBorder(Border border) {
        this.border = border;
    }

    protected Border getBorder() {
        return this.border;
    }
}
