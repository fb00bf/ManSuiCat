package com.group_finity.mascot;

import com.group_finity.mascot.environment.Environment;
import java.awt.Canvas;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.util.Map;

/** Deterministic monitor and mouse samples, without changing the user's desktop. */
public final class WindowsScreensTest {
    private static final Rectangle EXTERNAL = new Rectangle(0, 0, 1707, 912);
    private static final Rectangle LAPTOP = new Rectangle(2560, 0, 1707, 1019);
    private static final Environment DESKTOP = NativeFactory.getInstance().getEnvironment();
    private static final Canvas SOURCE = new Canvas();

    private static void check(boolean ok, String detail) {
        if (!ok) throw new AssertionError(detail);
    }

    private static void cursor(int x, int y) {
        var cursor = DESKTOP.getCursor();
        cursor.set(new Point(x, y));
        cursor.setDx(0);
        cursor.setDy(0);
    }

    private static MouseEvent button(int id, int x, int y) {
        return new MouseEvent(SOURCE, id, 0, 0, 64, 64, x, y, 1, false, MouseEvent.BUTTON1);
    }

    private static void checkScreen(Mascot pet, Rectangle screen) {
        var actual = pet.getEnvironment().getScreen().toRectangle();
        check(actual.equals(screen), "Expected " + screen + ", got " + actual);
    }

    private static void drop(Mascot pet, Rectangle window, int x, int y, int dx, boolean follow) throws Exception {
        var active = DESKTOP.getActiveIE();
        active.set(window);
        active.set(window); // Stationary window, no previous displacement.
        active.setVisible(true);
        pet.setFollowingMouse(false);
        pet.setAnchor(new Point(700, EXTERNAL.height));
        pet.setBehavior(Main.getInstance().getConfiguration(pet.getImageSet()).buildBehavior("StandUp"));
        cursor(700, 830);
        pet.getBehavior().mousePressed(button(MouseEvent.MOUSE_PRESSED, 700, 830));
        pet.tick();
        cursor(x, y);
        pet.tick();
        check(pet.isDragging(), "Missing drag before window drop");
        DESKTOP.getCursor().setDx(dx);
        pet.setFollowingMouse(follow);
        pet.getBehavior().mouseReleased(button(MouseEvent.MOUSE_RELEASED, x, y));
        check(!pet.isDragging(), "Still dragging after release");
    }

    private static void checkWindowDrops(Manager group, String imageSet) throws Exception {
        var pet = new Mascot(imageSet);
        group.add(pet);
        int original = group.getScalePercent();
        try {
            for (int scale : Manager.SCALE_PERCENTAGES) {
                group.setScalePercent(scale);
                var pose = pet.getEnvironment().firstCrawlPose();
                int height = pose.getSize().height - pose.getPadding().top();
                for (var screen : new Rectangle[]{EXTERNAL, LAPTOP}) {
                    int x = screen.x + 700;
                    var window = new Rectangle(screen.x + 100, screen.y + height, 1400, 600);
                    drop(pet, window, x, screen.y, 0, false);
                    checkScreen(pet, screen);
                    for (int tick = 0; tick < 70; tick++) {
                        check(pet.getAnchor().y == window.y && pet.getEnvironment().windowPoseFits(),
                                "Missed narrow ledge at " + scale + "%: " + pet.getAnchor());
                        pet.tick();
                    }
                    check(pet.getAnchor().x != x, "Did not crawl after release");
                    window.y--;
                    drop(pet, window, x, screen.y, 0, false);
                    pet.tick();
                    check(pet.getAnchor().y > window.y, "Caught a gap shorter than the crawl pose");
                }
            }
            // An 82 physical pixel gap at 150% display scaling. The hanging feet reach 72 points.
            group.setScalePercent(60);
            var window = new Rectangle(95, 55, 1400, 700);
            drop(pet, window, 700, 4, 0, true);
            cursor(1050, 4);
            for (int tick = 0; tick < 70; tick++) {
                check(pet.getAnchor().y == 55 && pet.getEnvironment().windowPoseFits(), "Follow clipped the roof");
                pet.tick();
            }
            check(pet.getAnchor().x > 700, "Could not follow along the roof");
            drop(pet, window, 700, 60, 0, false);
            check(pet.getAnchor().y == 132, "Pulled a drop inside the window onto its top");
            drop(pet, window, 50, 0, 0, false);
            check(pet.getAnchor().y == 72, "Caught a drop outside the window");
            drop(pet, window, 700, 0, 90, false);
            pet.tick();
            check(pet.getAnchor().x > 700 && pet.getAnchor().y > 55, "Intercepted a throw");
            System.out.println("Dragged drops onto low windows passed on both displays at all six scales");
        } finally {
            pet.dispose();
            DESKTOP.getActiveIE().setVisible(false);
            group.setScalePercent(original);
        }
    }

    public static void main(String[] args) throws Exception {
        for (var character : Main.getInstance().getCharacters().characters()) exercise(character.imageSet());
    }

    private static void exercise(String imageSet) throws Exception {
        var main = Main.getInstance();
        check(main.loadConfiguration(imageSet), "Missing pack " + imageSet);
        var config = main.getConfiguration(imageSet);
        var group = main.getManager();
        try {
            var pet = new Mascot(imageSet);
            group.add(pet);
            DESKTOP.getComplexScreen().set(Map.of("external", EXTERNAL, "laptop", LAPTOP));
            DESKTOP.getActiveIE().setVisible(false);
            checkWindowDrops(group, imageSet);
            cursor(1000, 935); // Launched from the external taskbar.
            pet.setAnchor(new Point(-4000, -4000));
            pet.setBehavior(config.buildBehavior(null, pet));
            checkScreen(pet, EXTERNAL);
            check(pet.getAnchor().x >= 0 && pet.getAnchor().x < EXTERNAL.width, "Spawned in a display gap");
            // Avoid an accidental wall catch on a randomly chosen first column.
            pet.setAnchor(new Point(700, pet.getAnchor().y));
            for (int i = 0; i < 125; i++) pet.tick();
            check(pet.getAnchor().y == EXTERNAL.height, "Pet fell past taskbar " + pet.getAnchor());

            pet.setBehavior(config.buildBehavior("StandUp"));
            pet.getBehavior().mousePressed(button(MouseEvent.MOUSE_PRESSED, 700, 800));
            pet.getBehavior().mouseReleased(button(MouseEvent.MOUSE_RELEASED, 700, 800));
            pet.tick();
            check(!pet.isDragging(), "A quick click stuck to the pointer");

            cursor(3500, 300);
            pet.setFollowingMouse(true);
            for (int i = 0; i < 300; i++) {
                pet.tick();
                checkScreen(pet, EXTERNAL);
                check(pet.getAnchor().x <= EXTERNAL.width, "Follow moved to a different monitor");
            }
            pet.setFollowingMouse(false);
            pet.getBehavior().mousePressed(button(MouseEvent.MOUSE_PRESSED, pet.getAnchor().x, 850));
            pet.tick();
            check(pet.isDragging(), "Failed to grab pet");
            checkScreen(pet, LAPTOP);
            pet.getBehavior().mouseReleased(button(MouseEvent.MOUSE_RELEASED, 3500, 400));
            cursor(700, 300);
            for (int i = 0; i < 95; i++) pet.tick();
            checkScreen(pet, LAPTOP);
            check(!pet.isDragging() && pet.getAnchor().y == LAPTOP.height, "Failed to land on laptop");

            pet.setPaused(true);
            check(group.split(pet), "Unable to split");
            var child = group.members().get(1);
            check(imageSet.equals(child.getImageSet()), "Split changed character");
            checkScreen(child, LAPTOP);
            // Disconnect while the parent is paused and the child is in flight.
            DESKTOP.getComplexScreen().set(Map.of("external", EXTERNAL));
            for (var member : group.members()) {
                member.tick();
                checkScreen(member, EXTERNAL);
                var p = member.getAnchor();
                check(p.x > 0 && p.x < EXTERNAL.width && p.y > 0 && p.y <= EXTERNAL.height,
                        "Off-screen after monitor removal " + p);
            }
            pet.setPaused(false);
            for (int i = 0; i < 100; i++) for (var member : group.members()) member.tick();
            for (var member : group.members()) checkScreen(member, EXTERNAL);
            System.out.println(imageSet + " cursor display, quick release, follow, manual crossing, split and unplug passed");
        } finally {
            group.disposeAll();
        }
    }
}
