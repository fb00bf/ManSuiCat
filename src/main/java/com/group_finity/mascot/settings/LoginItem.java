package com.group_finity.mascot.settings;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Path;

/** The OS registration is the source of truth. New installations never opt in implicitly. */
public abstract class LoginItem {
    enum Status {
        ENABLED, DISABLED, REQUIRES_APPROVAL, LEGACY_PENDING_APPROVAL;

        boolean active() { return this == ENABLED || this == LEGACY_PENDING_APPROVAL; }
        boolean needsApproval() { return this == REQUIRES_APPROVAL || this == LEGACY_PENDING_APPROVAL; }
    }

    final String entry;

    LoginItem(String entry) {
        this.entry = entry;
    }

    private static LoginItem current() throws IOException {
        try {
            var location = LoginItem.class.getProtectionDomain().getCodeSource().getLocation();
            return PlatformLoginItem.forJar(Path.of(location.toURI()).toAbsolutePath().normalize(),
                    Path.of(System.getProperty("user.home")));
        } catch (URISyntaxException | IllegalArgumentException | LinkageError e) {
            throw new IOException("Cannot locate the ManSuiCat login item", e);
        }
    }

    /** A null request reads the effective state and can finish a previously approved migration. */
    static synchronized Status configure(Boolean desired) throws IOException {
        return current().apply(desired);
    }

    public static boolean enabled() throws IOException {
        return configure(null).active();
    }

    public static void setEnabled(boolean enabled) throws IOException {
        if (configure(enabled).needsApproval()) throw new IOException("Login item requires approval");
    }

    static boolean usesNativeLogin() {
        return "native".equals(System.getProperty("mansui.login.mode"));
    }

    Status apply(Boolean desired) throws IOException {
        if (desired != null) update(desired);
        return registered() ? Status.ENABLED : Status.DISABLED;
    }

    public static synchronized void migrateIfNeeded() {
        if (!usesNativeLogin()) return;
        try {
            current().migrate();
        } catch (IOException e) {
            // Never prevent the pet from launching if the OS refuses migration.
            System.err.println("Login item migration: " + e.getMessage());
        }
    }

    void migrate() throws IOException {}

    abstract String read() throws IOException;
    abstract void create() throws IOException;
    abstract void remove() throws IOException;

    final boolean registered() throws IOException {
        return entry.equals(read());
    }

    final void update(boolean enable) throws IOException {
        String value = read();
        if (entry.equals(value)) {
            if (!enable) remove();
        } else if (enable) {
            if (value != null) throw new IOException("The login item belongs to a different installation");
            create();
        }
        if (registered() != enable) throw new IOException("Could not change the ManSuiCat login item");
    }
}
