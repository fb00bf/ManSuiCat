/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.animation;

import com.group_finity.mascot.Mascot;
import com.group_finity.mascot.exception.VariableException;
import com.group_finity.mascot.hotspot.Hotspot;
import com.group_finity.mascot.script.Variable;
import com.group_finity.mascot.script.VariableMap;
import java.util.List;

public class Animation {
    private final Variable condition;
    private final Frames frames;
    private final Hotspot[] hotspots;

    /** Immutable timing shared by normal playback and motions that supply their own position. */
    public static final class Frames {
        private final List<Pose> poses;
        private final int duration;
        private final int loopStart;

        public Frames(List<Pose> poses, int loopFrom) {
            if (loopFrom < 1 || loopFrom > poses.size()) throw new IllegalArgumentException("Invalid LoopFrom");
            this.poses = List.copyOf(poses);
            int ticks = 0, start = 0;
            for (int i = 0; i < poses.size(); i++) {
                int length = poses.get(i).getDuration();
                if (length <= 0) throw new IllegalArgumentException("Invalid pose duration");
                if (i == loopFrom - 1) start = ticks;
                ticks = Math.addExact(ticks, length);
            }
            duration = ticks;
            loopStart = start;
        }

        public Pose poseAt(int time) {
            // LoopFrom is one-based. Poses before it play only on entry.
            if (time >= duration) time = loopStart + (time - loopStart) % (duration - loopStart);
            for (Pose pose : poses) {
                if ((time -= pose.getDuration()) < 0) return pose;
            }
            throw new IllegalStateException("No matching pose");
        }

        public List<Pose> poses() { return poses; }
    }

    public Animation(Variable condition, Frames frames, Hotspot[] hotspots) {
        this.condition = condition;
        this.frames = frames;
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
        return frames.poseAt(time);
    }

    public int getDuration() {
        return frames.duration;
    }

    private Variable getCondition() {
        return this.condition;
    }

    public Hotspot[] getHotspots() {
        return this.hotspots;
    }
}
