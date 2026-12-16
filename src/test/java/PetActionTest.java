package com.group_finity.mascot;

import com.group_finity.mascot.behavior.UserBehavior;
import com.group_finity.mascot.environment.LayoutFixture;
import com.group_finity.mascot.image.ImagePairs;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.EnumSet;
import java.util.Map;
import static com.group_finity.mascot.PetAction.*;

/** Exercise menu commands with the actual pack, including in-between animation frames. */
public final class PetActionTest {
    private static final Manager group = new Manager();
    private static Mascot pet;

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(pet.getImageSet() + ": " + message + " at "
                + pet.getAnchor() + " " + pet.getBehavior() + " " + group.getScalePercent() + "%");
    }

    private static void place(int x, int y, boolean right) {
        pet.setAnchor(new Point(x, y));
        pet.setLookRight(right);
    }

    private static void options(EnumSet<PetAction> expected) {
        var actual = group.availableActions(pet);
        check(actual.equals(expected), "Expected " + expected + " got " + actual);
    }

    private static void play(PetAction cmd) {
        pet.setFollowingMouse(true);
        check(group.play(pet, cmd) && !pet.isFollowingMouse(), "Cannot start " + cmd);
    }

    private static void step(int ticks) {
        for (int i = 0; i < ticks; i++) pet.tick();
    }

    private static void pose(String name) {
        String key = "/" + pet.getImageSet() + "/" + name + ".png";
        check(pet.getImage() != null && pet.getImage() == ImagePairs.getImage(key, pet.isLookRight()), "Expected " + key);
    }

    private static void hold(String name, int ticks) {
        for (int i = 0; i < ticks; i++) {
            step(1);
            pose(name);
        }
    }

    private static boolean lin() {
        return "LinPianpian".equals(pet.getImageSet());
    }

    private static void walkingAndFalling() throws Exception {
        var config = Main.getInstance().getConfiguration(pet.getImageSet());
        place(800, 1080, false);
        var walk = config.buildAction("Walk", Map.of("TargetX", "550"));
        pet.setBehavior(new UserBehavior("Test", walk, config, true));
        int ticks = lin() ? 4 : 6;
        for (var name : new String[]{"shime1a", "shime2", lin() ? "walk3" : "shime1a", "shime3"}) {
            hold(name, ticks);
        }
        check(Math.abs(800 - pet.getAnchor().x - ticks * 8 * Manager.scale()) < 1, "Wrong walking stride");

        place(300, 220, true);
        pet.setBehavior(config.buildBehavior("Fall"));
        hold(lin() ? "fall2" : "shime4", 3);
        for (int loop = 0; loop < 2; loop++) {
            if (lin()) {
                for (var frame : new String[]{"fall3", "fall2", "fall4", "fall3"}) hold(frame, 3);
            } else {
                hold("shime4", 12);
            }
        }
        check(pet.getAnchor().x == 300 && pet.getAnchor().y > 220, "Incorrect free fall");
        for (int i = 0; i < 300 && pet.getAnchor().y < 1169; i++) step(1);
        check(pet.getAnchor().y == 1169, "Fall did not reach floor");
        if (lin()) {
            hold("land1", 3);
            hold("land2", 3);
            hold("shime1", 2);
            place(300, 500, false);
            var thrown = config.buildAction("Falling", Map.of("InitialVY", "-20"));
            pet.setBehavior(new UserBehavior("Test", thrown, config, true));
            hold("fall2", 3);
            hold("fall3", 3);
            check(pet.getAnchor().y < 500, "Throw lost its upward velocity");
        } else {
            hold("shime18", 3);
            hold("shime19", 4);
        }
    }

    private static void dance() {
        var action = pet.getBehavior();
        var origin = new Point(pet.getAnchor());
        hold("shime1", 5);
        int frame = 1;
        for (int ticks : new int[]{6, 5, 5, 5, 4, 4, 4, 4, 4, 5, 8, 9}) {
            hold("dance" + (frame < 10 ? "0" : "") + frame, ticks);
            check(pet.getAnchor().equals(origin), "Dance moved off its mark");
            frame++;
        }
        hold("shime1", 7);
        step(1);
        check(pet.getBehavior() != action, "Dance did not finish");
    }

    private static void floor() {
        place(700, 1080, true);
        options(EnumSet.range(EXCLUSIVE, JUMP));
        play(EXCLUSIVE);
        if (lin()) {
            dance();
        } else {
            step(55);
            pose("shime29a");
        }
        play(CAT);
        var interaction = pet.getBehavior();
        int frame = 38;
        for (int ticks : new int[]{14, 16, 18, 16}) {
            hold("shime" + frame++, ticks);
            check(group.getCount() == 1 && pet.getAnchor().equals(new Point(700, 1080)),
                    "Cat interaction created a pet or launched the parent");
        }
        step(1);
        check(pet.getBehavior() != interaction && group.getCount() == 1, "Cat animation did not finish cleanly");
        play(SIT);
        step(2);
        pose("shime11");
        play(DANGLE);
        step(8);
        pose("shime31");
        step(20);
        pose("shime33");
        var cursor = pet.getEnvironment().getCursor();
        cursor.set(new Point(500, 200));
        play(WATCH);
        step(1);
        check(!pet.isLookRight(), "Not facing cursor");
        pose("shime26");
        cursor.set(new Point(1200, 900));
        step(28);
        check(pet.isLookRight(), "Did not turn");
        pose("shime11");
        play(RUN);
        int ticks = lin() ? 3 : 5;
        for (int i = 1; i <= 4; i++) hold("run" + i, ticks);
        check(pet.getAnchor().x == 700 + Math.round(24 * ticks * Manager.scale()), "No running stride");
        int start = pet.getAnchor().x;
        play(CRAWL);
        if (lin()) {
            for (var name : new String[]{"shime20", "crawl2", "shime21", "crawl4"}) hold(name, 5);
            check(pet.getAnchor().x == start + Math.round(20 * Manager.scale()), "Wrong crawl speed");
        } else {
            step(40);
            pose("shime21");
        }
        check(pet.getAnchor().x > start, "Did not crawl");
        play(JUMP);
        step(1);
        pose("shime22");
        check(pet.getAnchor().y < 1080, "Jump did not leave floor");
        options(EnumSet.noneOf(PetAction.class));
        for (int i = 0; i < 60 && pet.getAnchor().y < 1080; i++) step(1);
        check(pet.getAnchor().y == 1080, "Jump did not land");
        step(1);
        pose(lin() ? "land1" : "shime18");
        options(EnumSet.range(EXCLUSIVE, JUMP));
    }

    private static void climbing() throws Exception {
        var config = Main.getInstance().getConfiguration(pet.getImageSet());
        for (int edge : new int[]{0, 1800}) {
            // Start the automatic climb at a floor corner, then resume midway by menu.
            place(edge, 1169, edge > 0);
            pet.setBehavior(config.buildBehavior("ClimbAlongWall"));
            if (lin()) {
                hold("cat-in1", 4);
                hold("cat-in2", 4);
                check(pet.getAnchor().equals(new Point(edge, 1169)), "Climbed before changing pose");
                for (var frame : new String[]{"shime14", "shime12", "shime13", "climb4"}) {
                    hold(frame, 5);
                    var bounds = pet.getBounds();
                    var padding = pet.getImage().getPadding();
                    int grip = edge == 0 ? bounds.x + padding.left() : bounds.x + bounds.width - padding.right();
                    check(grip == edge, "Lost wall contact on " + frame);
                }
            } else {
                hold("shime14", 20);
                hold("shime12", 4);
                hold("shime13", 4);
            }
            check(pet.getAnchor().x == edge && pet.getAnchor().y < 1169, "No lift from floor corner");
            place(edge, 600, edge > 0);
            options(EnumSet.of(CRAWL));
            var previous = pet.getBehavior();
            pet.setFollowingMouse(true);
            check(!group.play(pet, SIT) && !group.play(pet, EXCLUSIVE) && !group.play(pet, CAT)
                    && previous == pet.getBehavior() && pet.isFollowingMouse(), "Disabled action changed state");
            play(CRAWL);
            hold("shime14", 1);
            step(54);
            check(pet.getAnchor().x == edge && pet.getAnchor().y < 600, "Screen wall");
            place(edge, 39 + pet.getEnvironment().bodyHeight() + 5, edge > 0);
            play(CRAWL);
            for (int i = 0; i < 180 && pet.getAnchor().y != 39; i++) step(1);
            check(pet.getAnchor().y == 39 && pet.getBounds().y + pet.getImage().getPadding().top() == 39,
                    "Did not turn onto the ceiling");
            step(55);
            check(pet.getAnchor().x != edge && pet.getAnchor().y == 39, "Stuck at upper corner");
        }
        if (lin()) {
            place(0, 500, false);
            var down = config.buildAction("ClimbWall", Map.of("TargetY", "800"));
            pet.setBehavior(new UserBehavior("Test", down, config, true));
            for (var frame : new String[]{"shime14", "climb4", "shime13", "shime12"}) hold(frame, 5);
            check(pet.getAnchor().y == 500 + Math.round(20 * Manager.scale()), "Wrong descent");
        }
        place(500, 39, true);
        options(EnumSet.of(CRAWL));
        play(CRAWL);
        if (lin()) {
            for (var frame : new String[]{"shime25", "shime23", "shime24", "shime23"}) {
                hold(frame, 5);
                check(pet.getBounds().y + pet.getImage().getPadding().top() == 39, "Lost ceiling contact on " + frame);
            }
        } else {
            step(55);
        }
        check(pet.getAnchor().y == 39 && pet.getAnchor().x > 500, "Screen ceiling");
    }

    private static void window(int top) {
        var w = pet.getEnvironment().getActiveIE();
        var r = new Rectangle(300, top, 1000, 800 - top);
        w.setVisible(true);
        w.set(r);
        w.set(r);
    }

    private static void seating(int x, int y, boolean screenBottom) throws Exception {
        var config = Main.getInstance().getConfiguration(pet.getImageSet());
        for (boolean right : new boolean[]{false, true}) {
            place(x, y, right);
            play(SIT);
            step(1);
            pose("shime11");
            check(pet.getBounds().getMaxY() == y, "Normal sitting position");
            int head = pet.getBounds().y + pet.getImage().getPadding().top();
            // The automatic sequence begins on frame 30. The menu skips straight to the swing.
            pet.setBehavior(config.buildBehavior("SitWhileDanglingLegs"));
            for (int tick = 0; tick <= 40; tick++) {
                if (tick == 1) play(DANGLE);
                step(1);
                if (tick == 0) pose("shime30");
                if (tick == 1) pose("shime32");
                var bounds = pet.getBounds();
                var image = pet.getImage();
                check(pet.getAnchor().equals(new Point(x, y)) && pet.isLookRight() == right, "Seat moved");
                if (screenBottom) {
                    check(bounds.getMaxY() - image.getPadding().bottom() == y, "Feet clipped or floating");
                } else {
                    check(bounds.y + image.getCenter().y == y && bounds.getMaxY() - image.getPadding().bottom() > y,
                            "Legs did not hang over the ledge");
                    check(Math.abs(bounds.y + image.getPadding().top() - head) <= 4, "Raised sitting pose");
                }
            }
        }
    }

    private static void walkOffEdge(int edge, int top, String behavior) throws Exception {
        place(edge + 8, top, false);
        var config = Main.getInstance().getConfiguration(pet.getImageSet());
        var walk = config.buildAction("Walk", Map.of("TargetX", Integer.toString(edge - 100)));
        pet.setBehavior(new UserBehavior("Test", walk, config, true));
        step(5);
        var drop = pet.getBehavior();
        check(drop.toString().equals("Behavior(" + behavior + ")"), "Did not leave ledge");
        for (int i = 0; i < 80 && pet.getAnchor().y < 1169; i++) step(1);
        check(pet.getAnchor().y == 1169 && pet.getAnchor().x < edge - 20, "Did not drop clear of ledge");
        check((pet.getBehavior() == drop) == lin(), "Wrong landing behavior after " + behavior);
        if (lin()) {
            hold("land1", 3);
            hold("land2", 3);
            hold("shime1", 2);
        }
    }

    private static void ledges() throws Exception {
        window(300);
        place(650, 1080, true);
        play(JUMP);
        for (int i = 0; i < 20 && pet.getAnchor().y > 800; i++) step(1);
        check(pet.getAnchor().y == 800, "Did not catch window");
        int start = pet.getAnchor().x;
        options(EnumSet.of(CRAWL));
        play(CRAWL);
        step(55);
        check(pet.getAnchor().x != start && pet.getAnchor().y == 800, "Window underside");
        for (int edge : new int[]{300, 1300}) {
            place(edge, 310, edge == 300);
            options(EnumSet.of(CRAWL));
            play(CRAWL);
            for (int i = 0; i < 55 && pet.getAnchor().x == edge; i++) step(1);
            check(pet.getAnchor().y == 300 && pet.getAnchor().x > 300 && pet.getAnchor().x < 1300, "Window corner");
        }
        place(600, 300, true);
        options(EnumSet.range(EXCLUSIVE, JUMP));
        play(JUMP);
        step(1);
        for (int i = 0; i < 50 && pet.getAnchor().y < 300; i++) step(1);
        check(pet.getAnchor().y == 300, "Window jump did not return to ledge");
        walkOffEdge(300, 300, "WindowDrop");
        window(148);
        place(600, 148, false);
        options(EnumSet.of(SIT, DANGLE, WATCH, CRAWL));
        play(DANGLE);
        step(8);
        pose("shime31");
        check(pet.getEnvironment().windowPoseFits(), "Dangling pose measured from the feet");
        play(SIT);
        step(2);
        pose("shime11");
        check(pet.getBounds().getMaxY() == 148, "Low ledge sit");
        // The gap must fit the tallest pose, including intermediate frames.
        int low = 0;
        var poses = lin() ? new String[]{"shime20", "crawl2", "shime21", "crawl4"} : new String[]{"shime20", "shime21"};
        for (var name : poses) {
            var image = ImagePairs.getImage("/" + pet.getImageSet() + "/" + name + ".png", true);
            low = Math.max(low, 39 + image.heightAboveLedge());
        }
        window(low);
        place(600, low, true);
        options(EnumSet.of(CRAWL));
        play(CRAWL);
        for (int i = 0; i < 42; i++) {
            step(1);
            check(pet.getEnvironment().windowPoseFits(), "Crawling pose clipped the screen");
        }
        check(pet.getAnchor().x > 600 && pet.getBounds().getMaxY() == low, "Low ledge crawl");
        window(low - 1);
        place(600, low - 1, true);
        check(!pet.getEnvironment().canStandAboveWindow(600), "Accepted a gap shorter than a crawl pose");
        options(EnumSet.noneOf(PetAction.class));
        pet.getEnvironment().getActiveIE().setVisible(false);
    }

    private static void dock() throws Exception {
        var config = Main.getInstance().getConfiguration(pet.getImageSet());
        place(470, 1169, true);
        pet.setBehavior(new UserBehavior("Test", config.buildAction("Walk", Map.of("TargetX", "700")), config, true));
        step(10);
        options(EnumSet.of(CRAWL));
        play(CRAWL);
        step(60);
        check(pet.getAnchor().x == 500 && pet.getAnchor().y < 1169, "Dock climb lost");
        options(EnumSet.of(CRAWL));
        for (int i = 0; i < 250 && pet.getAnchor().y > 1080; i++) step(1);
        check(pet.getAnchor().y == 1080, "Dock top not reached");
        options(EnumSet.range(EXCLUSIVE, JUMP));
        walkOffEdge(500, 1080, "PlatformDrop");
    }

    private static void exercise(String imageSet) throws Exception {
        if (!Main.getInstance().loadConfiguration(imageSet)) throw new AssertionError("Cannot load " + imageSet);
        pet = new Mascot(imageSet);
        group.add(pet);
        try {
            LayoutFixture.set(NativeFactory.getInstance().getEnvironment(), new Rectangle(500, 1080, 800, 89));
            for (int scale : Manager.SCALE_PERCENTAGES) {
                group.setScalePercent(scale);
                floor();
                walkingAndFalling();
                climbing();
                seating(250, 1169, true);
                seating(700, 1080, false);
                window(300);
                seating(700, 300, false);
                pet.getEnvironment().getActiveIE().setVisible(false);
            }
            group.setScalePercent(100);
            ledges();
            dock();
            pet.setPaused(true);
            options(EnumSet.noneOf(PetAction.class));
            pet.setPaused(false);
            pet.setDragging(true);
            options(EnumSet.noneOf(PetAction.class));
            System.out.println(imageSet + " exclusive action, shared commands and climbing passed at six scales");
        } finally {
            group.disposeAll();
        }
    }

    public static void main(String[] args) throws Exception {
        Main.getInstance().getProperties().setProperty("Breeding", "true");
        exercise("Neuron");
        exercise("LinPianpian");
    }
}
