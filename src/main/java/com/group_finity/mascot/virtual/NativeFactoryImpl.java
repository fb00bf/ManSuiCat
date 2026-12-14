/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.virtual;

import com.group_finity.mascot.NativeFactory;
import com.group_finity.mascot.environment.Environment;
import com.group_finity.mascot.image.NativeImage;
import com.group_finity.mascot.image.TranslucentWindow;
import com.group_finity.mascot.virtual.VirtualEnvironment;
import com.group_finity.mascot.virtual.VirtualNativeImage;
import com.group_finity.mascot.virtual.VirtualTranslucentPanel;
import java.awt.image.BufferedImage;

public class NativeFactoryImpl
extends NativeFactory {
    private VirtualEnvironment environment = new VirtualEnvironment();

    @Override
    public Environment getEnvironment() {
        return this.environment;
    }

    @Override
    public NativeImage newNativeImage(BufferedImage src) {
        return new VirtualNativeImage(src);
    }

    @Override
    public TranslucentWindow newTransparentWindow() {
        VirtualTranslucentPanel panel = new VirtualTranslucentPanel();
        this.environment.addShimeji(panel);
        return panel;
    }
}
