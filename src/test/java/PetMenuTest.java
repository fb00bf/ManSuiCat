package com.group_finity.mascot;

import com.group_finity.mascot.ai.AiClient;
import com.group_finity.mascot.ai.AiState;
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
        Mascot kept, split;
        @Override public int getScalePercent() { return scale; }
        @Override public void setScalePercent(int percent) { scale = percent; }
        @Override public int getLimit() { return limit; }
        @Override public int getCount() { return 2; }
        @Override public boolean canAdd() { return getCount() < limit; }
        @Override public void setLimit(int value, Mascot keep) { limit = value; kept = keep; }
        @Override public boolean split(Mascot parent) { split = parent; return true; }
        @Override public void remove(Mascot pet) { pet.setManager(null); }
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

    private static BufferedImage render(Container surface, int scale) {
        var image = new BufferedImage(surface.getWidth() * scale, surface.getHeight() * scale, BufferedImage.TYPE_INT_ARGB_PRE);
        var g = image.createGraphics();
        g.scale(scale, scale);
        surface.printAll(g);
        g.dispose();
        return image;
    }

    private static void capture(Container surface, String variable) {
        String file = System.getenv(variable);
        if (file == null) return;
        try {
            ImageIO.write(render(surface, 2), "png", new File(file));
        } catch (IOException error) {
            throw new AssertionError(error);
        }
    }

    private static void checkTint(Color color, String theme) {
        int red = color.getRed(), green = color.getGreen(), blue = color.getBlue();
        boolean matches = switch (theme) {
            case "wheat" -> red > green && green > blue;
            case "celadon" -> green > red && red > blue;
            case "lilac" -> blue > red && red > green;
            default -> throw new AssertionError(theme);
        };
        check(matches, "Expected " + theme + ", got " + color);
    }

    private static void checkGradient(RootPaneContainer window, String theme) {
        var image = render(window.getContentPane(), 1);
        // Stay inside the rounded panel's five-pixel inset, clear of any rows.
        var start = new Color(image.getRGB(3, 12));
        var end = new Color(image.getRGB(image.getWidth() - 4, image.getHeight() - 13));
        checkTint(start, theme);
        checkTint(end, theme);
        check(start.getBlue() > end.getBlue(), "Missing menu gradient");
    }

    private static void checkTheme(PetMenu menu, String expanded, JWindow child, String theme) {
        checkGradient(menu, theme);
        checkGradient(child, theme);
        var row = render(button(menu, expanded), 1);
        checkTint(new Color(row.getRGB(row.getWidth() / 2, row.getHeight() / 2)), theme);
        var input = (JTextField) find(menu, JTextField.class::isInstance);
        int selection = switch (theme) {
            case "wheat" -> 0xFFCE66;
            case "celadon" -> 0x93CE99;
            case "lilac" -> 0xD4B5EF;
            default -> throw new AssertionError(theme);
        };
        check(input.getSelectionColor().equals(new Color(selection)), "Wrong limit selection color");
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
        checkRows(menu, "添加", "分化", "删除", "动作", "外观", "跟随鼠标", "AI 联动", "全局缩放", "limit", "divider", "语言", "设置", "退出");
        check(button(menu, "退出").isEnabled(), "Quit unavailable while paused");
        check(button(menu, "更多…") == null && button(menu, "应用") == null, "Legacy menu actions");
        check(find(menu, c -> c instanceof JLabel l && (l.getText().contains("当前")
                || l.getText().contains("20"))) == null, "Legacy status/limit label");
        JTextField input = (JTextField) find(menu, JTextField.class::isInstance);
        wheel(input, -1);
        check("4".equals(input.getText()) && manager.limit == 4, "Wheel did not apply");
        for (String invalid : new String[]{"", "0", "51", "1.3"}) {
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
        check(!button(menu, "添加").isEnabled() && !button(menu, "分化").isEnabled(), "Population controls enabled when full");
        input = (JTextField) find(menu, JTextField.class::isInstance);
        input.setText("49");
        input.postActionEvent();
        arrow(menu, "增加上限").doClick(0);
        wheel(input, -1);
        check(manager.limit == 50 && "50".equals(input.getText()) && !arrow(menu, "增加上限").isEnabled()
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
        String[] labels = {"万穗万穗", "逗猫", "坐下", "坐下荡腿", "坐下面向鼠标", "奔跑", "爬行", "跳跃", "拥抱同伴", "抛起同伴"};
        var commands = button(behaviorMenu, "爬行").getParent().getComponents();
        check(commands.length == labels.length, "Unexpected action count");
        for (int i = 0; i < commands.length; i++) {
            var choice = (JButton) commands[i];
            check(labels[i].equals(choice.getText()), "Unexpected action order " + i);
            check(choice.isEnabled() == labels[i].equals("爬行"), "Wall action " + choice.getText());
        }
        capture(behaviorMenu.getContentPane(), "MANSUI_WALL_CAPTURE");
        button(behaviorMenu, "万穗万穗").doClick(0);
        check(menu.isDisplayable() && pet.getBehavior() == null, "Disabled action played");
        menu.dispose();
        pet.setAnchor(new Point(250, 1169));
        pet.setFollowingMouse(true);
        menu = open(source, pet, manager, false);
        behaviorMenu = submenu(menu, "动作");
        check(!button(behaviorMenu, "拥抱同伴").isEnabled() && !button(behaviorMenu, "抛起同伴").isEnabled(),
                "Unpaired interaction enabled");
        capture(behaviorMenu.getContentPane(), "MANSUI_ACTIONS_CAPTURE");
        button(behaviorMenu, "万穗万穗").doClick(0);
        check(!menu.isDisplayable() && "Behavior(Exclusive)".equals(String.valueOf(pet.getBehavior())),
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
        pet.dispose();
    }

    private static void checkCharacters() {
        var manager = new Manager();
        var source = new JWindow();
        int oldLimit = manager.getLimit();
        try {
            manager.setLimit(3, null);
            manager.setExitOnLastRemoved(false);
            check(!manager.addCharacter("unknown") && manager.getCount() == 0, "Unknown character");
            var tray = PetMenu.tray(source.getGraphicsConfiguration(), manager);
            var picker = submenu(tray, "添加");
            checkTheme(tray, "添加", picker, "wheat");
            var rows = button(picker, "满穗").getParent().getComponents();
            check(rows[0] == button(picker, "满穗") && rows[1] == button(picker, "林翩翩")
                    && rows[2] == button(picker, "琼华"), "Character order");
            button(picker, "满穗").doClick(0);
            check(!tray.isDisplayable() && manager.getCount("Neuron") == 1 && manager.isExitOnLastRemoved(), "Tray add");
            var mansui = manager.members().get(0);
            var menu = new PetMenu(source, mansui, manager);
            check(!button(menu, "删除").isEnabled() && button(menu, "退出").isEnabled(),
                    "Last pet must disable Delete and keep Quit available");
            button(menu, "删除").doClick(0);
            check(menu.isDisplayable() && manager.getCount() == 1 && mansui.getManager() == manager,
                    "Disabled delete removed the last pet");
            picker = submenu(menu, "添加");
            checkTheme(menu, "添加", picker, "wheat");
            capture(picker.getContentPane(), "MANSUI_ADD_CAPTURE");
            button(picker, "林翩翩").doClick(0);
            check(!menu.isDisplayable() && manager.getCount("LinPianpian") == 1, "Pet add");
            var lin = manager.members().get(1);
            lin.setAnchor(new Point(900, 1080));
            menu = new PetMenu(source, lin, manager);
            var actions = submenu(menu, "动作");
            checkTheme(menu, "动作", actions, "celadon");
            capture(menu.getContentPane(), "MANSUI_LIN_MENU_CAPTURE");
            capture(actions.getContentPane(), "MANSUI_DANCE_CAPTURE");
            check(button(actions, "万穗万穗") == null && button(actions, "翩翩起舞").isEnabled(), "Wrong exclusive action");
            button(actions, "翩翩起舞").doClick(0);
            check(!menu.isDisplayable() && "Behavior(Exclusive)".equals(String.valueOf(lin.getBehavior())), "Dance dispatch");

            menu = new PetMenu(source, lin, manager);
            picker = submenu(menu, "添加");
            checkTheme(menu, "添加", picker, "celadon");
            button(picker, "琼华").doClick(0);
            check(!menu.isDisplayable() && manager.getCount("Qionghua") == 1, "Add Qionghua");
            var qionghua = manager.members().get(2);
            qionghua.setAnchor(new Point(750, 1080));
            menu = new PetMenu(source, qionghua, manager);
            actions = submenu(menu, "动作");
            checkTheme(menu, "动作", actions, "lilac");
            capture(menu.getContentPane(), "MANSUI_QIONGHUA_MENU_CAPTURE");
            capture(actions.getContentPane(), "MANSUI_FLOWER_CAPTURE");
            check(button(actions, "万穗万穗") == null && button(actions, "翩翩起舞") == null
                    && button(actions, "琼花漫天").isEnabled(), "Wrong Qionghua action");
            button(actions, "琼花漫天").doClick(0);
            check(!menu.isDisplayable() && "Behavior(Exclusive)".equals(String.valueOf(qionghua.getBehavior())),
                    "Flower dispatch");
            qionghua.dispose();

            menu = new PetMenu(source, lin, manager);
            picker = submenu(menu, "添加");
            check(manager.addCharacter("lin-pianpian"), "Failed to fill last slot");
            button(picker, "满穗").doClick(0);
            check(manager.getCount() == 3 && manager.getCount("Neuron") == 1 && menu.isDisplayable()
                    && !button(menu, "分化").isEnabled() && !button(menu, "添加").isEnabled()
                    && !button(picker, "林翩翩").isEnabled() && !button(picker, "琼华").isEnabled(),
                    "Stale picker bypassed the global limit");
            menu.dispose();
            tray = PetMenu.tray(source.getGraphicsConfiguration(), manager);
            checkGradient(tray, "wheat");
            check(!button(tray, "添加").isEnabled(), "Full tray add");
            tray.dispose();

            menu = new PetMenu(source, mansui, manager);
            check(button(menu, "删除").isEnabled(), "Cannot delete one of several pets");
            button(menu, "删除").doClick(0);
            check(!menu.isDisplayable() && mansui.getManager() == null && manager.getCount("LinPianpian") == 2,
                    "Wrong delete target");

            menu = new PetMenu(source, lin, manager);
            var remove = button(menu, "删除");
            check(remove.isEnabled(), "Same-character copies must count separately");
            // The count can change between menu refreshes and a queued click.
            manager.members().get(1).dispose();
            remove.doClick(0);
            check(!remove.isEnabled() && menu.isDisplayable() && manager.getCount() == 1
                    && lin.getManager() == manager && button(menu, "退出").isEnabled(),
                    "Stale click removed the last pet");
            check(manager.addCharacter("mansui"), "Could not add a second pet");
            var input = (JTextField) find(menu, JTextField.class::isInstance);
            input.postActionEvent();
            check(remove.isEnabled(), "Delete stayed disabled after a second pet arrived");
            input.setText("1");
            remove.doClick(0);
            check(!remove.isEnabled() && manager.getCount() == 1 && lin.getManager() == manager,
                    "Pending limit and Delete together removed the last pet");
            menu.dispose();
        } finally {
            manager.disposeAll();
            manager.setLimit(oldLimit, null);
            source.dispose();
        }
    }

    private static void checkPairMenu() {
        Manager manager = new Manager();
        Mascot actor = new Mascot("Neuron"), guest = new Mascot("LinPianpian");
        manager.add(actor);
        manager.add(guest);
        try {
            var config = Main.getInstance().getConfiguration("Neuron");
            actor.setAnchor(new Point(700, 1080));
            guest.setAnchor(new Point(900, 1080));
            actor.setBehavior(config.buildBehavior("StandUp"));
            guest.setBehavior(Main.getInstance().getConfiguration(guest.getImageSet()).buildBehavior("StandUp"));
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
        var other = new Mascot("LinPianpian") {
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
        pressEnter(trigger);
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

    private static void pressEnter(AbstractButton trigger) {
        for (boolean released : new boolean[]{false, true}) {
            var key = KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0, released);
            var binding = trigger.getInputMap().get(key);
            var action = trigger.getActionMap().get(binding);
            check(action != null, "Missing focused Enter action");
            action.actionPerformed(new ActionEvent(trigger, ActionEvent.ACTION_PERFORMED, "Enter"));
        }
    }

    private static JToggleButton toggle(Container parent, String text) {
        return (JToggleButton) find(parent, c -> c instanceof JToggleButton b && text.equals(b.getText()));
    }

    private static void checkAi() {
        var manager = new Population();
        var pet = new Mascot("Neuron");
        var other = new Mascot("Neuron");
        pet.setManager(manager);
        other.setManager(manager);
        var source = new JWindow();
        var menu = new PetMenu(source, pet, manager);
        if (Boolean.getBoolean("mansui.test.live")) menu.open(new Point(100, 120));
        var trigger = button(menu, "AI 联动");
        var master = toggle(trigger, "");
        var options = submenu(menu, "AI 联动");
        var codex = toggle(options, "Codex");
        var deepSeek = toggle(options, "DeepSeek Harness");
        check(!master.isSelected() && !pet.ai().enabled() && codex.isSelected() && !deepSeek.isSelected(),
                "AI defaults");
        deepSeek.doClick(0);
        deepSeek.doClick(0);
        check(!codex.isSelected() && deepSeek.isSelected() && pet.ai().client() == AiClient.DEEPSEEK
                && !pet.ai().enabled(), "Client selection changed activation or lost exclusivity");
        pressEnter(master);
        check(master.isSelected() && pet.ai().enabled() && options.isDisplayable(), "Master switch closed options");
        capture(menu.getContentPane(), "MANSUI_AI_MENU_CAPTURE");
        capture(options.getContentPane(), "MANSUI_AI_CAPTURE");
        String[] labels = {"显示工作中状态", "显示询问状态", "显示未读状态"};
        AiState[] states = {AiState.WORKING, AiState.ASKING, AiState.UNREAD};
        for (int i = 0; i < states.length; i++) {
            var item = toggle(options, labels[i]);
            check(item.isSelected(), "AI state not selected by default");
            item.doClick(0);
            for (var state : states) {
                check(pet.ai().visible(state) == (state == states[i] ? AiState.IDLE : state),
                        "AI state toggles are coupled");
            }
            item.doClick(0);
        }
        toggle(options, labels[1]).doClick(0);
        check(!other.ai().enabled() && other.ai().client() == AiClient.CODEX && other.ai().shows(AiState.ASKING),
                "Shared AI settings between two pets of the same character");
        master.doClick(0);
        menu.dispose();
        menu = new PetMenu(source, pet, manager);
        options = submenu(menu, "AI 联动");
        check(!toggle(button(menu, "AI 联动"), "").isSelected() && toggle(options, "DeepSeek Harness").isSelected()
                && !toggle(options, labels[1]).isSelected(), "AI preferences lost on disable or reopen");
        toggle(options, "Codex").doClick(0);
        check(toggle(options, "Codex").isSelected() && !toggle(options, "DeepSeek Harness").isSelected()
                && pet.ai().client() == AiClient.CODEX, "Codex did not replace DeepSeek");
        menu.dispose();
        source.dispose();
        pet.dispose();
        other.dispose();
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
        var lin = new Mascot("LinPianpian");
        lin.setManager(manager);
        var first = app.getCharacters().byId("mansui");
        var second = app.getCharacters().byId("lin-pianpian");
        var third = app.getCharacters().byId("qionghua");
        var qionghua = new Mascot(third.imageSet());
        qionghua.setManager(manager);
        var tray = PetMenu.tray(config, manager);
        checkRows(tray, "添加", "全局缩放", "limit", "divider", "语言", "设置", "退出");
        capture(tray.getContentPane(), "MANSUI_TRAY_CAPTURE");
        var input = (JTextField) find(tray, JTextField.class::isInstance);
        wheel(input, -1);
        check(manager.limit == 4, "Tray limit did not apply");
        input.setText("50");
        input.postActionEvent();
        check(manager.limit == 50 && !arrow(tray, "增加上限").isEnabled(), "Tray maximum");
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
            checkRows(tray, MenuText.get(tag, "add"), MenuText.get(tag, "scale"), "limit", "divider",
                    MenuText.get(tag, "language"), MenuText.get(tag, "settings"), MenuText.get(tag, "quit"));
            tray.dispose();
            menu = new PetMenu(source, pet, manager);
            checkRows(menu, MenuText.get(tag, "add"), MenuText.get(tag, "split"), MenuText.get(tag, "remove"),
                    MenuText.get(tag, "actions"), MenuText.get(tag, "appearance"), MenuText.get(tag, "follow"),
                    MenuText.get(tag, "ai"), MenuText.get(tag, "scale"), "limit", "divider",
                    MenuText.get(tag, "language"), MenuText.get(tag, "settings"), MenuText.get(tag, "quit"));
            var caption = (JLabel) find(menu, c -> c instanceof JLabel l && l.getLabelFor() != null);
            check(caption != null && MenuText.get(tag, "limit").equals(caption.getText())
                    && caption.getWidth() >= caption.getPreferredSize().width, "Clipped or wrong limit " + tag);
            check(arrow(menu, MenuText.get(tag, "increase")) != null
                    && arrow(menu, MenuText.get(tag, "decrease")) != null, "Limit arrows " + tag);
            var link = button(menu, MenuText.get(tag, "ai"));
            var master = toggle(link, "");
            check(master.getWidth() > 0 && master.getX() >= link.getFontMetrics(link.getFont()).stringWidth(link.getText()) + 11
                    && master.getX() + master.getWidth() <= link.getWidth() - 23, "Clipped AI control " + tag);
            var ai = submenu(menu, link.getText());
            for (String key : new String[]{"aiWorking", "aiAsking", "aiUnread"}) {
                var label = MenuText.get(tag, key);
                var item = toggle(ai, label);
                check(item != null && !label.isBlank() && !key.equals(label)
                        && item.getFontMetrics(item.getFont()).stringWidth(label) + 52 <= item.getWidth(),
                        "Missing or clipped AI option " + tag + " " + key);
            }
            var names = submenu(menu, MenuText.get(tag, "add"));
            String[] expected = switch (tag) {
                case "zh-CN" -> new String[]{"满穗", "林翩翩", "万穗万穗", "翩翩起舞", "琼华", "琼花漫天"};
                case "zh-TW" -> new String[]{"滿穗", "林翩翩", "萬穗萬穗", "翩翩起舞", "瓊華", "瓊花漫天"};
                case "ja-JP" -> new String[]{"満穂", "リン・ピエンピエン", "ハートを作る", "踊る", "チョンホア", "花吹雪"};
                default -> new String[]{"Man Sui", "Lin Pianpian", first.exclusiveActionName(tag),
                        second.exclusiveActionName(tag), "Qionghua", third.exclusiveActionName(tag)};
            };
            check(button(names, expected[0]) != null && button(names, expected[1]) != null
                    && button(names, expected[4]) != null, "Character labels " + tag);
            if (!tag.equals("en-GB")) {
                check(!"Add".equals(MenuText.get(tag, "add")) && !"Make a heart".equals(expected[2])
                        && !"Dance".equals(expected[3]) && !"Shower of flowers".equals(expected[5]), "Missing command translation " + tag);
            } else {
                check("Make a heart".equals(expected[2]) && "Dance".equals(expected[3])
                        && "Shower of flowers".equals(expected[5]), "English actions");
            }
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
                var label = action == PetAction.EXCLUSIVE ? expected[2] : MenuText.get(tag, action.name());
                var item = button(actions, label);
                check(item != null && action.name().equals(item.getName()) && !label.isBlank()
                        && item.getFontMetrics(item.getFont()).stringWidth(label) <= item.getWidth() - 11,
                        "Missing or clipped action " + tag + " " + action);
            }
            menu.dispose();
            menu = new PetMenu(source, lin, manager);
            actions = submenu(menu, MenuText.get(tag, "actions"));
            check(button(actions, expected[3]) != null && button(actions, expected[2]) == null, "Dance label " + tag);
            menu.dispose();
            menu = new PetMenu(source, qionghua, manager);
            actions = submenu(menu, MenuText.get(tag, "actions"));
            var flower = button(actions, expected[5]);
            check(flower != null && PetAction.EXCLUSIVE.name().equals(flower.getName())
                    && !expected[5].isBlank() && flower.getFontMetrics(flower.getFont()).stringWidth(expected[5])
                    <= flower.getWidth() - 11, "Missing or clipped flower label " + tag);
            menu.dispose();
        }
        qionghua.dispose();
        lin.dispose();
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
            for (var character : Main.getInstance().getCharacters().characters()) {
                check(Main.getInstance().loadConfiguration(character.imageSet()), "Load " + character.id());
            }
            LayoutFixture.set(NativeFactory.getInstance().getEnvironment(), new Rectangle(500, 1080, 800, 89));
            SwingUtilities.invokeAndWait(PetMenuTest::exercise);
            SwingUtilities.invokeAndWait(PetMenuTest::checkCharacters);
            SwingUtilities.invokeAndWait(PetMenuTest::checkPairMenu);
            SwingUtilities.invokeAndWait(PetMenuTest::checkAppearance);
            SwingUtilities.invokeAndWait(PetMenuTest::checkAi);
            SwingUtilities.invokeAndWait(PetMenuTest::checkLanguages);
            if (Boolean.getBoolean("mansui.test.live")) {
                SwingUtilities.invokeAndWait(PetMenuTest::checkTrayPosition);
                SwingUtilities.invokeAndWait(PetMenuTest::checkSettingsWindow);
                checkPointerExit();
            }
            checkSilentChanges();
            System.out.println("Pet and tray menus, 21 languages, AI link, action list, appearance, settings, scale, limit and independent controls passed");
        } finally {
            SwingUtilities.invokeAndWait(() -> {
                for (Window w : Window.getWindows()) w.dispose();
            });
        }
    }
}
