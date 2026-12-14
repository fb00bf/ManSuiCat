package com.group_finity.mascot.settings;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;

/** No network access needed. Exercise release metadata and download validation. */
public final class ReleaseClientTest {
    private interface Operation { void run() throws IOException; }

    private static void reject(Operation operation) {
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

        var dir = Files.createTempDirectory("mansui-release-");
        String filename = "ManSuiCat-1.0.0-macos-arm64.zip";
        var target = dir.resolve(filename);
        try {
            reject(() -> ReleaseClient.download("1.0.0", "../../other", dir, n -> {}));
            reject(() -> ReleaseClient.download("../", "macos-arm64.zip", dir, n -> {}));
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
