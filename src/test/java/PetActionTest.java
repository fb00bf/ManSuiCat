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

    private static void walkingAndFalling() throws Exception {
        var config = Main.getInstance().getConfiguration(pet.getImageSet());
        place(800, 1080, false);
        var walk = config.buildAction("Walk", Map.of("TargetX", "550"));
        pet.setBehavior(new UserBehavior("Test", walk, config, true));
        int ticks = 6;
        for (var name : new String[]{"shime1a", "shime2", "shime1a", "shime3"}) {
            hold(name, ticks);
        }
        check(Math.abs(800 - pet.getAnchor().x - ticks * 8 * Manager.scale()) < 1, "Wrong walking stride");

        place(300, 220, true);
        pet.setBehavior(config.buildBehavior("Fall"));
        hold("shime4", 27);
        check(pet.getAnchor().x == 300 && pet.getAnchor().y > 220, "Incorrect free fall");
        for (int i = 0; i < 300 && pet.getAnchor().y < 1169; i++) step(1);
        check(pet.getAnchor().y == 1169, "Fall did not reach floor");
        pose("shime4");
        hold("shime18", 3);
        hold("shime19", 4);
        place(300, 500, false);
        var thrown = config.buildAction("Falling", Map.of("InitialVY", "-20"));
        pet.setBehavior(new UserBehavior("Test", thrown, config, true));
        hold("shime4", 6);
        check(pet.getAnchor().y < 500, "Throw lost its upward velocity");
    }

    private static void checkPianpianScale() {
        var lin = Main.getInstance().getCharacters().byImageSet("LinPianpian");
        // A pose without an override still scales about its own anchor, including new frames.
        var seat = lin.frameScale("shime31.png", 64, 109);
        var drag = lin.frameScale("shime5.png", 64, 128);
        check(seat.factor() < 1 && seat.pivotX() == 64 && seat.pivotY() == 109,
                "Dangling pose lost character scale or seat pivot");
        check(Math.abs(drag.factor() - seat.factor() * 0.940) < 1e-9 && drag.pivotY() == 8,
                "Drag correction lost character scale or grip pivot");
        // Only compare grounded poses. The bow, jump and crouch have different silhouettes.
        for (boolean right : new boolean[]{false, true}) {
            var stand = ImagePairs.getImage("/LinPianpian/shime1.png", right);
            var linPad = stand.getPadding();
            var manPad = ImagePairs.getImage("/Neuron/shime1.png", right).getPadding();
            int widthDifference = Math.abs(linPad.left() + linPad.right() - manPad.left() - manPad.right());
            check(widthDifference <= 2 * Manager.scale() + 1, "Standing widths differ too much");
            for (String name : new String[]{"shime1a", "shime2", "dance01", "dance18", "toss"}) {
                var frame = ImagePairs.getImage("/LinPianpian/" + name + ".png", right);
                check(frame.getCenter().equals(stand.getCenter()) && frame.getSize().equals(stand.getSize()),
                        "Changed canvas or anchor for " + name);
                check(frame.getPadding().bottom() == 0, "Lost ground contact for " + name);
                check(Math.abs(frame.heightAboveLedge() - stand.heightAboveLedge()) <= 4 * Manager.scale() + 1,
                        "Unexpected height change from standing to " + name);
            }
            var fall = ImagePairs.getImage("/LinPianpian/shime4.png", right);
            int height = fall.heightAboveLedge() - fall.getPadding().bottom();
            check(height >= stand.heightAboveLedge() * 0.85 - 1 && height < stand.heightAboveLedge(),
                    "Falling pose lost its proportions");
        }
    }

    private static void dance() {
        var action = pet.getBehavior();
        var origin = new Point(pet.getAnchor());
        hold("shime1", 5);
        var standing = pet.getBounds();
        int frame = 1;
        for (int ticks : new int[]{7, 5, 5, 4, 3, 3, 3, 3, 3, 4, 6, 4, 3, 5, 3, 5, 8, 6}) {
            hold("dance" + (frame < 10 ? "0" : "") + frame, ticks);
            check(pet.getAnchor().equals(origin) && pet.getBounds().equals(standing),
                    "Dance moved off its mark at frame " + frame);
            frame++;
        }
        hold("shime1", 7);
        check(pet.getAnchor().equals(origin) && pet.getBounds().equals(standing), "Dance changed the standing pose");
        step(1);
        check(pet.getBehavior() != action, "Dance did not finish");
    }

    private static void flowers(boolean right) {
        var action = pet.getBehavior();
        var origin = new Point(pet.getAnchor());
        var stand = ImagePairs.getImage("/Qionghua/shime1.png", right);
        // Opening stance, twenty painted frames, and the return to standing.
        int[] durations = {4, 5, 4, 5, 4, 5, 5, 6, 5, 5, 6, 6, 5, 5, 6, 6, 6, 7, 5, 5, 5, 6};
        int tick = 0;
        for (int frame = 0; frame < durations.length; frame++) {
            String name = frame == 0 || frame == durations.length - 1 ? "shime1"
                    : "flower" + (frame < 10 ? "0" : "") + frame;
            for (int i = 0; i < durations[frame]; i++) {
                step(1);
                tick++;
                pose(name);
                check(pet.getBehavior() == action && pet.isLookRight() == right,
                        "Flower sequence ended early or turned at tick " + tick);
                var image = pet.getImage();
                check(pet.getAnchor().equals(origin) && image.getCenter().equals(stand.getCenter())
                                && image.getSize().equals(stand.getSize()) && image.getPadding().bottom() == 0,
                        "Flower sequence moved or lost ground contact at tick " + tick);
            }
        }
        check(tick == 116 && tick * Manager.TICK_INTERVAL == 4640, "Wrong flower sequence duration");
        step(1);
        check(pet.getBehavior() != action, "Flower sequence did not finish");
    }

    private static void floor() {
        place(700, 1080, true);
        options(EnumSet.range(EXCLUSIVE, JUMP));
        play(EXCLUSIVE);
        if ("LinPianpian".equals(pet.getImageSet())) {
            dance();
            place(700, 1080, false);
            play(EXCLUSIVE);
            dance();
        } else if ("Qionghua".equals(pet.getImageSet())) {
            flowers(true);
            place(700, 1080, false);
            play(EXCLUSIVE);
            flowers(false);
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
        int ticks = 5;
        for (int i = 1; i <= 4; i++) hold("run" + i, ticks);
        check(pet.getAnchor().x == 700 + Math.round(24 * ticks * Manager.scale()), "No running stride");
        int start = pet.getAnchor().x;
        play(CRAWL);
        hold("shime20", 28);
        check(pet.getAnchor().x == start, "Crawl moved before the first stride");
        hold("shime20", 4);
        hold("shime21", 8);
        check(pet.getAnchor().x == start + Math.round(20 * Manager.scale()), "Wrong crawl speed");
        play(JUMP);
        step(1);
        pose("shime22");
        check(pet.getAnchor().y < 1080, "Jump did not leave floor");
        options(EnumSet.noneOf(PetAction.class));
        for (int i = 0; i < 60 && pet.getAnchor().y < 1080; i++) step(1);
        check(pet.getAnchor().y == 1080, "Jump did not land");
        step(1);
        pose("shime18");
        options(EnumSet.range(EXCLUSIVE, JUMP));
    }

    private static void climbing() throws Exception {
        var config = Main.getInstance().getConfiguration(pet.getImageSet());
        for (int edge : new int[]{0, 1800}) {
            // Start the automatic climb at a floor corner, then resume midway by menu.
            place(edge, 1169, edge > 0);
            pet.setBehavior(config.buildBehavior("ClimbAlongWall"));
            hold("shime14", 16);
            check(pet.getAnchor().equals(new Point(edge, 1169)), "Climbed before the first stride");
            for (var frame : new String[]{"shime14", "shime12", "shime13"}) {
                hold(frame, 4);
                var bounds = pet.getBounds();
                var padding = pet.getImage().getPadding();
                int grip = edge == 0 ? bounds.x + padding.left() : bounds.x + bounds.width - padding.right();
                check(grip == edge, "Lost wall contact on " + frame);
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
        place(0, 500, false);
        var down = config.buildAction("ClimbWall", Map.of("TargetY", "800"));
        pet.setBehavior(new UserBehavior("Test", down, config, true));
        hold("shime14", 20);
        hold("shime12", 4);
        hold("shime13", 4);
        check(Math.abs(pet.getAnchor().y - 500 - 24 * Manager.scale()) < 1, "Wrong descent");
        place(500, 39, true);
        options(EnumSet.of(CRAWL));
        play(CRAWL);
        ceiling("shime25", 20);
        ceiling("shime23", 4);
        ceiling("shime24", 24);
        ceiling("shime23", 4);
        ceiling("shime25", 4);
        check(pet.getAnchor().y == 39 && Math.abs(pet.getAnchor().x - 500 - 36 * Manager.scale()) < 1, "Screen ceiling");
    }

    private static void ceiling(String frame, int ticks) {
        hold(frame, ticks);
        check(pet.getBounds().y + pet.getImage().getPadding().top() == 39, "Lost ceiling contact on " + frame);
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
        check(pet.getBehavior() != drop, "Wrong landing behavior after " + behavior);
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
        // Just enough headroom for the seated mouse-watching pose of this character.
        int seat = 39 + ImagePairs.getImage("/" + pet.getImageSet() + "/shime26.png", false).heightAboveLedge();
        window(seat);
        place(600, seat, false);
        options(EnumSet.of(SIT, DANGLE, WATCH, CRAWL));
        play(DANGLE);
        step(8);
        pose("shime31");
        check(pet.getEnvironment().windowPoseFits(), "Dangling pose measured from the feet");
        play(SIT);
        step(2);
        pose("shime11");
        check(pet.getBounds().getMaxY() == seat, "Low ledge sit");
        // The gap must fit the tallest pose, including intermediate frames.
        int low = 0;
        for (var name : new String[]{"shime20", "shime21"}) {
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
                if ("LinPianpian".equals(imageSet)) checkPianpianScale();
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
        exercise("Qionghua");
    }
}
