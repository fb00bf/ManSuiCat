package com.group_finity.mascot.settings;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.concurrent.TimeUnit;

/** The signed launcher owns the native login item. Only macOS 11–12 create a plist. */
final class PlatformLoginItem extends LoginItem {
    private static final String LABEL = "org.mansui.cat.login";
    private final Path file;
    private final Path launcher;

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
        this.launcher = app.resolve("Contents/MacOS/ManSuiCat");
    }

    @Override Status apply(Boolean desired) throws IOException {
        if (!usesNativeLogin()) return super.apply(desired);
        Status result = request(desired == null ? "status" : desired ? "enable" : "disable");
        if (desired != null && !result.needsApproval() && desired != result.active()) {
            throw new IOException("macOS did not apply the login item setting");
        }
        if (registered()) {
            if (result == Status.ENABLED || Boolean.FALSE.equals(desired)) {
                // Approval can arrive after the user returns from System Settings.
                remove();
            } else if (request("legacy-status") == Status.ENABLED) {
                // Leave the old item switchable while the new registration is pending.
                return result.needsApproval() ? Status.LEGACY_PENDING_APPROVAL : Status.ENABLED;
            }
        }
        return result;
    }

    @Override void migrate() throws IOException {
        // Only migrate a matching v1.0.0 entry for this exact application path.
        if (!registered()) return;
        if (request("migrate") == Status.ENABLED && registered()) remove();
    }

    private Status request(String action) throws IOException {
        Process process = new ProcessBuilder(launcher.toString(), "--login-item", action)
                .redirectError(ProcessBuilder.Redirect.INHERIT).start();
        try (var output = process.getInputStream()) {
            if (!process.waitFor(8, TimeUnit.SECONDS)) {
                throw new IOException("Timed out waiting for the macOS login item");
            }
            if (process.exitValue() != 0) throw new IOException("macOS login item failed: " + action);
            String response = new String(output.readNBytes(32), StandardCharsets.UTF_8).strip();
            return switch (response) {
                case "enabled" -> Status.ENABLED;
                case "disabled" -> Status.DISABLED;
                case "approval" -> Status.REQUIRES_APPROVAL;
                default -> throw new IOException("Unexpected macOS login status: " + response);
            };
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted waiting for the macOS login item", e);
        } finally {
            if (process.isAlive()) process.destroyForcibly();
        }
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
