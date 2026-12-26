package com.group_finity.mascot.win;

import com.group_finity.mascot.settings.SettingsWindow;
import com.group_finity.mascot.win.jna.RECT;
import com.group_finity.mascot.win.jna.User32;
import com.sun.jna.Native;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import java.awt.Dialog;
import java.awt.Window;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JWindow;

/** Keep the visible pets together at the front of the Windows topmost band. EDT only. */
final class WindowsPetWindow extends JWindow {
    private static final Pointer HWND_TOPMOST = Pointer.createConstant(-1L);
    private static final int ORDER_ONLY = User32.SWP_NOACTIVATE | User32.SWP_NOMOVE | User32.SWP_NOSIZE
            | User32.SWP_NOOWNERZORDER | User32.SWP_ASYNCWINDOWPOS;
    private static boolean unavailable;

    static void restoreOrder() {
        if (unavailable || !Platform.isWindows()) return;
        try {
            var pets = new LinkedHashSet<Pointer>();
            for (var window : Window.getWindows()) {
                if (!window.isShowing()) continue;
                // Let the user work in our own dialogs. Settings returns to its
                // regular level when another application becomes active.
                if (window instanceof SettingsWindow && window.isAlwaysOnTop() != window.isActive()) {
                    window.setAlwaysOnTop(window.isActive());
                }
                if (window instanceof Dialog && (window.isActive() || window.isAlwaysOnTop())) return;
                if (window instanceof WindowsPetWindow && window.isAlwaysOnTop()) {
                    pets.add(Native.getWindowPointer(window));
                }
            }
            if (!pets.isEmpty() && needsRaise(pets)) {
                for (var pet : pets) {
                    User32.INSTANCE.SetWindowPos(pet, HWND_TOPMOST, 0, 0, 0, 0, ORDER_ONLY);
                }
            }
        } catch (LinkageError failure) {
            // Swing's always-on-top setting still works if native integration fails.
            unavailable = true;
            Logger.getLogger(WindowsPetWindow.class.getName()).log(Level.WARNING, "Pet stacking unavailable", failure);
        }
    }

    private static boolean needsRaise(Set<Pointer> pets) {
        var api = User32.INSTANCE;
        for (var pet : pets) {
            if ((api.GetWindowLongW(pet, User32.GWL_EXSTYLE) & User32.WS_EX_TOPMOST) == 0) return true;
        }

        // Traverse only the windows above the last pet. Bound the walk in case
        // the desktop is being reordered concurrently. Compare native pixels.
        var below = new HashSet<>(pets);
        var rect = new RECT();
        var current = api.GetWindow(pets.iterator().next(), User32.GW_HWNDFIRST);
        for (int i = 0; i < 128 && current != null && !below.isEmpty(); i++,
                current = api.GetWindow(current, User32.GW_HWNDNEXT)) {
            if (below.remove(current) || !WindowsEnvironment.onDesktop(current)
                    || !api.GetWindowRect(current, rect)) continue;
            var bounds = rect.bounds();
            for (var pet : below) {
                if (api.GetWindowRect(pet, rect) && bounds.intersects(rect.bounds())) return true;
            }
        }
        return false;
    }
}
