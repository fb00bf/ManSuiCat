package com.group_finity.mascot;

import com.group_finity.mascot.ai.AiClient;
import com.group_finity.mascot.ai.AiState;
import com.group_finity.mascot.menu.MenuText;
import com.group_finity.mascot.menu.PetMenu;
import java.awt.Container;
import java.awt.EventQueue;
import java.awt.Frame;
import java.awt.SystemTray;
import java.awt.Window;
import java.awt.event.MouseEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JWindow;

/** Live startup with migrated preferences and the real tray listener, isolated from the user's data. */
public final class StartupTest {
    private static JButton button(Container parent, String text) {
        for (var child : parent.getComponents()) {
            if (child instanceof JButton b && text.equals(b.getText())) return b;
            if (child instanceof Container nested) {
                var match = button(nested, text);
                if (match != null) return match;
            }
        }
        return null;
    }

    private static void launch(Path state, String phase) throws Exception {
        boolean duplicate = phase.equals("duplicate");
        var builder = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-Dapple.awt.UIElement=true", "-Dmansui.data.dir=" + state.toAbsolutePath(),
                "-Djava.util.logging.config.file=conf/logging.properties",
                "-cp", System.getProperty("java.class.path"),
                duplicate ? Main.class.getName() : StartupTest.class.getName());
        String library = System.getProperty("mansui.dock.library");
        if (library != null) builder.command().add(1, "-Dmansui.dock.library=" + library);
        if (!duplicate) builder.command().add(phase);
        builder.environment().put("CODEX_HOME", state.resolve("codex").toString());
        builder.environment().put("DSH_HOME", state.resolve("harness").toString());
        var child = builder.inheritIO().start();
        if (!child.waitFor(duplicate ? 6 : 30, TimeUnit.SECONDS)) {
            child.destroyForcibly();
            throw new AssertionError(phase + " launch did not exit");
        }
        if (child.exitValue() != 0) throw new AssertionError(phase + " launch failed");
    }

    private static void awaitVisible(int count) throws Exception {
        var visible = new AtomicBoolean();
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (!visible.get() && System.nanoTime() < deadline) {
            Thread.sleep(40);
            EventQueue.invokeAndWait(() -> visible.set(Arrays.stream(Window.getWindows())
                    .filter(w -> w instanceof JWindow && w.isShowing() && w.getWidth() == 102).count() == count));
        }
        if (!visible.get()) throw new AssertionError("Expected " + count + " visible pets at 80% scaling");
    }

    private static void checkRestored(Path state, Main app) throws Exception {
        var manager = app.getManager();
        var pets = manager.members();
        if (pets.size() != 3 || manager.getScalePercent() != 80 || manager.getLimit() != 3
                || !"zh-CN".equals(app.getLanguageTag())) throw new AssertionError("Restart lost global settings or pets");
        var first = pets.get(0);
        var lin = pets.get(1);
        var copy = pets.get(2);
        if (!first.getImageSet().equals("Neuron") || !lin.getImageSet().equals("LinPianpian")
                || !copy.getImageSet().equals("Neuron") || !first.isFollowingMouse()
                || lin.isFollowingMouse() || copy.isFollowingMouse()
                || first.opacity(false) != 65 || lin.opacity(false) != 75 || copy.opacity(false) != 90
                || first.isGlass() || copy.isGlass() || lin.isGlass() != lin.supportsGlass()
                || (lin.supportsGlass() && lin.opacity(true) != 55)) {
            throw new AssertionError("Restart lost pet order, appearance or mouse following");
        }
        if (!first.ai().enabled() || first.ai().client() != AiClient.CODEX || first.ai().shows(AiState.WORKING)
                || !lin.ai().enabled() || lin.ai().client() != AiClient.DEEPSEEK || lin.ai().shows(AiState.ASKING)
                || copy.ai().enabled() || copy.ai().client() != AiClient.DEEPSEEK || copy.ai().shows(AiState.UNREAD)
                || !copy.ai().shows(AiState.WORKING) || !first.ai().shows(AiState.UNREAD)) {
            throw new AssertionError("Restart lost per-pet AI settings");
        }
        awaitVisible(3);
        Path file = state.resolve("conf/pets.json");
        var bytes = Files.readAllBytes(file);
        var modified = Files.getLastModifiedTime(file);
        launch(state, "duplicate");
        app.run();
        if (!modified.equals(Files.getLastModifiedTime(file)) || !Arrays.equals(bytes, Files.readAllBytes(file))
                || !pets.equals(manager.members())) {
            throw new AssertionError("Duplicate launch rewrote saved pets or replaced live pets");
        }
        EventQueue.invokeAndWait(() -> button(new PetMenu(new JPanel(), lin, manager), "退出").doClick(0));
        throw new AssertionError("Restored instance did not exit");
    }

    public static void main(String[] args) {
        try {
            if (args.length == 0) {
                // The real Quit handler terminates the process. Relaunch against the same isolated data.
                var state = Files.createTempDirectory(Path.of("."), "state").toAbsolutePath();
                var file = Files.createDirectory(state.resolve("conf")).resolve("settings.properties");
                Files.writeString(file, "Language=en-GB\nScaling=0.8\nMascotLimit=4\nBreeding=false\nThrowing=false\nActiveShimeji=Weuron\n");
                launch(state, "initial");
                launch(state, "restored");
                System.out.println("Quit, restore, visible duplicate characters and single-instance protection passed.");
                return;
            }
            var state = Path.of(System.getProperty("mansui.data.dir"));
            var file = state.resolve("conf/settings.properties");
            var defaults = Path.of("conf/settings.properties");
            var before = Files.readString(defaults);
            var app = Main.getInstance();
            app.run();
            if (args[0].equals("restored")) {
                checkRestored(state, app);
                return;
            }
            var manager = app.getManager();
            if (manager.getCount("Neuron") != 1 || manager.getScalePercent() != 80 || manager.getLimit() != 4
                    || !"en-GB".equals(app.getLanguageTag())) {
                throw new AssertionError("First launch or preference migration failed");
            }
            var original = manager.members().get(0);
            launch(state, "duplicate");
            app.run();
            manager.setLimit(3, manager.members().get(0));
            var saved = new Properties();
            try (var in = Files.newInputStream(file)) { saved.load(in); }
            if (!"3".equals(saved.getProperty("MascotLimit")) || !before.equals(Files.readString(defaults))) {
                throw new AssertionError("Preferences must be stored separately");
            }
            EventQueue.invokeAndWait(() -> {
                for (Window w : Window.getWindows()) {
                    if (w.isVisible() && (w instanceof Frame || w instanceof JDialog)) {
                        throw new AssertionError("Unexpected startup window");
                    }
                }
                if (SystemTray.getSystemTray().getTrayIcons().length != 1) throw new AssertionError("Duplicate tray");
                var icon = SystemTray.getSystemTray().getTrayIcons()[0];
                if (!"ManSuiCat".equals(icon.getToolTip()) || icon.getImage().getWidth(null) != 128) {
                    throw new AssertionError("Tray branding");
                }
                var click = new MouseEvent(new JPanel(), MouseEvent.MOUSE_RELEASED,
                        System.currentTimeMillis(), 0, 240, 60, 1, false, MouseEvent.BUTTON1);
                for (var listener : icon.getMouseListeners()) listener.mouseReleased(click);
                if (manager.getCount() != 1 || manager.members().get(0) != original) {
                    throw new AssertionError("Reopening replaced or added a pet");
                }
                var event = new MouseEvent(new JPanel(), MouseEvent.MOUSE_RELEASED,
                        System.currentTimeMillis(), 0, 240, 60, 1, true, MouseEvent.BUTTON3);
                for (var listener : icon.getMouseListeners()) listener.mouseReleased(event);
                var tray = Arrays.stream(Window.getWindows()).filter(w -> w instanceof PetMenu && w.isShowing())
                        .map(PetMenu.class::cast).findFirst().orElseThrow();
                if (tray.getContentPane().getComponentCount() != 7 || button(tray, "Add") == null
                        || button(tray, "Settings") == null
                        || PetMenu.isOpenFor(original)) {
                    throw new AssertionError("Unexpected tray controls or paused pet");
                }
                button(tray, MenuText.get("en-GB", "language")).doClick(0);
                var choices = Arrays.stream(tray.getOwnedWindows()).filter(w -> w instanceof JWindow && w.isShowing())
                        .findFirst().orElseThrow();
                button(choices, MenuText.name("zh-CN")).doClick(0);
                if (tray.isDisplayable() || manager.getCount() != 1 || manager.members().get(0) != original) {
                    throw new AssertionError("Language change replaced or added a pet");
                }
                for (var listener : icon.getMouseListeners()) listener.mouseReleased(event);
                var addMenu = Arrays.stream(Window.getWindows()).filter(w -> w instanceof PetMenu && w.isShowing())
                        .map(PetMenu.class::cast).findFirst().orElseThrow();
                button(addMenu, "添加").doClick(0);
                var picker = Arrays.stream(addMenu.getOwnedWindows()).filter(Window::isShowing).findFirst().orElseThrow();
                button(picker, "林翩翩").doClick(0);
                if (manager.getCount("LinPianpian") != 1 || manager.getCount() != 2 || !manager.members().contains(original)) {
                    throw new AssertionError("Tray did not add Lin Pianpian alongside Man Sui");
                }
            });
            // Wait for the first animation tick and AppKit's window handoff.
            awaitVisible(2);
            saved.clear();
            try (var in = Files.newInputStream(file)) { saved.load(in); }
            if (!"zh-CN".equals(saved.getProperty("Language")) || !"3".equals(saved.getProperty("MascotLimit"))
                    || !before.equals(Files.readString(defaults))) {
                throw new AssertionError("Language preference was not saved independently");
            }
            EventQueue.invokeAndWait(() -> {
                var menu = new PetMenu(new JPanel(), original, manager);
                if (button(menu, "语言") == null || button(menu, "动作") == null
                        || button(menu, "设置") == null || button(menu, "退出") == null) {
                    throw new AssertionError("Tray language did not update the pet menu");
                }
                if (!manager.addCharacter("mansui")) throw new AssertionError("Could not add a second Man Sui");
                var lin = manager.members().get(1);
                var copy = manager.members().get(2);
                original.setFollowingMouse(true);
                original.setAppearance(false, 65);
                original.ai().setShown(AiState.WORKING, false);
                original.ai().setEnabled(true);
                lin.setAppearance(false, 75);
                if (lin.supportsGlass()) lin.setAppearance(true, 55);
                lin.ai().setClient(AiClient.DEEPSEEK);
                lin.ai().setShown(AiState.ASKING, false);
                lin.ai().setEnabled(true);
                copy.setAppearance(false, 90);
                copy.ai().setClient(AiClient.DEEPSEEK);
                copy.ai().setShown(AiState.UNREAD, false);
                // Quit on the same EDT turn, before the coalesced save can fire.
                System.out.println("Single instance, tray, language persistence and pet menu passed. Testing exit.");
                button(menu, "退出").doClick(0);
                throw new AssertionError("Exit did not terminate the application");
            });
        } catch (Throwable error) {
            error.printStackTrace();
            System.exit(1);
        }
    }
}
