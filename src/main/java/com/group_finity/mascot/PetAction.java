package com.group_finity.mascot;

import com.group_finity.mascot.action.Action;
import com.group_finity.mascot.action.Animate;
import com.group_finity.mascot.action.Sequence;
import com.group_finity.mascot.animation.Animation;
import com.group_finity.mascot.animation.Pose;
import com.group_finity.mascot.behavior.UserBehavior;
import com.group_finity.mascot.behavior.WindowMotion;
import com.group_finity.mascot.config.Configuration;
import com.group_finity.mascot.environment.FloorCeiling;
import com.group_finity.mascot.environment.Wall;
import com.group_finity.mascot.exception.ActionInstantiationException;
import com.group_finity.mascot.exception.BehaviorInstantiationException;
import com.group_finity.mascot.exception.CantBeAliveException;
import com.group_finity.mascot.hotspot.Hotspot;
import com.group_finity.mascot.script.Constant;
import com.group_finity.mascot.script.VariableMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

/** Manual commands are independent of the pack's random behavior frequencies. */
public enum PetAction {
    HEART("万穗"), CAT("逗猫"), SIT("坐下"), DANGLE("坐下荡腿"), WATCH("坐下面向鼠标"),
    RUN("奔跑"), CRAWL("爬行"), JUMP("跳跃"), HUG("拥抱同伴"), TOSS("抛起同伴");

    public final String label;

    PetAction(String label) {
        this.label = label;
    }

    static EnumSet<PetAction> available(Mascot pet) {
        var options = EnumSet.noneOf(PetAction.class);
        var config = Main.getInstance().getConfiguration(pet.getImageSet());
        if (config == null || pet.isPaused() || pet.isDragging() || pet.isHotspotClicked()
                || pet.isSplitting() || CompanionActions.busy(pet)) return options;
        var env = pet.getEnvironment();
        var p = pet.getAnchor();
        // A Dock climb starts with both feet still at desktop height.
        if (pet.getBehavior() instanceof UserBehavior b && b.climbingPlatform()) {
            options.add(CRAWL);
            return options;
        }
        var floor = FloorSpan.at(pet);
        if (floor == null) {
            if (env.getWall().isOn(p) || env.getCeiling().isOn(p)) options.add(CRAWL);
            return options;
        }

        int room = floor.headroom();
        var behaviors = config.getBehaviorNames();
        if (behaviors.contains("HeartHeartHeart") && config.fitsAboveLedge("HeartHeartHeartAction", room)) options.add(HEART);
        if ("Neuron".equals(pet.getImageSet()) && config.fitsAboveLedge("PullUpShimeji1", room)) options.add(CAT);
        if (behaviors.contains("SitDown") && config.fitsAboveLedge("Sit", room)) options.add(SIT);
        if (config.fitsAboveLedge("SitAndDangleLegs", room)) options.add(DANGLE);
        if (behaviors.contains("SitAndFaceMouse") && config.fitsAboveLedge("SitAndLookAtMouse", room)) options.add(WATCH);
        if (floor.right() > floor.left()) {
            if (config.fitsAboveLedge("Run", room)) options.add(RUN);
            if (config.fitsAboveLedge("Creep", room)) options.add(CRAWL);
        }
        if (room - env.bodyHeight() >= scaled(40) && config.fitsAboveLedge("Jumping", room)) options.add(JUMP);
        if (CompanionActions.available(pet, false)) options.add(HUG);
        if (CompanionActions.available(pet, true)) options.add(TOSS);
        return options;
    }

    boolean start(Mascot pet) throws ActionInstantiationException, BehaviorInstantiationException, CantBeAliveException {
        var config = Main.getInstance().getConfiguration(pet.getImageSet());
        switch (this) {
            case HEART -> pet.setBehavior(config.buildBehavior("HeartHeartHeart"));
            case CAT -> play(pet, config, "PlayWithCat", cat(config));
            case SIT -> pet.setBehavior(config.buildBehavior("SitDown"));
            case WATCH -> {
                pet.setLookRight(pet.getAnchor().x < pet.getEnvironment().getCursor().getX());
                pet.setBehavior(config.buildBehavior("SitAndFaceMouse"));
            }
            // The automatic sequence spends several seconds sitting still first.
            case DANGLE -> play(pet, config, "SitWhileDanglingLegs",
                    config.buildAction("SitAndDangleLegs", Map.of("Duration", "520")));
            case RUN -> moveOnFloor(pet, config, true);
            case CRAWL -> crawl(pet, config);
            case JUMP -> jump(pet, config);
            case HUG, TOSS -> { return CompanionActions.play(pet, this == TOSS); }
        }
        return true;
    }

    private static int scaled(int points) {
        return (int) Math.round(points * Manager.scale());
    }

    // The original Gymbag sequence creates a pet and throws both into the air.
    // Start directly on the kitten, keeping just the four expressive poses.
    private static Action cat(Configuration config) {
        var clip = new Animation(new Constant(true), new Pose[] {
                new Pose("/Neuron/shime38.png", 14),
                new Pose("/Neuron/shime39.png", 16),
                new Pose("/Neuron/shime40.png", 18),
                new Pose("/Neuron/shime41.png", 16)
        }, new Hotspot[0]);
        var variables = new VariableMap();
        variables.put("BorderType", "Floor");
        return new Animate(config.getSchema(), List.of(clip), variables);
    }

    private static void play(Mascot pet, Configuration config, String name, Action action) throws CantBeAliveException {
        pet.setBehavior(new UserBehavior(name, action, config, true));
    }

    // Pick a real stride even at an edge. A random XML target can be the current x.
    private static int targetX(int x, int left, int right, int distance, boolean rightward) {
        if (rightward && right - x < Math.min(distance, x - left)) rightward = false;
        else if (!rightward && x - left < Math.min(distance, right - x)) rightward = true;
        return rightward ? Math.min(right, x + distance) : Math.max(left, x - distance);
    }

    private static void moveOnFloor(Mascot pet, Configuration config, boolean run)
            throws ActionInstantiationException, CantBeAliveException {
        var floor = FloorSpan.at(pet);
        int x = targetX(pet.getAnchor().x, floor.left(), floor.right(), scaled(run ? 480 : 100), pet.isLookRight());
        var move = config.buildAction(run ? "Run" : "Creep", Map.of("TargetX", String.valueOf(x)));
        play(pet, config, run ? "RunAlongWorkAreaFloor" : "CrawlAlongWorkAreaFloor", move);
    }

    private static void crawl(Mascot pet, Configuration config)
            throws ActionInstantiationException, BehaviorInstantiationException, CantBeAliveException {
        // Keep the current grip and corner interpolation on an ongoing Dock climb.
        if (pet.getBehavior() instanceof UserBehavior b && b.climbingPlatform()) return;
        var env = pet.getEnvironment();
        var p = pet.getAnchor();
        if (FloorSpan.at(pet) != null) {
            moveOnFloor(pet, config, false);
        } else if (env.getCeiling() instanceof FloorCeiling ceiling) {
            if (ceiling == env.getActiveIE().getBottomBorder()) {
                WindowMotion.crawlUnder(pet, config);
            } else {
                int x = targetX(p.x, ceiling.getLeft(), ceiling.getRight(), scaled(180), pet.isLookRight());
                play(pet, config, "ClimbAlongCeiling", config.buildAction("ClimbCeiling", Map.of("TargetX", String.valueOf(x))));
            }
        } else if (env.getWall() instanceof Wall wall) {
            if (wall.getArea() == env.getActiveIE()) {
                WindowMotion.climbSide(pet, config);
            } else {
                pet.setBehavior(config.buildBehavior("ClimbAlongWall"));
            }
        }
    }

    private static void jump(Mascot pet, Configuration config)
            throws ActionInstantiationException, BehaviorInstantiationException, CantBeAliveException {
        var env = pet.getEnvironment();
        var p = pet.getAnchor();
        if (env.canHangBelowWindow(p.x) && p.y > env.getActiveIE().getBottom()) {
            pet.setBehavior(config.buildBehavior("JumpFromBottomOfIE"));
            return;
        }
        // No reachable underside. Jump locally and use the normal landing physics,
        // so a missing window never sends the pet to the desktop origin.
        var floor = FloorSpan.at(pet);
        int rise = Math.min(scaled(144), floor.headroom() - env.bodyHeight());
        int x = targetX(p.x, floor.left(), floor.right(), scaled(48), pet.isLookRight());
        var up = config.buildAction("Jumping", Map.of("TargetX", String.valueOf(x), "TargetY", String.valueOf(p.y - rise)));
        var down = config.buildAction("Falling", Map.of());
        var land = config.buildAction("Bouncing", Map.of());
        play(pet, config, "ManualJump", new Sequence(config.getSchema(), new VariableMap(), up, down, land));
    }
}
