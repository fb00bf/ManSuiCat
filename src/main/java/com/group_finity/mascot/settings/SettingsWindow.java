package com.group_finity.mascot.settings;

import com.group_finity.mascot.Main;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;

/** A single optional window. No network, polling or window creation on pet startup. */
public final class SettingsWindow extends JDialog {
    private static final Color INK = new Color(0x432F28), GOLD = new Color(0xB5671F);
    private static final Color PAPER = new Color(0xFFFAF1), MUTED = new Color(0x795F50);
    private static SettingsWindow current;
    private final String tag = Main.getInstance().getLanguageTag();
    private final Font face = new Font(switch (tag) {
        case "zh-CN" -> "Microsoft YaHei UI";
        case "zh-TW" -> "Microsoft JhengHei UI";
        case "ja-JP" -> "Yu Gothic UI";
        case "ko-KR" -> "Malgun Gothic";
        default -> Font.DIALOG;
    }, Font.PLAIN, 14);
    private final JLabel status = label("", 13, false, MUTED);
    private final JLabel loginStatus = label("", 13, false, MUTED);
    private final JToggleButton toggle = new Switch();
    private final JButton button = new ActionButton();
    private enum State { CHECK, CHECKING, AVAILABLE, INSTALLING, MANUAL, READY }
    private State state = State.CHECK;
    private boolean loginBusy;
    private String candidate;

    public static void open(GraphicsConfiguration screen) {
        if (!EventQueue.isDispatchThread()) {
            EventQueue.invokeLater(() -> open(screen));
            return;
        }
        var previous = current == null ? null : current.getBounds();
        if (current != null && current.needsTranslation()) current.dispose();
        if (current == null) current = new SettingsWindow(screen);
        current.place(screen, previous);
        current.setVisible(true);
        current.toFront();
        current.requestFocus();
    }

    public static void languageChanged() {
        if (current != null && current.needsTranslation()) open(current.getGraphicsConfiguration());
    }

    private boolean needsTranslation() {
        return state != State.INSTALLING && !tag.equals(Main.getInstance().getLanguageTag());
    }

    private void place(GraphicsConfiguration screen, Rectangle previous) {
        // Swing bounds and insets are already in the target display's logical coordinates.
        var bounds = screen.getBounds();
        var insets = getToolkit().getScreenInsets(screen);
        int left = bounds.x + insets.left, top = bounds.y + insets.top;
        int dx = Math.max(0, bounds.width - insets.left - insets.right - getWidth());
        int dy = Math.max(0, bounds.height - insets.top - insets.bottom - getHeight());
        if (previous != null && bounds.contains(previous.getCenterX(), previous.getCenterY())) {
            setLocation(Math.max(left, Math.min(previous.x, left + dx)),
                    Math.max(top, Math.min(previous.y, top + dy)));
        } else {
            setLocation(left + dx / 2, top + dy / 2);
        }
    }

    @Override public void dispose() {
        if (state == State.INSTALLING) return;
        if (current == this) current = null;
        super.dispose();
    }

    private SettingsWindow(GraphicsConfiguration screen) {
        super((Frame) null, "", false, screen);
        setName("settingsWindow");
        setTitle(Main.NAME + "  ·  " + text("settings"));
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(PAPER);
        setContentPane(body);
        body.add(new Banner(), BorderLayout.NORTH);
        JPanel sections = new JPanel();
        sections.setOpaque(false);
        sections.setLayout(new BoxLayout(sections, BoxLayout.Y_AXIS));
        sections.setBorder(BorderFactory.createEmptyBorder(18, 20, 20, 20));
        body.add(sections);
        toggle.setName("launch");
        toggle.getAccessibleContext().setAccessibleName(text("launch"));
        toggle.addActionListener(e -> login(toggle.isSelected()));
        if (LoginItem.usesNativeLogin()) {
            addWindowFocusListener(new WindowAdapter() {
                @Override public void windowGainedFocus(WindowEvent event) {
                    // Refresh once on return from macOS System Settings, without polling.
                    if (!loginBusy) login(null);
                }
            });
        }
        button.setName("check");
        button.addActionListener(e -> click());
        button.setText(text("check"));
        status.setName("status");
        sections.add(card("system", text("launch"), toggle, loginStatus));
        sections.add(Box.createVerticalStrut(13));
        sections.add(card("updates", text("version") + "  v" + Main.VERSION, button, status));
        if (tag.startsWith("ar")) applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        pack();
        login(null);
    }

    private String text(String key) { return SettingsText.get(tag, key); }

    private JLabel label(String value, int size, boolean bold, Color color) {
        var label = new JLabel(value);
        label.setFont(face.deriveFont(bold ? Font.BOLD : Font.PLAIN, (float) size));
        label.setForeground(color);
        return label;
    }

    private JPanel card(String title, String value, JComponent control, JLabel note) {
        JPanel card = new JPanel(new BorderLayout(14, 0)) {
            @Override protected void paintComponent(Graphics original) {
                var g = smooth(original);
                g.setColor(Color.WHITE);
                g.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 28, 28);
                g.setColor(new Color(0xEFDFC9));
                g.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 28, 28);
                g.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(17, 17, 17, 18));
        card.add(new Emblem(title.equals("system")), BorderLayout.LINE_START);
        var lines = new JPanel(new BorderLayout(0, 4));
        lines.setOpaque(false);
        lines.add(label(text(title), 16, true, INK), BorderLayout.PAGE_START);
        var detail = label(value, 14, false, MUTED);
        detail.setLabelFor(control);
        lines.add(detail);
        card.add(lines);
        var side = new JPanel(new GridBagLayout());
        side.setOpaque(false);
        side.add(control);
        card.add(side, BorderLayout.LINE_END);
        note.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        note.setVisible(false);
        card.add(note, BorderLayout.PAGE_END);
        return card;
    }

    private void note(JLabel label, String value, boolean error) {
        label.setText(value);
        label.setForeground(error ? new Color(0xA23522) : MUTED);
        label.setVisible(!value.isEmpty());
        pack();
    }

    private <T> void work(Callable<T> task, Consumer<T> success, Runnable failed) {
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return task.call(); }
            @Override protected void done() {
                if (!isDisplayable()) return;
                try { success.accept(get()); }
                catch (Exception e) {
                    System.err.println("Settings: " + e.getMessage());
                    failed.run();
                }
            }
        }.execute();
    }

    private void login(Boolean desired) {
        loginBusy = true;
        toggle.setEnabled(false);
        work(() -> LoginItem.configure(desired), value -> {
            loginBusy = false;
            boolean approval = value.needsApproval();
            toggle.setSelected(value.active());
            toggle.setEnabled(true);
            note(loginStatus, approval ? text("loginApproval") : "", approval);
        }, () -> {
            loginBusy = false;
            toggle.setSelected(Boolean.FALSE.equals(desired));
            toggle.setEnabled(desired != null);
            note(loginStatus, text("loginError"), true);
        });
    }

    private void showState(State next, String action, String message, boolean error) {
        state = next;
        button.setEnabled(next != State.CHECKING && next != State.INSTALLING);
        button.setText(text(action));
        note(status, message, error);
    }

    private void click() {
        switch (state) {
            case CHECK, READY -> {
                showState(State.CHECKING, "checking", "", false);
                work(ReleaseClient::latest, version -> {
                    if (!ReleaseClient.newer(version, Main.VERSION)) {
                        showState(State.CHECK, "check", text("latest"), false);
                        return;
                    }
                    candidate = version;
                    var edition = UpdateInstaller.edition(UpdateInstaller.jar());
                    String message = text("new") + "  v" + candidate;
                    if (edition == UpdateInstaller.Edition.MANUAL) showState(State.MANUAL, "manual", message, false);
                    else {
                        boolean portable = edition == UpdateInstaller.Edition.PORTABLE;
                        if (edition == UpdateInstaller.Edition.MAC) message += "   ·   " + text("restart");
                        showState(State.AVAILABLE, portable ? "download" : "update", message, false);
                    }
                }, () -> showState(State.CHECK, "retry", text("error"), true));
            }
            case AVAILABLE -> {
                showState(State.INSTALLING, "downloading", "v" + candidate + "   ·   0%", false);
                work(() -> UpdateInstaller.install(candidate, pct -> EventQueue.invokeLater(() -> {
                    if (state != State.INSTALLING) return;
                    status.setText("v" + candidate + "   ·   " + pct + "%");
                    if (pct == 100) button.setText(text("installing"));
                })), exit -> {
                    if (exit) Main.getInstance().exit();
                    else showState(State.READY, "check", text("ready"), false);
                }, () -> showState(State.MANUAL, "manual", text("failed"), true));
            }
            case MANUAL -> {
                try { Desktop.getDesktop().browse(UpdateInstaller.RELEASES); }
                catch (Exception e) { showState(State.CHECK, "retry", UpdateInstaller.RELEASES.toString(), true); }
            }
            default -> { }
        }
    }

    private static Graphics2D smooth(Graphics graphics) {
        var g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        return g;
    }

    private final class Banner extends JPanel {
        private BufferedImage pet;

        Banner() {
            setPreferredSize(new Dimension(476, 120));
            var character = Main.getInstance().getCharacters().defaultCharacter();
            try { pet = ImageIO.read(new File("img/" + character.imageSet(), character.bannerImage())); }
            catch (IOException ignored) { }
        }

        @Override protected void paintComponent(Graphics graphics) {
            int w = getWidth(), h = getHeight();
            var g = smooth(graphics);
            g.setPaint(new GradientPaint(0, 0, new Color(0xFFF3D9), w, h, new Color(0xFFC663)));
            g.fillRect(0, 0, w, h);
            g.setColor(new Color(255, 250, 212, 180));
            g.fillOval(w-161, 14, 116, 116);
            for (int i=0; i<3; i++) {
                int y = 85 + 13*i;
                var ridge = new Path2D.Double();
                ridge.moveTo(0, h);
                ridge.curveTo(w*.45, h, w*.52, y-18, w*.72, y);
                ridge.quadTo(w*.88, y+15, w, y-34);
                ridge.lineTo(w, h);
                g.setColor(new Color(new int[]{0xFFCF79,0xFFB060,0xF8924C}[i]));
                g.fill(ridge);
            }
            g.setColor(new Color(0xFFF8D4));
            for (int[] point : new int[][]{{w-181,40,7},{w-165,53,4},{w-35,29,6},{w-48,20,3}}) {
                int x=point[0], y=point[1], r=point[2];
                g.fillPolygon(new int[]{x,x+2,x+r,x+2,x,x-2,x-r,x-2},
                        new int[]{y-r,y-2,y,y+2,y+r,y+2,y,y-2}, 8);
            }
            if (pet != null) g.drawImage(pet, w-163, 3, 118, 118, null);
            g.setFont(face.deriveFont(Font.BOLD, 29f));
            g.setColor(INK);
            g.drawString(Main.NAME, 29, 56);
            g.setFont(face.deriveFont(Font.BOLD, 15f));
            g.setColor(new Color(0x8A521D));
            g.drawString(text("settings"), 30, 84);
            g.dispose();
        }
    }

    private static final class Emblem extends JComponent {
        private final boolean system;
        Emblem(boolean system) {
            this.system = system;
            setPreferredSize(new Dimension(42, 42));
        }
        @Override protected void paintComponent(Graphics graphics) {
            var g = smooth(graphics);
            g.translate(0, (getHeight()-42)/2);
            g.setColor(new Color(system ? 0xFFF0CD : 0xFBE6D9));
            g.fillRoundRect(0,0,42,42,16,16);
            g.setColor(system ? GOLD : new Color(0xB55530));
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if (system) {
                g.drawArc(11,11,20,20,53,254);
                g.drawLine(21,9,21,21);
            } else {
                g.drawRoundRect(10,11,22,16,4,4);
                g.drawLine(21,27,21,31);
                g.drawLine(16,31,26,31);
                g.drawLine(21,23,21,15);
                g.drawPolyline(new int[]{17,21,25},new int[]{19,15,19},3);
            }
            g.dispose();
        }
    }

    private final class Switch extends JToggleButton {
        Switch() {
            setUI(new BasicButtonUI());
            setOpaque(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setPreferredSize(new Dimension(48, 30));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        @Override protected void paintComponent(Graphics graphics) {
            var g = smooth(graphics);
            if (hasFocus()) { g.setColor(GOLD); g.drawRoundRect(0,0,47,29,29,29); }
            g.setColor(new Color(isSelected() ? 0xE58A20 : 0xCEC7BF));
            g.fillRoundRect(2,2,44,26,26,26);
            g.setColor(Color.WHITE);
            g.fillOval(isSelected()?23:5,5,20,20);
            g.dispose();
        }
    }

    private final class ActionButton extends JButton {
        ActionButton() {
            setUI(new BasicButtonUI());
            setFont(face.deriveFont(Font.BOLD,14f));
            setDefaultCapable(false);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(10,19,10,19));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        @Override protected void paintComponent(Graphics graphics) {
            var g = smooth(graphics);
            g.setColor(new Color(!isEnabled()?0xF9E5C0:getModel().isPressed()?0xF3AB37:getModel().isRollover()?0xFFCD64:0xFFBE48));
            g.fillRoundRect(0,0,getWidth()-1,getHeight()-1,20,20);
            if (hasFocus()) { g.setColor(GOLD); g.drawRoundRect(0,0,getWidth()-1,getHeight()-1,20,20); }
            var fm = g.getFontMetrics();
            g.setColor(INK);
            g.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2,
                    (getHeight()-fm.getHeight())/2 + fm.getAscent());
            g.dispose();
        }
    }
}
