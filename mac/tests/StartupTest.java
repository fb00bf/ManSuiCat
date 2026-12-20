package com.group_finity.mascot;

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

    private static void checkSecondLaunch(Path state) throws Exception {
        var second = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-Dapple.awt.UIElement=true", "-Dmansui.data.dir=" + state.toAbsolutePath(),
                "-cp", System.getProperty("java.class.path"), Main.class.getName()).inheritIO().start();
        if (!second.waitFor(6, TimeUnit.SECONDS)) {
            second.destroyForcibly();
            throw new AssertionError("Duplicate launch did not exit");
        }
        if (second.exitValue() != 0) throw new AssertionError("Second launch was not a clean no-op");
    }

    public static void main(String[] args) {
        try {
            var state = Files.createTempDirectory(Path.of("."), "state");
            System.setProperty("mansui.data.dir", state.toAbsolutePath().toString());
            var file = Files.createDirectory(state.resolve("conf")).resolve("settings.properties");
            Files.writeString(file, "Language=en-GB\nScaling=0.8\nMascotLimit=4\nBreeding=false\nThrowing=false\nActiveShimeji=Weuron\n");
            var defaults = Path.of("conf/settings.properties");
            var before = Files.readString(defaults);
            var app = Main.getInstance();
            app.run();
            var manager = app.getManager();
            if (manager.getCount("Neuron") != 1 || manager.getScalePercent() != 80 || manager.getLimit() != 4
                    || !"en-GB".equals(app.getLanguageTag())) {
                throw new AssertionError("First launch or preference migration failed");
            }
            var original = manager.members().get(0);
            checkSecondLaunch(state);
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
            var bothVisible = new AtomicBoolean();
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
            while (!bothVisible.get() && System.nanoTime() < deadline) {
                Thread.sleep(40);
                EventQueue.invokeAndWait(() -> bothVisible.set(Arrays.stream(Window.getWindows())
                        .filter(w -> w instanceof JWindow && w.isShowing() && w.getWidth() == 102).count() == 2));
            }
            if (!bothVisible.get()) throw new AssertionError("Expected both pets on screen at 80% scaling");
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
