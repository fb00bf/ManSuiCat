package com.group_finity.mascot;

import com.group_finity.mascot.ai.AiState;
import com.group_finity.mascot.ai.AiClient;
import java.awt.Point;
import java.awt.Rectangle;
import com.group_finity.mascot.environment.LayoutFixture;
import com.group_finity.mascot.image.ImagePairs;
import com.group_finity.mascot.animation.Pose;
import com.group_finity.mascot.hotspot.Hotspot;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;

/** Run in the temporary pack created by test-motion.sh. */
public final class PopulationTest {
    private static final class Group extends Manager {
        Mascot latest;

        @Override
        public boolean add(Mascot pet) {
            if (!super.add(pet)) return false;
            latest = pet;
            return true;
        }
    }

    private static void require(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    private static void animate(Group group, Mascot parent) {
        int before = group.getCount(), time = parent.getTime();
        int frame = 42;
        var clip = parent.getSplit();
        require(clip != null && !group.split(parent) && !group.canAdd()
                && group.availableActions(parent).isEmpty(), "Pending split did not reserve exactly one slot");
        for (int length : new int[]{10, 8, 6, 7, 9}) {
            for (int tick = 0; tick < length; tick++) {
                parent.tick();
                require(clip.image() == ImagePairs.getImage("/" + parent.getImageSet() + "/shime" + frame + ".png", clip.right)
                        && clip.image() != null, "Wrong split frame " + frame);
                require(parent.getTime() == time && group.getCount() == before, "Behavior advanced or early spawn");
            }
            frame++;
        }
        parent.tick();
        require(!parent.isSplitting() && group.getCount() == before + 1, "Split did not finish exactly once");
        require(group.latest != parent && group.latest.getImageSet().equals(parent.getImageSet()), "Wrong split target");
    }

    private static void link(Mascot parent) {
        parent.ai().setClient(AiClient.DEEPSEEK);
        parent.ai().setEnabled(true);
        parent.ai().setShown(AiState.UNREAD, false);
    }

    private static void checkNewborn(Mascot parent, Mascot child) {
        require(parent.ai().enabled() && parent.ai().client() == AiClient.DEEPSEEK
                && !parent.ai().shows(AiState.UNREAD), "Split reset the parent");
        require(!child.ai().enabled() && child.ai().client() == AiClient.CODEX
                && child.ai().shows(AiState.WORKING) && child.ai().shows(AiState.ASKING)
                && child.ai().shows(AiState.UNREAD), "Newborn inherited AI settings");
    }

    private static void exercise(Group group) throws Exception {
        var app = Main.getInstance();
        var settings = app.getProperties();
        settings.remove("MascotLimit");
        require(group.getLimit() == 20, "Default limit changed");
        settings.setProperty("MascotLimit", "invalid");
        require(group.getLimit() == 20, "Invalid limit fallback");
        settings.setProperty("MascotLimit", "17");
        require(group.getLimit() == 17, "Lost existing limit");
        settings.setProperty("MascotLimit", "51");
        require(group.getLimit() == 50, "Over-limit preference");
        group.setLimit(51, null);
        require("50".equals(settings.getProperty("MascotLimit")), "Saved out-of-range limit");
        settings.setProperty("Breeding", "false");
        require(app.loadConfiguration("Neuron"), "Pack setup");
        Mascot parent = new Mascot("Neuron");
        var env = NativeFactory.getInstance().getEnvironment();
        LayoutFixture.set(env, new Rectangle(500, 1080, 800, 89));
        var area = parent.getEnvironment().getWorkArea();
        int x = area.getLeft() + 80;
        parent.setAnchor(new Point(x, area.getBottom()));
        group.add(parent);
        group.setLimit(2, parent);
        link(parent);
        parent.setAppearance(false, 35);
        if (parent.supportsGlass()) parent.setAppearance(true, 55);
        require(group.split(parent), "Manual split should work with automatic births disabled");
        animate(group, parent);
        Mascot child = group.latest;
        checkNewborn(parent, child);
        require(!child.isGlass() && child.opacity(false) == 100 && child.opacity(true) == 80,
                "A new pet must start in Normal at full opacity with fresh glass settings");
        child.setAppearance(false, 20);
        require(parent.isGlass() == parent.supportsGlass() && parent.opacity(false) == 35
                && (!parent.supportsGlass() || parent.opacity(true) == 55), "Split changed the parent's appearance");
        parent.setAppearance(false, 100);
        require(child.opacity(false) == 20 && !child.isGlass(), "Changing the parent affected the child");
        require(child.getAnchor().distance(parent.getAnchor()) < 40, "Did not start inside final split frame");
        require(!group.canAdd() && !group.split(parent), "Multiple births in same tick");
        for (int i = 0; i < 4; i++) child.tick();
        require(child.getImage() != null && child.getAnchor().x > x + 15 &&
                child.getAnchor().y < parent.getAnchor().y - 15, "Missing launch arc");
        require(!group.add(new Mascot("LinPianpian")) && group.getCount() == 2, "Cross-pack limit");
        group.setLimit(1, child);
        require(group.getCount() == 1 && parent.getManager() == null && child.getManager() == group,
                "Lowering the limit must retain the selected pet");
        Properties saved = new Properties();
        try (var input = Files.newInputStream(Path.of("conf/settings.properties"))) {
            saved.load(input);
        }
        require("1".equals(saved.getProperty("MascotLimit")) && "false".equals(saved.getProperty("Breeding")),
                "Limit or previous options not persisted");
        group.setLimit(2, child);
        require(!group.split(parent), "Removed parent split again");
        Mascot a = new Mascot("Neuron"), b = new Mascot("Neuron");
        var first = CompletableFuture.supplyAsync(() -> group.add(a));
        var second = CompletableFuture.supplyAsync(() -> group.add(b));
        require(first.join() != second.join() && group.getCount() == 2, "Race for the last slot");
        child.dispose();
        require(group.getCount() == 1 && group.canAdd(), "Deletion did not free one slot");
        Mascot survivor = group.latest;
        LayoutFixture.set(env, new Rectangle(500, 1080, 800, 89));
        var window = env.getActiveIE();
        window.setVisible(true);
        window.set(new Rectangle(500, 300, 600, 300));
        survivor.setImage(ImagePairs.getImage("/Neuron/shime23.png", false));
        survivor.setAnchor(new Point(800, 600));
        var hangingBounds = survivor.getBounds();
        require(hangingBounds.y + survivor.getImage().getPadding().top() == 599, "Missing hanging contact");
        require(group.split(survivor), "Hanging split");
        animate(group, survivor);
        require(!group.latest.isGlass() && group.latest.opacity(false) == 100, "Hanging split inherited appearance");
        require(group.latest.getAnchor().y == hangingBounds.getMaxY() - 1, "Incorrect hanging split origin");
        group.latest.dispose();
        settings.setProperty("Breeding", "true");
        link(survivor);
        survivor.setAppearance(false, 45);
        survivor.setAnchor(new Point(250, 1169));
        survivor.setBehavior(app.getConfiguration("Neuron").buildBehavior("SplitIntoTwo"));
        for (int i = 0; i < 40; i++) survivor.tick();
        require(group.getCount() == 2, "Automatic birth was blocked below cap");
        checkNewborn(survivor, group.latest);
        require(!group.latest.isGlass() && group.latest.opacity(false) == 100 && survivor.opacity(false) == 45,
                "Automatic birth must start in Normal and preserve the parent's opacity");
        survivor.setBehavior(app.getConfiguration("Neuron").buildBehavior("SplitIntoTwo"));
        for (int i = 0; i < 40; i++) survivor.tick();
        require(group.getCount() == 2, "Automatic birth exceeded cap");
    }

    private static void mixedPopulation(Group group, String id, String imageSet) throws Exception {
        group.disposeAll();
        var app = Main.getInstance();
        require(app.loadConfiguration(imageSet), "Cannot load " + imageSet);
        LayoutFixture.set(NativeFactory.getInstance().getEnvironment(), new Rectangle(500, 1080, 800, 89));
        group.setLimit(3, null);
        require(group.addCharacter("mansui"), "Could not add Mansui");
        var mansui = group.latest;
        require(group.addCharacter(id), "Could not add " + id);
        var other = group.latest;
        require(mansui.getImageSet().equals("Neuron") && other.getImageSet().equals(imageSet), "Wrong character added");
        for (var pet : group.members()) {
            pet.setAnchor(new Point(pet == other ? 900 : 700, 1080));
            pet.setBehavior(app.getConfiguration(pet.getImageSet()).buildBehavior("StandUp"));
            pet.tick();
        }
        other.setAppearance(false, 45);
        require(group.split(other) && !group.split(mansui) && !group.addCharacter("mansui")
                && !group.addCharacter(id), "Pending split did not reserve the shared last slot");
        animate(group, other);
        var child = group.latest;
        child.tick();
        require(group.getCount() == 3 && group.getCount("Neuron") == 1 && group.getCount(imageSet) == 2,
                "Expected one Mansui and two " + imageSet);
        require(!group.canAdd() && !group.addCharacter("mansui") && !group.addCharacter(id)
                && !group.split(mansui) && !group.split(other) && !group.split(child), "Mixed group exceeded cap");
        require(other.opacity(false) == 45 && child.opacity(false) == 100 && mansui.opacity(false) == 100,
                "Opacity leaked between characters");
        for (int percent : Manager.SCALE_PERCENTAGES) {
            group.setScalePercent(percent);
            for (var pet : group.members()) {
                String frame = pet == child ? "shime4" : "shime1";
                boolean posePreserved = pet.getImage() == ImagePairs.getImage(
                        "/" + pet.getImageSet() + "/" + frame + ".png", pet.isLookRight());
                require(pet.getBounds().height == Math.round(1.28 * percent) && posePreserved,
                        "Scale lost character pose for " + pet.getImageSet() + " at " + percent);
            }
        }
        group.setScalePercent(100);
        child.dispose();
        require(group.split(mansui), "Deletion did not free a slot for the other character");
        animate(group, mansui);
        group.latest.dispose();
        other.setBehavior(app.getConfiguration(imageSet).buildBehavior("SplitIntoTwo"));
        for (int i = 0; i < 40; i++) other.tick();
        require(group.getCount() == 3 && group.latest.getImageSet().equals(imageSet), "Wrong automatic split target");
    }

    private static void interruption(Group group) throws Exception {
        group.disposeAll();
        var config = Main.getInstance().getConfiguration("Neuron");
        Mascot parent = new Mascot("Neuron");
        parent.setAnchor(new Point(720, 1080));
        group.add(parent);
        parent.setBehavior(config.buildBehavior("StandUp"));
        parent.tick();
        parent.setFollowingMouse(true);
        require(group.split(parent), "Cannot split a following pet");
        parent.tick();
        group.setLimit(1, parent);
        group.setLimit(2, parent);
        require(!parent.isSplitting() && group.canAdd(), "Lowering the limit did not cancel the pending split");
        require(group.split(parent), "Slot not freed");
        parent.tick();
        parent.setBehavior(config.buildBehavior("Dragged"));
        parent.tick();
        require(parent.isDragging() && !parent.isSplitting() && !group.canSplit(parent)
                && group.canAdd(), "Dragging did not cancel");
        parent.setDragging(false);
        parent.setAnchor(new Point(720, 1080));
        parent.setBehavior(config.buildBehavior("StandUp"));
        require(group.split(parent), "Cannot split after interruption");
        for (int i = 0; i < 18; i++) parent.tick();
        group.setScalePercent(60);
        require(parent.getSplit().image().getSize().width == 77, "Stale split frame on resize");
        for (int i = 0; i < 23; i++) parent.tick();
        require(parent.isFollowingMouse() && !group.latest.isFollowingMouse() && group.getCount() == 2,
                "Split changed pursuit or lost child");
        group.latest.dispose();
        require(group.split(parent), "Cannot start final split");
        parent.dispose();
        for (int i = 0; i < 50; i++) parent.tick();
        require(group.getCount() == 0 && group.canAdd(), "Disposed parent left a reservation or spawned a child");
        group.setScalePercent(100);
    }

    private static void liveScale(Group group) throws Exception {
        group.disposeAll();
        var config = Main.getInstance().getConfiguration("Neuron");
        var parent = new Mascot("Neuron");
        group.add(parent);
        parent.setAnchor(new Point(720, 1080));
        parent.setBehavior(config.buildBehavior("StandUp"));
        parent.tick();
        parent.setFollowingMouse(true);
        parent.setPaused(true);
        var original = parent.getBehavior();
        group.setScalePercent(40);
        require(group.split(parent), "Split at reduced scale");
        var child = group.latest;
        child.tick();
        require(child.getBounds().height == 51 && !child.isFollowingMouse() && !child.isPaused(),
                "Child must use global scale and independent state");
        var flight = child.getBehavior();
        Point before = new Point(child.getAnchor());
        group.setScalePercent(120);
        require(child.getAnchor().equals(before), "Resize moved a flying pet");
        child.tick();
        // After two ticks, launch velocity -16 with drag 0.1 and gravity 2 gives -9.16 at 1x.
        int rise = before.y - child.getAnchor().y;
        require(child.getBehavior() == flight && Math.abs(rise - 9.16 * 1.2) < 1,
                "Flight lost during resize " + before + " -> " + child.getAnchor() + " " + child.getBehavior());
        var hit = new Hotspot("Test", new Rectangle(10, 20, 20, 30));
        var pose = new Pose("/Neuron/shime1.png", -1, 0, 1);
        for (int percent : Manager.SCALE_PERCENTAGES) {
            group.setScalePercent(percent);
            int size = (int) Math.round(1.28 * percent);
            require(parent.getBounds().height == size && child.getBounds().width == size &&
                            parent.getBounds().getMaxY() == 1080 && parent.getAnchor().equals(new Point(720, 1080)),
                    "Wrong size or moved feet at " + percent);
            require(parent.isFollowingMouse() && parent.isPaused() && original == parent.getBehavior()
                    && !child.isFollowingMouse() && !child.isPaused() && group.getCount() == 2,
                    "Scale leaked state or replaced a pet");
            child.setLookRight(true);
            int x = child.getAnchor().x;
            for (int i = 0; i < 10; i++) pose.next(child);
            require(child.getAnchor().x == x + percent / 10, "Lost fractional stride");
            require(child.getImage() == ImagePairs.getImage(pose.getImageName(), true), "Mirrored image stale");
            require(hit.contains(child, new Point(size - percent / 5, percent * 3 / 10))
                            && !hit.contains(child, new Point(size - percent / 2, percent * 3 / 10)),
                    "Incorrect hotspot at " + percent);
            Properties saved = new Properties();
            try (var input = Files.newInputStream(Path.of("conf/settings.properties"))) {
                saved.load(input);
            }
            require(Double.parseDouble(saved.getProperty("Scaling")) == percent / 100.0
                    && "2".equals(saved.getProperty("MascotLimit")), "Scale damaged settings");
        }
        group.setScalePercent(100);
        parent.dispose();
        require(child.getManager() == group && group.getCount() == 1, "Child removed with parent");
    }

    public static void main(String[] args) throws Exception {
        Group group = new Group();
        try {
            exercise(group);
            interruption(group);
            liveScale(group);
            mixedPopulation(group, "lin-pianpian", "LinPianpian");
            mixedPopulation(group, "qionghua", "Qionghua");
            System.out.println("Split motion, mixed character cap, six live sizes, independent states and persistence passed");
        } finally {
            group.disposeAll();
        }
    }
}
