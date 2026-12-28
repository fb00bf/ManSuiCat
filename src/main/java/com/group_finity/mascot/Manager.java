/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot;

import com.group_finity.mascot.action.Breed;
import com.group_finity.mascot.ai.AiMonitor;
import com.group_finity.mascot.action.Sequence;
import com.group_finity.mascot.behavior.UserBehavior;
import com.group_finity.mascot.config.Configuration;
import com.group_finity.mascot.exception.ActionInstantiationException;
import com.group_finity.mascot.exception.BehaviorInstantiationException;
import com.group_finity.mascot.exception.CantBeAliveException;
import com.group_finity.mascot.image.ImagePairs;
import com.group_finity.mascot.script.VariableMap;
import java.awt.Point;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Manager {
    private static final Logger log = Logger.getLogger(Manager.class.getName());
    public static final int TICK_INTERVAL = 40;
    public static final int MAX_PETS = 50;
    private static final int DEFAULT_LIMIT = 20;
    public static final List<Integer> SCALE_PERCENTAGES = List.of(20, 40, 60, 80, 100, 120);
    private final List<Mascot> mascots = new ArrayList<>();
    private static final String LIMIT = "MascotLimit";
    private volatile boolean exitOnLastRemoved = true;
    private Thread thread;
    private final AiMonitor ai = new AiMonitor();
    private volatile PetSession session;

    void remember(PetStore store) {
        session = new PetSession(store, this::snapshot);
    }

    void petsChanged() {
        PetSession current = session;
        if (current != null) current.changed();
    }

    void saveBeforeExit() {
        PetSession current = session;
        if (current != null) current.close();
    }

    List<PetStore.Entry> snapshot() {
        synchronized (mascots) {
            if (mascots.isEmpty()) return List.of();
            var layout = NativeFactory.getInstance().getEnvironment().getLayout();
            var catalog = Main.getInstance().getCharacters();
            var records = new ArrayList<PetStore.Entry>();
            for (var pet : mascots) {
                var character = catalog.byImageSet(pet.getImageSet());
                if (character != null) records.add(PetPlacement.capture(pet, character.id(), layout));
            }
            return records;
        }
    }

    public void setExitOnLastRemoved(boolean exitOnLastRemoved) {
        this.exitOnLastRemoved = exitOnLastRemoved;
    }

    public boolean isExitOnLastRemoved() {
        return this.exitOnLastRemoved;
    }

    public void start() {
        if (thread != null && thread.isAlive()) return;
        thread = new Thread(() -> {
            final long interval = TICK_INTERVAL * 1_000_000L;
            long deadline = System.nanoTime() + interval;
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    long remaining = deadline - System.nanoTime();
                    if (remaining > 0) {
                        java.util.concurrent.TimeUnit.NANOSECONDS.sleep(remaining);
                        continue;
                    }
                    // Keep the original cadence. After sleep or a long stall, skip missed frames.
                    if (remaining < -interval) deadline = System.nanoTime();
                    deadline += interval;
                    tick();
                }
            } catch (InterruptedException stopped) {
                Thread.currentThread().interrupt();
            } finally {
                ai.close();
            }
        }, "ManSuiCat-motion");
        thread.start();
    }

    public void stop() {
        if (thread == null || !thread.isAlive()) return;
        thread.interrupt();
        if (thread == Thread.currentThread()) return;
        try {
            thread.join();
        } catch (InterruptedException stopped) {
            Thread.currentThread().interrupt();
        }
    }

    private void tick() {
        synchronized (mascots) {
            NativeFactory.getInstance().getEnvironment().tick();
            // A birth counts immediately but first animates on the next tick.
            List<Mascot> frame = List.copyOf(mascots);
            for (Mascot mascot : frame) mascot.tick();
            boolean linked = false;
            for (Mascot mascot : frame) {
                mascot.apply();
                linked |= mascot.ai().enabled();
            }
            ai.setActive(linked);
            List<java.awt.Rectangle> occupied = linked ? new ArrayList<>() : List.of();
            for (Mascot mascot : frame) mascot.updateSignal(ai, occupied);
        }
        if (this.isExitOnLastRemoved() && getCount() == 0) {
            Main.getInstance().exit();
        }
    }

    public static double scale() {
        try {
            double saved = Double.parseDouble(Main.getInstance().getProperties().getProperty("Scaling", "1"));
            if (saved > 0 && saved <= 8) return saved;
        } catch (NumberFormatException ignored) {
            // Use the original size for invalid preferences.
        }
        return 1;
    }

    public int getScalePercent() {
        return (int) Math.round(scale() * 100);
    }

    public void setScalePercent(int percent) {
        if (!SCALE_PERCENTAGES.contains(percent)) throw new IllegalArgumentException("Invalid scale " + percent);
        double targetScale = percent / 100.0;
        synchronized (mascots) {
            if (targetScale == scale()) return;
            var live = mascots.stream().map(Mascot::getImage).toList();
            var changed = ImagePairs.rescale(targetScale, live);
            Main.getInstance().getProperties().setProperty("Scaling", Double.toString(targetScale));
            for (Mascot pet : mascots) {
                var image = changed.get(pet.getImage());
                if (image != null) pet.resizePose(image);
            }
        }
        Main.getInstance().updateConfigFile();
    }

    public int getLimit() {
        try {
            String saved = Main.getInstance().getProperties().getProperty(LIMIT);
            return saved == null ? DEFAULT_LIMIT : Math.max(1, Math.min(MAX_PETS, Integer.parseInt(saved)));
        } catch (NumberFormatException badLimit) {
            return DEFAULT_LIMIT;
        }
    }

    public void setLimit(int value, Mascot keep) {
        int limit = Math.max(1, Math.min(MAX_PETS, value));
        synchronized (mascots) {
            Main.getInstance().getProperties().setProperty(LIMIT, Integer.toString(limit));
            for (int i = mascots.size() - 1; mascots.size() > limit; i--) {
                Mascot candidate = mascots.get(i);
                if (candidate != keep) candidate.dispose();
            }
            int slots = limit - mascots.size();
            for (Mascot pet : mascots) {
                if (pet.isSplitting() && slots-- <= 0) pet.setSplit(null);
            }
        }
        Main.getInstance().updateConfigFile();
    }

    public boolean canAdd() {
        synchronized (mascots) {
            // An animation reserves a slot without creating an invisible window.
            int used = mascots.size();
            for (Mascot pet : mascots) if (pet.isSplitting()) used++;
            return used < getLimit();
        }
    }

    List<Mascot> members() {
        synchronized (mascots) {
            return List.copyOf(mascots);
        }
    }

    public EnumSet<PetAction> availableActions(Mascot pet) {
        synchronized (mascots) {
            return pet.getManager() == this ? PetAction.available(pet) : EnumSet.noneOf(PetAction.class);
        }
    }

    public boolean play(Mascot pet, PetAction action) {
        // A companion may have left the ledge since the menu's last refresh.
        synchronized (mascots) {
            if (!availableActions(pet).contains(action)) return false;
            try {
                if (!action.start(pet)) return false;
                pet.setFollowingMouse(false);
                return true;
            } catch (ActionInstantiationException | BehaviorInstantiationException | CantBeAliveException error) {
                log.log(Level.WARNING, "Cannot start " + action, error);
                return false;
            }
        }
    }

    public int followIndex(Mascot pet) {
        synchronized (mascots) {
            int index = 0;
            for (Mascot other : mascots) {
                if (other == pet) break;
                if (other.isFollowingMouse()) index++;
            }
            return index;
        }
    }

    /** Add the chosen character independently of the pet that opened the menu. */
    public boolean addCharacter(String id) {
        return create(id, null, null, 0);
    }

    /** Register the entire population before starting the motion clock, even
     * for pets whose first frame will be delayed. Never replay a saved action. */
    boolean restore(List<PetStore.Entry> saved) {
        var catalog = Main.getInstance().getCharacters();
        var pets = saved.stream().filter(e -> catalog.byId(e.character()) != null).limit(getLimit()).toList();
        if (!pets.isEmpty()) {
            var desktop = NativeFactory.getInstance().getEnvironment();
            desktop.init();
            var placement = new PetPlacement(desktop);
            // Space arrivals by 120 ms, capping the whole group at 1.5 s.
            int span = Math.min(120 * (pets.size() - 1), 1500);
            for (var record : pets) {
                int delay = span * getCount() / Math.max(1, pets.size() - 1) / TICK_INTERVAL;
                create(record.character(), record, placement, delay);
            }
        }
        return getCount() > 0 || addCharacter(catalog.defaultCharacter().id());
    }

    private boolean create(String id, PetStore.Entry saved, PetPlacement placement, int delay) {
        var app = Main.getInstance();
        var character = app.getCharacters().byId(id);
        if (character == null || !canAdd()) return false;
        var config = app.getConfiguration(character.imageSet());
        if (config == null) return false;
        var pet = new Mascot(character.imageSet());
        pet.setLookRight(Math.random() < 0.5);
        try {
            if (saved == null) {
                pet.setAnchor(new Point(-4000, -4000));
                pet.setBehavior(config.buildBehavior(null, pet));
            } else {
                var pose = config.motionPose("Falling", 0).getImage().getImage(pet.isLookRight());
                pet.setAnchor(placement.drop(saved, pose));
                pet.restore(saved, delay);
                pet.setBehavior(config.buildBehavior(config.getSchema().getString("Fall")));
            }
            // Animation ticks may reserve the last slot while we prepare the window.
            if (!add(pet)) return false;
            setExitOnLastRemoved(true);
            return true;
        } catch (BehaviorInstantiationException | CantBeAliveException error) {
            log.log(Level.SEVERE, "Cannot create " + id, error);
            pet.dispose();
            var messages = app.getLanguageBundle();
            if (saved == null && messages != null) Main.showError(messages.getString("FailedInitialiseFirstActionErrorMessage")
                    + "\n" + error.getMessage());
            return false;
        }
    }

    public boolean add(Mascot mascot) {
        synchronized (mascots) {
            if (mascots.contains(mascot)) return false;
            if (canAdd()) {
                mascot.setManager(this);
                mascots.add(mascot);
                petsChanged();
                return true;
            }
        }
        mascot.dispose();
        return false;
    }

    // Recheck the menu action under the same lock as births and limit changes.
    public boolean deletePet(Mascot pet) {
        synchronized (mascots) {
            if (mascots.size() <= 1 || !mascots.contains(pet)) return false;
            pet.dispose();
            return true;
        }
    }

    public void remove(Mascot mascot) {
        synchronized (mascots) {
            if (mascots.remove(mascot)) {
                mascot.setManager(null);
                petsChanged();
            }
        }
    }

    public boolean canSplit(Mascot parent) {
        synchronized (mascots) {
            return parent != null && parent.getManager() == this && !parent.isSplitting()
                    && !parent.isDragging() && !parent.isHotspotClicked()
                    && !CompanionActions.busy(parent) && canAdd();
        }
    }

    public boolean split(Mascot parent) {
        synchronized (mascots) {
            if (!canSplit(parent)) return false;
            Configuration config = Main.getInstance().getConfiguration(parent.getImageSet());
            if (config == null) return false;
            var origin = splitOrigin(parent);
            var env = parent.getEnvironment();
            boolean right = env.getWall().isOn(parent.getAnchor()) != parent.isLookRight();
            var area = env.getWorkArea();
            int reach = env.bodyHeight();
            if (origin.x - area.getLeft() < reach) right = true;
            if (area.getRight() - origin.x < reach) right = false;
            // Paused parents have no animation ticks. Their child is still independent.
            if (parent.isPaused()) {
                return launch(parent, config, origin, right);
            }
            try {
                if (config.buildAction("Divide1", Map.of()) instanceof Breed divide) {
                    parent.setSplit(new SplitAnimation(parent, divide.frames(), right));
                    return true;
                }
            } catch (ActionInstantiationException error) {
                log.log(Level.WARNING, "Missing split frames", error);
            }
            return launch(parent, config, origin, right);
        }
    }

    private static Point splitOrigin(Mascot parent) {
        // A hanging pet is drawn below its logical anchor.
        var bounds = parent.getBounds();
        return bounds.isEmpty() ? new Point(parent.getAnchor())
                : new Point(bounds.x + bounds.width / 2, bounds.y + bounds.height);
    }

    void finishSplit(Mascot parent, SplitAnimation split) {
        synchronized (mascots) {
            if (parent.getSplit() != split || parent.getManager() != this) return;
            parent.setSplit(null);
            var config = Main.getInstance().getConfiguration(parent.getImageSet());
            if (config == null || !canSplit(parent)) return;
            // In shime46 the second face is roughly one third across the canvas.
            var box = split.bounds(parent);
            var origin = new Point(box.x + (split.right ? 2 : 1) * box.width / 3, box.y + box.height);
            launch(parent, config, origin, split.right);
        }
    }

    private boolean launch(Mascot parent, Configuration config, Point origin, boolean right) {
        boolean hanging = parent.getEnvironment().getCeiling().isOn(parent.getAnchor());
        Mascot child = new Mascot(parent.getImageSet());
        try {
            // Fall.hasNext considers a touch on a floor or wall a completed landing.
            child.setAnchor(new Point(origin.x + (right ? 1 : -1), origin.y - 1));
            child.setLookRight(right);
            var flight = config.buildAction("Falling", Map.of(
                    "InitialVX", right ? "12" : "-12", "InitialVY", hanging ? "0" : "-16"));
            var landing = config.buildAction("Bouncing", Map.of());
            var action = new Sequence(config.getSchema(), new VariableMap(), flight, landing);
            child.setBehavior(new UserBehavior("Divided", action, config, true));
            return add(child);
        } catch (ActionInstantiationException | CantBeAliveException error) {
            log.log(Level.WARNING, "Cannot split " + parent, error);
        }
        child.dispose();
        return false;
    }

    public void setBehaviorAll(String name) {
        synchronized (mascots) {
            for (Mascot pet : List.copyOf(mascots)) {
                try {
                    var config = Main.getInstance().getConfiguration(pet.getImageSet());
                    pet.setBehavior(config.buildBehavior(config.getSchema().getString(name)));
                } catch (BehaviorInstantiationException | CantBeAliveException error) {
                    log.log(Level.SEVERE, "Cannot start " + name, error);
                    var messages = Main.getInstance().getLanguageBundle();
                    Main.showError(messages.getString("FailedSetBehaviourErrorMessage") + "\n"
                            + error.getMessage() + "\n" + messages.getString("SeeLogForDetails"));
                    pet.dispose();
                }
            }
        }
    }

    public void remainOne() {
        synchronized (mascots) {
            for (int i = mascots.size() - 1; i > 0; i--) mascots.get(i).dispose();
            if (!mascots.isEmpty()) mascots.get(0).setSplit(null);
        }
    }

    public void togglePauseAll() {
        synchronized (mascots) {
            boolean pause = !isPaused();
            for (Mascot pet : mascots) pet.setPaused(pause);
        }
    }

    public boolean isPaused() {
        synchronized (mascots) {
            return !mascots.isEmpty() && mascots.get(0).isPaused();
        }
    }

    public int getCount() {
        return getCount(null);
    }

    public int getCount(String imageSet) {
        synchronized (mascots) {
            if (imageSet == null) return mascots.size();
            int count = 0;
            for (Mascot pet : mascots) if (imageSet.equals(pet.getImageSet())) count++;
            return count;
        }
    }

    public void disposeAll() {
        synchronized (mascots) {
            for (int i = mascots.size() - 1; i >= 0; i--) mascots.get(i).dispose();
        }
    }
}
