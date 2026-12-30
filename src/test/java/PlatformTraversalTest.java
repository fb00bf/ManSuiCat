package com.group_finity.mascot;

import com.group_finity.mascot.behavior.UserBehavior;
import com.group_finity.mascot.config.Configuration;
import com.group_finity.mascot.environment.LayoutFixture;
import com.group_finity.mascot.image.ImagePairs;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.Map;

/** Run against the actual character XML and physics, without showing a window. */
public final class PlatformTraversalTest {
    static Configuration config;
    static final Rectangle platform = new Rectangle(158, 1080, 1484, 89);
    static Mascot pet;

    public static void main(String[] args) {
        try {
            Main app = Main.getInstance();
            if (!app.loadConfiguration("Neuron")) throw new AssertionError("Cannot load ManSui");
            config = app.getConfiguration("Neuron");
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

    private static boolean hopping() {
        return pet.getBehavior() instanceof UserBehavior b && b.hoppingOntoPlatform();
    }

    static void traverse(int dir) throws Exception {
        int edge = dir == 1 ? 158 : 1642;
        walk(edge - 94 * dir, 1169, 900);
        boolean sawClimb = false;
        for (int i = 0; i < 360; i++) {
            Point from = pet.getAnchor();
            pet.tick();
            Point to = pet.getAnchor();
            if (hopping()) continue;
            if (to.y > 1080) require(to.y <= from.y && from.y - to.y <= 2, "non-continuous climb");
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
            }
            WindowTraversalTest.checkCrawlClearance();
        }
        checkDockScales(group);
        Main app = Main.getInstance();
        for (String imageSet : new String[]{"LinPianpian", "Qionghua"}) {
            pet.dispose();
            require(app.loadConfiguration(imageSet), "Cannot load " + imageSet);
            config = app.getConfiguration(imageSet);
            pet = new Mascot(imageSet);
            require(group.add(pet), "could not attach " + imageSet);
            checkDockScales(group);
        }
        System.out.println("Screen edges and all three characters' rounded Dock climbs passed at all six scales");
    }

    private static void checkDockScales(Manager group) throws Exception {
        for (int scale : Manager.SCALE_PERCENTAGES) {
            group.setScalePercent(scale);
            for (int dir : new int[]{1, -1}) {
                checkRoundedCorner(new Rectangle(125, 1080, 1550, 89), dir, null);
                checkRoundedCorner(new Rectangle(852, 1127, 96, 42), dir, null);
            }
        }
        checkRoundedCorner(platform, 1, group);
        group.setScalePercent(100);
    }

    private static void checkRoundedCorner(Rectangle dock, int dir, Manager resize) throws Exception {
        LayoutFixture.set(environment(), dock);
        int edge = dir > 0 ? dock.x : dock.x + dock.width;
        int radius = Math.min(dock.width / 2, dock.height / 3);
        walk(edge - dir * 80, 1169, 900);
        boolean attached = false, paused = false, resized = false;
        int flight = 0;
        double lastCenter = 0, lastY = 0;
        for (int tick = 0; tick < 1300; tick++) {
            pet.tick();
            var p = pet.getAnchor();
            if (resize != null && p.x == edge && !hopping() && p.y <= 1145 && !resized) {
                resize.setScalePercent(20);
                resized = true;
            }
            var b = pet.getBounds();
            var pad = pet.getImage().getPadding();
            double center = b.getCenterX() + (pad.left() - pad.right()) / 2.0;
            double cy = b.getCenterY() + (pad.top() - pad.bottom()) / 2.0;
            int bottom = b.y + b.height - pad.bottom();
            require(bottom <= dock.getMaxY(), "clipped at base of Dock");
            if (hopping()) {
                require(++flight <= 24, "stalled above Dock");
                require(pet.getImage() == ImagePairs.getImage(config.motionPose("Jumping", 0).getImageName(),
                        dir > 0), "kept climbing during takeoff");
                require(Math.abs(center - lastCenter) <= 7 && Math.abs(cy - lastY) <= 14, "jerky takeoff");
                if (!paused) {
                    pet.setPaused(true);
                    pet.tick();
                    require(p.equals(pet.getAnchor()) && b.equals(pet.getBounds()), "paused corner moved");
                    pet.setPaused(false);
                    paused = true;
                }
            } else if (p.y == dock.y) {
                int step = (p.x - edge) * dir;
                require(attached || dock.height < b.height / 2, "skipped a full-height climb");
                require(resize == null || resized, "missed resize during climb");
                require(paused && flight > 1 && step >= radius && step <= dock.width / 2, "missed rounded corner");
                require(pet.getImage() == ImagePairs.getImage(config.motionPose("Walk", 0).getImageName(),
                        dir > 0) && bottom == dock.y, "did not step immediately onto Dock");
                require(Math.abs(center - lastCenter) <= 6 && Math.abs(cy - lastY) <= 6, "body jumped on landing");
                return;
            } else if (p.x == edge) {
                attached = true;
                require(flight == 0 && (center - edge) * dir < 0, "climbing pose already over Dock");
                // The tail may hang below the front shoe. Check the leading half of the sprite.
                int foot = b.height - pad.bottom();
                while (foot > 0 && pet.getImage().sideInset(foot - 1, dir > 0) >= b.width / 2) foot--;
                require(b.y + foot - dock.y >= (b.height - pad.top() - pad.bottom()) / 5,
                        "front foot reached lip while still climbing");
            }
            lastCenter = center;
            lastY = cy;
            double distance = Double.POSITIVE_INFINITY;
            // Signed distance from the visible silhouette to the rounded rectangle.
            for (int y = 0; y < b.height; y++) {
                int margin = pet.getImage().sideInset(y, dir > 0);
                if (margin == b.width) continue;
                int x = dir > 0 ? b.x + b.width - margin : b.x + margin;
                int dx = Math.max(0, radius + (edge - x) * dir);
                int dy = Math.max(0, dock.y + radius - (b.y + y + 1));
                distance = Math.min(distance, Math.hypot(dx, dy) - radius);
            }
            if (!hopping() && p.x == edge) {
                // Nearest logical point can differ by half a point on each axis.
                require(Math.abs(distance) <= Math.sqrt(0.5), "Dock contact distance " + distance);
            } else {
                require(distance >= -1, "stride or hop overlapped Dock by " + -distance);
            }
        }
        throw new AssertionError("stalled on Dock");
    }

    static void require(boolean ok, String message) {
        if (!ok) throw new AssertionError(message + " at " + pet.getAnchor() + " " + pet.getBehavior());
    }
}
