/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.mac;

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
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.image.BufferedImage;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JComponent;
import javax.swing.JWindow;
import org.mansui.macos.DisplayWorkArea;
import org.mansui.macos.Geometry;

final class MacTranslucentWindow implements TranslucentWindow {
    record Sprite(BufferedImage pixels, int topPadding) implements NativeImage {}
    private record Frame(Rectangle bounds, NativeImage image, int crop) {}

    private final JWindow window = new JWindow() {
        @Override public void paint(Graphics graphics) {
            // Window.paint clears translucent windows before painting their children.
            // macOS can present that clear as a blank frame. The sprite is the
            // entire window and already replaces transparent pixels with Src.
            getContentPane().paint(graphics);
        }
    };
    private final AtomicReference<Frame> pending = new AtomicReference<>();
    private volatile Frame submitted;
    private volatile boolean disposed;
    private Sprite sprite;
    private int cropTop;
    private boolean changed;
    private boolean glass, overlay;
    private int opacity = 100;

    @Override public boolean supportsGlass() { return Glass.AVAILABLE; }

    @Override public void setAppearance(boolean useGlass, int percent) {
        if (!EventQueue.isDispatchThread()) {
            EventQueue.invokeLater(() -> setAppearance(useGlass, percent));
            return;
        }
        if (disposed) return;
        glass = useGlass && supportsGlass();
        opacity = Math.max(10, Math.min(100, percent));
        refreshMaterial();
    }

    private void refreshMaterial() {
        boolean shown = glass && sprite != null && window.isDisplayable()
                && Glass.show(window, sprite.pixels(), cropTop, opacity);
        if (overlay && !shown) Glass.clear(window);
        overlay = shown;
        window.repaint();
    }

    MacTranslucentWindow() {
        window.setFocusableWindowState(false);
        var root = window.getRootPane();
        root.putClientProperty("Window.shadow", Boolean.FALSE);
        // Dragged.tick already positions the pet from screen coordinates.
        root.putClientProperty("apple.awt.draggableWindowBackground", Boolean.FALSE);
        window.setBackground(new Color(0, 0, 0, 0));
        root.setOpaque(false);
        window.setContentPane(new JComponent() {
            @Override
            protected void paintComponent(Graphics graphics) {
                if (sprite == null) return;
                Graphics2D g = (Graphics2D) graphics.create();
                try {
                    // Replace the complete frame, including transparent pixels, in one draw.
                    g.setComposite(AlphaComposite.Src.derive(overlay ? 0.01f : opacity / 100f));
                    BufferedImage pixels = sprite.pixels();
                    if (pixels.getWidth() != getWidth()) {
                        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    }
                    g.drawImage(pixels, 0, -cropTop, getWidth(), getHeight() + cropTop, null);
                } finally {
                    g.dispose();
                }
            }
        });
        window.getContentPane().setBackground(new Color(0, 0, 0, 0));
        // AppKit can reposition windows after display changes. Invalidate our
        // cached request if the actual window no longer matches it.
        window.addComponentListener(new ComponentAdapter() {
            @Override public void componentMoved(ComponentEvent e) { verifyBounds(); }
            @Override public void componentResized(ComponentEvent e) { verifyBounds(); }
            @Override public void componentHidden(ComponentEvent e) { verifyBounds(); }

            private void verifyBounds() {
                Frame last = submitted;
                if (last != null && last.image() != null
                        && (!window.isVisible() || !window.getBounds().equals(last.bounds()))) submitted = null;
            }
        });
    }

    @Override
    public synchronized void present(Rectangle bounds, NativeImage image) {
        if (disposed) return;
        Frame last = submitted;
        Frame next;
        if (image == null) {
            if (last != null && last.image() == null) return;
            next = new Frame(null, null, 0);
        } else {
            // AppKit pushes windows down at the menu bar. Shorten the canvas
            // without cutting into the pose or changing its logical anchor.
            int overlap = DisplayWorkArea.topOverlap(bounds);
            int crop = Math.min(((Sprite) image).topPadding(), overlap);
            int y = bounds.y + overlap, height = bounds.height - crop;
            // Reject unchanged frames before allocating or waking the EDT.
            if (last != null && last.image() == image && last.crop() == crop
                    && last.bounds().x == bounds.x && last.bounds().y == y
                    && last.bounds().width == bounds.width && last.bounds().height == height) return;
            next = new Frame(new Rectangle(bounds.x, y, bounds.width, height), image, crop);
        }
        submitted = next;
        // If the event thread falls behind, skip stale positions instead of replaying them.
        if (pending.getAndSet(next) == null) EventQueue.invokeLater(this::displayLatest);
    }

    private void displayLatest() {
        Frame next = pending.getAndSet(null);
        if (disposed) return;
        changed = cropTop != next.crop();
        cropTop = next.crop();
        boolean showing = next.image() != null && !window.isVisible();
        TranslucentWindow.super.present(next.bounds(), next.image());
        if (showing && window.isAlwaysOnTop()) Geometry.aboveDock(window, false);
    }

    @Override
    public Component asComponent() {
        return window;
    }

    @Override
    public void setImage(NativeImage image) {
        changed |= image != sprite;
        sprite = (Sprite) image;
    }

    @Override
    public void updateImage() {
        if (changed) {
            refreshMaterial();
            changed = false;
        }
    }

    @Override
    public void dispose() {
        disposed = true;
        EventQueue.invokeLater(() -> {
            if (overlay) Glass.clear(window);
            window.dispose();
        });
    }

    @Override
    public void setAlwaysOnTop(boolean onTop) {
        window.setAlwaysOnTop(onTop);
    }
}
