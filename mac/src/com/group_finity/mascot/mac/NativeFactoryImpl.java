/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.mac;

import com.group_finity.mascot.NativeFactory;
import com.group_finity.mascot.environment.Environment;
import com.group_finity.mascot.image.NativeImage;
import com.group_finity.mascot.image.TranslucentWindow;
import com.group_finity.mascot.mac.MacEnvironment;
import com.group_finity.mascot.mac.MacTranslucentWindow;
import java.awt.image.BufferedImage;
import org.mansui.macos.Geometry;

public class NativeFactoryImpl
extends NativeFactory {
    private final Environment environment = new MacEnvironment();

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

    @Override
    public void showMenu(java.awt.Window menu) {
        super.showMenu(menu);
        Geometry.aboveDock(menu, true);
    }
}
