package com.group_finity.mascot;

import com.group_finity.mascot.behavior.UserBehavior;
import com.group_finity.mascot.config.Configuration;
import com.group_finity.mascot.config.Entry;
import com.group_finity.mascot.environment.LayoutFixture;
import java.awt.Point;
import java.awt.Rectangle;
import java.io.File;
import java.util.Map;
import javax.xml.parsers.DocumentBuilderFactory;

/** Run against the actual character XML and physics, without showing a window. */
public final class PlatformTraversalTest {
    static final Configuration config = new Configuration();
    static final Rectangle platform = new Rectangle(158, 1080, 1484, 89);
    static Mascot pet;

    public static void main(String[] args) {
        try {
            var parser = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            for (String xml : new String[]{"actions", "behaviors"}) {
                var doc = parser.parse(new File("img/Neuron/conf/" + xml + ".xml"));
                config.load(new Entry(doc.getDocumentElement()), "Neuron");
            }
            config.validate();
            pet = new Mascot("Neuron");
            var detected = NativeFactory.getInstance().getEnvironment().getPlatforms();
            System.out.println("Detected platforms: " + detected);
            LayoutFixture.set(environment(), platform);
            var support = environment().getPlatforms().get(0);
            LayoutFixture.set(environment(), new Rectangle(platform));
            require(support == environment().getPlatforms().get(0), "same geometry invalidated support");
            for (int dir : new int[]{1, -1}) traverse(dir);
            dropAt(900, 1080);
            dropAt(75, 1169);
            dropAt(1725, 1169);
            walk(300, 1080, 1500);
            pet.tick();
            LayoutFixture.set(environment(), new Rectangle(400, 1080, 1000, 89));
            for (int i=0; i<24 && pet.getAnchor().y < 1169; i++) pet.tick();
            require(pet.getAnchor().y == 1169, "lost support after shrinking");
            LayoutFixture.set(environment(), platform);
            pet.tick();
            require(pet.getAnchor().y == 1080, "recovered after expanding");
            walk(90, 1169, 500);
            for (int i = 0; i < 70 && pet.getAnchor().y == 1169; i++) pet.tick();
            require(pet.getAnchor().y > 1080 && pet.getAnchor().y < 1169, "started climb");
            LayoutFixture.set(environment(), new Rectangle(400, 1080, 1000, 89));
            for (int i = 0; i < 30 && pet.getAnchor().y < 1169; i++) pet.tick();
            require(pet.getAnchor().y == 1169, "recovered after wall moved");
            WindowTraversalTest.run();
            verifyScaling();
            pet.dispose();
            System.out.println("All platform traversal tests passed");
            System.exit(0);
        } catch (Throwable error) {
            error.printStackTrace();
            System.exit(1);
        }
    }

    private static com.group_finity.mascot.environment.Environment environment() {
        return NativeFactory.getInstance().getEnvironment();
    }

    static void walk(int x, int y, int target) throws Exception {
        pet.setAnchor(new Point(x, y));
        var action = config.buildAction("Walk", Map.of("TargetX", Integer.toString(target)));
        pet.setBehavior(new UserBehavior("WalkAlongWorkAreaFloor", action, config, true));
    }

    static void traverse(int dir) throws Exception {
        int edge = dir == 1 ? 158 : 1642;
        walk(edge - 94 * dir, 1169, 900);
        boolean sawClimb = false;
        for (int i = 0; i < 360; i++) {
            Point from = pet.getAnchor();
            pet.tick();
            Point to = pet.getAnchor();
            require(to.y <= from.y && from.y - to.y <= 2, "non-continuous climb");
            if (to.y > 1080 && to.y < 1169) {
                sawClimb = true;
                require((edge - to.x) * dir >= 0 && pet.getImage() != null, "invalid wall pose");
            }
            if (to.y == 1080 && (to.x - edge) * dir >= 20) break;
        }
        require(sawClimb && pet.getAnchor().y == 1080 && (pet.getAnchor().x - edge) * dir >= 20,
                "climb did not finish");
        System.out.println("Climbed onto platform: " + pet.getAnchor());

        walk(edge + 22 * dir, 1080, edge - 98 * dir);
        boolean falling = false;
        for (int i = 0; i < 40; i++) {
            Point from = pet.getAnchor();
            pet.tick();
            Point to = pet.getAnchor();
            require(to.y >= from.y && to.y - from.y <= 20, "non-continuous fall");
            if (to.y > 1080 && to.y < 1169) falling = true;
            if (to.y == 1169) break;
        }
        require(falling && pet.getAnchor().y == 1169 && (edge - pet.getAnchor().x) * dir > 25,
                "did not fall clear of edge");
        System.out.println("Fell to desktop: " + pet.getAnchor());
    }

    static void dropAt(int x, int floor) throws Exception {
        pet.setAnchor(new Point(x, 980));
        pet.setBehavior(config.buildBehavior("Fall"));
        for (int i = 0; i < 36 && pet.getAnchor().y < floor; i++) pet.tick();
        require(pet.getAnchor().equals(new Point(x, floor)), "incorrect landing");
    }

    private static void verifyScaling() throws Exception {
        Manager group = new Manager();
        require(group.add(pet), "could not attach test pet");
        LayoutFixture.set(environment(), platform);
        for (int scale : Manager.SCALE_PERCENTAGES) {
            group.setScalePercent(scale);
            for (int dir : new int[]{1, -1}) {
                int wall = dir > 0 ? 1800 : 0;
                pet.setAnchor(new Point(wall, 600));
                pet.setLookRight(dir > 0);
                var climb = config.buildAction("ClimbWall", Map.of("TargetY", "300"));
                pet.setBehavior(new UserBehavior("Test", climb, config, true));
                for (int tick = 0; tick < 60; tick++) {
                    pet.tick();
                    var b = pet.getBounds();
                    var pad = pet.getImage().getPadding();
                    int contact = dir > 0 ? b.x + b.width - pad.right() : b.x + pad.left();
                    require(pet.getAnchor().x == wall && contact == wall, "clipped screen edge");
                }
                require(pet.getAnchor().y < 600, "stuck on screen edge at " + scale);
                checkRoundedCorner(dir, null);
            }
            WindowTraversalTest.checkCrawlClearance();
        }
        checkRoundedCorner(1, group);
        group.setScalePercent(100);
        System.out.println("Both screen edges and rounded Dock climbs passed at all six scales");
    }

    private static void checkRoundedCorner(int dir, Manager resize) throws Exception {
        int edge = dir > 0 ? platform.x : platform.x + platform.width;
        int radius = 29;
        walk(edge - dir * 60, 1169, 900);
        boolean attached = false;
        for (int tick = 0; tick < 1300; tick++) {
            pet.tick();
            var p = pet.getAnchor();
            if (p.y == platform.y) {
                require(attached && (p.x - edge) * dir >= radius, "missed top of rounded corner");
                return;
            }
            if (p.x != edge) continue;
            if (resize != null && !attached && p.y <= 1130) resize.setScalePercent(20);
            attached = resize == null || resize.getScalePercent() == 20;
            var b = pet.getBounds();
            double distance = Double.POSITIVE_INFINITY;
            // Signed distance from the visible silhouette to the rounded rectangle.
            for (int y = 0; y < b.height; y++) {
                int margin = pet.getImage().sideInset(y, dir > 0);
                if (margin == b.width) continue;
                int x = dir > 0 ? b.x + b.width - margin : b.x + margin;
                int dx = Math.max(0, radius + (edge - x) * dir);
                int dy = Math.max(0, platform.y + radius - (b.y + y + 1));
                distance = Math.min(distance, Math.hypot(dx, dy) - radius);
            }
            require(distance >= -1.6 && distance <= 0.6, "Dock contact distance " + distance);
        }
        throw new AssertionError("stalled on Dock");
    }

    static void require(boolean ok, String message) {
        if (!ok) throw new AssertionError(message + " at " + pet.getAnchor() + " " + pet.getBehavior());
    }
}
