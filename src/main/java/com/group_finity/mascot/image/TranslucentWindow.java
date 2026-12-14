/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.image;

import com.group_finity.mascot.image.NativeImage;
import java.awt.Component;
import java.awt.Rectangle;

public interface TranslucentWindow {
    public Component asComponent();

    default boolean supportsGlass() { return false; }

    /** Opacity is a percentage from 10 to 100. Refresh even if motion is paused. */
    default void setAppearance(boolean glass, int opacity) {}

    /** Submit one pose. A null image is an intentional hidden pose. */
    default void present(Rectangle bounds, NativeImage image) {
        Component window = asComponent();
        if (image == null) {
            if (window.isVisible()) window.setVisible(false);
            return;
        }
        window.setBounds(bounds);
        setImage(image);
        if (!window.isVisible()) window.setVisible(true);
        updateImage();
    }

    public void setImage(NativeImage var1);

    public void updateImage();

    public void dispose();

    public void setAlwaysOnTop(boolean var1);
}
