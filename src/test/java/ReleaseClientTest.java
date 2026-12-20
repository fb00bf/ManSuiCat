package com.group_finity.mascot.settings;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;

/** No network access needed. Exercise release metadata and download validation. */
public final class ReleaseClientTest {
    private interface Operation { void run() throws IOException, InterruptedException; }

    private static void reject(Operation operation) throws InterruptedException {
        try {
            operation.run();
            throw new AssertionError("Expected a rejected release");
        } catch (IOException expected) {}
    }

    private static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }

    private static ByteArrayInputStream stream(String text) {
        return new ByteArrayInputStream(text.getBytes(StandardCharsets.US_ASCII));
    }

    // Simulate the disk image commands without mounting a volume or launching any app.
    private static void diskImage() throws Exception {
        var dir = Files.createTempDirectory("Man Sui & 满穗 ");
        Path archive = dir.resolve("test.dmg"), next = dir.resolve("next.app");
        Path app = dir.resolve("ManSuiCat.app");
        class Image implements UpdateInstaller.MacCommand {
            Path mount;
            boolean copied, detached, failCopy, failDetach;

            @Override public void run(String... args) throws IOException {
                var command = List.of(args);
                if (args[0].equals("/usr/bin/ditto")) {
                    check(command.equals(List.of("/usr/bin/ditto", mount.resolve("ManSuiCat.app").toString(), next.toString())));
                    if (failCopy) throw new IOException("Copy failed");
                    copied = true;
                } else if (args[1].equals("attach")) {
                    check(command.containsAll(List.of("-readonly", "-nobrowse", "-noautoopen", archive.toString())));
                    mount = Path.of(args[command.indexOf("-mountpoint") + 1]);
                    check(!mount.startsWith(dir) && Files.getPosixFilePermissions(mount.getParent())
                            .equals(PosixFilePermissions.fromString("rwx------")));
                    Files.move(app, mount.resolve("ManSuiCat.app"));
                } else {
                    check(command.equals(List.of("/usr/bin/hdiutil", "detach", mount.toString())));
                    if (failDetach) throw new IOException("Detach failed");
                    Files.move(mount.resolve("ManSuiCat.app"), app);
                    detached = true;
                }
            }
        }
        try {
            Files.createFile(archive);
            for (String name : List.of("Info.plist", "MacOS/ManSuiCat", "Resources/launch.sh",
                    "Resources/runtime/bin/java", "Resources/java/ManSuiCat.jar")) {
                Path file = app.resolve("Contents").resolve(name);
                Files.createDirectories(file.getParent());
                Files.createFile(file);
            }
            var success = new Image();
            UpdateInstaller.copyFromDmg(archive, next, success);
            check(success.copied && success.detached && Files.notExists(success.mount.getParent()));
            var failed = new Image();
            failed.failCopy = true;
            reject(() -> UpdateInstaller.copyFromDmg(archive, next, failed));
            check(failed.detached && Files.notExists(failed.mount.getParent()));
            var busy = new Image();
            busy.failDetach = true;
            reject(() -> UpdateInstaller.copyFromDmg(archive, next, busy));
            check(busy.copied && Files.exists(busy.mount.resolve("ManSuiCat.app/Contents/Info.plist")));
            Files.move(busy.mount.resolve("ManSuiCat.app"), app);
            Files.delete(busy.mount);
            Files.delete(busy.mount.getParent());
            Path launcher = app.resolve("Contents/MacOS/ManSuiCat");
            Files.delete(launcher);
            Files.createSymbolicLink(launcher, archive);
            var linked = new Image();
            reject(() -> UpdateInstaller.copyFromDmg(archive, next, linked));
            check(!linked.copied && linked.detached && Files.notExists(linked.mount.getParent()));
        } finally {
            try (var files = Files.walk(dir)) {
                for (Path file : files.sorted(Comparator.reverseOrder()).toList()) Files.delete(file);
            }
        }
    }

    public static void main(String[] args) throws Exception {
        String root = "https://github.com/fb00bf/ManSuiCat/releases/tag/v";
        check(ReleaseClient.versionFromTag(root + "1.0.0").equals("1.0.0"));
        check(ReleaseClient.newer("1.0.0", "0.9.0") && ReleaseClient.newer("1.10.0", "1.9.9"));
        check(!ReleaseClient.newer("1.0.0", "1.0.0") && !ReleaseClient.newer("1.0.9", "1.0.10"));
        reject(() -> ReleaseClient.versionFromTag(root.replace("fb00bf", "someone") + "1.2.3"));
        for (String bad : List.of("../bad", "01.2.3", "1.0", "1.0.0-rc", "9999999999.0.0")) {
            reject(() -> ReleaseClient.versionFromTag(root + bad));
            check(!ReleaseClient.newer(bad, "0.0.1"));
        }
        String host = "release-assets.githubusercontent.com";
        ReleaseClient.assetLocation("https://" + host + "/asset?sig=example");
        for (String url : List.of("http://" + host, "https://" + host + ".invalid", "https://" + host + "@other",
                "https://other@" + host, "https://" + host + ":443", "file:///foo")) {
            reject(() -> ReleaseClient.assetLocation(url));
        }

        check(UpdateInstaller.Edition.MAC.suffix.equals("macos-arm64.dmg"));
        String filename = ReleaseClient.packageName("1.3.0", UpdateInstaller.Edition.MAC.suffix);
        check(filename.equals("ManSuiCat-1.3.0-macos-arm64.dmg"));
        for (var edition : List.of(UpdateInstaller.Edition.SETUP, UpdateInstaller.Edition.PORTABLE)) {
            check(ReleaseClient.packageName("1.3.0", edition.suffix).equals("ManSuiCat-1.3.0-" + edition.suffix));
        }
        reject(() -> ReleaseClient.packageName("1.3.0", "macos-arm64.zip"));
        if (System.getProperty("os.name").startsWith("Mac")) diskImage();
        var dir = Files.createTempDirectory("mansui-release-");
        var target = dir.resolve(filename);
        try {
            reject(() -> ReleaseClient.download("1.0.0", "../../other", dir, n -> {}));
            reject(() -> ReleaseClient.download("../", "macos-arm64.dmg", dir, n -> {}));
            byte[] data = new byte[150_000];
            data[0] = 1;
            byte[] expected = MessageDigest.getInstance("SHA-256").digest(data);
            String line = HexFormat.of().formatHex(expected) + "  " + filename + "\r\n";
            check(Arrays.equals(expected, ReleaseClient.checksum(stream("other\n" + line), filename)));
            reject(() -> ReleaseClient.checksum(stream(line), "another.zip"));
            reject(() -> ReleaseClient.checksum(stream(line + line), filename));
            reject(() -> ReleaseClient.checksum(stream(line + " ".repeat(16_384)), filename));
            var progress = new ArrayList<Integer>();
            for (int size : new int[]{0, data.length + 1, data.length - 1, Integer.MAX_VALUE}) {
                reject(() -> ReleaseClient.saveVerified(new ByteArrayInputStream(data), size,
                        expected, target, progress::add));
            }
            reject(() -> ReleaseClient.saveVerified(stream("corrupt"), -1, expected, target, progress::add));
            check(!progress.contains(100) && Files.notExists(target));
            progress.clear();
            ReleaseClient.saveVerified(new ByteArrayInputStream(data), data.length, expected, target, progress::add);
            check(progress.get(0) == 0 && progress.get(progress.size() - 1) == 100 && progress.size() > 2);
            reject(() -> ReleaseClient.saveVerified(new ByteArrayInputStream(data), -1, expected, target, n -> {}));
            check(Arrays.equals(Files.readAllBytes(target), data));
        } finally {
            Files.deleteIfExists(target);
            Files.delete(dir); // Also detects leftover partial downloads.
        }
        System.out.println("Release tags, origins, checksums, progress and partial file cleanup passed");
    }
}
