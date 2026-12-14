/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot;

import com.group_finity.mascot.config.Configuration;
import com.group_finity.mascot.config.Entry;
import com.group_finity.mascot.image.ImagePairs;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Locale;
import java.util.Properties;
import java.util.ResourceBundle;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import java.util.logging.LogManager;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.xml.parsers.DocumentBuilderFactory;

public final class Main {
    public static final String NAME = "ManSuiCat";
    public static final String VERSION = "0.7.0";
    private static final String PACK = "Neuron";
    private static final Logger log = Logger.getLogger(Main.class.getName());
    private static final Main instance = new Main();
    private final Path data = dataDirectory();
    private final Path settings = data.resolve("conf/settings.properties");
    private final AtomicBoolean exiting = new AtomicBoolean();
    private FileLock instanceLock;
    private final Manager manager = new Manager();
    private final Properties properties = new Properties();
    private volatile Configuration configuration;
    private volatile ResourceBundle languageBundle;
    private JDialog form;

    private static Path dataDirectory() {
        String override = System.getProperty("mansui.data.dir");
        if (override != null) return Path.of(override);
        // Read the Unicode Windows profile path in Java, outside the launcher command line.
        if (System.getProperty("os.name").startsWith("Windows")) {
            String local = System.getenv("LOCALAPPDATA");
            if (local != null && !local.isBlank()) return Path.of(local, NAME);
            return Path.of(System.getProperty("user.home"), "AppData", "Local", NAME);
        }
        return Path.of(".");
    }

    private Main() {
        try (var input = Files.newInputStream(Path.of("conf/logging.properties"))) {
            LogManager.getLogManager().readConfiguration(input);
        } catch (IOException e) {
            log.log(Level.WARNING, "Cannot read logging configuration", e);
        }
    }

    public static Main getInstance() { return instance; }
    public Properties getProperties() { return properties; }
    public ResourceBundle getLanguageBundle() { return languageBundle; }
    public Configuration getConfiguration(String imageSet) { return PACK.equals(imageSet) ? configuration : null; }
    Manager getManager() { return manager; }

    public static void showError(String message) {
        JOptionPane.showMessageDialog(null, message, NAME, JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        try {
            instance.run();
        } catch (Exception e) {
            log.log(Level.SEVERE, "Startup failed", e);
            showError(NAME + " — " + e.getMessage());
            System.exit(1);
        }
    }

    // The OS releases the lock even on a crash. Keep the file in place so
    // simultaneous launches always compete for the same file, including on restart.
    private synchronized boolean claimInstance() throws IOException {
        if (instanceLock != null) return false;
        Files.createDirectories(data);
        var channel = FileChannel.open(data.resolve(NAME + ".lock"),
                StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        try {
            instanceLock = channel.tryLock();
            return instanceLock != null;
        } finally {
            if (instanceLock == null) channel.close();
        }
    }

    public void run() throws Exception {
        if (!claimInstance()) return;
        Path defaults = Path.of("conf/settings.properties");
        try (var input = Files.newInputStream(defaults)) {
            properties.load(input);
        }
        if (Files.isRegularFile(settings) && !Files.isSameFile(settings, defaults)) {
            try (var input = Files.newInputStream(settings)) {
                properties.load(input);
            }
        }
        properties.remove("AlwaysShowShimejiChooser");
        properties.remove("ActiveShimeji");
        languageBundle = language(properties.getProperty("Language", "zh-CN"));
        if (!loadConfiguration(PACK)) System.exit(1);
        var image = ImageIO.read(Path.of("img/icon.png").toFile());
        if (Taskbar.isTaskbarSupported() && Taskbar.getTaskbar().isSupported(Taskbar.Feature.ICON_IMAGE)) {
            Taskbar.getTaskbar().setIconImage(image);
        }
        TrayIcon icon = new TrayIcon(image, NAME);
        icon.setImageAutoSize(true);
        icon.addMouseListener(new MouseAdapter() {
            @Override public void mouseReleased(MouseEvent event) {
                if (event.isPopupTrigger() || SwingUtilities.isRightMouseButton(event)) {
                    showTrayMenu(icon, event.getPoint());
                } else if (SwingUtilities.isLeftMouseButton(event)) {
                    if (manager.getCount() == 0) {
                        createMascot();
                        manager.setExitOnLastRemoved(true);
                    }
                } else if (SwingUtilities.isMiddleMouseButton(event) && event.getClickCount() == 2) {
                    boolean visible = manager.isExitOnLastRemoved();
                    manager.setExitOnLastRemoved(!visible);
                    if (visible) manager.disposeAll();
                    else createMascot();
                }
            }
        });
        createMascot();
        SystemTray.getSystemTray().add(icon);
        manager.start();
    }

    boolean loadConfiguration(String imageSet) {
        if (!PACK.equals(imageSet)) return false;
        try {
            var factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            var parser = factory.newDocumentBuilder();
            var config = new Configuration();
            for (String file : new String[]{"actions.xml", "behaviors.xml"}) {
                var xml = parser.parse(Path.of("img", PACK, "conf", file).toFile());
                config.load(new Entry(xml.getDocumentElement()), PACK);
            }
            config.validate();
            configuration = config;
            return true;
        } catch (Exception e) {
            log.log(Level.SEVERE, "Cannot load " + PACK, e);
            if (languageBundle != null) showError(languageBundle.getString("FailedLoadConfigErrorMessage") + "\n" + e.getMessage());
            return false;
        }
    }

    private void createMascot() {
        if (!manager.canAdd()) return;
        Mascot pet = new Mascot(PACK);
        pet.setAnchor(new Point(-4000, -4000));
        pet.setLookRight(Math.random() < 0.5);
        try {
            pet.setBehavior(configuration.buildBehavior(null, pet));
            manager.add(pet);
        } catch (Exception e) {
            log.log(Level.SEVERE, "Failed to initialize pet", e);
            pet.dispose();
            showError(languageBundle.getString("FailedInitialiseFirstActionErrorMessage") + "\n" + e.getMessage());
        }
    }

    private static ResourceBundle language(String tag) throws IOException {
        try (var loader = new URLClassLoader(new URL[]{Path.of("conf").toUri().toURL()})) {
            return ResourceBundle.getBundle("language", Locale.forLanguageTag(tag), loader);
        }
    }

    private void showTrayMenu(TrayIcon icon, Point cursor) {
        if (form != null) form.dispose();
        form = new JDialog((Frame) null, NAME, false);
        form.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        form.setAlwaysOnTop(true);
        form.setIconImage(icon.getImage());
        var panel = new JPanel(new GridLayout(0, 1, 0, 5));
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));
        form.setContentPane(panel);
        addButton(panel, "CallShimeji", this::createMascot);
        addButton(panel, "FollowCursor", () -> manager.setBehaviorAll("ChaseMouse"));
        addButton(panel, "ReduceToOne", manager::remainOne);
        addButton(panel, "RestoreWindows", () -> NativeFactory.getInstance().getEnvironment().restoreIE());
        var options = new JPopupMenu();
        addToggle(options, "BreedingCloning", "Breeding");
        addToggle(options, "ThrowingWindows", "Throwing");
        addToggle(options, "Multiscreen", "Multiscreen");
        addSubmenu(panel, "AllowedBehaviours", options);
        addButton(panel, "Settings", () -> showSettings(icon));
        var languages = new JPopupMenu();
        for (String tag : ("en-GB ar-SA ca-ES de-DE es-ES fr-FR hr-HR it-IT nl-NL pl-PL pt-BR pt-PT "
                + "ru-RU ro-RO sr-RS fi-FI vi-VN zh-CN zh-TW ko-KR ja-JP").split(" ")) {
            Locale locale = Locale.forLanguageTag(tag);
            var item = new JMenuItem(locale.getDisplayName(locale));
            item.addActionListener(e -> {
                try {
                    languageBundle = language(tag);
                    properties.setProperty("Language", tag);
                    updateConfigFile();
                    form.dispose();
                } catch (IOException ex) {
                    log.log(Level.WARNING, "Cannot load language " + tag, ex);
                }
            });
            languages.add(item);
        }
        addSubmenu(panel, "Language", languages);
        addButton(panel, manager.isPaused() ? "ResumeAnimations" : "PauseAnimations", manager::togglePauseAll);
        addButton(panel, "DismissAll", this::exit);
        form.pack();
        Rectangle area = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int x = Math.max(area.x, Math.min(cursor.x, area.x + area.width) - form.getWidth());
        int y = cursor.y - form.getHeight() < area.y ? Math.max(area.y, cursor.y) : cursor.y - form.getHeight();
        form.setLocation(x, y);
        form.setVisible(true);
    }

    private void addButton(JPanel panel, String label, Runnable action) {
        var button = new JButton(languageBundle.getString(label));
        button.addActionListener(e -> {
            form.dispose();
            action.run();
        });
        panel.add(button);
    }

    private void addSubmenu(JPanel panel, String label, JPopupMenu popup) {
        var button = new JButton(languageBundle.getString(label));
        button.addActionListener(e -> popup.show(button, 0, button.getHeight()));
        panel.add(button);
    }

    private void addToggle(JPopupMenu popup, String label, String key) {
        var item = new JCheckBoxMenuItem(languageBundle.getString(label),
                Boolean.parseBoolean(properties.getProperty(key, "true")));
        item.addActionListener(e -> {
            properties.setProperty(key, Boolean.toString(item.isSelected()));
            updateConfigFile();
        });
        popup.add(item);
    }

    private void showSettings(TrayIcon icon) {
        var dialog = new SettingsWindow(null, true);
        dialog.setIconImage(icon.getImage());
        dialog.display();
        if (dialog.getEnvironmentReloadRequired() || dialog.getImageReloadRequired()) {
            boolean exit = manager.isExitOnLastRemoved();
            manager.setExitOnLastRemoved(false);
            manager.disposeAll();
            if (dialog.getEnvironmentReloadRequired()) {
                NativeFactory.getInstance().getEnvironment().dispose();
                NativeFactory.resetInstance();
            }
            ImagePairs.clear();
            if (loadConfiguration(PACK)) createMascot();
            manager.setExitOnLastRemoved(exit);
        }
        if (dialog.getInteractiveWindowReloadRequired()) NativeFactory.getInstance().getEnvironment().refreshCache();
    }

    synchronized void updateConfigFile() {
        try {
            Files.createDirectories(settings.getParent());
            Path temp = Files.createTempFile(settings.getParent(), "settings", ".tmp");
            try {
                try (var output = Files.newOutputStream(temp)) {
                    properties.store(output, NAME);
                }
                Files.move(temp, settings, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(temp);
            }
        } catch (IOException e) {
            log.log(Level.WARNING, "Cannot save preferences", e);
        }
    }

    public void exit() {
        if (!exiting.compareAndSet(false, true)) return;
        manager.setExitOnLastRemoved(false);
        manager.stop();
        manager.disposeAll();
        System.exit(0);
    }
}
