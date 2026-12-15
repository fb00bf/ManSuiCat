package com.group_finity.mascot.settings;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

/** Exercise the process boundary without registering anything in the current user's session. */
public final class MacLoginItemTest {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    private static void fixture(Path home) throws Exception {
        Path app = home.resolve("满穗 & Cats.app");
        Path jar = app.resolve("Contents/Resources/java/ManSuiCat.jar");
        Path launcher = app.resolve("Contents/MacOS/ManSuiCat");
        Path plist = home.resolve("Library/LaunchAgents/org.mansui.cat.login.plist");
        Path command = launcher.resolveSibling("command");
        Path reply = launcher.resolveSibling("reply");
        Files.createDirectories(launcher.getParent());
        Files.writeString(launcher, """
                #!/bin/sh
                set -eu
                cd "$(dirname "$0")"
                test "$1" = --login-item
                echo "$2" > command
                if test "$2" = legacy-status; then echo enabled; exit 0; fi
                if test "$(cat reply)" = failed; then exit 1; fi
                cat reply
                """);
        check(launcher.toFile().setExecutable(true), "Mock launcher not executable");
        var item = PlatformLoginItem.forJar(jar, home);
        System.setProperty("mansui.login.mode", "native");
        item.migrate();
        check(!Files.exists(command), "New installation tried to opt in");
        Files.writeString(reply, "disabled");
        check(item.apply(null) == LoginItem.Status.DISABLED && Files.readString(command).equals("status\n"),
                "Initial status");
        Files.writeString(reply, "approval");
        check(item.apply(true) == LoginItem.Status.REQUIRES_APPROVAL, "Missing approval prompt");
        check(Files.readString(command).equals("enable\n") && !Files.exists(plist), "Unexpected legacy opt-in");
        Files.writeString(reply, "enabled");
        check(item.apply(null) == LoginItem.Status.ENABLED, "System approval not reflected");
        Files.writeString(reply, "disabled");
        check(item.apply(false) == LoginItem.Status.DISABLED && Files.readString(command).equals("disable\n"),
                "Native disable");

        System.setProperty("mansui.login.mode", "legacy");
        item.apply(true);
        check(Files.readString(plist).equals(item.entry), "macOS 11–12 registration");
        System.setProperty("mansui.login.mode", "native");
        for (String result : new String[]{"disabled", "approval", "failed", "invalid"}) {
            Files.writeString(reply, result);
            boolean error = false;
            try { item.migrate(); } catch (IOException expected) { error = true; }
            check(error == (result.equals("failed") || result.equals("invalid")), "Unexpected result " + result);
            check(Files.readString(command).equals("migrate\n") && item.registered(), "Lost old item on " + result);
        }
        Files.writeString(reply, "approval");
        var pending = item.apply(null);
        check(pending.active() && pending.needsApproval() && item.registered(), "Pending migration hid active agent");
        Files.writeString(reply, "disabled");
        check(!item.apply(false).active() && !Files.exists(plist), "Could not disable pending migration");
        Files.writeString(plist, item.entry);
        Files.writeString(reply, "enabled");
        check(item.apply(null).active() && !Files.exists(plist), "Approval left a duplicate");
        Files.writeString(plist, item.entry);
        item.migrate();
        check(!Files.exists(plist), "Successful migration left a duplicate");
        Files.delete(command);
        item.migrate();
        Files.writeString(plist, "another installation");
        item.migrate();
        check(!Files.exists(command), "Repeated or cross-installation migration");
        Files.writeString(reply, "disabled");
        item.apply(false);
        check(Files.readString(plist).equals("another installation"), "Removed unrelated entry");
        Files.writeString(plist, item.entry);
        item.apply(false);
        check(!Files.exists(plist), "Failed to cancel pending migration");
    }

    public static void main(String[] args) throws Exception {
        Path home = Files.createTempDirectory("Mac login ");
        try {
            fixture(home);
        } finally {
            try (var paths = Files.walk(home)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.delete(path);
            }
        }
        System.out.println("macOS native login, approval, migration, failure and legacy compatibility passed");
    }
}
