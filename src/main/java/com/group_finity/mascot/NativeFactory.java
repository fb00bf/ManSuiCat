/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot;

import com.group_finity.mascot.ai.AiClient;
import javax.swing.JWindow;
import com.group_finity.mascot.environment.Environment;
import com.group_finity.mascot.environment.MascotEnvironment;
import com.group_finity.mascot.image.NativeImage;
import com.group_finity.mascot.image.TranslucentWindow;
import java.util.ServiceLoader;
import java.awt.image.BufferedImage;

public abstract class NativeFactory {
    private static NativeFactory instance;

    public static NativeFactory getInstance() {
        return instance;
    }

    public static void resetInstance() {
        String environment = Main.getInstance().getProperties().getProperty("Environment", "generic");
        if (environment.equals("generic")) {
            instance = ServiceLoader.load(NativeFactory.class).findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing desktop adapter"));
        } else if (environment.equals("virtual")) {
            instance = new com.group_finity.mascot.virtual.NativeFactoryImpl();
        }
    }

    public abstract Environment getEnvironment();

    public MascotEnvironment newMascotEnvironment(Mascot pet) {
        return new MascotEnvironment(pet);
    }

    public abstract NativeImage newNativeImage(BufferedImage var1);

    /** Logical top margin available to adapters whose windows cannot extend under the menu bar. */
    public NativeImage newNativeImage(BufferedImage pixels, int topPadding) {
        return newNativeImage(pixels);
    }

    /** Adapters with fixed-size native bitmaps need one pixel per logical point. */
    public int getSpritePixelRatio() {
        return 1;
    }

    public abstract TranslucentWindow newTransparentWindow();

    /** Unknown, hidden and minimized windows do not acknowledge an unread task. */
    public AiClient foregroundClient() { return null; }

    /** Return a non-focusable, click-through window, or null when unsupported. */
    public JWindow newIndicatorWindow() { return null; }

    public boolean showIndicator(JWindow window) { return false; }

    /** Platform adapters can place the menu above the desktop sprites. */
    public void showMenu(java.awt.Window menu) {
        menu.setVisible(true);
    }

    static {
        NativeFactory.resetInstance();
    }
}
