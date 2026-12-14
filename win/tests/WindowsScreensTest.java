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

    public static void main(String[] args) throws Exception {
        var main = Main.getInstance();
        check(main.loadConfiguration("Neuron"), "Missing pack");
        var config = main.getConfiguration("Neuron");
        var group = main.getManager();
        try {
            var pet = new Mascot("Neuron");
            group.add(pet);
            DESKTOP.getComplexScreen().set(Map.of("external", EXTERNAL, "laptop", LAPTOP));
            DESKTOP.getActiveIE().setVisible(false);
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
            System.out.println("Cursor display, quick release, follow, manual crossing, split and unplug passed");
        } finally {
            group.disposeAll();
        }
    }
}
