package com.group_finity.mascot.ai;

import com.group_finity.mascot.Main;
import com.group_finity.mascot.Manager;
import com.group_finity.mascot.Mascot;
import com.group_finity.mascot.NativeFactory;
import com.group_finity.mascot.environment.Area;
import com.group_finity.mascot.image.MascotImage;
import com.group_finity.mascot.menu.AiBadge;
import java.awt.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JWindow;
import static com.group_finity.mascot.ai.IndicatorPosition.Side;

/** Separate from the pet's input surface and animation clock, including Liquid Glass. */
public final class AiIndicator implements AutoCloseable {
    private record Frame(Rectangle bounds, AiState state, long elapsed) {}
    private final String theme;
    private final IndicatorPosition position = new IndicatorPosition();
    private final AtomicReference<Frame> pending = new AtomicReference<>();
    private volatile boolean disposed;
    private AiState previous;
    private long started;
    // EDT only
    private JWindow window;
    private AiBadge badge;

    public AiIndicator(String imageSet) {
        var character = Main.getInstance().getCharacters().byImageSet(imageSet);
        theme = character == null ? null : character.menuTheme();
    }

    public void show(Mascot pet, AiState state, Rectangle canvas, MascotImage pose, List<Rectangle> occupied) {
        if (disposed) return;
        long now = System.nanoTime() / 1_000_000;
        var padding = pose.getPadding();
        Rectangle body = new Rectangle(canvas.x + padding.left(), canvas.y + padding.top(),
                canvas.width - padding.left() - padding.right(), canvas.height - padding.top() - padding.bottom());
        // A combined desktop can include empty space between displays.
        var display = pet.getEnvironment().getWorkArea();
        int overlap = 0;
        for (var candidate : pet.getEnvironment().getComplexScreen().getAreas()) {
            var portion = body.intersection(candidate.toRectangle());
            if (!portion.isEmpty() && portion.width * portion.height > overlap) {
                display = candidate;
                overlap = portion.width * portion.height;
            }
        }
        var screen = display.toRectangle();
        if (!body.intersects(screen)) {
            submit(new Frame(null, AiState.IDLE, 0));
            return;
        }
        if (state != previous) {
            previous = state;
            started = now;
        }
        double scale = Math.max(.72, Manager.scale());
        var bounds = position.place(body, pet.getAnchor(), screen, preferred(pet, display), occupied, scale, now);
        occupied.add(bounds);
        submit(new Frame(bounds, state, now - started));
    }

    static Side preferred(Mascot pet, Area screen) {
        var env = pet.getEnvironment();
        Point p = pet.getAnchor();
        if (screen.getTopBorder().isOn(p)) return Side.BELOW;
        if (screen.getLeftBorder().isOn(p)) return Side.RIGHT;
        if (screen.getRightBorder().isOn(p)) return Side.LEFT;
        for (Area dock : env.getPlatforms()) {
            if (!dock.isVisible()) continue;
            if (dock.getTopBorder().isOn(p)) return Side.ABOVE;
            if (dock.getLeftBorder().isOn(p)) return Side.LEFT;
            if (dock.getRightBorder().isOn(p)) return Side.RIGHT;
        }
        if (screen.getBottomBorder().isOn(p)) return Side.ABOVE;
        Area window = env.getActiveIE();
        if (window.isVisible()) {
            if (window.getTopBorder().isOn(p)) return Side.ABOVE;
            if (window.getBottomBorder().isOn(p)) return Side.BELOW;
            if (window.getLeftBorder().isOn(p)) return Side.LEFT;
            if (window.getRightBorder().isOn(p)) return Side.RIGHT;
        }
        return null;
    }

    private void submit(Frame frame) {
        if (pending.getAndSet(frame) == null) EventQueue.invokeLater(this::display);
    }

    private void display() {
        var frame = pending.getAndSet(null);
        if (disposed) return;
        if (frame.bounds == null) {
            if (window != null) window.setVisible(false);
            return;
        }
        var factory = NativeFactory.getInstance();
        if (window == null) {
            window = factory.newIndicatorWindow();
            if (window == null) {
                disposed = true;
                return;
            }
            window.setFocusableWindowState(false);
            window.setAutoRequestFocus(false);
            window.setAlwaysOnTop(true);
            window.getRootPane().putClientProperty("Window.shadow", Boolean.FALSE);
            window.setBackground(new Color(0, true));
            window.getRootPane().setOpaque(false);
            badge = new AiBadge(theme);
            window.setContentPane(badge);
        }
        if (!window.getBounds().equals(frame.bounds)) window.setBounds(frame.bounds);
        badge.display(frame.state, frame.elapsed);
        if (!window.isVisible()) {
            try {
                if (!factory.showIndicator(window)) close();
            } catch (LinkageError | RuntimeException unavailable) {
                close();
            }
        }
    }

    @Override public void close() {
        disposed = true;
        EventQueue.invokeLater(() -> {
            if (window != null) window.dispose();
        });
    }
}
