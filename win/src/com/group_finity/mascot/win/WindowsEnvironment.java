/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.win;

import com.group_finity.mascot.Main;
import com.group_finity.mascot.environment.Area;
import com.group_finity.mascot.environment.DesktopLayout;
import com.group_finity.mascot.environment.Environment;
import com.group_finity.mascot.win.jna.Dwmapi;
import com.group_finity.mascot.win.jna.RECT;
import com.group_finity.mascot.win.jna.User32;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import java.awt.EventQueue;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

class WindowsEnvironment extends Environment {
    private static final String DEFAULT_TITLES = "/a/b/c/d/e/f/g/h/i/j/k/l/m/n/o/p/q/r/s/t/u/v/w/x/y/z";
    private static final int OWN_PID = (int) ProcessHandle.current().pid();
    private static final int MOVE_ONLY = User32.SWP_NOSIZE | User32.SWP_NOZORDER
            | User32.SWP_NOACTIVATE | User32.SWP_ASYNCWINDOWPOS;

    // Windows AWT keeps each monitor's desktop origin in device coordinates.
    // Only distances from that origin scale, including on a display to the left.
    record Display(Rectangle pixels, Rectangle work, double sx, double sy) {
        Rectangle logical(Rectangle r) {
            int x = (int) Math.round((r.x - pixels.x) / sx);
            int y = (int) Math.round((r.y - pixels.y) / sy);
            int right = (int) Math.round((r.x + r.width - pixels.x) / sx);
            int bottom = (int) Math.round((r.y + r.height - pixels.y) / sy);
            return new Rectangle(pixels.x + x, pixels.y + y, right - x, bottom - y);
        }

        Point physical(Point p) {
            return new Point(pixels.x + (int) Math.round((p.x - pixels.x) * sx),
                    pixels.y + (int) Math.round((p.y - pixels.y) * sy));
        }
    }

    private record Target(Pointer handle, int pid) {}
    private record Window(Target target, Display display, Rectangle pixels, String title) {}

    private volatile List<Display> displays = List.of();
    private final Area primary = new Area();
    private Area activeIE = new Area();
    private final Map<Target, Point> moved = new HashMap<>();
    private final char[] titleBuffer = new char[1024];
    private String[] filters;
    private Window active;
    private Pointer foreground;
    private long nextOrderCheck;
    private int skip;
    private boolean nativeUnavailable;

    WindowsEnvironment() {
        activeIE.setVisible(false);
    }

    @Override
    protected DesktopLayout captureLayout() {
        var environment = GraphicsEnvironment.getLocalGraphicsEnvironment();
        var screens = new HashMap<String, Rectangle>();
        var detected = new ArrayList<Display>();
        for (var device : environment.getScreenDevices()) {
            var config = device.getDefaultConfiguration();
            var b = config.getBounds();
            var insets = Toolkit.getDefaultToolkit().getScreenInsets(config);
            var work = new Rectangle(b.x + insets.left, b.y + insets.top,
                    b.width - insets.left - insets.right, b.height - insets.top - insets.bottom);
            if (work.isEmpty()) work = b;
            screens.put(device.getIDstring(), work);
            var transform = config.getDefaultTransform();
            double sx = transform.getScaleX(), sy = transform.getScaleY();
            var pixels = new Rectangle(b.x, b.y, (int) Math.round(b.width * sx), (int) Math.round(b.height * sy));
            var display = new Display(pixels, work, sx, sy);
            if (device.equals(environment.getDefaultScreenDevice())) detected.add(0, display);
            else detected.add(display);
        }
        if (!detected.isEmpty()) displays = List.copyOf(detected);
        return new DesktopLayout(screens, List.of());
    }

    @Override protected int displayBottom(Area work) {
        // The taskbar is a ledge. Only the monitor's physical edge clips the feet.
        var area = work.toRectangle();
        for (var display : displays) {
            if (display.work.equals(area)) {
                return display.pixels.y + (int) Math.round(display.pixels.height / display.sy);
            }
        }
        return super.displayBottom(work);
    }

    private Display displayFor(Rectangle pixels) {
        Display best = null;
        long largest = 0;
        for (var display : displays) {
            var overlap = display.pixels.intersection(pixels);
            if (overlap.isEmpty()) continue;
            long area = (long) overlap.width * overlap.height;
            if (area > largest) {
                largest = area;
                best = display;
            }
        }
        return best;
    }

    private boolean allowedTitle(String title) {
        if (title.isBlank() || title.equals("Program Manager")) return false;
        if (filters == null) {
            String saved = Main.getInstance().getProperties().getProperty("InteractiveWindows", DEFAULT_TITLES);
            // The bundled alphabet was a catch-all that missed Chinese-only titles.
            filters = DEFAULT_TITLES.equals(saved) ? new String[0] : saved.split("/", -1);
        }
        if (filters.length == 0) return true;
        for (String filter : filters) if (!filter.isBlank() && title.contains(filter)) return true;
        return false;
    }

    private static int owner(Pointer handle) {
        var pid = new IntByReference();
        User32.INSTANCE.GetWindowThreadProcessId(handle, pid);
        return pid.getValue();
    }

    private static boolean visible(Pointer handle) {
        var api = User32.INSTANCE;
        return !api.IsZoomed(handle) && onDesktop(handle);
    }

    // Other virtual desktops can contain WS_VISIBLE windows, too.
    static boolean onDesktop(Pointer handle) {
        var api = User32.INSTANCE;
        if (!api.IsWindowVisible(handle) || api.IsIconic(handle)) return false;
        var cloaked = new IntByReference();
        return Dwmapi.INSTANCE.DwmGetWindowAttribute(handle, Dwmapi.DWMWA_CLOAKED, cloaked, Integer.BYTES) != 0
                || cloaked.getValue() == 0;
    }

    private static Rectangle frame(Pointer handle) {
        // GetWindowRect includes invisible resize borders on modern Windows.
        var rect = new RECT();
        if (Dwmapi.INSTANCE.DwmGetWindowAttribute(handle, Dwmapi.DWMWA_EXTENDED_FRAME_BOUNDS, rect, rect.size()) != 0
                && !User32.INSTANCE.GetWindowRect(handle, rect)) return new Rectangle();
        return rect.bounds();
    }

    private Window sample(Pointer handle) {
        if (handle == null) return null;
        var api = User32.INSTANCE;
        int pid = owner(handle);
        // Opening a pet menu should not drop companions standing on another window.
        if (pid == OWN_PID && active != null) {
            handle = active.target.handle;
            pid = owner(handle);
        }
        if (pid == 0 || pid == OWN_PID || handle.equals(api.GetShellWindow()) || !visible(handle)) return null;
        if ((api.GetWindowLongW(handle, User32.GWL_EXSTYLE)
                & (User32.WS_EX_TOOLWINDOW | User32.WS_EX_NOACTIVATE)) != 0) return null;
        String title = new String(titleBuffer, 0, api.GetWindowTextW(handle, titleBuffer, titleBuffer.length));
        if (!allowedTitle(title)) return null;
        var pixels = frame(handle);
        var display = displayFor(pixels);
        if (display == null || display.logical(pixels).contains(display.work)) return null;
        return new Window(new Target(handle, pid), display, pixels, title);
    }

    private void updateWindow() {
        var api = User32.INSTANCE;
        var handle = api.GetForegroundWindow();
        boolean changed = !Objects.equals(handle, foreground);
        // The taskbar and non-activating overlays can move above a paused pet
        // without changing the foreground. Check once per group, not per frame.
        long now = System.nanoTime();
        if (changed || now - nextOrderCheck >= 0) {
            nextOrderCheck = now + 1_000_000_000L;
            EventQueue.invokeLater(WindowsPetWindow::restoreOrder);
        }
        if (skip > 0 && !changed && api.GetAsyncKeyState(User32.VK_LBUTTON) >= 0) {
            skip--;
            // Do not replay a previous displacement while reusing a sample.
            if (active != null) activeIE.set(activeIE.toRectangle());
            return;
        }
        foreground = handle;
        var next = sample(handle);
        skip = Objects.equals(active, next) ? 3 : 0;
        if (next == null || active == null || !active.target.equals(next.target)) {
            activeIE.setVisible(false);
            if (active != null) activeIE.set(new Rectangle(-1, -1, 0, 0));
            // Release the previous window for one tick so an ongoing throw
            // cannot transfer to an unrelated application on a focus change.
            if (active != null && next != null) next = null;
            if (next != null) {
                activeIE = new Area();
                activeIE.set(next.display.logical(next.pixels));
            }
        }
        active = next;
        if (active != null) activeIE.set(active.display.logical(active.pixels));
    }

    // Launching from the taskbar can put the pointer just outside every work area.
    Area nearest(int x, int y) {
        Area best = null;
        long distance = Long.MAX_VALUE;
        for (var area : getScreens()) {
            long dx = x - Math.max(area.getLeft(), Math.min(x, area.getRight() - 1));
            long dy = y - Math.max(area.getTop(), Math.min(y, area.getBottom() - 1));
            long d = dx * dx + dy * dy;
            if (d < distance) {
                best = area;
                distance = d;
            }
        }
        return best != null ? best : getWorkArea();
    }

    @Override
    public synchronized void tick() {
        int x = cursor.getX(), y = cursor.getY();
        super.tick();
        // A gap between two scaled screens must not become throw velocity.
        if (getScreens().size() > 1 && nearest(x, y) != nearest(cursor.getX(), cursor.getY())) {
            cursor.setDx(0);
            cursor.setDy(0);
        }
        if (!displays.isEmpty()) primary.set(displays.get(0).work);
        if (nativeUnavailable) return;
        try {
            updateWindow();
        } catch (LinkageError failure) {
            nativeUnavailable = true;
            active = null;
            activeIE.setVisible(false);
            Logger.getLogger(getClass().getName()).log(Level.WARNING, "Window tracking unavailable", failure);
        }
    }

    @Override
    public synchronized void moveActiveIE(Point point) {
        if (active == null || !activeIE.isVisible()) return;
        var api = User32.INSTANCE;
        var handle = active.target.handle;
        if (!handle.equals(api.GetForegroundWindow()) || api.GetAsyncKeyState(User32.VK_LBUTTON) < 0
                || !active.equals(sample(handle))) return;
        var outer = new RECT();
        if (!api.GetWindowRect(handle, outer)) return;
        var dest = active.display.physical(point);
        dest.translate(outer.left - active.pixels.x, outer.top - active.pixels.y);
        if (api.SetWindowPos(handle, null, dest.x, dest.y, 0, 0, MOVE_ONLY)) {
            moved.putIfAbsent(active.target, new Point(outer.left, outer.top));
            skip = 0;
        }
    }

    @Override
    public synchronized void restoreIE() {
        for (var entry : moved.entrySet()) {
            var handle = entry.getKey().handle;
            if (owner(handle) != entry.getKey().pid || !visible(handle) || displayFor(frame(handle)) != null) continue;
            var origin = entry.getValue();
            User32.INSTANCE.SetWindowPos(handle, null, origin.x, origin.y, 0, 0, MOVE_ONLY);
        }
        moved.clear();
        skip = 0;
    }

    @Override public Area getWorkArea() { return getScreens().size() > 1 ? primary : getScreen(); }
    // Each pet keeps its own four borders even at a seam between monitors.
    @Override public boolean isScreenTopBottom(Point p) {
        for (var area : getScreens())
            if (area.getTopBorder().isOn(p) || area.getBottomBorder().isOn(p)) return true;
        return false;
    }
    @Override public boolean isScreenLeftRight(Point p) {
        for (var area : getScreens())
            if (area.getLeftBorder().isOn(p) || area.getRightBorder().isOn(p)) return true;
        return false;
    }
    @Override public Area getActiveIE() { return activeIE; }
    @Override public String getActiveIETitle() { return active == null ? "" : active.title; }
    @Override public synchronized void refreshCache() { filters = null; skip = 0; }
    @Override public void dispose() {}
}
