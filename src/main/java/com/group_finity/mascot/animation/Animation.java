/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.animation;

import com.group_finity.mascot.Mascot;
import com.group_finity.mascot.exception.VariableException;
import com.group_finity.mascot.hotspot.Hotspot;
import com.group_finity.mascot.script.Variable;
import com.group_finity.mascot.script.VariableMap;

public class Animation {
    private final Variable condition;
    private final Pose[] poses;
    private final int duration;
    private final Hotspot[] hotspots;

    public Animation(Variable condition, Pose[] poses, Hotspot[] hotspots) {
        if (poses.length == 0) {
            throw new IllegalArgumentException("poses.length==0");
        }
        this.condition = condition;
        this.poses = poses;
        int ticks = 0;
        for (Pose pose : poses) ticks += pose.getDuration();
        this.duration = ticks;
        this.hotspots = hotspots;
    }

    public boolean isEffective(VariableMap variables) throws VariableException {
        return (Boolean)this.getCondition().get(variables);
    }

    public void init() {
        this.getCondition().init();
    }

    public void initFrame() {
        this.getCondition().initFrame();
    }

    public void next(Mascot mascot, int time) {
        this.getPoseAt(time).next(mascot);
    }

    public Pose getPoseAt(int time) {
        time %= duration;
        for (Pose pose : poses) {
            if ((time -= pose.getDuration()) >= 0) continue;
            return pose;
        }
        return null;
    }

    public int getDuration() {
        return duration;
    }

    private Variable getCondition() {
        return this.condition;
    }

    public Hotspot[] getHotspots() {
        return this.hotspots;
    }
}
