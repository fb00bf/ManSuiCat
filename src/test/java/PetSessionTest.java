package com.group_finity.mascot;

import com.group_finity.mascot.PetStore.Entry;
import com.group_finity.mascot.ai.AiClient;
import com.group_finity.mascot.ai.AiState;
import com.group_finity.mascot.environment.DesktopLayout;
import com.group_finity.mascot.environment.LayoutFixture;
import com.group_finity.mascot.image.ImagePairs;
import java.awt.Point;
import java.awt.Rectangle;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/** Exercise real character packs with deterministic fake displays, without starting AI readers. */
public final class PetSessionTest {
    private static final Entry FIRST = new Entry("mansui", true, 45, 55, true,
            true, AiClient.DEEPSEEK, false, true, false, "Test", .25);

    private static Entry normal(String character, String display, double x) {
        return new Entry(character, false, 100, 80, false, false, AiClient.CODEX,
                true, true, true, display, x);
    }

    private static void require(boolean ok, String reason) {
        if (!ok) throw new AssertionError(reason);
    }

    private static void awaitSave(PetStore store, List<Entry> expected) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (!store.load().equals(expected) && System.nanoTime() < deadline) Thread.sleep(20);
        require(store.load().equals(expected), "Event save mismatch " + store.load() + " vs " + expected);
    }

    private static void lifecycle(PetStore store) throws Exception {
        var desktop = NativeFactory.getInstance().getEnvironment();
        LayoutFixture.set(desktop, new Rectangle(500, 1080, 800, 89));
        var group = new Manager();
        try {
            require(group.restore(List.of(normal("uninstalled", "", 0), FIRST,
                    normal("lin-pianpian", "Test", .75), normal("mansui", "Test", .25))), "Startup failed");
            var pets = group.members();
            require(pets.size() == 3 && group.getCount("Neuron") == 2, "Lost duplicate or restored unknown pet");
            var first = pets.get(0);
            var lin = pets.get(1);
            var copy = pets.get(2);
            require(first.getAnchor().equals(new Point(450, 40)) && lin.getAnchor().equals(new Point(1350, 40))
                    && Math.abs(copy.getAnchor().x - 450) > 30, "Wrong or overlapping arrivals");
            require(first.isGlass() == first.supportsGlass() && first.opacity(false) == 45 && first.opacity(true) == 55
                    && first.isFollowingMouse() && first.ai().enabled() && first.ai().client() == AiClient.DEEPSEEK
                    && !first.ai().shows(AiState.WORKING) && first.ai().shows(AiState.ASKING)
                    && !first.ai().shows(AiState.UNREAD), "Lost preferences");
            require(!copy.ai().enabled() && !copy.isFollowingMouse() && copy.opacity(false) == 100, "Shared duplicate state");
            for (int frame = 0; frame <= 6; frame++) {
                for (var pet : pets) pet.tick();
                require(first.getImage() != null && (lin.getImage() != null) == (frame >= 3)
                        && (copy.getImage() != null) == (frame >= 6), "Arrival timing at frame " + frame);
            }
            group.remember(store);
            first.setFollowingMouse(false);
            first.ai().setEnabled(false);
            lin.setAppearance(false, 40);
            awaitSave(store, group.snapshot());
            var saved = store.load();
            lin.setAnchor(new Point(900, 1080));
            Thread.sleep(650);
            require(store.load().equals(saved), "Motion should not trigger periodic saves");
            lin.ai().setShown(AiState.ASKING, false);
            awaitSave(store, group.snapshot());
            require(group.deletePet(copy) && !group.deletePet(copy), "Duplicate deletion");
            awaitSave(store, group.snapshot());
            lin.setPaused(true);
            require(group.split(lin), "Split failed");
            awaitSave(store, group.snapshot());
            require(store.load().get(2).normalOpacity() == 100 && store.load().get(2).asking(), "Newborn inherited settings");

            // Quit during a climb, before the last preference edits have been written.
            var w = desktop.getActiveIE();
            w.setVisible(true);
            w.set(new Rectangle(540, 240, 420, 500));
            first.setAnchor(new Point(540, 410));
            first.setImage(ImagePairs.getImage("/Neuron/shime13.png", true));
            first.setLookRight(true);
            first.setAppearance(false, 65);
            first.ai().setShown(AiState.ASKING, false);
            lin.setFollowingMouse(true);
            var expected = group.snapshot();
            require(expected.get(0).x() == .3, "Wrong climbing position");
            group.saveBeforeExit();
            group.disposeAll();
            group.saveBeforeExit();
            require(store.load().equals(expected), "Final save lost edits or was overwritten on disposal");
        } finally {
            group.saveBeforeExit();
            group.disposeAll();
        }

        desktop.getActiveIE().setVisible(false);
        var restarted = new Manager();
        try {
            require(restarted.restore(store.load()) && restarted.getCount() == 3, "Restart");
            var pet = restarted.members().get(0);
            require(pet.getAnchor().equals(new Point(540, 40)) && pet.opacity(false) == 65
                    && !pet.ai().enabled() && pet.ai().client() == AiClient.DEEPSEEK && !pet.ai().shows(AiState.ASKING)
                    && !restarted.members().get(1).isPaused() && restarted.members().get(1).isFollowingMouse(),
                    "Unexpected restart state");
            for (int i = 0; i < 150 && pet.getAnchor().y < 1080; i++) pet.tick();
            require(pet.getAnchor().equals(new Point(540, 1080)), "Did not land on current platform " + pet.getAnchor());
            require(restarted.split(pet) && restarted.snapshot().size() == 3, "Saved an unborn split");
        } finally {
            restarted.disposeAll();
        }
    }

    private static void displays() throws Exception {
        var desktop = NativeFactory.getInstance().getEnvironment();
        var left = new Rectangle(-1440, 120, 1440, 780);
        var main = new Rectangle(0, 35, 1920, 1120);
        var layout = new DesktopLayout(Map.of("left", left, "main", main,
                "above", new Rectangle(0, -965, 1920, 1000)), List.of());
        LayoutFixture.set(desktop, layout);
        var group = new Manager();
        try {
            var saved = List.of(normal("mansui", "left", .75), normal("lin-pianpian", "main", .5),
                    normal("qionghua", "above", .3));
            require(group.restore(saved), "Multiple screens");
            require(group.getCount("Qionghua") == 1, "Missing Qionghua after restore");
            var first = group.members().get(0);
            require(first.getAnchor().equals(new Point(-360, 121)), "Negative display origin");
            for (int i = 0; i < 5; i++) for (var pet : group.members()) pet.tick();
            require(group.snapshot().equals(saved), "Display changed while entering from above " + group.snapshot());
            for (int i = 0; i < 150 && first.getAnchor().y < 900; i++) first.tick();
            require(first.getAnchor().equals(new Point(-360, 900)), "Missed shorter screen " + first.getAnchor());
            var pose = ImagePairs.getImage("/Neuron/shime4.png", false);
            var placement = new PetPlacement(layout, "main", new Rectangle());
            require(placement.drop(normal("mansui", "removed", .25), pose).equals(new Point(480, 36)),
                    "Removed monitor did not map to primary");
            require(placement.drop(normal("mansui", "left", 0), pose).x > -1440
                    && placement.drop(normal("mansui", "left", 1), pose).x < 0, "Unreachable edge position");
        } finally {
            group.disposeAll();
        }
    }

    private static void limits() {
        var settings = Main.getInstance().getProperties();
        var group = new Manager();
        try {
            settings.setProperty("MascotLimit", "1");
            require(group.restore(List.of(normal("unknown", "", 0))) && group.getCount("Neuron") == 1, "Default pet");
            require(!group.deletePet(group.members().get(0)) && group.getCount() == 1, "Deleted last pet");
            group.disposeAll();
            settings.setProperty("MascotLimit", "2");
            require(group.restore(Collections.nCopies(3, normal("lin-pianpian", "main", .5)))
                    && group.getCount("LinPianpian") == 2, "Saved population exceeded limit");
            group.disposeAll();
            settings.setProperty("MascotLimit", "50");
            require(group.restore(Collections.nCopies(51, normal("mansui", "main", .5)))
                    && group.getCount() == 50 && group.snapshot().size() == 50, "Wrong population at startup");
            var last = group.members().get(49);
            require(!group.canAdd() && !group.addCharacter("lin-pianpian") && !group.split(last),
                    "Added a 51st pet");
            for (int t = 0; t < 38; t++) last.tick();
            require(last.getImage() != null, "Arrival took longer than 1.5 seconds");
        } finally {
            group.disposeAll();
        }
    }

    public static void main(String[] args) throws Exception {
        var app = Main.getInstance();
        app.getProperties().setProperty("Breeding", "false");
        for (var character : app.getCharacters().characters()) {
            require(app.loadConfiguration(character.imageSet()), "Character setup " + character.id());
        }
        NativeFactory.getInstance().getEnvironment().init();
        lifecycle(new PetStore(Files.createTempDirectory(Path.of("."), "pet-session")));
        displays();
        limits();
        System.out.println("Pet restart, per-copy options, event saves, exit, missing window, display changes and limits passed");
    }
}
