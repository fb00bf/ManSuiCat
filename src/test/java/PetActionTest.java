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
        if (!condition) throw new AssertionError(message + " at " + pet.getAnchor() + " " + pet.getBehavior()
                + " " + group.getScalePercent() + "%");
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
        check(pet.getImage() != null && pet.getImage() == ImagePairs.getImage("/Neuron/" + name + ".png", pet.isLookRight()),
                "Expected " + name);
    }

    private static void floor() {
        place(700, 1080, true);
        options(EnumSet.range(HEART, JUMP));
        play(HEART);
        step(55);
        pose("shime29a");
        play(CAT);
        var interaction = pet.getBehavior();
        int frame = 38;
        for (int ticks : new int[]{14, 16, 18, 16}) {
            step(1);
            pose("shime" + frame);
            step(ticks - 1);
            pose("shime" + frame++);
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
        for (int i = 1; i <= 4; i++) {
            step(5);
            pose("run" + i);
        }
        check(pet.getAnchor().x == 700 + Math.round(120 * Manager.scale()), "No running stride");
        int start = pet.getAnchor().x;
        play(CRAWL);
        step(40);
        pose("shime21");
        check(pet.getAnchor().x > start, "Did not crawl");
        play(JUMP);
        step(1);
        pose("shime22");
        check(pet.getAnchor().y < 1080, "Jump did not leave floor");
        options(EnumSet.noneOf(PetAction.class));
        for (int i = 0; i < 60 && pet.getAnchor().y < 1080; i++) step(1);
        check(pet.getAnchor().y == 1080, "Jump did not land");
        step(1);
        pose("shime18");
        options(EnumSet.range(HEART, JUMP));
    }

    private static void climbing() {
        for (int edge : new int[]{0, 1800}) {
            place(edge, 600, edge > 0);
            options(EnumSet.of(CRAWL));
            var previous = pet.getBehavior();
            pet.setFollowingMouse(true);
            check(!group.play(pet, SIT) && !group.play(pet, HEART) && !group.play(pet, CAT) && previous == pet.getBehavior()
                    && pet.isFollowingMouse(), "Disabled action changed state");
            play(CRAWL);
            step(55);
            check(pet.getAnchor().x == edge && pet.getAnchor().y < 600, "Screen wall");
            place(edge, 39 + pet.getEnvironment().bodyHeight() + 5, edge > 0);
            play(CRAWL);
            for (int i = 0; i < 180 && pet.getAnchor().y != 39; i++) step(1);
            check(pet.getAnchor().y == 39 && pet.getBounds().y + pet.getImage().getPadding().top() == 39,
                    "Did not turn onto the ceiling");
            step(55);
            check(pet.getAnchor().x != edge && pet.getAnchor().y == 39, "Stuck at upper corner");
        }
        place(500, 39, true);
        options(EnumSet.of(CRAWL));
        play(CRAWL);
        step(55);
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
        var config = Main.getInstance().getConfiguration("Neuron");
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

    private static void ledges() {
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
            step(55);
            check(pet.getAnchor().y == 300 && pet.getAnchor().x != edge, "Window corner");
        }
        place(600, 300, true);
        options(EnumSet.range(HEART, JUMP));
        play(JUMP);
        step(1);
        for (int i = 0; i < 50 && pet.getAnchor().y < 300; i++) step(1);
        check(pet.getAnchor().y == 300, "Window jump did not return to ledge");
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
        window(120);
        place(600, 120, true);
        options(EnumSet.of(CRAWL));
        play(CRAWL);
        step(42);
        check(pet.getAnchor().x > 600 && pet.getBounds().getMaxY() == 120, "Low ledge crawl");
        window(90);
        place(600, 90, true);
        options(EnumSet.noneOf(PetAction.class));
        pet.getEnvironment().getActiveIE().setVisible(false);
    }

    private static void dock() throws Exception {
        var config = Main.getInstance().getConfiguration("Neuron");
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
        options(EnumSet.range(HEART, JUMP));
    }

    public static void main(String[] args) throws Exception {
        try {
            var app = Main.getInstance();
            if (!app.loadConfiguration("Neuron")) throw new AssertionError("Cannot load pack");
            app.getProperties().setProperty("Breeding", "true");
            pet = new Mascot("Neuron");
            group.add(pet);
            LayoutFixture.set(NativeFactory.getInstance().getEnvironment(), new Rectangle(500, 1080, 800, 89));
            for (int scale : Manager.SCALE_PERCENTAGES) {
                group.setScalePercent(scale);
                floor();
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
            System.out.println("Manual commands, contact-specific availability and jumps passed");
        } finally {
            group.disposeAll();
        }
    }
}
