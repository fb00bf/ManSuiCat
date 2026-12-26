/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.mac;

import com.group_finity.mascot.NativeFactory;
import com.group_finity.mascot.ai.AiClient;
import javax.swing.JWindow;
import com.group_finity.mascot.environment.Environment;
import com.group_finity.mascot.image.NativeImage;
import com.group_finity.mascot.image.TranslucentWindow;
import com.group_finity.mascot.mac.MacEnvironment;
import com.group_finity.mascot.mac.MacTranslucentWindow;
import java.awt.image.BufferedImage;
import org.mansui.macos.Geometry;

public class NativeFactoryImpl
extends NativeFactory {
    private final MacEnvironment environment = new MacEnvironment();

    @Override
    public Environment getEnvironment() {
        return this.environment;
    }

    @Override
    public NativeImage newNativeImage(BufferedImage src) {
        return newNativeImage(src, 0);
    }

    @Override
    public NativeImage newNativeImage(BufferedImage src, int topPadding) {
        return new MacTranslucentWindow.Sprite(src, topPadding);
    }

    @Override
    public int getSpritePixelRatio() {
        return 2;
    }

    @Override
    public TranslucentWindow newTransparentWindow() {
        return new MacTranslucentWindow();
    }

    @Override public AiClient foregroundClient() {
        int pid = environment.visiblePid();
        if (pid == 0) return null;
        String bundle = Geometry.foregroundBundle(pid);
        if ("com.openai.codex".equalsIgnoreCase(bundle)) return AiClient.CODEX;
        if ("com.deepseek.dsh".equalsIgnoreCase(bundle)) return AiClient.DEEPSEEK;
        return null;
    }

    @Override public JWindow newIndicatorWindow() {
        return Geometry.AVAILABLE ? new JWindow() : null;
    }

    @Override public boolean showIndicator(JWindow window) {
        if (!window.isDisplayable()) window.addNotify();
        if (!Geometry.passThrough(window)) return false;
        window.setVisible(true);
        Geometry.aboveDock(window, false);
        return true;
    }

    @Override
    public void showMenu(java.awt.Window menu) {
        super.showMenu(menu);
        Geometry.aboveDock(menu, true);
    }
}
