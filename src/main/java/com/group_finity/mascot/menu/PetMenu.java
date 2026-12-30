package com.group_finity.mascot.menu;

import com.group_finity.mascot.CharacterDefinition;
import com.group_finity.mascot.Main;
import com.group_finity.mascot.Manager;
import com.group_finity.mascot.Mascot;
import com.group_finity.mascot.NativeFactory;
import com.group_finity.mascot.PetAction;
import com.group_finity.mascot.ai.AiClient;
import com.group_finity.mascot.ai.AiState;
import com.group_finity.mascot.settings.SettingsWindow;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.EnumMap;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicTextFieldUI;
import javax.swing.plaf.basic.BasicScrollBarUI;

/** Focusable context menu for the otherwise non-focusable transparent pet. */
public final class PetMenu extends JDialog {
    enum Palette {
        WHEAT(0xFFF9E6, 0xFFDD91, 0xDDB567, 0x402C18, 0x9A5208, 0x998978,
                0xFFCC62, 0xEEAE3D, 0xD7A452, 0xC8FFFEF8, 0xD9B569, 0xE8CB92, 0xFFCE66, 0xFFDA85, 0xC2BEB6),
        CELADON(0xECF4DF, 0xA7CBA5, 0x779D74, 0x243C25, 0x23593A, 0x597155,
                0x90BE8D, 0x7DB083, 0x608E65, 0xC8F8FFF6, 0x799A74, 0xA2BE98, 0x93CE99, 0xADD4A9, 0xABBDA8),
        LILAC(0xFAF5FF, 0xD8C3EA, 0xA189BB, 0x382646, 0x653981, 0x766582,
                0xCDB1E5, 0xB898D6, 0x9372AF, 0xC8FEFAFF, 0xA487BD, 0xC4AED6, 0xD4B5EF, 0xE2CEF2, 0xBEB1C9);

        final Color start, end, border, ink, accent, disabled, hover, pressed, thumb;
        final Color field, fieldBorder, fieldDivider, selection, arrowHover, arrowDisabled;

        static Palette forTheme(String theme) {
            if ("lilac".equals(theme)) return LILAC;
            return "celadon".equals(theme) ? CELADON : WHEAT;
        }

        Palette(int start, int end, int border, int ink, int accent, int disabled, int hover, int pressed,
                int thumb, int field, int fieldBorder, int fieldDivider, int selection, int arrowHover, int arrowDisabled) {
            this.start = new Color(start);
            this.end = new Color(end);
            this.border = new Color(border);
            this.ink = new Color(ink);
            this.accent = new Color(accent);
            this.disabled = new Color(disabled);
            this.hover = new Color(hover);
            this.pressed = new Color(pressed);
            this.thumb = new Color(thumb);
            this.field = new Color(field, true);
            this.fieldBorder = new Color(fieldBorder);
            this.fieldDivider = new Color(fieldDivider);
            this.selection = new Color(selection);
            this.arrowHover = new Color(arrowHover);
            this.arrowDisabled = new Color(arrowDisabled);
        }
    }

    private static final Font DEFAULT_FONT = new Font(Font.DIALOG, Font.PLAIN, 14);
    // A Windows JRE can omit Hangul from its logical Dialog font even when
    // Malgun Gothic is installed. Choose the script per row in the language list.
    private static Font fontFor(String tag) {
        String family = switch (tag) {
            case "ko-KR" -> "Malgun Gothic";
            case "ja-JP" -> "Yu Gothic UI";
            case "zh-CN" -> "Microsoft YaHei UI";
            case "zh-TW" -> "Microsoft JhengHei UI";
            default -> Font.DIALOG;
        };
        Font font = new Font(family, Font.PLAIN, 14);
        return font.canDisplayUpTo(MenuText.name(tag)) == -1 ? font : DEFAULT_FONT;
    }
    private static final int ROW_HEIGHT = 31;
    private static volatile PetMenu active;
    private final Mascot pet;
    private final CharacterDefinition character;
    private final Palette palette;
    private final Manager manager;
    private final String tag = Main.getInstance().getLanguageTag();
    private final Font menuFont = fontFor(tag);
    private final JButton add = new JButton(text("add"));
    private final JButton language = new JButton(text("language"));
    private final JButton split = new JButton(text("split"));
    private final JButton remove = new JButton(text("remove"));
    private final JButton actions = new JButton(text("actions"));
    private final JButton appearance = new JButton(text("appearance"));
    private final JButton ai = new JButton(text("ai"));
    private final JCheckBox aiEnabled = new JCheckBox("");
    private final JButton scale = new JButton(text("scale"));
    private final JToggleButton follow = new JToggleButton(text("follow"));
    private final JTextField input = new JTextField(2);
    private final JButton up = arrow(1), down = arrow(-1);
    private final EnumMap<PetAction, JButton> choices = new EnumMap<>(PetAction.class);
    private final ArrayList<JButton> addChoices = new ArrayList<>();
    private final Timer refresh = new Timer(150, e -> updateActions());
    private final Timer typing = new Timer(700, e -> commit());
    private final Timer pointer = new Timer(30, e -> checkPointer());
    private JWindow submenu;
    private JButton expanded;
    private boolean closing;
    private boolean updating;
    private int menuWidth;
    private boolean entered;
    private long opened;

    private String text(String key) { return MenuText.get(tag, key); }

    public static void openTray(Manager manager) {
        // TrayIcon events may use device pixels. MouseInfo supplies both the
        // actual monitor and a location in the logical coordinates used by Swing.
        var info = MouseInfo.getPointerInfo();
        if (info == null) return;
        tray(info.getDevice().getDefaultConfiguration(), manager).open(info.getLocation());
    }

    public static PetMenu tray(GraphicsConfiguration config, Manager manager) {
        return new PetMenu(config, null, manager);
    }

    public PetMenu(Component source, Mascot pet, Manager manager) {
        this(source.getGraphicsConfiguration(), pet, manager);
    }

    private PetMenu(GraphicsConfiguration config, Mascot pet, Manager manager) {
        super((Window) null, Main.NAME, ModalityType.MODELESS, config);
        this.pet = pet;
        character = pet == null ? null : Main.getInstance().getCharacters().byImageSet(pet.getImageSet());
        palette = Palette.forTheme(character == null ? null : character.menuTheme());
        this.manager = manager;
        setType(Type.UTILITY);
        setUndecorated(true);
        getRootPane().setWindowDecorationStyle(JRootPane.NONE);
        setAlwaysOnTop(true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        makeTransparent(this);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        addWindowFocusListener(new WindowAdapter() {
            @Override public void windowLostFocus(WindowEvent e) {
                dispose();
            }
        });

        JPanel body = panel();
        body.setFocusable(true);
        setContentPane(body);
        JButton settings = new JButton(text("settings"));
        JButton quit = new JButton(text("quit"));
        var fm = getFontMetrics(menuFont);
        menuWidth = Math.max(204, Math.max(fm.stringWidth(text("scale")) + 96,
                fm.stringWidth(text("limit")) + fm.stringWidth(text("unit")) + 106));
        menuWidth = Math.max(menuWidth, fm.stringWidth(text("language")) + fm.stringWidth(MenuText.name(tag)) + 62);
        if (pet != null) menuWidth = Math.max(menuWidth, fm.stringWidth(ai.getText()) + 92);
        for (var item : new AbstractButton[]{add, split, remove, actions, appearance, follow, language, settings, quit}) {
            menuWidth = Math.max(menuWidth, fm.stringWidth(item.getText()) + 52);
        }
        add.addActionListener(e -> toggleSubmenu(add));
        split.addActionListener(e -> {
            commit();
            if (attached() && manager.split(pet)) dispose();
            else updateActions();
        });
        remove.addActionListener(e -> {
            if (closing || !attached()) return;
            if (typing.isRunning()) commit();
            if (manager.deletePet(pet)) dispose();
            else updateActions();
        });
        settings.addActionListener(e -> {
            var screen = getGraphicsConfiguration();
            dispose();
            SettingsWindow.open(screen);
        });
        quit.addActionListener(e -> {
            dispose();
            Main.getInstance().exit();
        });
        actions.addActionListener(e -> toggleSubmenu(actions));
        follow.addActionListener(e -> {
            closeSubmenu();
            if (attached()) pet.setFollowingMouse(follow.isSelected());
        });
        scale.addActionListener(e -> toggleSubmenu(scale));
        language.addActionListener(e -> toggleSubmenu(language));
        body.add(row(add));
        if (pet != null) {
            body.add(row(split));
            body.add(row(remove));
            body.add(row(actions));
            appearance.setName("appearance");
            appearance.addActionListener(e -> toggleSubmenu(appearance));
            body.add(row(appearance));
            body.add(row(follow));
            body.add(aiRow());
        }
        body.add(row(scale));
        body.add(limitRow());
        body.add(divider());
        body.add(row(language));
        body.add(row(settings));
        body.add(row(quit));
        showLimit(manager.getLimit());
        updateActions();
        pack();
    }

    private static void makeTransparent(Window window) {
        if (window.getGraphicsConfiguration().getDevice().isWindowTranslucencySupported(
                GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSLUCENT)) {
            window.setBackground(new Color(0, 0, 0, 0));
            ((RootPaneContainer) window).getRootPane().setOpaque(false);
        }
    }

    private JPanel panel() {
        JPanel body = new JPanel() {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = smooth(graphics);
                int w = getWidth() - 1, h = getHeight() - 1;
                g.setPaint(new GradientPaint(0, 0, palette.start, w, h, palette.end));
                g.fillRoundRect(0, 0, w, h, 16, 16);
                g.setColor(palette.border);
                g.drawRoundRect(0, 0, w, h, 16, 16);
                g.dispose();
            }
        };
        // Every child is inset inside the fully painted part of the rounded
        // panel. End child repaints here so Swing buffers the gradient and the
        // highlight together instead of clearing a strip in the native window.
        body.setOpaque(true);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        return body;
    }

    private static Graphics2D smooth(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return g;
    }

    private AbstractButton row(AbstractButton item) {
        item.setUI(new BasicButtonUI() {
            @Override public void paint(Graphics graphics, JComponent c) {
                Graphics2D g = smooth(graphics);
                var model = item.getModel();
                if (model.isEnabled() && (model.isRollover() || model.isPressed() || item == expanded || item.hasFocus())) {
                    g.setColor(model.isPressed() ? palette.pressed : palette.hover);
                    g.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 12, 12);
                }
                if (item == add || item == actions || item == appearance || item == ai || item == scale || item == language) {
                    int x = c.getWidth() - 19, y = c.getHeight() / 2;
                    g.setColor(item.isEnabled() ? palette.ink : palette.disabled);
                    g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.drawPolyline(new int[]{x - 2, x + 2, x - 2}, new int[]{y - 4, y, y + 4}, 3);
                    if (item == scale || item == language) {
                        var fm = g.getFontMetrics();
                        String value = item == scale ? manager.getScalePercent() + "%" : MenuText.name(tag);
                        g.drawString(value, x - 14 - fm.stringWidth(value), (c.getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                    }
                } else if (item instanceof JCheckBox) {
                    int x = c.getWidth() - 38, y = c.getHeight() / 2 - 8;
                    g.setColor(model.isSelected() ? palette.accent : palette.field);
                    g.fillRoundRect(x, y, 28, 16, 16, 16);
                    g.setColor(model.isSelected() ? palette.accent : palette.fieldBorder);
                    g.drawRoundRect(x, y, 28, 16, 16, 16);
                    g.setColor(model.isSelected() ? Color.WHITE : palette.disabled);
                    g.fillOval(x + (model.isSelected() ? 14 : 2), y + 2, 12, 12);
                } else if (model.isSelected()) {
                    int x = c.getWidth() - 25, y = c.getHeight() / 2;
                    g.setColor(palette.accent);
                    g.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.drawPolyline(new int[]{x, x + 4, x + 12}, new int[]{y, y + 4, y - 5}, 3);
                }
                if (item instanceof OpacityChoice choice) {
                    var fm = g.getFontMetrics();
                    String value = choice.percent();
                    g.setColor(model.isSelected() ? palette.accent : palette.ink);
                    g.drawString(value, c.getWidth() - 36 - fm.stringWidth(value),
                            (c.getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                }
                g.setColor(item.isEnabled() ? palette.ink : palette.disabled);
                var fm = g.getFontMetrics();
                g.drawString(item.getText(), 11, (c.getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g.dispose();
            }
        });
        // Aqua pulses the dialog's default button every 50 ms. These are
        // menu items, so let Enter activate only the focused row instead.
        if (item instanceof JButton button) button.setDefaultCapable(false);
        item.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "pressed");
        item.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0, true), "released");
        item.setRolloverEnabled(true);
        item.setOpaque(false);
        item.setContentAreaFilled(false);
        item.setBorderPainted(false);
        item.setHorizontalAlignment(SwingConstants.LEFT);
        item.setFont(menuFont);
        item.setPreferredSize(new Dimension(menuWidth, ROW_HEIGHT));
        item.setMaximumSize(item.getPreferredSize());
        item.setAlignmentX(Component.CENTER_ALIGNMENT);
        return item;
    }

    // Keep the switch independent of the label and chevron. The submenu can
    // be configured without turning on monitoring for this pet.
    private JButton aiRow() {
        row(ai);
        ai.setLayout(new BorderLayout());
        ai.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 27));
        ai.addActionListener(e -> toggleSubmenu(ai));
        row(aiEnabled);
        aiEnabled.setPreferredSize(new Dimension(48, ROW_HEIGHT));
        aiEnabled.getAccessibleContext().setAccessibleName(ai.getText());
        aiEnabled.addActionListener(e -> {
            if (!closing && attached()) pet.ai().setEnabled(aiEnabled.isSelected());
        });
        ai.add(aiEnabled, BorderLayout.EAST);
        return ai;
    }

    private void aiOptions(JPanel rows) {
        var clients = new ButtonGroup();
        for (var client : AiClient.values()) {
            var choice = new JRadioButton(switch (client) {
                case CODEX -> "Codex";
                case DEEPSEEK -> "DeepSeek Harness";
            });
            clients.add(choice);
            choice.setSelected(pet.ai().client() == client);
            choice.addActionListener(e -> {
                if (!closing && expanded == ai && attached()) pet.ai().setClient(client);
            });
            rows.add(row(choice));
        }
        rows.add(divider());
        rows.add(stateOption("aiWorking", AiState.WORKING));
        rows.add(stateOption("aiAsking", AiState.ASKING));
        rows.add(stateOption("aiUnread", AiState.UNREAD));
    }

    private AbstractButton stateOption(String key, AiState state) {
        var choice = new JCheckBox(text(key), pet.ai().shows(state));
        choice.addActionListener(e -> {
            if (!closing && expanded == ai && attached()) pet.ai().setShown(state, choice.isSelected());
        });
        return row(choice);
    }

    private final class OpacityChoice extends JButton {
        final boolean glass;
        private double remainder;

        OpacityChoice(boolean glass) {
            super(text(glass ? "glass" : "normal"));
            this.glass = glass;
            setName(glass ? "glass" : "normal");
            setToolTipText(text("opacityHint"));
            addActionListener(e -> choose(0));
            addMouseWheelListener(e -> {
                e.consume();
                double rotation = e.getPreciseWheelRotation();
                if (rotation == 0) return;
                // Trackpads emit many sub-notch deltas. Keep them per mode and
                // discard the old direction as soon as scrolling reverses.
                if (rotation * remainder < 0) remainder = 0;
                remainder += rotation;
                int steps = (int) (remainder + Math.copySign(1e-8, remainder));
                remainder -= steps;
                if (Math.abs(remainder) < 1e-8) remainder = 0;
                if (steps != 0) choose(-5 * steps);
            });
            sync();
        }

        String percent() { return pet.opacity(glass) + "%"; }

        private void sync() {
            setSelected(glass == pet.isGlass());
            getAccessibleContext().setAccessibleName(getText() + " " + percent());
            repaint();
        }

        private void choose(int change) {
            if (closing || expanded != appearance || !attached()) return;
            int current = pet.opacity(glass);
            int next = Math.max(10, Math.min(100, current + change));
            if (glass == pet.isGlass() && next == current) return;
            pet.setAppearance(glass, next);
            for (var child : getParent().getComponents()) {
                if (child instanceof OpacityChoice choice) choice.sync();
            }
        }
    }

    private void toggleSubmenu(JButton parent) {
        boolean collapse = expanded == parent;
        closeSubmenu();
        if (collapse || !attached()) return;
        commit();
        JPanel rows = new JPanel();
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        rows.setOpaque(false);
        if (parent == language) {
            for (String option : MenuText.tags()) {
                var choice = new JButton(MenuText.name(option));
                choice.setName(option);
                choice.setSelected(option.equals(tag));
                choice.addActionListener(e -> {
                    Main.getInstance().setLanguage(option);
                    dispose();
                });
                rows.add(row(choice));
                choice.setFont(fontFor(option));
            }
        } else if (parent == add) {
            if (!manager.canAdd()) return;
            for (var character : Main.getInstance().getCharacters().characters()) {
                JButton choice = new JButton(character.displayName(tag));
                choice.setName(character.id());
                choice.addActionListener(e -> {
                    if (closing || expanded != add || !attached()) return;
                    if (manager.addCharacter(character.id())) dispose();
                    else updateActions();
                });
                addChoices.add(choice);
                rows.add(row(choice));
            }
        } else if (parent == appearance) {
            rows.add(row(new OpacityChoice(false)));
            if (pet.supportsGlass()) rows.add(row(new OpacityChoice(true)));
        } else if (parent == ai) {
            aiOptions(rows);
        } else if (parent == scale) {
            for (int percent : Manager.SCALE_PERCENTAGES) {
                JButton choice = new JButton(percent + "%");
                choice.setSelected(percent == manager.getScalePercent());
                choice.addActionListener(e -> {
                    if (attached()) manager.setScalePercent(percent);
                    dispose();
                });
                rows.add(row(choice));
            }
        } else {
            for (PetAction action : PetAction.values()) {
                JButton choice = new JButton(action == PetAction.EXCLUSIVE
                        ? character.exclusiveActionName(tag)
                        : text(action.name()));
                choice.setName(action.name());
                choice.addActionListener(e -> {
                    if (manager.play(pet, action)) dispose();
                    else updateActions();
                });
                choices.put(action, choice);
                rows.add(row(choice));
            }
            updateActions();
        }
        int width = parent == scale ? 92 : 146;
        for (var child : rows.getComponents()) {
            if (!(child instanceof AbstractButton button)) continue;
            var fm = button.getFontMetrics(button.getFont());
            int valueWidth = parent == appearance ? fm.stringWidth("100%") + 14 : 0;
            if (button instanceof JCheckBox) valueWidth = 8;
            width = Math.max(width, fm.stringWidth(button.getText()) + 52 + valueWidth);
        }
        for (var child : rows.getComponents()) {
            child.setPreferredSize(new Dimension(width, child.getPreferredSize().height));
            child.setMaximumSize(child.getPreferredSize());
        }
        Rectangle area = workArea();
        // Beside the Dock the parent can extend below the normal work area. Keep
        // the triggering row connected to the submenu even at the bottom corner.
        if (pet != null) area.add(getBounds());
        JPanel content = panel();
        int maxRows = Math.max(1, (area.height - 10) / ROW_HEIGHT);
        if (parent == language) maxRows = Math.min(maxRows, 12);
        if (rows.getComponentCount() > maxRows) {
            var scroll = new JScrollPane(rows, ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS,
                    ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            scroll.setOpaque(false);
            scroll.getViewport().setOpaque(false);
            scroll.setBorder(null);
            var bar = scroll.getVerticalScrollBar();
            bar.setUnitIncrement(ROW_HEIGHT);
            bar.setUI(new BasicScrollBarUI() {
                @Override protected JButton createDecreaseButton(int orientation) {
                    var button = new JButton();
                    button.setPreferredSize(new Dimension());
                    return button;
                }
                @Override protected JButton createIncreaseButton(int orientation) {
                    return createDecreaseButton(orientation);
                }
                @Override protected void paintTrack(Graphics g, JComponent c, Rectangle track) {}
                @Override protected void paintThumb(Graphics graphics, JComponent c, Rectangle thumb) {
                    var g = smooth(graphics);
                    g.setColor(isDragging ? palette.accent : palette.thumb);
                    g.fillRoundRect(thumb.x + 2, thumb.y, thumb.width - 4, thumb.height, 6, 6);
                    g.dispose();
                }
            });
            bar.setPreferredSize(new Dimension(10, ROW_HEIGHT));
            bar.setOpaque(false);
            scroll.setPreferredSize(new Dimension(rows.getPreferredSize().width
                    + scroll.getVerticalScrollBar().getPreferredSize().width, maxRows * ROW_HEIGHT));
            if (parent == language) {
                int selected = MenuText.tags().indexOf(tag);
                int first = Math.max(0, Math.min(selected - maxRows / 2, rows.getComponentCount() - maxRows));
                scroll.getViewport().setViewPosition(new Point(0, first * ROW_HEIGHT));
            }
            content.add(scroll);
        } else {
            content.add(rows);
        }
        submenu = new JWindow(this, getGraphicsConfiguration());
        submenu.setFocusableWindowState(false);
        makeTransparent(submenu);
        submenu.setContentPane(content);
        submenu.pack();
        int x = getX() + getWidth() - 1;
        if (x + submenu.getWidth() > area.x + area.width) x = getX() - submenu.getWidth() + 1;
        int y = getY() + parent.getY() - 5;
        submenu.setLocation(Math.max(area.x, x),
                Math.max(area.y, Math.min(y, area.y + area.height - submenu.getHeight())));
        expanded = parent;
        parent.repaint();
        if (isShowing()) NativeFactory.getInstance().showMenu(submenu);
    }

    private void closeSubmenu() {
        if (submenu == null) return;
        choices.clear();
        addChoices.clear();
        submenu.dispose();
        submenu = null;
        expanded.repaint();
        expanded = null;
    }

    private JSeparator divider() {
        JSeparator line = new JSeparator() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(palette.border);
                g.fillRect(11, getHeight() / 2, getWidth() - 22, 1);
            }
        };
        line.setOpaque(false);
        line.setPreferredSize(new Dimension(menuWidth, 7));
        line.setMaximumSize(line.getPreferredSize());
        line.setAlignmentX(Component.CENTER_ALIGNMENT);
        return line;
    }

    private JPanel limitRow() {
        JPanel row = new JPanel(new BorderLayout(6, 0));
        row.setName("limit");
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(3, 11, 3, 11));
        row.setPreferredSize(new Dimension(menuWidth, 34));
        row.setMaximumSize(row.getPreferredSize());
        row.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel title = new JLabel(text("limit")), unit = new JLabel(text("unit"));
        title.setLabelFor(input);
        for (JLabel label : new JLabel[]{title, unit}) {
            label.setFont(menuFont);
            label.setForeground(palette.ink);
        }
        JPanel editor = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = smooth(graphics);
                int w = getWidth() - 1, h = getHeight() - 1;
                g.setColor(palette.field);
                g.fillRoundRect(0, 0, w, h, 10, 10);
                g.setColor(input.hasFocus() ? palette.accent : palette.fieldBorder);
                g.drawRoundRect(0, 0, w, h, 10, 10);
                g.setColor(palette.fieldDivider);
                g.drawLine(w - 22, 1, w - 22, h - 1);
                g.dispose();
            }
        };
        editor.setPreferredSize(new Dimension(61, 28));
        editor.setOpaque(false);
        input.setUI(new BasicTextFieldUI());
        input.setFont(menuFont);
        input.setForeground(palette.ink);
        input.setSelectionColor(palette.selection);
        input.setSelectedTextColor(palette.ink);
        input.setCaretColor(palette.ink);
        input.setOpaque(false);
        input.setBorder(BorderFactory.createEmptyBorder(0, 3, 0, 3));
        input.setHorizontalAlignment(JTextField.CENTER);
        // Wait for a second digit before applying a reduction that removes pets.
        typing.setRepeats(false);
        input.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { edited(); }
            @Override public void removeUpdate(DocumentEvent e) { edited(); }
            @Override public void changedUpdate(DocumentEvent e) { edited(); }
            private void edited() {
                if (updating || closing) return;
                updateArrows(enteredLimit());
                typing.restart();
            }
        });
        input.addActionListener(e -> { commit(); input.selectAll(); });
        input.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                SwingUtilities.invokeLater(input::selectAll);
                editor.repaint();
            }
            @Override public void focusLost(FocusEvent e) {
                if (!closing) commit();
                editor.repaint();
            }
        });
        input.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_DOWN) {
                    step(e.getKeyCode() == KeyEvent.VK_UP ? 1 : -1);
                    e.consume();
                }
            }
        });
        JPanel arrows = new JPanel(new GridLayout(2, 1));
        arrows.setOpaque(false);
        arrows.add(up);
        arrows.add(down);
        editor.add(input);
        editor.add(arrows, BorderLayout.EAST);
        JPanel right = new JPanel(new BorderLayout(6, 0));
        right.setOpaque(false);
        right.add(editor);
        right.add(unit, BorderLayout.EAST);
        row.add(title);
        row.add(right, BorderLayout.EAST);
        row.addMouseWheelListener(e -> {
            if (e.getWheelRotation() != 0) step(-Integer.signum(e.getWheelRotation()));
            e.consume();
        });
        return row;
    }

    private JButton arrow(int delta) {
        JButton button = new JButton() {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = smooth(graphics);
                int x = getWidth() / 2, y = getHeight() / 2 + delta;
                if (isEnabled() && getModel().isRollover()) {
                    g.setColor(palette.arrowHover);
                    g.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 2, 6, 6);
                }
                g.setColor(isEnabled() ? palette.ink : palette.arrowDisabled);
                g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawPolyline(new int[]{x - 4, x, x + 4}, new int[]{y + 2*delta, y - 2*delta, y + 2*delta}, 3);
                g.dispose();
            }
        };
        button.getAccessibleContext().setAccessibleName(text(delta > 0 ? "increase" : "decrease"));
        button.setPreferredSize(new Dimension(22, 14));
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setRolloverEnabled(true);
        button.setDefaultCapable(false);
        button.setFocusable(false);
        button.addActionListener(e -> step(delta));
        return button;
    }

    private boolean attached() { return pet == null || pet.getManager() == manager; }

    private void updateActions() {
        boolean canAdd = manager.canAdd();
        add.setEnabled(canAdd);
        for (var choice : addChoices) choice.setEnabled(canAdd);
        if (pet == null) return;
        split.setEnabled(manager.canSplit(pet));
        remove.setEnabled(attached() && manager.getCount() > 1);
        follow.setSelected(pet.isFollowingMouse());
        aiEnabled.setSelected(pet.ai().enabled());
        if (!choices.isEmpty()) {
            var available = manager.availableActions(pet);
            choices.forEach((action, choice) -> choice.setEnabled(available.contains(action)));
        }
    }

    private int enteredLimit() {
        try {
            int n = Integer.parseInt(input.getText().strip());
            if (n >= 1 && n <= Manager.MAX_PETS) return n;
        } catch (NumberFormatException ignored) {}
        return manager.getLimit();
    }

    private void step(int delta) {
        closeSubmenu();
        save(Math.min(Manager.MAX_PETS, Math.max(1, enteredLimit() + delta)));
    }

    private void commit() { save(enteredLimit()); }

    private void save(int value) {
        typing.stop();
        if (closing || !attached()) return;
        if (manager.getLimit() != value) manager.setLimit(value, pet);
        showLimit(value);
        updateActions();
    }

    private void showLimit(int value) {
        updating = true;
        try {
            if (!input.getText().equals(Integer.toString(value))) input.setText(Integer.toString(value));
        } finally {
            updating = false;
        }
        updateArrows(value);
    }

    private void updateArrows(int value) {
        down.setEnabled(value > 1);
        up.setEnabled(value < Manager.MAX_PETS);
    }

    public static boolean isOpenFor(Mascot pet) {
        PetMenu current = active;
        return pet != null && current != null && current.pet == pet;
    }

    public static void closeFor(Mascot pet) {
        PetMenu current = active;
        if (current != null && current.pet == pet) SwingUtilities.invokeLater(current::dispose);
    }

    // An exit from a button isn't necessarily an exit from the menu. Check both
    // windows together, including when the pointer leaves the application.
    private void checkPointer() {
        PointerInfo info = MouseInfo.getPointerInfo();
        if (!attached() || info == null) {
            dispose();
            return;
        }
        Point cursor = info.getLocation();
        if (getBounds().contains(cursor) || (submenu != null && submenu.getBounds().contains(cursor))) {
            entered = true;
        } else if (pet != null || entered || System.nanoTime() - opened > 5_000_000_000L) {
            // Let the pointer travel from the tray across the taskbar to the menu.
            dispose();
        }
    }

    @Override public void dispose() {
        if (closing) return;
        if (typing.isRunning()) commit();
        closing = true;
        if (active == this) active = null;
        typing.stop();
        refresh.stop();
        pointer.stop();
        closeSubmenu();
        super.dispose();
    }

    private Rectangle workArea() {
        GraphicsConfiguration screen = getGraphicsConfiguration();
        Rectangle area = screen.getBounds();
        Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(screen);
        return new Rectangle(area.x + insets.left, area.y + insets.top,
                area.width - insets.left - insets.right, area.height - insets.top - insets.bottom);
    }

    public void open(Point cursor) {
        if (active != null) active.dispose();
        if (!attached()) {
            dispose();
            return;
        }
        active = this;
        Rectangle area = workArea();
        // A pet beside the Dock can be outside the normal work area.
        if (pet != null) area.add(new Rectangle(cursor.x, cursor.y, 1, 1));
        int x = Math.min(cursor.x - 8, area.x + area.width - getWidth());
        int y = Math.min(cursor.y - 8, area.y + area.height - getHeight());
        setLocation(Math.max(area.x, x), Math.max(area.y, y));
        opened = System.nanoTime();
        NativeFactory.getInstance().showMenu(this);
        refresh.start();
        pointer.start();
        getContentPane().requestFocusInWindow();
    }
}
