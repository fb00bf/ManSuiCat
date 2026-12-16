package com.group_finity.mascot;

import com.group_finity.mascot.environment.LayoutFixture;
import com.group_finity.mascot.image.ImagePairs;
import java.awt.Point;
import java.awt.Rectangle;

/** Exercise independent pursuit with real pack poses and a simulated desktop cursor. */
public final class FollowMouseTest {
    private static final class Group extends Manager {
        Mascot last;
        @Override public boolean add(Mascot pet) {
            if (!super.add(pet)) return false;
            last = pet;
            return true;
        }
    }

    private static void check(boolean condition, String detail) {
        if (!condition) throw new AssertionError(detail);
    }

    private static void advance(int ticks, Mascot... pets) {
        for (int i = 0; i < ticks; i++) {
            for (var pet : pets) pet.tick();
        }
    }

    public static void main(String[] args) throws Exception {
        Group group = new Group();
        try {
            var app = Main.getInstance();
            app.getProperties().setProperty("MascotLimit", "10");
            check(app.loadConfiguration("Neuron"), "Pack setup");
            var config = app.getConfiguration("Neuron");
            var a = new Mascot("Neuron");
            var b = new Mascot("Neuron");
            var c = new Mascot("Neuron");
            var env = NativeFactory.getInstance().getEnvironment();
            LayoutFixture.set(env, new Rectangle(500, 1080, 800, 89));
            for (var pet : new Mascot[]{a,b,c}) {
                check(group.add(pet) && !pet.isFollowingMouse(), "Initial state");
                pet.setAnchor(new Point(600, 1080));
                pet.setBehavior(config.buildBehavior("StandUp"));
            }
            env.getCursor().set(new Point(1000, 100));
            a.setFollowingMouse(true);
            b.setFollowingMouse(true);
            advance(130, a, b, c);
            check(a.getAnchor().x > 900 && a.getAnchor().x < 960 && b.getAnchor().x > 1040,
                    "Two followers should flank the cursor");
            check(!c.isFollowingMouse() && c.getAnchor().x == 600, "Unselected pet moved");
            Point stop = new Point(a.getAnchor());
            env.getCursor().set(new Point(1003, 110));
            advance(12, a, b);
            check(a.getAnchor().equals(stop), "Cursor jitter");
            env.getCursor().set(new Point(stop.x, stop.y - 32));
            advance(15, a);
            check(a.getAnchor().equals(stop), "Cannot click a fleeing follower");
            env.getCursor().set(new Point(22, 200));
            advance(280, a, b);
            check(a.getAnchor().x < 100 && b.getAnchor().x - a.getAnchor().x > 80,
                    "Overlapping followers near screen edge");
            b.setFollowingMouse(false);
            env.getCursor().set(new Point(720, 650));
            advance(2, a, b);
            check(!b.isFollowingMouse() && !b.getBehavior().toString().equals("Behavior(FollowMouse)"),
                    "Turning off one pet did not restore natural behavior");
            // From the left screen edge the route includes the complete 89-point Dock climb.
            advance(380, a);
            check(a.isFollowingMouse() && Math.abs(a.getAnchor().x - 656) <= 5,
                    "Lost pursuit after cursor moved at " + a.getAnchor() + " " + a.getBehavior());
            check(group.split(a), "Cannot split while following");
            advance(41, a);
            check(group.last != c && !group.last.isFollowingMouse() && a.isFollowingMouse(), "Child inherited pursuit");
            LayoutFixture.set(env, new Rectangle(500, 1080, 800, 89));
            a.setAnchor(new Point(350, 1169));
            a.setBehavior(config.buildBehavior("StandUp"));
            env.getCursor().set(new Point(900, 600));
            advance(350, a);
            check(a.getAnchor().y == 1080 && a.getAnchor().x > 800, "Could not follow over Dock");
            env.getCursor().set(new Point(280, 600));
            advance(240, a);
            check(a.getAnchor().y == 1169 && a.getAnchor().x < 260, "Could not follow off Dock");
            group.disposeAll();
            check(app.loadConfiguration("LinPianpian"), "Lin Pianpian setup");
            var mansui = new Mascot("Neuron");
            var lin = new Mascot("LinPianpian");
            env.getCursor().set(new Point(1000, 100));
            for (var pet : new Mascot[]{mansui, lin}) {
                group.add(pet);
                pet.setAnchor(new Point(600, 1080));
                pet.setBehavior(app.getConfiguration(pet.getImageSet()).buildBehavior("StandUp"));
                pet.setFollowingMouse(true);
            }
            advance(130, mansui, lin);
            check(mansui.getAnchor().x < 960 && lin.getAnchor().x > 1040, "Mixed followers shared a parking spot");
            for (var pet : group.members()) {
                check(pet.getImage() != null && pet.getImage() == ImagePairs.getImage(
                        "/" + pet.getImageSet() + "/shime26.png", pet.isLookRight()), "Follower displayed the wrong character");
            }
            mansui.setFollowingMouse(false);
            advance(130, lin);
            check(!mansui.isFollowingMouse() && lin.isFollowingMouse() && Math.abs(lin.getAnchor().x - 936) <= 5,
                    "Remaining follower did not move into the free position");
            System.out.println("Independent and mixed pursuit, cursor jitter, split defaults and Dock traversal passed");
        } finally {
            group.disposeAll();
        }
    }
}
