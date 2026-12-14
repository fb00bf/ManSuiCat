package com.group_finity.mascot;

import com.group_finity.mascot.menu.PetMenu;
import java.awt.EventQueue;
import java.awt.Frame;
import java.awt.SystemTray;
import java.awt.Window;
import java.awt.event.MouseEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;

/** Live startup with migrated preferences and the real tray listener, isolated from the user's data. */
public final class StartupTest {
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
            Files.writeString(file, "Scaling=0.8\nMascotLimit=4\nBreeding=false\nThrowing=false\nActiveShimeji=Weuron\n");
            var defaults = Path.of("conf/settings.properties");
            var before = Files.readString(defaults);
            var app = Main.getInstance();
            app.run();
            var manager = app.getManager();
            if (manager.getCount("Neuron") != 1 || manager.getScalePercent() != 80 || manager.getLimit() != 4) {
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
                boolean found = false;
                for (var window : Window.getWindows()) {
                    if (window instanceof JDialog dialog && dialog.isVisible() && "ManSuiCat".equals(dialog.getTitle())) {
                        found = true;
                        ((JButton) dialog.getContentPane().getComponent(0)).doClick(0);
                    }
                }
                if (!found) throw new AssertionError("Tray controls");
                if (manager.getCount() != 2) throw new AssertionError("Explicit add failed");
                var menu = new PetMenu(new JPanel(), original, manager);
                for (var row : menu.getContentPane().getComponents()) {
                    if (row instanceof JButton button && "退出".equals(button.getText())) {
                        System.out.println("Single instance, tray, settings and explicit add passed. Testing exit with two pets.");
                        button.doClick(0);
                    }
                }
                throw new AssertionError("Exit did not terminate the application");
            });
        } catch (Throwable error) {
            error.printStackTrace();
            System.exit(1);
        }
    }
}
