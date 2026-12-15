package com.group_finity.mascot;

import com.group_finity.mascot.behavior.UserBehavior;
import com.group_finity.mascot.environment.Area;
import com.group_finity.mascot.environment.LayoutFixture;
import com.group_finity.mascot.image.ImagePairLoader;
import com.group_finity.mascot.image.ImagePairs;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.Map;
import static com.group_finity.mascot.PlatformTraversalTest.*;

final class WindowTraversalTest {
    private static Area window(int top, int bottom) {
        var area = pet.getEnvironment().getActiveIE();
        Rectangle r = new Rectangle(300, top, 1000, bottom - top);
        area.set(r);
        area.set(r);
        area.setVisible(true);
        return area;
    }

    private static void motion(String name, Map<String,String> parameters) throws Exception {
        var action = config.buildAction(name, parameters);
        pet.setBehavior(new UserBehavior("Test", action, config, true));
    }

    static void checkCrawlClearance() throws Exception {
        var env = pet.getEnvironment();
        int ceiling = env.getWorkArea().getTop();
        for (boolean right : new boolean[]{false, true}) {
            pet.setLookRight(right);
            pet.setAnchor(new Point(800, ceiling));
            motion("ClimbCeiling", Map.of("TargetX", right ? "1200" : "400"));
            for (int tick = 0; tick < 64; tick++) {
                pet.tick();
                require(pet.getAnchor().y == ceiling && pet.getBounds().y + pet.getImage().getPadding().top() == ceiling,
                        "gap between hanging pose and screen edge");
            }
            require(right ? pet.getAnchor().x > 800 : pet.getAnchor().x < 800, "ceiling climb stalled");
        }
        var first = ImagePairs.getImage("/Neuron/shime20.png", false);
        var second = ImagePairs.getImage("/Neuron/shime21.png", false);
        int height = Math.max(first.getSize().height - first.getPadding().top(),
                second.getSize().height - second.getPadding().top());
        int top = ceiling + height;
        var w = window(top, 800);
        pet.setImage(ImagePairs.getImage("/Neuron/shime1.png", true));
        pet.setLookRight(true);
        pet.setAnchor(new Point(800, top - 5));
        pet.setBehavior(config.buildBehavior("Fall"));
        for (int i = 0; i < 30 && pet.getAnchor().y < top; i++) pet.tick();
        require(pet.getAnchor().y == top && env.needsWindowCrawl(), "missed low roof");
        for (int i = 0; i < 70; i++) {
            require(pet.getBounds().getMaxY() == top && pet.getBounds().y + pet.getImage().getPadding().top() >= ceiling,
                    "low roof clipped a pose");
            pet.tick();
        }
        require(pet.getAnchor().x > 800, "could not crawl along low roof");
        env.getCursor().set(new Point(500, 500));
        pet.setFollowingMouse(true);
        int x = pet.getAnchor().x;
        for (int i = 0; i < 70; i++) {
            pet.tick();
            require(env.needsWindowCrawl() && env.windowPoseFits(), "follow rose through menu bar");
        }
        require(pet.getAnchor().x < x, "could not follow along low roof");
        pet.setFollowingMouse(false);
        motion("Sprawl", Map.of());
        w.set(new Rectangle(300, top - 1, 1000, 801 - top));
        pet.tick();
        window(top - 1, 800);
        require(!env.canStandAboveWindow(800), "accepted a gap shorter than a crawl pose");
        for (int i = 0; i < 20; i++) pet.tick();
        require(pet.getAnchor().y > top, "failed to drop from closed gap");
        int wide = ceiling + env.bodyHeight();
        window(wide, 800);
        pet.setAnchor(new Point(800, wide));
        motion("Stand", Map.of());
        pet.tick();
        w.set(new Rectangle(300, top, 1000, 800 - top));
        pet.tick();
        require(env.needsWindowCrawl() && env.windowPoseFits(), "standing pet failed to duck");
        for (int y = top; y < wide;) {
            y = Math.min(y + 15, wide);
            w.set(new Rectangle(300, y, 1000, 800 - y));
            pet.tick();
            require(pet.getAnchor().y == y, "crawl lost contact with moving window");
        }
        window(wide, 800);
        pet.tick();
        require(!env.needsWindowCrawl() && pet.getImage().getPadding().top() < first.getPadding().top(),
                "failed to stand after window moved down");
        window(top, 800);
        for (int dir : new int[]{1, -1}) {
            int edge = dir > 0 ? 300 : 1300;
            pet.setAnchor(new Point(edge - dir, top + 8));
            motion("Falling", Map.of("InitialVX", Integer.toString(dir * 12)));
            for (int i = 0; i < 300 && pet.getAnchor().y > top; i++) pet.tick();
            require(pet.getAnchor().y == top && env.windowPoseFits(), "did not fold onto low roof");
            for (int i = 0; i < 70; i++) pet.tick();
            require((pet.getAnchor().x - edge) * dir > 0 && pet.getAnchor().y == top,
                    "failed to crawl in from wall");
        }
        Manager group = pet.getManager();
        if (group != null && group.getScalePercent() == 100) {
            group.setScalePercent(40);
            pet.tick();
            pet.tick();
            require(!env.needsWindowCrawl() && pet.getAnchor().y == top, "shrinking lost support");
            group.setScalePercent(100);
            pet.tick();
            require(env.needsWindowCrawl() && env.windowPoseFits(), "did not duck after enlarging");
            group.setScalePercent(120);
            for (int i = 0; i < 5; i++) pet.tick();
            require(pet.getAnchor().y > top, "did not drop after outgrowing window gap");
            group.setScalePercent(100);
        }
        w.setVisible(false);
        System.out.println("Crawl clearance verified at " + height + " points for " + first.getSize().height + " point frame");
    }

    private static void checkContacts() throws Exception {
        for (int id : new int[]{12, 13, 14, 23, 24, 25}) {
            String name = "Neuron/shime" + id + ".png";
            ImagePairLoader.load(name, null, new Point(64, id < 20 ? 128 : 48), 0.7,
                    ImagePairLoader.Filter.NEAREST_NEIGHBOUR);
            for (String key : new String[]{"/" + name, name}) {
                for (boolean right : new boolean[]{true, false}) {
                    var image = ImagePairs.getImage(key, right);
                    var padding = image.getPadding();
                    pet.setImage(image);
                    pet.setLookRight(right);
                    int edge = right ? 300 : 1300;
                    if (id < 20) {
                        pet.setAnchor(new Point(edge, 510));
                        var bounds = pet.getBounds();
                        int inset = right ? bounds.x + bounds.width - padding.right() - edge
                                : edge - (bounds.x + padding.left());
                        require(inset == 1, "side gap " + key);
                        if (key.startsWith("/")) {
                            require((right ? padding.right() : padding.left()) == (id == 12 ? 41 : 42),
                                    "incorrect side contour " + key);
                        }
                    } else {
                        pet.setAnchor(new Point(820, 800));
                        require(pet.getBounds().y + padding.top() == 799, "underside gap " + key);
                        if (key.startsWith("/")) require(padding.top() == 27, "incorrect hanging contour " + key);
                    }
                }
            }
        }
    }

    static void run() throws Exception {
        LayoutFixture.set(NativeFactory.getInstance().getEnvironment(), platform);
        var w = window(300, 800);
        checkContacts();
        pet.setAnchor(new Point(800, 200));
        pet.setBehavior(config.buildBehavior("Fall"));
        for (int i = 0; i < 30 && pet.getAnchor().y < 300; i++) pet.tick();
        require(pet.getAnchor().y == 300, "missed window top");
        for (String name : new String[]{"Stand", "Sit", "SitAndDangleLegs", "Sprawl", "Walk", "Run", "Creep"}) {
            motion(name, Map.of("TargetX", "1050"));
            pet.tick();
            require(pet.getBounds().y + pet.getImage().getCenter().y == 300 && pet.getAnchor().y == 300,
                    name + " lost its ledge anchor");
        }
        pet.setAnchor(new Point(800, 300));
        motion("Sit", Map.of());
        w.set(new Rectangle(320, 310, 900, 490));
        pet.tick();
        require(pet.getAnchor().equals(new Point(770, 310)), "window resize displaced sitter");
        w.setVisible(false);
        for (int i = 0; i < 5; i++) pet.tick();
        require(pet.getAnchor().y > 310, "still sitting on a closed window");

        window(56, 968);
        require(!pet.getEnvironment().canStandAboveWindow(900), "no headroom");
        pet.setAnchor(new Point(900, 40));
        pet.setBehavior(config.buildBehavior("Fall"));
        for (int i = 0; i < 90 && pet.getAnchor().y < 1080; i++) pet.tick();
        require(pet.getAnchor().y == 1080, "perched inside a high window");
        walk(900, 1080, 1100);
        for (int i = 0; i < 15; i++) pet.tick();
        require(pet.getAnchor().x > 900 && pet.getAnchor().y == 1080, "lost floor under low window");
        require(!pet.getEnvironment().canHangBelowWindow(900), "insufficient gap over Dock");
        window(300, 800);
        for (int dir : new int[]{1,-1}) {
            int edge = dir > 0 ? 300 : 1300;
            pet.setAnchor(new Point(edge - dir * 6, 480));
            motion("Falling", Map.of("InitialVX", Integer.toString(dir * 12)));
            pet.tick();
            require(pet.getAnchor().x == edge, "missed side");
            int y = pet.getAnchor().y;
            for (int i = 0; i < 450 && pet.getAnchor().y > 300; i++) {
                pet.tick();
                require(pet.getAnchor().x == edge && pet.getAnchor().y <= y && y - pet.getAnchor().y <= 2,
                        "side climb jumped");
                y = pet.getAnchor().y;
            }
            require(y == 300, "never reached upper edge");
            for (int i = 0; i < 14; i++) pet.tick();
            require((pet.getAnchor().x - edge) * dir > 0 && pet.getBounds().getMaxY() == 300,
                    "failed transition to window top");
            walk(edge + dir * 10, 300, edge - dir * 150);
            for (int i = 0; i < 24; i++) pet.tick();
            require(pet.getAnchor().y > 300 && (pet.getAnchor().x - edge) * dir < 0, "window edge drop");
        }
        pet.setAnchor(new Point(365, 970));
        motion("Jumping", Map.of("TargetX", "365", "TargetY", "800"));
        for (int i = 0; i < 12; i++) pet.tick();
        require(pet.getAnchor().y == 800 && pet.getBounds().y + pet.getImage().getPadding().top() == 799,
                "not hanging below window");
        for (int i = 0; i < 200 && pet.getAnchor().y == 800; i++) {
            var previous = pet.getBounds();
            pet.tick();
            require(Math.abs(previous.y - pet.getBounds().y) <= 10, "jump at lower corner");
        }
        require(pet.getAnchor().x == 300 && pet.getAnchor().y < 800, "underside did not turn onto wall");
        System.out.println("Window top, sides, underside, clearance and resize passed");
    }
}
