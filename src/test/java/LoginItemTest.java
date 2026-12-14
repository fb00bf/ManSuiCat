package com.group_finity.mascot.settings;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import javax.xml.parsers.DocumentBuilderFactory;

/** No writes to the system registry or the user's real LaunchAgents directory. */
public final class LoginItemTest {
    private static void check(boolean ok, String detail) {
        if (!ok) throw new AssertionError(detail);
    }

    private static void toggle(LoginItem item) throws Exception {
        check(!item.registered(), "Unexpected opt-in");
        item.update(true);
        item.update(true);
        check(item.registered(), "Setting not saved");
        item.update(false);
        item.update(false);
        check(item.read() == null, "Login item was not removed");
    }

    private static final class MemoryItem extends LoginItem {
        String value;
        MemoryItem(String entry) { super(entry); }
        @Override String read() { return value; }
        @Override void create() { value = entry; }
        @Override void remove() { value = null; }
    }

    private static void fixture(Path dir) throws Exception {
        var mac = dir.resolve("ManSuiCat.app");
        var macJar = mac.resolve("Contents/Resources/java/ManSuiCat.jar");
        var windowsJar = dir.resolve("app/ManSuiCat.jar");
        Files.createDirectories(macJar.getParent());
        Files.createDirectories(windowsJar.getParent());
        Files.createDirectories(mac.resolve("Contents/MacOS"));
        Files.createFile(mac.resolve("Contents/MacOS/ManSuiCat"));
        var exe = Files.createFile(dir.resolve("ManSuiCat.exe"));
        Files.createFile(macJar);
        Files.createFile(windowsJar);

        // Each distribution contains just one adapter. A Windows test can also
        // run on a Mac, so use the packaged layout rather than the host OS.
        PlatformLoginItem item;
        try {
            item = PlatformLoginItem.forJar(macJar, dir);
        } catch (IOException wrongLayout) {
            item = PlatformLoginItem.forJar(windowsJar, dir);
            check(item.entry.equals("\"" + exe + "\""), "Launcher path not quoted");
            return;
        }
        toggle(item);
        item.update(true);
        var file = dir.resolve("Library/LaunchAgents/org.mansui.cat.login.plist");
        var xml = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file.toFile());
        var strings = xml.getElementsByTagName("array").item(0).getTextContent();
        check(strings.equals("/usr/bin/open-g" + mac), "Launch argument did not round trip");
        item.update(false);
        Files.writeString(file, "unrelated");
        item.update(false);
        check(Files.readString(file).equals("unrelated"), "Foreign file removed");
    }

    public static void main(String[] args) throws Exception {
        var item = new MemoryItem("ManSuiCat");
        toggle(item);
        item.value = "another installation";
        item.update(false);
        try {
            item.update(true);
            throw new AssertionError("Overwrote foreign entry");
        } catch (IOException expected) {
            check("another installation".equals(item.value), "Foreign value modified");
        }
        var dir = Files.createTempDirectory("Man Sui & 满穗 100% ");
        try {
            fixture(dir);
        } finally {
            try (var paths = Files.walk(dir)) {
                for (var file : paths.sorted(Comparator.reverseOrder()).toList()) Files.delete(file);
            }
        }
        System.out.println("Login item defaults, ownership, path escaping and toggles passed");
    }
}
