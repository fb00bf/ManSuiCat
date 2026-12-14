package com.group_finity.mascot.settings;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.concurrent.TimeUnit;
import java.util.function.IntConsumer;

/** Called only after an explicit click on an available update. */
final class UpdateInstaller {
    private UpdateInstaller() {}
    static final URI RELEASES = URI.create("https://github.com/fb00bf/ManSuiCat/releases/latest");

    enum Edition {
        MAC("macos-arm64.zip"), SETUP("windows-x64-setup.exe"), PORTABLE("windows-x64-portable.zip"), MANUAL("");
        final String suffix;
        Edition(String suffix) { this.suffix = suffix; }
    }

    static Path jar() {
        try {
            return Path.of(UpdateInstaller.class.getProtectionDomain().getCodeSource().getLocation().toURI())
                    .toAbsolutePath().normalize();
        } catch (Exception e) {
            return Path.of(".");
        }
    }

    static Edition edition(Path jar) {
        if (jar.endsWith("Contents/Resources/java/ManSuiCat.jar")) {
            if (jar.toString().contains("/AppTranslocation/")) return Edition.MANUAL;
            Path app = jar.getParent().getParent().getParent().getParent();
            if (app.getParent() != null && app.getFileName().toString().endsWith(".app")
                    && Files.isRegularFile(app.resolve("Contents/MacOS/ManSuiCat"))
                    && Files.isWritable(app.getParent())) return Edition.MAC;
        } else if (jar.endsWith("app/ManSuiCat.jar")) {
            Path dir = jar.getParent().getParent();
            if (Files.isRegularFile(dir.resolve("ManSuiCat.exe"))) {
                return Files.isRegularFile(dir.resolve("Uninstall.exe")) ? Edition.SETUP : Edition.PORTABLE;
            }
        }
        return Edition.MANUAL;
    }

    static boolean install(String version, IntConsumer progress) throws Exception {
        var jar = jar();
        Edition edition = edition(jar);
        if (edition == Edition.MANUAL) throw new IOException("Update this installation manually");
        Path work = edition == Edition.PORTABLE
                ? Files.createTempDirectory(Files.createDirectories(Path.of(System.getProperty("user.home"), "Downloads")), "ManSuiCat-")
                : Files.createTempDirectory("ManSuiCat-");
        boolean keep = false;
        try {
            Path file = ReleaseClient.download(version, edition.suffix, work, progress);
            if (edition == Edition.MAC) {
                replaceMac(jar.getParent().getParent().getParent().getParent(), file, version);
            } else if (edition == Edition.SETUP) {
                // The installer waits for the user's choices before checking the instance lock.
                new ProcessBuilder(file.toString()).directory(work.toFile()).start();
                keep = true;
            } else {
                Desktop.getDesktop().open(work.toFile());
                keep = true;
                return false;
            }
            return true;
        } finally {
            if (!keep) cleanup(work);
        }
    }

    private static void cleanup(Path dir) {
        try (var paths = Files.walk(dir)) {
            for (var path : paths.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(path);
        } catch (IOException e) {
            System.err.println("Cannot remove update staging directory: " + e.getMessage());
        }
    }

    private static String run(String... command) throws Exception {
        Process child = new ProcessBuilder(command).redirectError(ProcessBuilder.Redirect.DISCARD).start();
        if (!child.waitFor(90, TimeUnit.SECONDS)) {
            child.destroyForcibly();
            throw new IOException("Update validation timed out");
        }
        if (child.exitValue() != 0) throw new IOException("Update validation failed: " + command[0]);
        return new String(child.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).strip();
    }

    private static String field(Path bundle, String key) throws Exception {
        return run("/usr/bin/plutil", "-extract", key, "raw", "-o", "-", bundle.resolve("Contents/Info.plist").toString());
    }

    static void replaceMac(Path app, Path archive, String version) throws Exception {
        if (!"org.mansui.cat".equals(field(app, "CFBundleIdentifier")) || Files.isSymbolicLink(app))
            throw new IOException("Not the installed ManSuiCat bundle");
        // Stage beside the installation so both renames stay on the same filesystem.
        Path stage = Files.createTempDirectory(app.getParent(), ".mansuicat-");
        Path previous = stage.resolve("Previous.app");
        Path next = stage.resolve("ManSuiCat.app");
        try {
            run("/usr/bin/ditto", "-x", "-k", archive.toString(), stage.toString());
            if (!"org.mansui.cat".equals(field(next, "CFBundleIdentifier"))
                    || !version.equals(field(next, "CFBundleShortVersionString"))
                    || !Files.isExecutable(next.resolve("Contents/Resources/runtime/bin/java"))
                    || !Files.isExecutable(next.resolve("Contents/MacOS/ManSuiCat")))
                throw new IOException("Unexpected update bundle");
            run("/usr/bin/codesign", "--verify", "--strict", "--deep", next.toString());
            Files.move(app, previous);
            try {
                Files.move(next, app);
                // Launch only after the JVM releases the single-instance lock. Pass paths as arguments.
                new ProcessBuilder("/bin/sh", "-c", """
                        while kill -0 "$1" 2>/dev/null; do sleep 0.2; done
                        if /usr/bin/open -n "$2"; then
                            /bin/rm -rf "$3/Previous.app"
                            /bin/rmdir "$3"
                        else
                            /bin/mv "$2" "$3/Failed.app" && /bin/mv "$3/Previous.app" "$2" && /usr/bin/open -n "$2"
                        fi
                        """, "ManSuiCat", Long.toString(ProcessHandle.current().pid()), app.toString(), stage.toString())
                        .directory(stage.toFile()).redirectOutput(ProcessBuilder.Redirect.DISCARD)
                        .redirectError(ProcessBuilder.Redirect.DISCARD).start();
            } catch (Exception failure) {
                if (Files.exists(app) && !Files.exists(next)) Files.move(app, next);
                Files.move(previous, app);
                throw failure;
            }
        } finally {
            if (!Files.exists(previous)) cleanup(stage);
        }
    }
}
