/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot;

import com.group_finity.mascot.config.Configuration;
import com.group_finity.mascot.config.Entry;
import com.group_finity.mascot.menu.MenuText;
import com.group_finity.mascot.menu.PetMenu;
import com.group_finity.mascot.settings.LoginItem;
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
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.ResourceBundle;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import java.util.logging.LogManager;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.xml.parsers.DocumentBuilderFactory;

public final class Main {
    public static final String NAME = "ManSuiCat";
    public static final String VERSION = "1.3.0";
    private static final Logger log = Logger.getLogger(Main.class.getName());
    private static final Main instance = new Main();
    private final Path data = dataDirectory();
    private final Path settings = data.resolve("conf/settings.properties");
    private final AtomicBoolean exiting = new AtomicBoolean();
    private FileLock instanceLock;
    private final Manager manager = new Manager();
    private final Properties properties = new Properties();
    private final Map<String, Configuration> configurations = new ConcurrentHashMap<>();
    private CharacterCatalog characters;
    private volatile ResourceBundle languageBundle;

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
    public Configuration getConfiguration(String imageSet) { return configurations.get(imageSet); }
    public synchronized CharacterCatalog getCharacters() {
        if (characters == null) {
            try {
                characters = CharacterCatalog.load(Path.of("characters"));
            } catch (IOException error) {
                throw new IllegalStateException("Cannot load character catalog", error);
            }
        }
        return characters;
    }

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
        languageBundle = language(getLanguageTag());
        var catalog = getCharacters();
        for (var character : catalog.characters()) {
            if (!loadConfiguration(character.imageSet())) throw new IOException("Cannot load " + character.id());
        }
        if (!manager.addCharacter(catalog.defaultCharacter().id())) {
            throw new IOException("Cannot create the default character");
        }
        var image = ImageIO.read(Path.of("img/icon.png").toFile());
        if (Taskbar.isTaskbarSupported() && Taskbar.getTaskbar().isSupported(Taskbar.Feature.ICON_IMAGE)) {
            Taskbar.getTaskbar().setIconImage(image);
        }
        TrayIcon icon = new TrayIcon(image, NAME);
        icon.setImageAutoSize(true);
        icon.addMouseListener(new MouseAdapter() {
            @Override public void mouseReleased(MouseEvent event) {
                if (event.isPopupTrigger() || SwingUtilities.isRightMouseButton(event)) {
                    PetMenu.openTray(manager);
                } else if (SwingUtilities.isLeftMouseButton(event)) {
                    if (manager.getCount() == 0) manager.addCharacter(catalog.defaultCharacter().id());
                } else if (SwingUtilities.isMiddleMouseButton(event) && event.getClickCount() == 2) {
                    if (manager.isExitOnLastRemoved()) {
                        manager.setExitOnLastRemoved(false);
                        manager.disposeAll();
                    } else {
                        manager.addCharacter(catalog.defaultCharacter().id());
                    }
                }
            }
        });
        SystemTray.getSystemTray().add(icon);
        manager.start();
        LoginItem.migrateIfNeeded();
    }

    boolean loadConfiguration(String imageSet) {
        try {
            var character = getCharacters().byImageSet(imageSet);
            if (character == null) return false;
            var factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            var parser = factory.newDocumentBuilder();
            var config = new Configuration();
            Path shared = Path.of("characters", "common", "conf");
            Path specific = Path.of("characters", character.id(), "conf");
            for (Path file : List.of(shared.resolve("actions.xml"), specific.resolve("actions.xml"),
                    shared.resolve("behaviors.xml"))) {
                var xml = parser.parse(file.toFile());
                config.load(new Entry(xml.getDocumentElement()), imageSet);
            }
            config.validate();
            configurations.put(imageSet, config);
            return true;
        } catch (Exception e) {
            log.log(Level.SEVERE, "Cannot load character configuration for " + imageSet, e);
            return false;
        }
    }

    private static ResourceBundle language(String tag) throws IOException {
        try (var loader = new URLClassLoader(new URL[]{Path.of("conf").toUri().toURL()})) {
            return ResourceBundle.getBundle("language", Locale.forLanguageTag(tag), loader);
        }
    }

    public String getLanguageTag() {
        String tag = properties.getProperty("Language", "zh-CN");
        return MenuText.tags().contains(tag) ? tag : "zh-CN";
    }

    public void setLanguage(String tag) {
        if (!MenuText.tags().contains(tag)) throw new IllegalArgumentException("Unknown language " + tag);
        try {
            languageBundle = language(tag);
            properties.setProperty("Language", tag);
            EventQueue.invokeLater(com.group_finity.mascot.settings.SettingsWindow::languageChanged);
            updateConfigFile();
        } catch (IOException ex) {
            log.log(Level.WARNING, "Cannot load language " + tag, ex);
        }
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
