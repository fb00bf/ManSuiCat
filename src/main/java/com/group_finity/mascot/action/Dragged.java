/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.action;

import com.group_finity.mascot.Manager;
import com.group_finity.mascot.Mascot;
import com.group_finity.mascot.action.ActionBase;
import com.group_finity.mascot.animation.Animation;
import com.group_finity.mascot.environment.Location;
import com.group_finity.mascot.exception.VariableException;
import com.group_finity.mascot.script.VariableMap;
import java.awt.Point;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Logger;

public class Dragged
extends ActionBase {
    private static final Logger log = Logger.getLogger(Dragged.class.getName());
    private static final String VARIABLE_FOOTX = "FootX";
    private static final String VARIABLE_FOOTDX = "FootDX";
    public static final String PARAMETER_OFFSETX = "OffsetX";
    private static final int DEFAULT_OFFSETX = 0;
    public static final String PARAMETER_OFFSETY = "OffsetY";
    private static final int DEFAULT_OFFSETY = 120;
    private double footX;
    private double footDx;
    private int timeToRegist;

    public Dragged(ResourceBundle schema, List<Animation> animations, VariableMap context) {
        super(schema, animations, context);
    }

    @Override
    public void init(Mascot mascot) throws VariableException {
        super.init(mascot);
        this.setFootX(getEnvironment().getCursor().getX() + (int) Math.round(getOffsetX() * Manager.scale()));
        this.setTimeToRegist(250);
    }

    @Override
    public boolean hasNext() throws VariableException {
        boolean intime = this.getTime() < this.getTimeToRegist();
        boolean lukewarm = Math.random() >= 0.1;
        return super.hasNext() && (intime || lukewarm);
    }

    @Override
    protected void tick() throws VariableException {
        this.getMascot().setLookRight(false);
        this.getMascot().setDragging(true);
        this.getEnvironment().refreshWorkArea();
        Location cursor = this.getEnvironment().getCursor();
        double scale = Manager.scale();
        int x = cursor.getX() + (int) Math.round(getOffsetX() * scale);
        if (Math.abs(x - getMascot().getAnchor().x) >= Math.round(5 * scale)) {
            this.setTime(0);
        }
        int newX = cursor.getX();
        this.setFootDx((this.getFootDx() + ((double)newX - this.getFootX()) * 0.1) * 0.8);
        this.setFootX(this.getFootX() + this.getFootDx());
        this.putVariable(this.getSchema().getString(VARIABLE_FOOTDX), this.getFootDx());
        this.putVariable(this.getSchema().getString(VARIABLE_FOOTX), this.getFootX());
        this.getAnimation().next(this.getMascot(), this.getTime());
        getMascot().setAnchor(new Point(x, cursor.getY() + (int) Math.round(getOffsetY() * scale)));
    }

    @Override
    protected void refreshHotspots() {
        this.getMascot().getHotspots().clear();
    }

    public void setTimeToRegist(int timeToRegist) {
        this.timeToRegist = timeToRegist;
    }

    private int getTimeToRegist() {
        return this.timeToRegist;
    }

    private void setFootX(double footX) {
        this.footX = footX;
    }

    private double getFootX() {
        return this.footX;
    }

    private void setFootDx(double footDx) {
        this.footDx = footDx;
    }

    private double getFootDx() {
        return this.footDx;
    }

    private int getOffsetX() throws VariableException {
        return ((Number)this.eval(this.getSchema().getString(PARAMETER_OFFSETX), Number.class, 0)).intValue();
    }

    private int getOffsetY() throws VariableException {
        return ((Number)this.eval(this.getSchema().getString(PARAMETER_OFFSETY), Number.class, 120)).intValue();
    }
}
