/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.win;

import com.group_finity.mascot.image.NativeImage;
import com.group_finity.mascot.image.TranslucentWindow;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Component;
import java.awt.EventQueue;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JComponent;
import javax.swing.JWindow;

final class WindowsTranslucentWindow implements TranslucentWindow {
    record Sprite(BufferedImage pixels) implements NativeImage {}
    private record Frame(Rectangle bounds, NativeImage image) {}

    private final JWindow window = new WindowsPetWindow();
    private final AtomicReference<Frame> pending = new AtomicReference<>();
    private volatile boolean disposed;
    private Sprite sprite;
    private AlphaComposite paint = AlphaComposite.Src;

    WindowsTranslucentWindow() {
        // AWT owns the layered window and scales its backing surface for the
        // current monitor. The animation and mouse coordinates stay logical.
        window.setFocusableWindowState(false);
        window.setBackground(new Color(0, 0, 0, 0));
        window.getRootPane().setOpaque(false);
        window.setContentPane(new JComponent() {
            @Override protected void paintComponent(Graphics graphics) {
                if (sprite == null) return;
                var g = (Graphics2D) graphics.create();
                try {
                    // Replace transparent pixels too, so the previous pose leaves no hit area.
                    g.setComposite(paint);
                    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    g.drawImage(sprite.pixels(), 0, 0, getWidth(), getHeight(), null);
                } finally {
                    g.dispose();
                }
            }
        });
    }

    @Override
    public void present(Rectangle bounds, NativeImage image) {
        if (disposed) return;
        // The motion thread must never block on a menu callback on the EDT.
        if (pending.getAndSet(new Frame(bounds, image)) == null) EventQueue.invokeLater(this::displayLatest);
    }

    private void displayLatest() {
        var frame = pending.getAndSet(null);
        if (disposed) return;
        if (window.isVisible() && frame.image() != null && frame.image() == sprite) {
            if (!frame.bounds().equals(window.getBounds())) window.setBounds(frame.bounds());
            return;
        }
        boolean showing = !window.isVisible() && frame.image() != null;
        TranslucentWindow.super.present(frame.bounds(), frame.image());
        if (showing) WindowsPetWindow.restoreOrder();
    }

    @Override public void setAppearance(boolean glass, int opacity) {
        if (disposed || glass) return;
        if (!EventQueue.isDispatchThread()) {
            EventQueue.invokeLater(() -> setAppearance(false, opacity));
            return;
        }
        // Keep the shared sprite unchanged. SRC replaces the previous frame, including its alpha.
        paint = AlphaComposite.Src.derive(opacity / 100f);
        updateImage();
    }

    @Override public Component asComponent() { return window; }
    @Override public void setImage(NativeImage image) { sprite = (Sprite) image; }
    @Override public void updateImage() { window.getContentPane().repaint(); }
    @Override public void setAlwaysOnTop(boolean onTop) { window.setAlwaysOnTop(onTop); }

    @Override public void dispose() {
        disposed = true;
        EventQueue.invokeLater(window::dispose);
    }
}
