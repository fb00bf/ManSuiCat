package com.group_finity.mascot.settings;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Path;

/** The OS registration is the source of truth. New installations never opt in implicitly. */
public abstract class LoginItem {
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

    public static boolean enabled() throws IOException {
        return current().registered();
    }

    public static synchronized void setEnabled(boolean enabled) throws IOException {
        current().update(enabled);
    }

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
