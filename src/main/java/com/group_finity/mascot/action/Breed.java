/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.action;

import com.group_finity.mascot.Main;
import com.group_finity.mascot.Manager;
import com.group_finity.mascot.Mascot;
import com.group_finity.mascot.action.Animate;
import com.group_finity.mascot.animation.Animation;
import com.group_finity.mascot.exception.BehaviorInstantiationException;
import com.group_finity.mascot.exception.CantBeAliveException;
import com.group_finity.mascot.exception.LostGroundException;
import com.group_finity.mascot.exception.VariableException;
import com.group_finity.mascot.script.VariableMap;
import java.awt.Point;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Breed
extends Animate {
    private static final Logger log = Logger.getLogger(Breed.class.getName());
    public static final String PARAMETER_BORNX = "BornX";
    private static final int DEFAULT_BORNX = 0;
    public static final String PARAMETER_BORNY = "BornY";
    private static final int DEFAULT_BORNY = 0;
    public static final String PARAMETER_BORNBEHAVIOUR = "BornBehaviour";
    private static final String DEFAULT_BORNBEHAVIOUR = "";
    public static final String PARAMETER_BORNMASCOT = "BornMascot";
    private static final String DEFAULT_BORNMASCOT = "";
    public static final String PARAMETER_BORNTRANSIENT = "BornTransient";
    private static final boolean DEFAULT_BORNTRANSIENT = false;

    public Breed(ResourceBundle schema, List<Animation> animations, VariableMap context) {
        super(schema, animations, context);
    }

    /** Manual splitting reuses the original frames and timing with its own launch physics. */
    public Animation frames() {
        return getAnimations().get(0);
    }

    @Override
    protected void tick() throws LostGroundException, VariableException {
        super.tick();
        if (this.getTime() == this.getAnimation().getDuration() - 1 && (this.getBornTransient() ? Boolean.parseBoolean(Main.getInstance().getProperties().getProperty("Transients", "true")) : Boolean.parseBoolean(Main.getInstance().getProperties().getProperty("Breeding", "true")))) {
            this.breed();
        }
    }

    private void breed() throws VariableException {
        var manager = getMascot().getManager();
        if (manager == null || !manager.canAdd()) return;
        String childType = Main.getInstance().getConfiguration(this.getBornMascot()) != null ? this.getBornMascot() : this.getMascot().getImageSet();
        Mascot mascot = new Mascot(childType);
        log.log(Level.INFO, "Breed Mascot ({0},{1},{2})", new Object[]{this.getMascot(), this, mascot});
        double scale = Manager.scale();
        int dx = (int) Math.round(getBornX() * scale);
        int dy = (int) Math.round(getBornY() * scale);
        Point origin = getMascot().getAnchor();
        mascot.setAnchor(new Point(origin.x + (getMascot().isLookRight() ? -dx : dx), origin.y + dy));
        mascot.setLookRight(this.getMascot().isLookRight());
        try {
            mascot.setBehavior(Main.getInstance().getConfiguration(childType).buildBehavior(this.getBornBehaviour()));
            manager.add(mascot);
        }
        catch (BehaviorInstantiationException | CantBeAliveException e) {
            log.log(Level.SEVERE, "Fatal Exception", e);
            Main.showError(Main.getInstance().getLanguageBundle().getString("FailedCreateNewShimejiErrorMessage") + "\n" + e.getMessage() + "\n" + Main.getInstance().getLanguageBundle().getString("SeeLogForDetails"));
            mascot.dispose();
        }
    }

    private int getBornX() throws VariableException {
        return ((Number)this.eval(this.getSchema().getString(PARAMETER_BORNX), Number.class, 0)).intValue();
    }

    private int getBornY() throws VariableException {
        return ((Number)this.eval(this.getSchema().getString(PARAMETER_BORNY), Number.class, 0)).intValue();
    }

    private String getBornBehaviour() throws VariableException {
        return this.eval(this.getSchema().getString(PARAMETER_BORNBEHAVIOUR), String.class, "");
    }

    private String getBornMascot() throws VariableException {
        return this.eval(this.getSchema().getString(PARAMETER_BORNMASCOT), String.class, "");
    }

    private boolean getBornTransient() throws VariableException {
        return this.eval(this.getSchema().getString(PARAMETER_BORNTRANSIENT), Boolean.class, false);
    }
}
