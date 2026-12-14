/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.virtual;

import com.group_finity.mascot.image.NativeImage;
import com.group_finity.mascot.image.TranslucentWindow;
import com.group_finity.mascot.virtual.VirtualNativeImage;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics;
import javax.swing.JPanel;

class VirtualTranslucentPanel
extends JPanel
implements TranslucentWindow {
    private VirtualNativeImage image;

    VirtualTranslucentPanel() {
    }

    @Override
    public String toString() {
        return "VirtualTranslucentPanel[hashCode=" + this.hashCode() + ",bounds=" + this.getBounds() + "]";
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (this.image != null) {
            g.drawImage(this.image.getManagedImage(), 0, 0, null);
        }
    }

    @Override
    public Component asComponent() {
        return this;
    }

    @Override
    public void setAlwaysOnTop(boolean onTop) {
    }

    @Override
    public void setImage(NativeImage image) {
        this.image = (VirtualNativeImage)image;
    }

    @Override
    public void dispose() {
        Container parent = this.getParent();
        if (parent != null) {
            parent.remove(this);
            parent.repaint();
        }
    }

    @Override
    public void updateImage() {
        this.repaint();
    }

    @Override
    public boolean contains(int x, int y) {
        if (super.contains(x, y)) {
            try {
                return (this.image.getManagedImage().getRGB(x, y) & 0xFF000000) >>> 24 > 0;
            }
            catch (Exception ex) {
                return false;
            }
        }
        return false;
    }
}
