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
            double beat = state == AiState.UNREAD ? heartbeat(elapsed % 2400 / 2400.0) : 0;
            g.scale(1 + .18*beat, 1 + .18*beat);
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
                case UNREAD -> mail(g, beat);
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
        // Rock around the dot. The lift trails each swing so there's no idle hold.
        double phase = 2*Math.PI*t;
        double swing = Math.sin(2*phase);
        double lift = Math.sin(4*phase - .7);
        g.setColor(palette.border);
        sparkle(g, -11, -.5 - 1.5*swing, 2.6 + 1.1*swing);
        sparkle(g, 11, 1.5 + 1.5*swing, 2.6 - 1.1*swing);
        g.setColor(palette.accent);
        g.translate(0, 1.75*lift - .5);
        g.rotate(.28*swing + .05*Math.sin(phase), 0, 6);
        g.setStroke(stroke(3f));
        var hook = new Path2D.Double();
        hook.moveTo(-4.4, -4.1);
        hook.curveTo(-4.2, -9.4, 5, -9.5, 5, -4.3);
        hook.curveTo(5, -1.2, .1, -1.3, .1, 1.95);
        g.draw(hook);
        g.fill(new Ellipse2D.Double(-1.7, 5.25, 3.6, 3.6));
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

    private static double heartbeat(double t) {
        // A small contraction, a strong beat, a softer echo and a slow recovery.
        return -.08*pulse(t, 0, .16) + .22*pulse(t, .11, .33)
                + .15*pulse(t, .31, .55) - .09*pulse(t, .51, 1);
    }

    private void mail(Graphics2D g, double beat) {
        g.scale(1 + beat, 1 + beat);
        var body = new RoundRectangle2D.Double(-10.5, -7.5, 21, 15, 5, 5);
        g.setColor(palette.start);
        g.fill(body);
        g.setStroke(stroke(1.2f));
        g.setColor(palette.border);
        g.draw(new Line2D.Double(-9.5, 6.5, -2, 0));
        g.draw(new Line2D.Double(9.5, 6.5, 2, 0));
        g.setStroke(stroke(1.65f));
        g.setColor(palette.accent);
        g.draw(body);
        var flap = new Path2D.Double();
        flap.moveTo(-9.6, -6);
        flap.lineTo(0, 1.6);
        flap.lineTo(9.6, -6);
        g.draw(flap);
        g.translate(0, 1.1);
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
