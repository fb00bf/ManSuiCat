package com.group_finity.mascot.settings;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.WString;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.win32.StdCallLibrary;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Register the GUI launcher so both installed and portable builds use their own runtime. */
final class PlatformLoginItem extends LoginItem {
    private static final Pointer HKCU = Pointer.createConstant((long) 0x80000001);
    private static final WString RUN = new WString("Software\\Microsoft\\Windows\\CurrentVersion\\Run");
    private static final WString NAME = new WString("ManSuiCat");
    private static final int REG_SZ = 1, RRF_RT_REG_SZ = 2, ERROR_FILE_NOT_FOUND = 2;

    private interface Registry extends StdCallLibrary {
        Registry API = Native.load("Advapi32", Registry.class);
        int RegGetValueW(Pointer key, WString path, WString name, int flags, Pointer type,
                         char[] buffer, IntByReference bytes);
        int RegSetKeyValueW(Pointer key, WString path, WString name, int type, char[] value, int bytes);
        int RegDeleteKeyValueW(Pointer key, WString path, WString name);
    }

    static PlatformLoginItem forJar(Path jar, Path home) throws IOException {
        if (!jar.endsWith("app/ManSuiCat.jar")) throw new IOException("Missing Windows package");
        Path launcher = jar.getParent().getParent().resolve("ManSuiCat.exe");
        if (!Files.isRegularFile(launcher)) throw new IOException("Missing ManSuiCat.exe");
        return new PlatformLoginItem(launcher);
    }

    private PlatformLoginItem(Path launcher) {
        super("\"" + launcher + "\"");
    }

    private static void check(int code) throws IOException {
        if (code != 0) throw new IOException("Windows login item error " + code);
    }

    @Override String read() throws IOException {
        char[] value = new char[261];
        int code = Registry.API.RegGetValueW(HKCU, RUN, NAME, RRF_RT_REG_SZ, null, value,
                new IntByReference(value.length * Native.WCHAR_SIZE));
        if (code == ERROR_FILE_NOT_FOUND) return null;
        check(code);
        return Native.toString(value);
    }

    @Override void create() throws IOException {
        if (entry.length() > 260) throw new IOException("The Windows login command is too long");
        char[] value = Native.toCharArray(entry);
        check(Registry.API.RegSetKeyValueW(HKCU, RUN, NAME, REG_SZ, value, value.length * Native.WCHAR_SIZE));
    }

    @Override void remove() throws IOException {
        check(Registry.API.RegDeleteKeyValueW(HKCU, RUN, NAME));
    }
}
