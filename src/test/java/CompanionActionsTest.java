package com.group_finity.mascot;

import com.group_finity.mascot.behavior.UserBehavior;
import com.group_finity.mascot.environment.LayoutFixture;
import com.group_finity.mascot.image.ImagePairs;
import java.awt.Canvas;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.util.Map;

/** Run both roles with actual pack images, without presenting a desktop window. */
public final class CompanionActionsTest {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static void stand(Mascot pet, int x, int y) throws Exception {
        pet.setAnchor(new Point(x, y));
        pet.setBehavior(Main.getInstance().getConfiguration(pet.getImageSet()).buildBehavior("StandUp"));
        pet.tick();
    }

    private static boolean showing(Mascot pet, String pose) {
        return pet.getImage() == ImagePairs.getImage("/" + pet.getImageSet() + "/" + pose + ".png", pet.isLookRight());
    }

    private static void exercise(Mascot a, Mascot b, boolean toss) throws Exception {
        stand(a, toss ? 1000 : 700, 1080);
        stand(b, toss ? 700 : 1000, 1080);
        a.setFollowingMouse(true);
        b.setFollowingMouse(true);
        var manager = a.getManager();
        PetAction command = toss ? PetAction.TOSS : PetAction.HUG;
        check(manager.availableActions(a).contains(command) && manager.play(a, command), "Pair failed to start");
        check(manager.availableActions(a).isEmpty() && manager.availableActions(b).isEmpty()
                && !manager.play(b, PetAction.SIT), "Busy pet could be interrupted by another command");
        boolean close = false, poseSeen = false;
        boolean bothManSui = a.getImageSet().equals("Neuron") && b.getImageSet().equals("Neuron");
        int approach = 2 * (int) Math.round((bothManSui ? 23 : 35) * Manager.scale());
        int height = 0;
        for (int i = 0; i < 180 && (CompanionActions.busy(a) || CompanionActions.busy(b)); i++) {
            // Exercise both orders in the manager's frame list.
            if (toss) { b.tick(); a.tick(); }
            else { a.tick(); b.tick(); }
            check(a.getImage() != null && b.getImage() != null,
                    command + " lost " + (a.getImage() == null ? a : b).getImageSet() + " at tick " + i);
            if (i < 6) {
                for (var pet : new Mascot[]{a, b}) {
                    check(showing(pet, "run" + (1 + i / 4)), "Incorrect approach stride for " + pet.getImageSet());
                }
            }
            check(a.isLookRight() != b.isLookRight() && a.getAnchor().y == 1080, "Pair lost orientation or floor");
            check(b.getBounds().y + b.getBounds().height == b.getAnchor().y,
                    "Toss snapped to a window passing behind the guest");
            height = Math.max(height, 1080 - b.getAnchor().y);
            int separation = Math.abs(a.getAnchor().x - b.getAnchor().x);
            if (showing(a, "shime16") && showing(b, "shime16")) {
                check(separation >= approach, "Partners overlapped before contact");
            }
            boolean touching = separation == (toss ? approach : 2 * Math.round(35 * Manager.scale()));
            close |= touching;
            for (var pet : new Mascot[]{a, b}) {
                check(!showing(pet, "shime34") && !showing(pet, "shime35") && !showing(pet, "shime36"),
                        command + " used a cut-out window-carry pose");
            }
            poseSeen |= toss ? showing(a, "toss") && showing(b, "shime16") && b.getAnchor().y < 1080
                    : touching && showing(a, "shime37") && showing(b, "shime37");
        }
        check(!CompanionActions.busy(a) && !CompanionActions.busy(b) && close, "No contact or no release");
        check(poseSeen, command + " did not use the correct poses for " + a.getImageSet() + " and " + b.getImageSet());
        check(b.isFollowingMouse() && !a.isFollowingMouse(), "Changed pursuit settings");
        check(b.getAnchor().y == 1080 && height == Math.round((toss ? 180 : 0) * Manager.scale()),
                "Unexpected flight height " + height);
        b.tick();
        check(b.getBehavior().toString().equals("Behavior(FollowMouse)"), "Partner did not resume pursuit");
        b.setFollowingMouse(false);
    }

    private static void exercisePair(Mascot a, Mascot b) throws Exception {
        for (int scale : Manager.SCALE_PERCENTAGES) {
            a.getManager().setScalePercent(scale);
            for (boolean toss : new boolean[]{false, true}) {
                exercise(a, b, toss);
                if (!a.getImageSet().equals(b.getImageSet())) exercise(b, a, toss);
            }
        }
    }

    private static void window(Mascot a, Mascot b) throws Exception {
        var roof = a.getEnvironment().getActiveIE();
        roof.setVisible(true);
        roof.set(new Rectangle(200, 212, 900, 500));
        stand(a, 400, 212);
        stand(b, 510, 212);
        check(CompanionActions.available(a, false) && !CompanionActions.available(a, true),
                "Throw should need more clearance than a hug");
        roof.set(new Rectangle(200, 212, 100, 500));
        stand(a, 220, 212);
        stand(b, 270, 212);
        check(!CompanionActions.available(a, false), "Both pets must fit on the window");

        // The visible work area begins at 39, leaving 201 points for body and arc.
        roof.set(new Rectangle(200, 240, 600, 500));
        roof.set(roof.toRectangle());
        stand(a, 790, 240);
        stand(b, 790, 240);
        check(CompanionActions.play(a, true), "Could not separate overlapping pets near an edge");
        for (int i = 0; i < 60 && b.getAnchor().y == 240; i++) {
            a.tick();
            b.tick();
            check(a.getAnchor().x <= 800 && b.getAnchor().x <= 800, "Ran off the window");
        }
        check(b.getAnchor().y < 240, "No toss on a low window");
        for (int i = 0; i < 12; i++) {
            a.tick();
            b.tick();
            check(b.getBounds().y >= 39, "Toss clipped the top of the work area");
        }
        roof.setVisible(false);
        a.tick();
        b.tick();
        check(!CompanionActions.busy(a) && !CompanionActions.busy(b), "Losing support did not break the pair");
        int before = b.getAnchor().y;
        a.tick();
        b.tick();
        check(a.getAnchor().y > 240 && b.getAnchor().y > before, "Pets did not fall after the window closed");
    }

    private static void interrupt(Mascot a, Mascot b) throws Exception {
        stand(a, 160, 1169);
        var config = Main.getInstance().getConfiguration("Neuron");
        var walk = config.buildAction("Walk", Map.of("TargetX", "900"));
        b.setAnchor(new Point(484, 1169));
        b.setBehavior(new UserBehavior("WalkAlongWorkAreaFloor", walk, config, true));
        b.tick();
        check(b.getBehavior() instanceof UserBehavior climbing && climbing.climbingPlatform()
                && b.getAnchor().y == 1169 && !CompanionActions.available(a, false),
                "First frame of Dock climb still counted as standing on the ground");
        stand(b, 260, 1169);
        check(CompanionActions.play(a, false), "Did not recognize adjacent desktop positions");
        b.setPaused(true);
        a.tick();
        check(a.getAnchor().x == 160 && b.getAnchor().x == 260, "A paused pet was moved");
        b.setPaused(false);
        a.tick();
        b.tick();
        check(a.getAnchor().x > 160 && b.getAnchor().x < 260, "Pair stayed frozen after resume");
        var event = new MouseEvent(new Canvas(), MouseEvent.MOUSE_PRESSED, 0, 0,
                0, 0, 1, false, MouseEvent.BUTTON1);
        b.getBehavior().mousePressed(event);
        a.tick();
        check(!CompanionActions.busy(a) && b.getBehavior().toString().equals("Behavior(Dragged)"),
                "Drag did not release the other participant");
    }

    public static void main(String[] args) throws Exception {
        Manager group = new Manager();
        try {
            Main app = Main.getInstance();
            app.getProperties().setProperty("MascotLimit", "10");
            String[] characters = {"Neuron", "LinPianpian", "Qionghua"};
            for (String name : characters) {
                check(app.loadConfiguration(name), "Cannot load " + name);
                int expected = name.equals("Neuron") ? 23 : 35;
                check(app.getCharacters().byImageSet(name).hugApproachOffset() == expected,
                        "Wrong approach distance for " + name);
            }
            var env = NativeFactory.getInstance().getEnvironment();
            Mascot a = new Mascot("Neuron"), b = new Mascot("Neuron"), c = new Mascot("Neuron");
            LayoutFixture.set(env, new Rectangle(500, 1080, 800, 89));
            group.add(a);
            stand(a, 600, 1080);
            check(!CompanionActions.available(a, false), "A single pet could hug itself");
            group.add(b);
            stand(b, 800, 1080);
            b.setPaused(true);
            check(!CompanionActions.available(a, true), "Paused partner was eligible");
            b.setPaused(false);
            b.setDragging(true);
            check(!CompanionActions.available(a, false), "Dragged partner was eligible");
            b.setDragging(false);
            stand(a, 390, 1169);
            check(!CompanionActions.available(a, true), "Pets on different levels could interact");
            stand(b, 1400, 1169);
            check(!CompanionActions.available(a, true), "Could run through the Dock");
            // At 100%, the guest's feet cross the window's lower edge at the apex.
            env.getActiveIE().set(new Rectangle(300, 200, 900, 700));
            env.getActiveIE().setVisible(true);
            exercisePair(a, b);
            group.setScalePercent(100);
            window(a, b);
            interrupt(a, b);
            group.add(c);
            stand(a, 800, 1080);
            stand(b, 1100, 1080);
            stand(c, 900, 1080);
            check(CompanionActions.play(a, false) && CompanionActions.busy(c) && !CompanionActions.busy(b),
                    "Did not choose the closest companion");
            c.dispose();
            a.tick();
            check(!CompanionActions.busy(a) && !CompanionActions.busy(b) && b.getAnchor().x == 1100,
                    "Interaction did not terminate on removal");
            b.dispose();
            a.dispose();
            // The Man Sui pair already ran against the window. Isolate each remaining pair.
            for (int i = 1; i < characters.length; i++) {
                for (int j = 0; j <= i; j++) {
                    var first = new Mascot(characters[j]);
                    var second = new Mascot(characters[i]);
                    group.add(first);
                    group.add(second);
                    exercisePair(first, second);
                    first.dispose();
                    second.dispose();
                }
            }
            System.out.println("Same and mixed character contact, flight, independent settings, eligibility and interruption passed");
        } finally {
            group.disposeAll();
        }
    }
}
