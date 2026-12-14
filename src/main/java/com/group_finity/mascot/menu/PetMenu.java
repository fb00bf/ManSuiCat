package com.group_finity.mascot.menu;

import com.group_finity.mascot.Main;
import com.group_finity.mascot.Manager;
import com.group_finity.mascot.Mascot;
import com.group_finity.mascot.PetAction;
import java.awt.*;
import java.awt.event.*;
import java.util.EnumMap;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicTextFieldUI;

/** Focusable context menu for the otherwise non-focusable transparent pet. */
public final class PetMenu extends JDialog {
    private static final Color INK = new Color(0x402C18);
    private static final Color AMBER = new Color(0x9A5208);
    private static final Font FONT = new Font(Font.DIALOG, Font.PLAIN, 14);
    private static final int ROW_HEIGHT = 31;
    private static volatile PetMenu active;
    private final Mascot pet;
    private final Manager manager;
    private final JButton split = new JButton("分化");
    private final JButton actions = new JButton("动作");
    private final JButton scale = new JButton("全局缩放");
    private final JToggleButton follow = new JToggleButton("跟随鼠标");
    private final JTextField input = new JTextField(2);
    private final JButton up = arrow(1), down = arrow(-1);
    private final EnumMap<PetAction, JButton> choices = new EnumMap<>(PetAction.class);
    private final Timer refresh = new Timer(150, e -> updateActions());
    private final Timer typing = new Timer(700, e -> commit());
    private final Timer pointer = new Timer(30, e -> checkPointer());
    private JWindow submenu;
    private JButton expanded;
    private boolean closing;
    private boolean updating;

    public PetMenu(Component source, Mascot pet, Manager manager) {
        super((Window) null, Main.NAME, ModalityType.MODELESS, source.getGraphicsConfiguration());
        this.pet = pet;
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
        JButton remove = new JButton("删除");
        JButton quit = new JButton("退出");
        split.addActionListener(e -> {
            commit();
            if (attached() && manager.split(pet)) dispose();
            else updateActions();
        });
        remove.addActionListener(e -> {
            dispose();
            if (attached()) pet.dispose();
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
        body.add(row(split));
        body.add(row(remove));
        body.add(row(actions));
        body.add(row(follow));
        body.add(row(scale));
        body.add(limitRow());
        body.add(divider());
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

    private static JPanel panel() {
        JPanel body = new JPanel() {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = smooth(graphics);
                int w = getWidth() - 1, h = getHeight() - 1;
                g.setPaint(new GradientPaint(0, 0, new Color(0xFFF9E6), w, h, new Color(0xFFDD91)));
                g.fillRoundRect(0, 0, w, h, 16, 16);
                g.setColor(new Color(0xDDB567));
                g.drawRoundRect(0, 0, w, h, 16, 16);
                g.dispose();
            }
        };
        body.setOpaque(false);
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
                    g.setColor(model.isPressed() ? new Color(0xEEAE3D) : new Color(0xFFCC62));
                    g.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 12, 12);
                }
                if (item == actions || item == scale) {
                    int x = c.getWidth() - 19, y = c.getHeight() / 2;
                    g.setColor(INK);
                    g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.drawPolyline(new int[]{x - 2, x + 2, x - 2}, new int[]{y - 4, y, y + 4}, 3);
                    if (item == scale) {
                        var fm = g.getFontMetrics();
                        String value = manager.getScalePercent() + "%";
                        g.drawString(value, x - 14 - fm.stringWidth(value), (c.getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                    }
                } else if (model.isSelected()) {
                    int x = c.getWidth() - 25, y = c.getHeight() / 2;
                    g.setColor(AMBER);
                    g.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.drawPolyline(new int[]{x, x + 4, x + 12}, new int[]{y, y + 4, y - 5}, 3);
                }
                g.setColor(item.isEnabled() ? INK : new Color(0x998978));
                var fm = g.getFontMetrics();
                g.drawString(item.getText(), 11, (c.getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g.dispose();
            }
        });
        item.setRolloverEnabled(true);
        item.setOpaque(false);
        item.setContentAreaFilled(false);
        item.setBorderPainted(false);
        item.setHorizontalAlignment(SwingConstants.LEFT);
        item.setFont(FONT);
        item.setPreferredSize(new Dimension(204, ROW_HEIGHT));
        item.setMaximumSize(item.getPreferredSize());
        item.setAlignmentX(Component.CENTER_ALIGNMENT);
        return item;
    }

    private void toggleSubmenu(JButton parent) {
        boolean collapse = expanded == parent;
        closeSubmenu();
        if (collapse || !attached()) return;
        commit();
        JPanel rows = new JPanel();
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        rows.setOpaque(false);
        if (parent == scale) {
            for (int percent : Manager.SCALE_PERCENTAGES) {
                JButton choice = new JButton(percent + "%");
                choice.setSelected(percent == manager.getScalePercent());
                choice.addActionListener(e -> {
                    if (attached()) manager.setScalePercent(percent);
                    dispose();
                });
                rows.add(row(choice));
                choice.setPreferredSize(new Dimension(92, ROW_HEIGHT));
                choice.setMaximumSize(choice.getPreferredSize());
            }
        } else {
            for (PetAction action : PetAction.values()) {
                JButton choice = new JButton(action.label);
                choice.setName(action.name());
                choice.addActionListener(e -> {
                    if (manager.play(pet, action)) dispose();
                    else updateActions();
                });
                choices.put(action, choice);
                rows.add(row(choice));
                choice.setPreferredSize(new Dimension(146, ROW_HEIGHT));
                choice.setMaximumSize(choice.getPreferredSize());
            }
            updateActions();
        }
        if (rows.getComponentCount() == 0) return;
        Rectangle area = workArea();
        // Beside the Dock the parent can extend below the normal work area. Keep
        // the triggering row connected to the submenu even at the bottom corner.
        area.add(getBounds());
        JPanel content = panel();
        int maxRows = Math.max(1, (area.height - 10) / ROW_HEIGHT);
        if (rows.getComponentCount() > maxRows) {
            var scroll = new JScrollPane(rows, ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS,
                    ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            scroll.setOpaque(false);
            scroll.getViewport().setOpaque(false);
            scroll.setBorder(null);
            scroll.getVerticalScrollBar().setUnitIncrement(ROW_HEIGHT);
            scroll.setPreferredSize(new Dimension(rows.getPreferredSize().width
                    + scroll.getVerticalScrollBar().getPreferredSize().width, maxRows * ROW_HEIGHT));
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
        if (isShowing()) submenu.setVisible(true);
    }

    private void closeSubmenu() {
        if (submenu == null) return;
        choices.clear();
        submenu.dispose();
        submenu = null;
        expanded.repaint();
        expanded = null;
    }

    private static JSeparator divider() {
        JSeparator line = new JSeparator() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(new Color(0xDDB567));
                g.fillRect(11, getHeight() / 2, getWidth() - 22, 1);
            }
        };
        line.setOpaque(false);
        line.setPreferredSize(new Dimension(204, 7));
        line.setMaximumSize(line.getPreferredSize());
        line.setAlignmentX(Component.CENTER_ALIGNMENT);
        return line;
    }

    private JPanel limitRow() {
        JPanel row = new JPanel(new BorderLayout(6, 0));
        row.setName("limit");
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(3, 11, 3, 11));
        row.setPreferredSize(new Dimension(204, 34));
        row.setMaximumSize(row.getPreferredSize());
        row.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel title = new JLabel("全局上限"), unit = new JLabel("只");
        title.setLabelFor(input);
        for (JLabel label : new JLabel[]{title, unit}) {
            label.setFont(FONT);
            label.setForeground(INK);
        }
        JPanel editor = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = smooth(graphics);
                int w = getWidth() - 1, h = getHeight() - 1;
                g.setColor(new Color(255, 254, 248, 200));
                g.fillRoundRect(0, 0, w, h, 10, 10);
                g.setColor(input.hasFocus() ? AMBER : new Color(0xD9B569));
                g.drawRoundRect(0, 0, w, h, 10, 10);
                g.setColor(new Color(0xE8CB92));
                g.drawLine(w - 22, 1, w - 22, h - 1);
                g.dispose();
            }
        };
        editor.setPreferredSize(new Dimension(61, 28));
        editor.setOpaque(false);
        input.setUI(new BasicTextFieldUI());
        input.setFont(FONT);
        input.setForeground(INK);
        input.setSelectionColor(new Color(0xFFCE66));
        input.setSelectedTextColor(INK);
        input.setCaretColor(INK);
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
                    g.setColor(new Color(0xFFDA85));
                    g.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 2, 6, 6);
                }
                g.setColor(isEnabled() ? INK : new Color(0xC2BEB6));
                g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawPolyline(new int[]{x - 4, x, x + 4}, new int[]{y + 2*delta, y - 2*delta, y + 2*delta}, 3);
                g.dispose();
            }
        };
        button.getAccessibleContext().setAccessibleName(delta > 0 ? "增加上限" : "降低上限");
        button.setPreferredSize(new Dimension(22, 14));
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setRolloverEnabled(true);
        button.setFocusable(false);
        button.addActionListener(e -> step(delta));
        return button;
    }

    private boolean attached() { return pet.getManager() == manager; }

    private void updateActions() {
        split.setEnabled(manager.canSplit(pet));
        follow.setSelected(pet.isFollowingMouse());
        if (!choices.isEmpty()) {
            var available = manager.availableActions(pet);
            choices.forEach((action, choice) -> choice.setEnabled(available.contains(action)));
        }
    }

    private int enteredLimit() {
        try {
            int n = Integer.parseInt(input.getText().strip());
            if (n >= 1 && n <= 20) return n;
        } catch (NumberFormatException ignored) {}
        return manager.getLimit();
    }

    private void step(int delta) {
        closeSubmenu();
        save(Math.min(20, Math.max(1, enteredLimit() + delta)));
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
        up.setEnabled(value < 20);
    }

    public static boolean isOpenFor(Mascot pet) {
        PetMenu current = active;
        return current != null && current.pet == pet;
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
        if (!getBounds().contains(cursor) && (submenu == null || !submenu.getBounds().contains(cursor))) {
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
        area.add(new Rectangle(cursor.x, cursor.y, 1, 1));
        int x = Math.min(cursor.x - 8, area.x + area.width - getWidth());
        int y = Math.min(cursor.y - 8, area.y + area.height - getHeight());
        setLocation(Math.max(area.x, x), Math.max(area.y, y));
        setVisible(true);
        refresh.start();
        pointer.start();
        getContentPane().requestFocusInWindow();
    }
}
