package com.group_finity.mascot;

import com.group_finity.mascot.environment.LayoutFixture;
import com.group_finity.mascot.menu.MenuText;
import com.group_finity.mascot.menu.PetMenu;
import com.group_finity.mascot.settings.SettingsText;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.util.Arrays;
import java.util.function.Predicate;
import javax.swing.*;

/** Drive only the isolated test pets. No system mouse events or user settings. */
public final class PetMenuTest {
    private static final class Population extends Manager {
        int limit = 3;
        int scale = 100;
        Mascot kept, split, removed;
        @Override public int getScalePercent() { return scale; }
        @Override public void setScalePercent(int percent) { scale = percent; }
        @Override public int getLimit() { return limit; }
        @Override public int getCount() { return 2; }
        @Override public boolean canAdd() { return getCount() < limit; }
        @Override public void setLimit(int value, Mascot keep) { limit = value; kept = keep; }
        @Override public boolean split(Mascot parent) { split = parent; return true; }
        @Override public void remove(Mascot pet) { removed = pet; pet.setManager(null); }
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    private static Component find(Container parent, Predicate<Component> match) {
        for (Component c : parent.getComponents()) {
            if (match.test(c)) return c;
            if (c instanceof Container child) {
                Component result = find(child, match);
                if (result != null) return result;
            }
        }
        return null;
    }

    private static JButton button(Container menu, String text) {
        return (JButton) find(menu, c -> c instanceof JButton b && text.equals(b.getText()));
    }

    private static void checkMenuPainting(RootPaneContainer window) {
        var panel = (JComponent) window.getContentPane();
        check(panel.isOpaque() && panel.isDoubleBuffered(),
                "A row repaint can clear a strip of the translucent window");
        check(find(panel, c -> c instanceof JButton b && b.getHeight() > 0 && b.isDefaultCapable()) == null,
                "Menu rows must not pulse as the dialog's default button");
    }

    private static JWindow submenu(PetMenu menu, String text) {
        button(menu, text).doClick(0);
        var child = (JWindow) Arrays.stream(menu.getOwnedWindows())
                .filter(Window::isDisplayable).findFirst().orElseThrow();
        checkMenuPainting(child);
        if (menu.isShowing()) {
            check(child.isShowing() && menu.getBounds().intersects(child.getBounds()), "Submenu gap");
            var trigger = button(menu, text);
            int mid = trigger.getLocationOnScreen().y + trigger.getHeight() / 2;
            check(mid >= child.getY() && mid < child.getY() + child.getHeight(), "Unreachable submenu");
        }
        return child;
    }

    private static PetMenu open(JWindow source, Mascot pet, Population manager, boolean controlClick) {
        if (!Boolean.getBoolean("mansui.test.live")) {
            return new PetMenu(source, pet, manager);
        }
        int button = controlClick ? MouseEvent.BUTTON1 : MouseEvent.BUTTON3;
        for (int id : new int[]{MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED}) {
            int modifiers = controlClick && id == MouseEvent.MOUSE_PRESSED ? InputEvent.CTRL_DOWN_MASK : 0;
            source.dispatchEvent(new MouseEvent(source, id, System.currentTimeMillis(), modifiers,
                    15, 15, 100, 120, 1, false, button));
        }
        return Arrays.stream(Window.getWindows()).filter(w -> w instanceof PetMenu && w.isShowing())
                .map(PetMenu.class::cast).findFirst().orElseThrow();
    }

    private static JButton arrow(PetMenu menu, String name) {
        return (JButton) find(menu, c -> c instanceof JButton b &&
                name.equals(b.getAccessibleContext().getAccessibleName()));
    }

    private static void wheel(JTextField input, int delta) {
        Component row = find(SwingUtilities.getWindowAncestor(input), c -> "limit".equals(c.getName()));
        row.dispatchEvent(new MouseWheelEvent(row, MouseEvent.MOUSE_WHEEL, 0, 0, 1, 1, 0, false,
                MouseWheelEvent.WHEEL_UNIT_SCROLL, 1, delta));
    }

    private static void capture(Container surface, String variable) {
        String file = System.getenv(variable);
        if (file == null) return;
        var image = new BufferedImage(surface.getWidth() * 2, surface.getHeight() * 2, BufferedImage.TYPE_INT_ARGB_PRE);
        var g = image.createGraphics();
        g.scale(2, 2);
        surface.printAll(g);
        g.dispose();
        try {
            ImageIO.write(image, "png", new File(file));
        } catch (IOException error) {
            throw new AssertionError(error);
        }
    }

    private static void checkRows(PetMenu menu, String... expected) {
        checkMenuPainting(menu);
        Component[] rows = menu.getContentPane().getComponents();
        check(rows.length == expected.length, "Unexpected rows or separators");
        for (int i = 0; i < expected.length; i++) {
            String title = rows[i] instanceof AbstractButton b ? b.getText()
                    : rows[i] instanceof JSeparator ? "divider" : rows[i].getName();
            check(expected[i].equals(title), "Row " + i + ": " + title);
        }
        int divider = rows.length - 4;
        var language = rows[divider + 1];
        check(rows[divider + 2] instanceof JButton settings && settings.isEnabled()
                && settings.getActionListeners().length > 0
                && settings.getFontMetrics(settings.getFont()).stringWidth(settings.getText()) + 22 <= settings.getWidth(),
                "Missing or clipped settings button");
        check(rows[divider] instanceof JSeparator line && line.getOrientation() == SwingConstants.HORIZONTAL
                && line.getHeight() > 0 && line.getHeight() < language.getHeight() / 2
                && line.getY() + line.getHeight() == language.getY(), "Language must follow a thin divider");
    }

    private static void exercise() {
        JDialog.setDefaultLookAndFeelDecorated(true);
        Population manager = new Population();
        Mascot pet = new Mascot("Neuron");
        pet.setManager(manager);
        pet.setPaused(true);
        JWindow source = Arrays.stream(Window.getWindows()).filter(JWindow.class::isInstance)
                .map(JWindow.class::cast).findFirst().orElseThrow();
        PetMenu menu = open(source, pet, manager, false);
        check(menu.isFocusableWindow(), "Number entry cannot receive focus");
        checkRows(menu, "分化", "删除", "动作", "外观", "跟随鼠标", "全局缩放", "limit", "divider", "语言", "设置", "退出");
        check(button(menu, "退出").isEnabled(), "Quit unavailable while paused");
        check(button(menu, "更多…") == null && button(menu, "应用") == null, "Legacy menu actions");
        check(find(menu, c -> c instanceof JLabel l && (l.getText().contains("当前")
                || l.getText().contains("20"))) == null, "Legacy status/limit label");
        JTextField input = (JTextField) find(menu, JTextField.class::isInstance);
        wheel(input, -1);
        check("4".equals(input.getText()) && manager.limit == 4, "Wheel did not apply");
        for (String invalid : new String[]{"", "0", "21", "1.3"}) {
            input.setText(invalid);
            input.postActionEvent();
            check(manager.limit == 4 && "4".equals(input.getText()), "Accepted " + invalid);
        }
        input.setText("1");
        check(manager.limit == 4, "Intermediate keystroke removed pets");
        input.postActionEvent();
        wheel(input, 1);
        check(!arrow(menu, "降低上限").isEnabled() && arrow(menu, "增加上限").isEnabled(), "Minimum buttons");
        check(manager.kept == pet && manager.limit == 1 && pet.isPaused(), "Wrong pet or pause state");
        menu.dispose();
        menu = open(source, pet, manager, true);
        check(!button(menu, "分化").isEnabled(), "Split allowed when full");
        input = (JTextField) find(menu, JTextField.class::isInstance);
        input.setText("19");
        input.postActionEvent();
        arrow(menu, "增加上限").doClick(0);
        wheel(input, -1);
        check(manager.limit == 20 && !arrow(menu, "增加上限").isEnabled()
                && arrow(menu, "降低上限").isEnabled(), "Maximum buttons");
        Mascot other = new Mascot("Neuron");
        other.setManager(manager);
        var follow = (JToggleButton) find(menu, JToggleButton.class::isInstance);
        check(!follow.isSelected() && follow.getText().equals("跟随鼠标"), "Follow default");
        follow.doClick(0);
        check(follow.isSelected() && pet.isFollowingMouse() && !other.isFollowingMouse(), "Follow leaked");
        capture(menu.getContentPane(), "MANSUI_MENU_CAPTURE");
        menu.dispose();
        other.setFollowingMouse(true);
        menu = open(source, pet, manager, false);
        follow = (JToggleButton) find(menu, JToggleButton.class::isInstance);
        check(follow.isSelected(), "Reopened menu lost check");
        follow.doClick(0);
        check(!follow.isSelected() && !pet.isFollowingMouse() && other.isFollowingMouse(), "Follow off leaked");
        var choices = submenu(menu, "全局缩放");
        for (int value : new int[]{20, 40, 60, 80, 100, 120}) {
            var choice = button(choices, value + "%");
            check(choice != null && choice.isSelected() == (value == 100), "Scale option " + value);
        }
        button(choices, "20%").doClick(0);
        check(manager.scale == 20 && !menu.isDisplayable() && !choices.isDisplayable(), "Scale choice");
        pet.setPaused(false);
        pet.setAnchor(new Point(0, 610));
        pet.setLookRight(false);
        menu = open(source, pet, manager, false);
        var behaviorMenu = submenu(menu, "动作");
        String[] labels = {"万穗", "逗猫", "坐下", "坐下荡腿", "坐下面向鼠标", "奔跑", "爬行", "跳跃", "拥抱同伴", "抛起同伴"};
        var commands = button(behaviorMenu, "爬行").getParent().getComponents();
        check(commands.length == labels.length, "Unexpected action count");
        for (int i = 0; i < commands.length; i++) {
            var choice = (JButton) commands[i];
            check(labels[i].equals(choice.getText()), "Unexpected action order " + i);
            check(choice.isEnabled() == labels[i].equals("爬行"), "Wall action " + choice.getText());
        }
        capture(behaviorMenu.getContentPane(), "MANSUI_WALL_CAPTURE");
        button(behaviorMenu, "万穗").doClick(0);
        check(menu.isDisplayable() && pet.getBehavior() == null, "Disabled action played");
        menu.dispose();
        pet.setAnchor(new Point(250, 1169));
        pet.setFollowingMouse(true);
        menu = open(source, pet, manager, false);
        behaviorMenu = submenu(menu, "动作");
        check(!button(behaviorMenu, "拥抱同伴").isEnabled() && !button(behaviorMenu, "抛起同伴").isEnabled(),
                "Unpaired interaction enabled");
        capture(behaviorMenu.getContentPane(), "MANSUI_ACTIONS_CAPTURE");
        button(behaviorMenu, "万穗").doClick(0);
        check(!menu.isDisplayable() && "Behavior(HeartHeartHeart)".equals(String.valueOf(pet.getBehavior())),
                "Renamed heart action did not play the original animation");
        pet.setFollowingMouse(true);
        menu = open(source, pet, manager, false);
        behaviorMenu = submenu(menu, "动作");
        button(behaviorMenu, "逗猫").doClick(0);
        check(!menu.isDisplayable() && "Behavior(PlayWithCat)".equals(String.valueOf(pet.getBehavior()))
                && !pet.isFollowingMouse(), "Cat action did not play");
        menu = open(source, pet, manager, false);
        behaviorMenu = submenu(menu, "动作");
        button(behaviorMenu, "坐下").doClick(0);
        check(!menu.isDisplayable() && !behaviorMenu.isDisplayable(), "Action did not close menu");
        check("Behavior(SitDown)".equals(String.valueOf(pet.getBehavior())) && !pet.isFollowingMouse()
                && other.getBehavior() == null && other.isFollowingMouse(), "Wrong action target");
        other.dispose();
        menu = open(source, pet, manager, false);
        button(menu, "分化").doClick(0);
        check(manager.split == pet, "Wrong split target");
        menu = open(source, pet, manager, false);
        button(menu, "删除").doClick(0);
        check(manager.removed == pet && !menu.isDisplayable(), "Wrong delete target");
    }

    private static void checkPairMenu() {
        Manager manager = new Manager();
        Mascot actor = new Mascot("Neuron"), guest = new Mascot("Neuron");
        manager.add(actor);
        manager.add(guest);
        try {
            var config = Main.getInstance().getConfiguration("Neuron");
            actor.setAnchor(new Point(700, 1080));
            guest.setAnchor(new Point(900, 1080));
            actor.setBehavior(config.buildBehavior("StandUp"));
            guest.setBehavior(config.buildBehavior("StandUp"));
            actor.setFollowingMouse(true);
            guest.setFollowingMouse(true);
            var source = new JWindow();
            var menu = new PetMenu(source, actor, manager);
            var options = submenu(menu, "动作");
            check(button(options, "拥抱同伴").isEnabled() && button(options, "抛起同伴").isEnabled(),
                    "Ready pair disabled");
            guest.setDragging(true);
            button(options, "拥抱同伴").doClick(0);
            check(menu.isDisplayable() && !button(options, "拥抱同伴").isEnabled() && actor.isFollowingMouse(),
                    "Stale option changed state");
            guest.setDragging(false);
            button(menu, "动作").doClick(0);
            options = submenu(menu, "动作");
            button(options, "抛起同伴").doClick(0);
            check(!menu.isDisplayable() && CompanionActions.busy(actor) && CompanionActions.busy(guest)
                    && !actor.isFollowingMouse() && guest.isFollowingMouse(), "Pair dispatch");
            source.dispose();
        } catch (Exception error) {
            throw new AssertionError(error);
        } finally {
            manager.disposeAll();
        }
    }

    private static void scroll(JButton row, double rotation) {
        var event = new MouseWheelEvent(row, MouseEvent.MOUSE_WHEEL, 0, 0, 1, 1, 1, 1, 0, false,
                MouseWheelEvent.WHEEL_UNIT_SCROLL, 1, (int) rotation, rotation);
        row.dispatchEvent(event);
        check(event.isConsumed(), "Wheel event fell through the appearance menu");
    }

    private static void checkAppearance() {
        var manager = new Population();
        var pet = new Mascot("Neuron");
        var other = new Mascot("Neuron") {
            @Override public boolean supportsGlass() { return false; }
        };
        pet.setManager(manager);
        other.setManager(manager);
        var source = new JWindow();
        var menu = new PetMenu(source, pet, manager);
        var options = submenu(menu, "外观");
        // doClick alone never transfers keyboard focus. Reproduce the focus event
        // that starts Aqua's 50 ms default-button pulse after a real click.
        var trigger = button(menu, "外观");
        var focus = new FocusEvent(trigger, FocusEvent.FOCUS_GAINED);
        for (var listener : trigger.getFocusListeners()) listener.focusGained(focus);
        check(menu.getRootPane().getDefaultButton() == null && !trigger.isDefaultCapable(),
                "Focused appearance row can start the default-button animation");
        var normal = button(options, "普通");
        var glass = button(options, "液态玻璃");
        check(normal.isSelected() && pet.opacity(false) == 100, "Normal default");
        check((glass != null) == pet.supportsGlass(), "Glass capability");
        scroll(normal, .4);
        check(pet.opacity(false) == 100, "Fractional trackpad step");
        scroll(normal, .6);
        check(pet.opacity(false) == 95 && normal.getAccessibleContext().getAccessibleName().contains("95%"),
                "Opacity did not refresh");
        scroll(normal, 30);
        check(pet.opacity(false) == 10, "Minimum opacity");
        scroll(normal, -30);
        check(pet.opacity(false) == 100, "Maximum opacity");
        scroll(normal, 3);
        if (glass != null) {
            check(!glass.isSelected() && pet.opacity(true) == 80, "Glass default");
            scroll(glass, -1);
            check(glass.isSelected() && !normal.isSelected() && pet.isGlass()
                    && pet.opacity(true) == 85, "Select glass by scrolling");
            scroll(glass, 3);
            normal.doClick(0);
            check(!pet.isGlass() && normal.isSelected() && !glass.isSelected()
                    && pet.opacity(false) == 85 && pet.opacity(true) == 70, "Appearance values were coupled");
            glass.doClick(0);
            check(pet.isGlass() && pet.opacity(true) == 70, "Select glass by click");
        }
        check(menu.isDisplayable() && options.isDisplayable(), "Opacity closed the menu");
        for (boolean released : new boolean[]{false, true}) {
            var key = KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0, released);
            var binding = trigger.getInputMap().get(key);
            var action = trigger.getActionMap().get(binding);
            check(action != null, "Missing focused Enter action");
            action.actionPerformed(new ActionEvent(trigger, ActionEvent.ACTION_PERFORMED, "Enter"));
        }
        check(menu.isDisplayable() && !options.isDisplayable(), "Enter did not collapse appearance");
        menu.dispose();
        menu = new PetMenu(source, pet, manager);
        options = submenu(menu, "外观");
        check(button(options, "普通").isSelected() == !pet.isGlass()
                && pet.opacity(false) == 85, "Lost appearance after reopening the menu");
        menu.dispose();
        menu = new PetMenu(source, other, manager);
        options = submenu(menu, "外观");
        check(button(options, "液态玻璃") == null && button(options, "普通").isSelected()
                && other.opacity(false) == 100, "Appearance leaked between pets or platforms");
        menu.dispose();
        pet.dispose();
        other.dispose();
        source.dispose();
    }

    private static void checkLanguages() {
        var tags = MenuText.tags();
        check(tags.size() == 21 && tags.stream().distinct().count() == 21, "Missing or duplicate languages");
        var manager = new Population();
        var pet = new Mascot("Neuron");
        pet.setManager(manager);
        var source = new JWindow();
        var config = source.getGraphicsConfiguration();
        var app = Main.getInstance();
        var tray = PetMenu.tray(config, manager);
        checkRows(tray, "全局缩放", "limit", "divider", "语言", "设置", "退出");
        capture(tray.getContentPane(), "MANSUI_TRAY_CAPTURE");
        var input = (JTextField) find(tray, JTextField.class::isInstance);
        wheel(input, -1);
        check(manager.limit == 4, "Tray limit did not apply");
        button(submenu(tray, "全局缩放"), "80%").doClick(0);
        check(manager.scale == 80 && !tray.isDisplayable(), "Tray scale did not apply");

        // Switch from both entry points and read the resulting labels on the other menu.
        for (int i = 0; i < tags.size(); i++) {
            String previous = app.getLanguageTag(), tag = tags.get(i);
            var menu = i % 2 == 0 ? PetMenu.tray(config, manager) : new PetMenu(source, pet, manager);
            var languages = submenu(menu, MenuText.get(previous, "language"));
            if (i == 0) capture(languages.getContentPane(), "MANSUI_LANGUAGES_CAPTURE");
            var choice = (JButton) find(languages, c -> c instanceof JButton && tag.equals(c.getName()));
            check(choice != null && MenuText.name(tag).equals(choice.getText()), "Missing language " + tag);
            var current = button(languages, MenuText.name(previous));
            check(current != null && current.isSelected(), "Wrong language selection " + previous);
            choice.doClick(0);
            check(!menu.isDisplayable() && tag.equals(app.getLanguageTag())
                    && tag.equals(app.getProperties().getProperty("Language")), "Language did not change " + tag);
            for (String key : new String[]{"system", "launch", "updates", "version", "check", "checking", "latest",
                    "new", "update", "download", "downloading", "retry", "error", "failed", "loginError",
                    "loginApproval", "manual", "installing", "restart", "ready"}) {
                String text = SettingsText.get(tag, key);
                check(!text.isBlank() && !text.equals(key), "Missing settings text " + tag + " " + key);
            }
            tray = PetMenu.tray(config, manager);
            checkRows(tray, MenuText.get(tag, "scale"), "limit", "divider",
                    MenuText.get(tag, "language"), MenuText.get(tag, "settings"), MenuText.get(tag, "quit"));
            tray.dispose();
            menu = new PetMenu(source, pet, manager);
            checkRows(menu, MenuText.get(tag, "split"), MenuText.get(tag, "remove"),
                    MenuText.get(tag, "actions"), MenuText.get(tag, "appearance"), MenuText.get(tag, "follow"),
                    MenuText.get(tag, "scale"), "limit", "divider",
                    MenuText.get(tag, "language"), MenuText.get(tag, "settings"), MenuText.get(tag, "quit"));
            var caption = (JLabel) find(menu, c -> c instanceof JLabel l && l.getLabelFor() != null);
            check(caption != null && MenuText.get(tag, "limit").equals(caption.getText())
                    && caption.getWidth() >= caption.getPreferredSize().width, "Clipped or wrong limit " + tag);
            check(arrow(menu, MenuText.get(tag, "increase")) != null
                    && arrow(menu, MenuText.get(tag, "decrease")) != null, "Limit arrows " + tag);
            var looks = submenu(menu, MenuText.get(tag, "appearance"));
            for (String key : new String[]{"normal", "glass"}) {
                var item = button(looks, MenuText.get(tag, key));
                if (key.equals("glass") && !pet.supportsGlass()) {
                    check(item == null, "Unsupported glass menu on " + tag);
                    continue;
                }
                check(item != null && key.equals(item.getName()) &&
                        MenuText.get(tag, "opacityHint").equals(item.getToolTipText()), "Appearance row " + tag);
                var fm = item.getFontMetrics(item.getFont());
                check(fm.stringWidth(item.getText()) + fm.stringWidth("100%") + 48 <= item.getWidth(),
                        "Clipped appearance label " + tag);
            }
            var actions = submenu(menu, MenuText.get(tag, "actions"));
            for (var action : PetAction.values()) {
                var label = MenuText.get(tag, action.name());
                var item = button(actions, label);
                check(item != null && action.name().equals(item.getName()) && !label.isBlank()
                        && item.getFontMetrics(item.getFont()).stringWidth(label) <= item.getWidth() - 11,
                        "Missing or clipped action " + tag + " " + action);
            }
            menu.dispose();
        }
        var reset = PetMenu.tray(config, manager);
        button(submenu(reset, MenuText.get(app.getLanguageTag(), "language")), MenuText.name("zh-CN")).doClick(0);
        check("zh-CN".equals(app.getLanguageTag()), "Language reset failed");
        source.dispose();
        pet.dispose();
    }

    private static JDialog settingsWindow() {
        var windows = Arrays.stream(Window.getWindows())
                .filter(w -> w.isShowing() && "settingsWindow".equals(w.getName())).toList();
        check(windows.size() == 1, "Expected one settings window, found " + windows.size());
        return (JDialog) windows.get(0);
    }

    private static Rectangle workArea(GraphicsConfiguration config) {
        var bounds = config.getBounds();
        var insets = Toolkit.getDefaultToolkit().getScreenInsets(config);
        return new Rectangle(bounds.x + insets.left, bounds.y + insets.top,
                bounds.width - insets.left - insets.right, bounds.height - insets.top - insets.bottom);
    }

    private static JDialog openSettings(PetMenu menu, GraphicsConfiguration config) {
        var work = workArea(config);
        menu.open(new Point(work.x + 120, work.y + 160));
        button(menu, "设置").doClick(0);
        var dialog = settingsWindow();
        check(!menu.isDisplayable(), "Settings left the menu open");
        check(work.contains(dialog.getBounds()), "Settings outside " + work + ": " + dialog.getBounds());
        return dialog;
    }

    private static void checkSettingsWindow() {
        var screens = GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices();
        for (int i = 0; i < screens.length; i++) {
            checkSettingsWindow(screens[i].getDefaultConfiguration(),
                    screens[(i + 1) % screens.length].getDefaultConfiguration());
        }
    }

    private static void checkSettingsWindow(GraphicsConfiguration here, GraphicsConfiguration next) {
        var manager = new Population();
        var pet = new Mascot("Neuron");
        pet.setManager(manager);
        var source = new JWindow(here);
        try {
            var dialog = openSettings(new PetMenu(source, pet, manager), here);
            check(!PetMenu.isOpenFor(pet), "Settings left the pet paused");
            check(!dialog.isModal(), "Settings must allow continued pet interaction");
            var work = workArea(here);
            dialog.setLocation(work.x + 20, work.y + 20);
            var moved = dialog.getLocation();
            check(openSettings(PetMenu.tray(here, manager), here) == dialog
                    && moved.equals(dialog.getLocation()), "Same-screen reopen lost the user's position");
            check(openSettings(PetMenu.tray(next, manager), next) == dialog, "Tray replaced the settings window");
            check(openSettings(new PetMenu(source, pet, manager), here) == dialog, "Pet replaced the settings window");
            dialog.dispatchEvent(new WindowEvent(dialog, WindowEvent.WINDOW_CLOSING));
            check(!dialog.isShowing() && pet.getManager() == manager, "Closing settings affected the pet");
            openSettings(PetMenu.tray(here, manager), here).dispose();
        } finally {
            source.dispose();
            pet.dispose();
        }
    }

    private static void checkTrayPosition() {
        for (var device : GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices()) {
            var config = device.getDefaultConfiguration();
            var bounds = config.getBounds();
            var work = workArea(config);
            var tray = PetMenu.tray(config, new Population());
            tray.open(new Point(bounds.x + bounds.width - 1, bounds.y + bounds.height - 1));
            check(tray.isShowing() && work.contains(tray.getBounds()),
                    "Tray outside work area " + work + " " + tray.getBounds());
            var child = submenu(tray, "语言");
            check(work.contains(child.getBounds()), "Language list outside work area " + child.getBounds());
            tray.dispose();
        }
    }

    private static void checkPointerExit() throws Exception {
        Population manager = new Population();
        Mascot[] pets = new Mascot[2];
        PetMenu[] menus = new PetMenu[2];
        SwingUtilities.invokeAndWait(() -> {
            for (int i = 0; i < 2; i++) {
                pets[i] = new Mascot("Neuron");
                pets[i].setManager(manager);
                pets[i].setAnchor(new Point(250, 1169));
                try {
                    pets[i].setBehavior(Main.getInstance().getConfiguration("Neuron").buildBehavior("SitDown"));
                } catch (Exception error) {
                    throw new AssertionError(error);
                }
                var source = Arrays.stream(Window.getWindows()).filter(JWindow.class::isInstance)
                        .map(JWindow.class::cast).findFirst().orElseThrow();
                var menu = menus[i] = new PetMenu(source, pets[i], manager);
                Rectangle area = menu.getGraphicsConfiguration().getBounds();
                Point cursor = MouseInfo.getPointerInfo().getLocation();
                // Put the test menu away from the real pointer. Never move the user's mouse.
                int x = cursor.x < area.getCenterX() ? area.x + area.width - 10 : area.x + 10;
                Point target = new Point(x, area.y + area.height - 5);
                menu.open(target);
                check(menu.getBounds().contains(target), "Pointer outside opening menu");
                pets[i].tick();
                check(pets[i].getTime() == 0, "Menu did not pause owner");
            }
            check(!menus[0].isDisplayable() && !PetMenu.isOpenFor(pets[0]), "Stale menu");
            pets[0].tick();
            check(pets[0].getTime() == 1, "Previous pet did not resume immediately");
            submenu(menus[1], "全局缩放");
        });
        Thread.sleep(200);
        SwingUtilities.invokeAndWait(() -> {
            check(!menus[1].isDisplayable() && !PetMenu.isOpenFor(pets[1]), "Menu remained after exit");
            pets[1].tick();
            check(pets[1].getTime() == 1, "Menu owner did not resume on exit");
            for (Mascot pet : pets) pet.dispose();
        });
    }

    private static void checkSilentChanges() throws Exception {
        Manager manager = new Manager();
        PetMenu[] current = new PetMenu[1];
        Mascot[] pets = new Mascot[4];
        SwingUtilities.invokeAndWait(() -> {
            for (int i = 0; i < pets.length; i++) {
                pets[i] = new Mascot("Neuron");
                manager.add(pets[i]);
            }
            manager.setLimit(4, pets[3]);
            JWindow source = Arrays.stream(Window.getWindows()).filter(JWindow.class::isInstance)
                    .map(JWindow.class::cast).findFirst().orElseThrow();
            var menu = current[0] = new PetMenu(source, pets[3], manager);
            arrow(menu, "降低上限").doClick(0);
            check(manager.getCount() == 3 && pets[3].getManager() == manager, "Expected one silent removal");
            arrow(menu, "增加上限").doClick(0);
            check(manager.getLimit() == 4 && manager.getCount() == 3, "Raising limit spawned a pet");
            var input = (JTextField) find(menu, JTextField.class::isInstance);
            input.setText("1");
            input.setText("12");
            check(manager.getCount() == 3, "Removed pets mid-entry");
        });
        Thread.sleep(950);
        SwingUtilities.invokeAndWait(() -> {
            check(manager.getLimit() == 12 && manager.getCount() == 3, "Silent two-digit limit failed");
            ((JTextField) find(current[0], JTextField.class::isInstance)).setText("2");
        });
        Thread.sleep(950);
        SwingUtilities.invokeAndWait(() -> {
            check(manager.getLimit() == 2 && manager.getCount() == 2, "Silent reduction failed");
            current[0].dispose();
            manager.disposeAll();
        });
    }

    public static void main(String[] args) throws Exception {
        try {
            check(Main.getInstance().loadConfiguration("Neuron"), "Load action list");
            LayoutFixture.set(NativeFactory.getInstance().getEnvironment(), new Rectangle(500, 1080, 800, 89));
            SwingUtilities.invokeAndWait(PetMenuTest::exercise);
            SwingUtilities.invokeAndWait(PetMenuTest::checkPairMenu);
            SwingUtilities.invokeAndWait(PetMenuTest::checkAppearance);
            SwingUtilities.invokeAndWait(PetMenuTest::checkLanguages);
            if (Boolean.getBoolean("mansui.test.live")) {
                SwingUtilities.invokeAndWait(PetMenuTest::checkTrayPosition);
                SwingUtilities.invokeAndWait(PetMenuTest::checkSettingsWindow);
                checkPointerExit();
            }
            checkSilentChanges();
            System.out.println("Pet and tray menus, 21 languages, action list, appearance, settings, scale, limit and independent controls passed");
        } finally {
            SwingUtilities.invokeAndWait(() -> {
                for (Window w : Window.getWindows()) w.dispose();
            });
        }
    }
}
