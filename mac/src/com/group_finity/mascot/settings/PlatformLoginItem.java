package com.group_finity.mascot.settings;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/** A user LaunchAgent runs once at the next graphical login, including on macOS 11–12. */
final class PlatformLoginItem extends LoginItem {
    private static final String LABEL = "org.mansui.cat.login";
    private final Path file;

    static PlatformLoginItem forJar(Path jar, Path home) throws IOException {
        if (!jar.endsWith("Contents/Resources/java/ManSuiCat.jar")) throw new IOException("Missing Mac bundle");
        Path app = jar.getParent().getParent().getParent().getParent();
        if (app == null || !app.getFileName().toString().endsWith(".app")
                || !Files.isRegularFile(app.resolve("Contents/MacOS/ManSuiCat"))
                || app.toString().contains("/AppTranslocation/")) {
            throw new IOException("Move ManSuiCat to Applications before enabling login");
        }
        return new PlatformLoginItem(home.resolve("Library/LaunchAgents/" + LABEL + ".plist"), app);
    }

    private PlatformLoginItem(Path file, Path app) {
        super("""
                <?xml version="1.0" encoding="UTF-8"?>
                <plist version="1.0">
                <dict>
                    <key>Label</key><string>%s</string>
                    <key>LimitLoadToSessionType</key><string>Aqua</string>
                    <key>ProgramArguments</key>
                    <array><string>/usr/bin/open</string><string>-g</string><string>%s</string></array>
                    <key>RunAtLoad</key><true/>
                </dict>
                </plist>
                """.formatted(LABEL, app.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")));
        this.file = file;
    }

    @Override String read() throws IOException {
        if (Files.notExists(file, LinkOption.NOFOLLOW_LINKS)) return null;
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS) || Files.size(file) > 65536)
            throw new IOException("Unexpected launch agent file");
        return Files.readString(file);
    }

    @Override void create() throws IOException {
        Files.createDirectories(file.getParent());
        Files.writeString(file, entry, StandardOpenOption.CREATE_NEW);
    }

    @Override void remove() throws IOException {
        Files.deleteIfExists(file);
    }
}
