/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.win;

import com.group_finity.mascot.NativeFactory;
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
