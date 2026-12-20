package com.group_finity.mascot.settings;

import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Set;
import java.util.function.IntConsumer;
import java.util.regex.Pattern;
import javax.net.ssl.HttpsURLConnection;

/** Blocking release operations. Only call these on a background thread. */
public final class ReleaseClient {
    private static final String RELEASES = "https://github.com/fb00bf/ManSuiCat/releases/";
    static final String MAC_PACKAGE = "macos-arm64.dmg";
    private static final Set<String> PACKAGES = Set.of(
            MAC_PACKAGE, "windows-x64-setup.exe", "windows-x64-portable.zip");
    private static final Pattern VERSION = Pattern.compile("(?:0|[1-9][0-9]{0,8})(?:\\.(?:0|[1-9][0-9]{0,8})){2}");
    private static final int MAX_MANIFEST = 16 * 1024;
    private static final int MAX_PACKAGE = 256 * 1024 * 1024;

    private ReleaseClient() {}

    /** GitHub redirects /latest to the latest published stable release. */
    public static String latest() throws IOException {
        var request = connect(URI.create(RELEASES + "latest"));
        try {
            request.setRequestMethod("HEAD");
            return versionFromTag(redirect(request));
        } finally {
            request.disconnect();
        }
    }

    static String versionFromTag(String location) throws IOException {
        String prefix = RELEASES + "tag/v";
        if (!location.startsWith(prefix) || !VERSION.matcher(location.substring(prefix.length())).matches()) {
            throw new IOException("Invalid release tag");
        }
        return location.substring(prefix.length());
    }

    public static boolean newer(String candidate, String current) {
        if (!VERSION.matcher(candidate).matches() || !VERSION.matcher(current).matches()) return false;
        String[] a = candidate.split("[.]"), b = current.split("[.]");
        for (int i = 0; i < 3; i++) {
            int diff = Integer.parseInt(a[i]) - Integer.parseInt(b[i]);
            if (diff != 0) return diff > 0;
        }
        return false;
    }

    private static HttpsURLConnection connect(URI url) throws IOException {
        var request = (HttpsURLConnection) url.toURL().openConnection();
        request.setConnectTimeout(10_000);
        request.setReadTimeout(20_000);
        request.setUseCaches(false);
        request.setInstanceFollowRedirects(false);
        request.setRequestProperty("User-Agent", "ManSuiCat");
        return request;
    }

    private static String redirect(HttpsURLConnection request) throws IOException {
        int status = request.getResponseCode();
        String location = request.getHeaderField("Location");
        if ((status != 302 && status != 307) || location == null) {
            throw new IOException("Expected a GitHub release redirect, received HTTP " + status);
        }
        return location;
    }

    static URI assetLocation(String location) throws IOException {
        final URI uri;
        try {
            uri = URI.create(location);
        } catch (IllegalArgumentException error) {
            throw new IOException("Invalid release asset URL");
        }
        if (!"https".equals(uri.getScheme()) || !"release-assets.githubusercontent.com".equals(uri.getHost())
                || uri.getPort() != -1 || uri.getRawUserInfo() != null || uri.getRawFragment() != null) {
            throw new IOException("Unexpected release asset origin");
        }
        return uri;
    }

    private static HttpsURLConnection asset(String url, int limit) throws IOException {
        var request = connect(URI.create(url));
        try {
            if (request.getResponseCode() != 200) {
                var location = assetLocation(redirect(request));
                request.disconnect();
                request = connect(location);
            }
            if (request.getResponseCode() != 200 || request.getContentLengthLong() > limit) {
                throw new IOException("Release asset missing or too large (HTTP " + request.getResponseCode() + ")");
            }
            return request;
        } catch (IOException failure) {
            request.disconnect();
            throw failure;
        }
    }

    static byte[] checksum(InputStream in, String filename) throws IOException {
        byte[] data = in.readNBytes(MAX_MANIFEST + 1);
        if (data.length > MAX_MANIFEST) throw new IOException("Checksum manifest too large");
        var pattern = Pattern.compile("([a-fA-F0-9]{64}) [ *]" + Pattern.quote(filename));
        byte[] digest = null;
        for (String line : new String(data, StandardCharsets.US_ASCII).split("\\R")) {
            var match = pattern.matcher(line);
            if (!match.matches()) continue;
            if (digest != null) throw new IOException("Duplicate checksum");
            digest = HexFormat.of().parseHex(match.group(1));
        }
        if (digest == null) throw new IOException("Missing release checksum");
        return digest;
    }

    static String packageName(String version, String suffix) throws IOException {
        if (!VERSION.matcher(version).matches() || !PACKAGES.contains(suffix)) {
            throw new IOException("Invalid release package");
        }
        return "ManSuiCat-" + version + "-" + suffix;
    }

    public static Path download(String version, String suffix, Path dir, IntConsumer progress) throws IOException {
        String filename = packageName(version, suffix);
        String root = RELEASES + "download/v" + version + "/";
        byte[] expected;
        var manifest = asset(root + "SHA256SUMS.txt", MAX_MANIFEST);
        try (var in = manifest.getInputStream()) {
            expected = checksum(in, filename);
        } finally {
            manifest.disconnect();
        }
        Files.createDirectories(dir);
        var request = asset(root + filename, MAX_PACKAGE);
        try (var in = request.getInputStream()) {
            return saveVerified(in, request.getContentLengthLong(), expected, dir.resolve(filename), progress);
        } finally {
            request.disconnect();
        }
    }

    static Path saveVerified(InputStream in, long size, byte[] expected, Path target, IntConsumer progress)
            throws IOException {
        final MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException impossible) {
            throw new AssertionError(impossible);
        }
        if (size == 0 || size > MAX_PACKAGE) throw new IOException("Invalid release size");
        Path temp = Files.createTempFile(target.getParent(), "ManSuiCat-", ".part");
        try {
            long total = 0;
            int percent = 0;
            progress.accept(0);
            try (var out = Files.newOutputStream(temp)) {
                byte[] buffer = new byte[64 * 1024];
                for (int n; (n = in.read(buffer)) != -1;) {
                    if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException();
                    total += n;
                    if (total > MAX_PACKAGE || (size > 0 && total > size)) throw new IOException("Oversized update");
                    digest.update(buffer, 0, n);
                    out.write(buffer, 0, n);
                    if (size > 0 && total * 100 / size > percent && total < size) {
                        percent = (int) (total * 100 / size);
                        progress.accept(percent);
                    }
                }
            }
            if (total == 0 || (size > 0 && total != size) || !MessageDigest.isEqual(expected, digest.digest())) {
                throw new IOException("Update verification failed");
            }
            Files.move(temp, target);
            progress.accept(100);
            return target;
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
