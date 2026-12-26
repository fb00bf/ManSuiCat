/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.win;

import com.group_finity.mascot.NativeFactory;
import com.group_finity.mascot.ai.AiClient;
import javax.swing.JWindow;
import com.group_finity.mascot.win.jna.User32;
import com.sun.jna.Native;
import com.sun.jna.ptr.IntByReference;
import java.nio.file.Path;
import java.util.Locale;
import com.group_finity.mascot.Mascot;
import com.group_finity.mascot.environment.Environment;
import com.group_finity.mascot.environment.MascotEnvironment;
import com.group_finity.mascot.image.NativeImage;
import com.group_finity.mascot.image.TranslucentWindow;
import java.awt.image.BufferedImage;

public class NativeFactoryImpl
extends NativeFactory {
    private final WindowsEnvironment environment = new WindowsEnvironment();

    @Override
    public Environment getEnvironment() {
        return this.environment;
    }

    @Override
    public MascotEnvironment newMascotEnvironment(Mascot pet) {
        return new WindowsMascotEnvironment(pet, environment);
    }

    @Override public AiClient foregroundClient() {
        var api = User32.INSTANCE;
        var handle = api.GetForegroundWindow();
        if (handle == null || !WindowsEnvironment.onDesktop(handle)) return null;
        var pid = new IntByReference();
        api.GetWindowThreadProcessId(handle, pid);
        String name = ProcessHandle.of(Integer.toUnsignedLong(pid.getValue()))
                .flatMap(process -> process.info().command())
                .map(path -> Path.of(path).getFileName().toString().toLowerCase(Locale.ROOT)).orElse("");
        return switch (name) {
            case "codex.exe" -> AiClient.CODEX;
            case "deepseek harness.exe", "deepseekharness.exe", "deepseek-harness.exe" -> AiClient.DEEPSEEK;
            default -> null;
        };
    }

    @Override public JWindow newIndicatorWindow() { return new WindowsPetWindow(); }

    @Override public boolean showIndicator(JWindow window) {
        if (!window.isDisplayable()) window.addNotify();
        var handle = Native.getWindowPointer(window);
        var api = User32.INSTANCE;
        int style = api.GetWindowLongW(handle, User32.GWL_EXSTYLE);
        api.SetWindowLongW(handle, User32.GWL_EXSTYLE,
                style | User32.WS_EX_TRANSPARENT | User32.WS_EX_NOACTIVATE | User32.WS_EX_LAYERED);
        if ((api.GetWindowLongW(handle, User32.GWL_EXSTYLE) & User32.WS_EX_TRANSPARENT) == 0) return false;
        window.setVisible(true);
        WindowsPetWindow.restoreOrder();
        return true;
    }

    @Override
    public NativeImage newNativeImage(BufferedImage src) {
        return new WindowsTranslucentWindow.Sprite(src);
    }

    @Override
    public int getSpritePixelRatio() {
        return 2;
    }

    @Override
    public TranslucentWindow newTransparentWindow() {
        return new WindowsTranslucentWindow();
    }
}
