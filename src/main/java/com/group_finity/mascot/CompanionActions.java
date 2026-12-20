package com.group_finity.mascot;

import com.group_finity.mascot.behavior.Behavior;
import com.group_finity.mascot.behavior.UserBehavior;
import com.group_finity.mascot.exception.ActionInstantiationException;
import com.group_finity.mascot.exception.BehaviorInstantiationException;
import com.group_finity.mascot.exception.CantBeAliveException;
import com.group_finity.mascot.image.ImagePairs;
import com.group_finity.mascot.menu.PetMenu;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/** One short-lived interaction per pair. The legacy hug frames depict a different cast. */
final class CompanionActions {
    private static final Logger log = Logger.getLogger(CompanionActions.class.getName());
    // In pack coordinates, each pet extends ~40 points either side of the anchor.
    private static final int REACH = 40;
    private static final int BODY = 128;
    private static final int WINDUP = 8;
    private static final int HUG_HOLD = 30;
    private static final int FLIGHT = 26;
    private static final int LANDING = 6;

    static boolean busy(Mascot pet) {
        return pet.getBehavior() instanceof Role;
    }

    // Crossing a window border in midair does not make the guest hang from it.
    static boolean inFlight(Mascot pet) {
        return pet.getBehavior() instanceof Role role && role.airborne;
    }

    private static boolean free(Mascot pet) {
        return pet.getBehavior() instanceof UserBehavior normal && !normal.climbingPlatform() && !pet.isPaused()
                && !pet.isDragging() && !pet.isHotspotClicked() && !pet.isSplitting();
    }

    private static int scaled(double points) {
        return (int) Math.round(points * Manager.scale());
    }

    private static boolean fits(FloorSpan floor, boolean toss) {
        // Keep room for both silhouettes, and for a visible arc when tossing.
        return floor != null && floor.right() - floor.left() >= 2 * scaled(2 * REACH)
                && floor.headroom() >= scaled(toss ? BODY + 68 : BODY);
    }

    private static Mascot partner(Mascot actor, FloorSpan stage, boolean toss) {
        if (actor.getManager() == null || !free(actor)) return null;
        if (!fits(stage, toss)) return null;
        Mascot nearest = null;
        int distance = Integer.MAX_VALUE;
        for (var other : actor.getManager().members()) {
            if (other == actor || !free(other) || PetMenu.isOpenFor(other)
                    || !stage.equals(FloorSpan.at(other))) continue;
            int gap = Math.abs(other.getAnchor().x - actor.getAnchor().x);
            if (gap < distance) {
                nearest = other;
                distance = gap;
            }
        }
        return nearest;
    }

    static boolean available(Mascot actor, boolean toss) {
        return actor != null && partner(actor, FloorSpan.at(actor), toss) != null;
    }

    static boolean play(Mascot actor, boolean toss) {
        if (actor == null) return false;
        var floor = FloorSpan.at(actor);
        Mascot other = partner(actor, floor, toss);
        if (other == null) return false;
        var pair = new CompanionActions(actor, other, floor, toss);
        try {
            actor.setBehavior(pair.lead);
            other.setBehavior(pair.guest);
            return true;
        } catch (CantBeAliveException error) {
            log.log(Level.WARNING, "Cannot start companion action", error);
            return false;
        }
    }

    private final Role lead, guest;
    private final FloorSpan stage;
    private final boolean toss;
    private final int center, direction, approachOffset;
    private int stride, time;
    private boolean together, finished;

    private CompanionActions(Mascot actor, Mascot partner, FloorSpan floor, boolean toss) {
        lead = new Role(actor, toss ? "IHurlYou" : "IHugYou");
        guest = new Role(partner, toss ? "IAmHurled" : "IAmHugged");
        this.toss = toss;
        stage = floor;
        center = (actor.getAnchor().x + partner.getAnchor().x) / 2;
        direction = actor.getAnchor().x <= partner.getAnchor().x ? 1 : -1;
        var characters = Main.getInstance().getCharacters();
        approachOffset = Math.max(characters.byImageSet(actor.getImageSet()).hugApproachOffset(),
                characters.byImageSet(partner.getImageSet()).hugApproachOffset());
    }

    private final class Role implements Behavior {
        final Mascot pet;
        final Behavior previous;
        final String name;
        boolean airborne;

        Role(Mascot pet, String name) {
            this.pet = pet;
            this.previous = pet.getBehavior();
            this.name = name;
        }

        @Override public void init(Mascot pet) {
            pet.getHotspots().clear();
        }

        @Override public boolean isHidden() { return true; }
        @Override public String toString() { return "Behavior(" + name + ")"; }
        @Override public void mousePressed(MouseEvent event) throws CantBeAliveException { previous.mousePressed(event); }
        @Override public void mouseReleased(MouseEvent event) throws CantBeAliveException { previous.mouseReleased(event); }

        @Override public void next() throws CantBeAliveException {
            Role other = this == lead ? guest : lead;
            if (other.pet.getManager() != pet.getManager() || other.pet.getBehavior() != other
                    || other.pet.isDragging()) finished = true;
            if (!finished && (PetMenu.isOpenFor(other.pet) || other.pet.isPaused())) return;
            // Manager ticks each mascot once before presenting either window.
            if (!finished && this == lead) advance();
            if (finished) {
                var config = Main.getInstance().getConfiguration(pet.getImageSet());
                try {
                    if (pet.getEnvironment().getFloor().isOn(pet.getAnchor())) {
                        var stand = config.buildAction("Stand", Map.of("Duration", "10"));
                        pet.setBehavior(new UserBehavior("StandUp", stand, config, true));
                    } else {
                        pet.setBehavior(config.buildBehavior("Fall"));
                    }
                } catch (ActionInstantiationException | BehaviorInstantiationException error) {
                    throw new CantBeAliveException("Cannot leave companion action", error);
                }
            }
        }

        void pose(int x, int lift, String frame) {
            poseImage(x, lift, "/" + pet.getImageSet() + "/" + frame + ".png");
        }

        void poseImage(int x, int lift, String key) {
            airborne = lift > 0;
            pet.setLookRight((this == lead) == (direction > 0));
            pet.setAnchor(new Point(x, stage.y() - lift));
            pet.setImage(ImagePairs.getImage(key, pet.isLookRight()));
        }

        boolean approach(int target) {
            int dx = target - pet.getAnchor().x;
            // Preserve the fractional run stride at 20–80%, including after a resize.
            int step = scaled(8 * (stride + 1)) - scaled(8 * stride);
            if (Math.abs(dx) <= step) {
                pose(target, 0, "shime15");
                return true;
            }
            var dash = Main.getInstance().getConfiguration(pet.getImageSet()).motionPose("Dash", stride);
            poseImage(pet.getAnchor().x + Integer.signum(dx) * step, 0, dash.getImageName());
            return false;
        }
    }

    private void advance() {
        if (!stage.equals(FloorSpan.at(lead.pet)) || !fits(stage, toss)) {
            finished = true;
            return;
        }
        int margin = scaled(2 * REACH);
        int mid = Math.max(stage.left() + margin, Math.min(center, stage.right() - margin));
        if (!together) {
            int offset = direction * scaled(REACH);
            boolean a = lead.approach(mid - offset);
            boolean b = guest.approach(mid + offset);
            together = a && b;
            stride++;
            return;
        }

        // Reach out, lean in, then either release or launch the guest in an arc.
        if (time < WINDUP || !toss) {
            int end = 2 * WINDUP + HUG_HOLD;
            double squeeze = Math.min(1, Math.min(time, end - time) / (double) WINDUP);
            // Respect the wider reach of either partner before switching to the embrace.
            int offset = direction * scaled(squeeze < 1 ? REACH - (REACH - approachOffset) * squeeze : 35);
            if (squeeze == 1) mid += scaled(2 * Math.sin((time - WINDUP) * 2 * Math.PI / HUG_HOLD));
            String pose = squeeze < 0.5 ? "shime15" : squeeze < 1 ? "shime16" : "shime37";
            lead.pose(mid - offset, 0, pose);
            guest.pose(mid + offset, 0, pose);
            finished = time == end;
        } else {
            double flight = Math.min(1, (time - WINDUP) / (double) FLIGHT);
            int height = Math.min(scaled(180), stage.headroom() - scaled(BODY));
            int lift = (int) Math.round(height * 4 * flight * (1 - flight));
            // The window-carry poses have a transparent cutout for the window corner.
            lead.pose(mid - direction * scaled(approachOffset + (REACH - approachOffset) * Math.min(1, flight * 3)), 0,
                    flight < 0.3 ? "toss" : "shime15");
            guest.pose(mid + direction * scaled(approachOffset + (REACH - approachOffset) * flight), lift,
                    flight < 0.35 ? "shime16" : flight < 0.65 ? "shime37" : flight < 1 ? "shime15" : "shime11");
            finished = time == WINDUP + FLIGHT + LANDING;
        }
        time++;
    }
}
