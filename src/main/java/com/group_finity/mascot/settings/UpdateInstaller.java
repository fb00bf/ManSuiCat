package com.group_finity.mascot.settings;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.Comparator;
import java.util.concurrent.TimeUnit;
import java.util.function.IntConsumer;

/** Called only after an explicit click on an available update. */
final class UpdateInstaller {
    private UpdateInstaller() {}
    static final URI RELEASES = URI.create("https://github.com/fb00bf/ManSuiCat/releases/latest");

    enum Edition {
        MAC(ReleaseClient.MAC_PACKAGE), SETUP("windows-x64-setup.exe"), PORTABLE("windows-x64-portable.zip"), MANUAL("");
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
            if (app != null && app.getParent() != null && app.getFileName().toString().endsWith(".app")
                    && Files.isDirectory(app, LinkOption.NOFOLLOW_LINKS)
                    && Files.isRegularFile(app.resolve("Contents/MacOS/ManSuiCat"), LinkOption.NOFOLLOW_LINKS)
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

    private static String run(String... command) throws IOException, InterruptedException {
        var builder = new ProcessBuilder(command).redirectError(ProcessBuilder.Redirect.DISCARD);
        boolean readField = command[0].equals("/usr/bin/plutil");
        if (!readField) builder.redirectOutput(ProcessBuilder.Redirect.DISCARD);
        Process child = builder.start();
        try {
            child.getOutputStream().close();
            if (!child.waitFor(90, TimeUnit.SECONDS)) throw new IOException("Update command timed out: " + command[0]);
            if (child.exitValue() != 0) throw new IOException("Update command failed: " + command[0]);
            return readField ? new String(child.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).strip() : "";
        } finally {
            if (child.isAlive()) {
                child.destroyForcibly();
                child.waitFor(5, TimeUnit.SECONDS);
            }
        }
    }

    private static String field(Path bundle, String key) throws Exception {
        return run("/usr/bin/plutil", "-extract", key, "raw", "-o", "-", bundle.resolve("Contents/Info.plist").toString());
    }

    private static void checkBundlePaths(Path app) throws IOException {
        if (!Files.isDirectory(app, LinkOption.NOFOLLOW_LINKS)) throw new IOException("Missing application bundle");
        Path contents = app.toRealPath().resolve("Contents");
        for (String name : new String[]{"Info.plist", "MacOS/ManSuiCat", "Resources/launch.sh",
                "Resources/runtime/bin/java", "Resources/java/ManSuiCat.jar"}) {
            Path file = contents.resolve(name);
            if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS) || !file.toRealPath().equals(file)) {
                throw new IOException("Missing or linked application file: " + name);
            }
        }
    }

    interface MacCommand {
        void run(String... command) throws IOException, InterruptedException;
    }

    static void copyFromDmg(Path archive, Path next, MacCommand command) throws IOException, InterruptedException {
        if (!archive.getFileName().toString().endsWith(".dmg") || !Files.isRegularFile(archive, LinkOption.NOFOLLOW_LINKS))
            throw new IOException("Expected a disk image");
        // Keep the mount outside both recursively cleaned directories. The parent stays private
        // even when the read-only volume replaces the permissions on the mount point itself.
        Path root = Files.createTempDirectory("ManSuiCat-mount-", PosixFilePermissions.asFileAttribute(
                PosixFilePermissions.fromString("rwx------")));
        Path mount = root.resolve("volume");
        boolean attached = false;
        try {
            Files.createDirectory(mount);
            command.run("/usr/bin/hdiutil", "attach", "-readonly", "-nobrowse", "-noautoopen",
                    "-mountpoint", mount.toString(), archive.toAbsolutePath().toString());
            attached = true;
            Path bundle = mount.resolve("ManSuiCat.app");
            checkBundlePaths(bundle);
            command.run("/usr/bin/ditto", bundle.toString(), next.toString());
        } finally {
            // A timed-out attach may already have mounted the image. Never walk this tree,
            // and leave both directories alone if detach fails.
            if (attached || (Files.exists(mount) && !Files.getFileStore(root).equals(Files.getFileStore(mount)))) {
                command.run("/usr/bin/hdiutil", "detach", mount.toString());
            }
            Files.deleteIfExists(mount);
            Files.delete(root);
        }
    }

    static void replaceMac(Path app, Path archive, String version) throws Exception {
        checkBundlePaths(app);
        if (!"org.mansui.cat".equals(field(app, "CFBundleIdentifier")))
            throw new IOException("Not the installed ManSuiCat bundle");
        // Stage beside the installation so both renames stay on the same filesystem.
        Path stage = Files.createTempDirectory(app.getParent(), ".mansuicat-");
        Path previous = stage.resolve("Previous.app");
        Path next = stage.resolve("ManSuiCat.app");
        try {
            copyFromDmg(archive, next, UpdateInstaller::run);
            checkBundlePaths(next);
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
