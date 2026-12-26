package com.group_finity.mascot.menu;

import com.group_finity.mascot.ai.AiState;
import java.awt.*;
import java.awt.geom.*;
import javax.swing.JComponent;

/** Paint in logical coordinates so the curves stay crisp on Retina and mixed-DPI displays. */
public final class AiBadge extends JComponent {
    private final PetMenu.Palette palette;
    private AiState state = AiState.IDLE;
    private long elapsed;

    public AiBadge(String theme) {
        palette = PetMenu.Palette.forTheme(theme);
        setOpaque(false);
    }

    public void display(AiState state, long elapsed) {
        this.state = state;
        this.elapsed = elapsed;
        repaint();
    }

    @Override protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setComposite(AlphaComposite.Clear);
            g.fillRect(0, 0, getWidth(), getHeight());
            if (state == AiState.IDLE) return;
            g.setComposite(AlphaComposite.SrcOver);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g.scale(getWidth() / 46.0, getHeight() / 40.0);
            g.translate(23, 20);
            if (state == AiState.UNREAD && elapsed < 640) {
                double bounce = Math.sin(Math.PI * elapsed / 320.0);
                g.translate(0, -bounce * bounce * (elapsed < 320 ? 2 : 1));
            }
            double h = state == AiState.ASKING ? 32 : 30;
            var bubble = new RoundRectangle2D.Double(-20, -h/2, 40, h, h, h);
            g.translate(0, 1.5);
            g.setColor(new Color(0x2533210B, true));
            g.fill(bubble);
            g.translate(0, -1.5);
            g.setPaint(new GradientPaint(-6, -14, palette.start, 6, 18, palette.end));
            g.fill(bubble);
            g.setColor(palette.border);
            g.draw(bubble);
            g.setColor(palette.accent);
            switch (state) {
                case WORKING -> dots(g, elapsed % 1400 / 1400.0);
                case ASKING -> question(g, elapsed % 2000 / 2000.0);
                case UNREAD -> mail(g, elapsed % 2400 / 2400.0);
                default -> {}
            }
        } finally {
            g.dispose();
        }
    }

    private static double pulse(double t, double start, double end) {
        if (t <= start || t >= end) return 0;
        double x = Math.sin(Math.PI * (t - start) / (end - start));
        return x * x;
    }

    private static void dots(Graphics2D g, double t) {
        for (int i = 0; i < 3; i++) {
            double k = pulse(t - 0.14 * i, 0, .58);
            g.setComposite(AlphaComposite.SrcOver.derive((float)(.58 + .42*k)));
            g.fill(new Ellipse2D.Double(8*i-10.4, -1.4-4*k, 4.8, 4.8));
        }
    }

    private void question(Graphics2D g, double t) {
        double tilt = -.19*pulse(t, 0, .20) + .14*pulse(t, .16, .32) - .05*pulse(t, .29, .42);
        g.translate(0, -1.4*pulse(t, 0, .32));
        g.rotate(tilt, 0, 6);
        g.setStroke(stroke(2.7f));
        var hook = new Path2D.Double();
        hook.moveTo(-4.4, -4.1);
        hook.curveTo(-4.2, -9.4, 5, -9.5, 5, -4.3);
        hook.curveTo(5, -1.2, .1, -1.3, .1, 1.95);
        g.draw(hook);
        g.fill(new Ellipse2D.Double(-1.55, 5.25, 3.3, 3.3));
        g.setColor(palette.border);
        sparkle(g, -10, 0, 2.1 + 1.6*pulse(t, 0, .36));
        sparkle(g, 9, 3, 1.7 + 1.5*pulse(t, .12, .48));
    }

    private static void sparkle(Graphics2D g, double x, double y, double radius) {
        var star = new Path2D.Double();
        star.moveTo(x, y-radius);
        star.quadTo(x, y, x+radius, y);
        star.quadTo(x, y, x, y+radius);
        star.quadTo(x, y, x-radius, y);
        star.quadTo(x, y, x, y-radius);
        g.fill(star);
    }

    private static BasicStroke stroke(float width) {
        return new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    }

    private void mail(Graphics2D g, double t) {
        double lift = pulse(t, .05, .36);
        double open = pulse(t, .07, .34);
        g.translate(0, 1 - 1.6*lift);
        g.rotate(.05*pulse(t, .17, .36) - .07*pulse(t, .05, .22));
        var body = new RoundRectangle2D.Double(-10, -7, 20, 14, 5, 5);
        g.setColor(palette.start);
        g.fill(body);
        g.setStroke(stroke(1.2f));
        g.setColor(palette.border);
        g.draw(new Line2D.Double(-9, 6, -2, 0));
        g.draw(new Line2D.Double(9, 6, 2, 0));
        g.setStroke(stroke(1.55f));
        g.setColor(palette.accent);
        g.draw(body);
        var flap = new Path2D.Double();
        flap.moveTo(-9.3, -5.6);
        flap.lineTo(0, 1.6 - 13*open);
        flap.lineTo(9.3, -5.6);
        g.setColor(open > .55 ? palette.end : palette.start);
        g.fill(flap);
        g.setColor(palette.accent);
        g.draw(flap);
        g.translate(0, 1.1 - 6.8*open);
        g.scale(1 + .22*lift, 1 + .22*lift);
        var heart = new Path2D.Double();
        heart.moveTo(0, 3);
        heart.curveTo(-7, -.6, -2, -4.5, 0, -1.8);
        heart.curveTo(2, -4.5, 7, -.6, 0, 3);
        g.setColor(palette.end);
        g.fill(heart);
        g.setStroke(stroke(1.15f));
        g.setColor(palette.accent);
        g.draw(heart);
    }
}
