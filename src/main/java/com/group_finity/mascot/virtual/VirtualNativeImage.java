/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.virtual;

import com.group_finity.mascot.image.NativeImage;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.awt.image.ImageObserver;
import java.awt.image.ImageProducer;

class VirtualNativeImage
implements NativeImage {
    private final BufferedImage managedImage;

    public VirtualNativeImage(BufferedImage image) {
        this.managedImage = image;
    }

    public void flush() {
        this.managedImage.flush();
    }

    public Graphics getGraphics() {
        return this.managedImage.createGraphics();
    }

    public int getHeight() {
        return this.managedImage.getHeight();
    }

    public int getWidth() {
        return this.managedImage.getWidth();
    }

    public int getHeight(ImageObserver observer) {
        return this.managedImage.getHeight(observer);
    }

    public Object getProperty(String name, ImageObserver observer) {
        return this.managedImage.getProperty(name, observer);
    }

    public ImageProducer getSource() {
        return this.managedImage.getSource();
    }

    public int getWidth(ImageObserver observer) {
        return this.managedImage.getWidth(observer);
    }

    BufferedImage getManagedImage() {
        return this.managedImage;
    }
}
