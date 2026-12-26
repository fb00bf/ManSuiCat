package com.group_finity.mascot.ai;

import com.group_finity.mascot.menu.AiBadge;
import com.group_finity.mascot.Mascot;
import com.group_finity.mascot.NativeFactory;
import com.group_finity.mascot.image.MascotImage;
import java.util.ArrayList;
import javax.swing.JWindow;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import static com.group_finity.mascot.ai.AiState.*;
import static com.group_finity.mascot.ai.AiClient.*;
import static com.group_finity.mascot.ai.IndicatorPosition.Side.*;

public final class AiLinkTest {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static void await(BooleanSupplier ready) throws Exception {
        long deadline = System.nanoTime() + 5_000_000_000L;
        while (!ready.getAsBoolean()) {
            check(System.nanoTime() < deadline, "Monitor timeout");
            Thread.sleep(15);
        }
    }

    private static void monitor() throws Exception {
        var opens = new AtomicInteger();
        var closes = new AtomicInteger();
        var foreground = new AtomicReference<AiClient>();
        class Source implements AiSource {
            volatile AiSample next;
            Source(AiState state) { next = new AiSample(state, 0); }
            @Override public AiSample poll() { return next; }
            @Override public void close() { closes.incrementAndGet(); }
        }
        var codex = new Source(ASKING);
        var harness = new Source(WORKING);
        try (var observer = new AiMonitor(() -> { opens.incrementAndGet(); return codex; },
                () -> { opens.incrementAndGet(); return harness; }, foreground::get)) {
            observer.setActive(false);
            check(opens.get() == 0, "Default-off read a source");
            for (int i = 0; i < 20; i++) observer.setActive(true);
            await(() -> observer.state(CODEX) == ASKING && observer.state(DEEPSEEK) == WORKING);
            check(opens.get() == 2, "Duplicate client monitors");
            // Strictly later than the last foreground sample, even on a coarse clock.
            foreground.set(CODEX);
            harness.next = new AiSample(IDLE, System.currentTimeMillis() + 1);
            await(() -> observer.state(DEEPSEEK) == UNREAD);
            check(observer.state(CODEX) == ASKING, "Focus answered an open question");
            foreground.set(DEEPSEEK);
            codex.next = new AiSample(IDLE, System.currentTimeMillis() + 1);
            await(() -> observer.state(DEEPSEEK) == IDLE && observer.state(CODEX) == UNREAD);
            observer.setActive(false);
            check(observer.state(CODEX) == IDLE, "Old state after stop");
            await(() -> closes.get() == 2);
        }

        var activity = new AiMonitor.Activity(100);
        check(activity.update(new AiSample(IDLE, 90), false, 120) == IDLE, "Historical completion");
        check(activity.update(new AiSample(WORKING, 125), false, 130) == WORKING, "Busy must win");
        check(activity.update(new AiSample(ASKING, 125), false, 140) == ASKING, "Question must win");
        check(activity.update(new AiSample(IDLE, 0), false, 150) == UNREAD, "Lost unread completion");
        check(activity.update(new AiSample(IDLE, 0), true, 160) == IDLE, "Automatic read");
        check(activity.update(new AiSample(IDLE, 155), false, 170) == IDLE, "Delayed completion resurfaced");
        check(activity.update(new AiSample(IDLE, 180), true, 180) == IDLE, "Finished in foreground");
        check(activity.update(new AiSample(IDLE, 180), false, 190) == IDLE, "Read message resurfaced");
        var one = new AiSettings();
        var two = new AiSettings();
        two.setEnabled(true);
        for (var state : List.of(WORKING, ASKING, UNREAD)) {
            check(one.shows(state) && one.visible(state) == IDLE, "Default settings");
            one.setEnabled(true);
            one.setShown(state, false);
            check(one.visible(state) == IDLE && two.visible(state) == state, "Filter leaked across pets");
            one.setEnabled(false);
        }
    }

    private static void positions() {
        var screen = new Rectangle(-1080, -200, 1080, 920);
        var body = new Rectangle(-900, 160, 80, 92);
        var anchor = new Point(-860, 252);
        for (double scale : new double[]{.72, .8, 1, 1.2}) {
            var path = new IndicatorPosition();
            var start = path.place(body, anchor, screen, ABOVE, List.of(), scale, 0);
            check(start.getMaxY() < body.y, "Floor position");
            var turn = path.place(body, anchor, screen, RIGHT, List.of(), scale, 10);
            check(start.equals(turn), "Instant jump");
            var between = path.place(body, anchor, screen, RIGHT, List.of(), scale, 160);
            check(between.x > start.x && between.y > start.y && !between.intersects(body), "Cut across the face");
            var end = path.place(body, anchor, screen, RIGHT, List.of(), scale, 310);
            check(end.x > body.getMaxX(), "Wall position");
            check(path.place(body, anchor, screen, null, List.of(), scale, 500).equals(end), "Falling changed side");
            var other = new IndicatorPosition().place(body, anchor, screen, ABOVE, List.of(start), scale, 0);
            check(!other.intersects(start), "Bubbles overlap");
            for (var side : IndicatorPosition.Side.values()) {
                for (int x : new int[]{screen.x, -80}) for (int y : new int[]{screen.y, 628}) {
                    var corner = new Rectangle(x, y, 80, 92);
                    var r = new IndicatorPosition().place(corner, new Point(x+40, y+92),
                            screen, side, List.of(), scale, 0);
                    check(screen.contains(r) && !corner.intersects(r), "Corner " + r);
                }
            }
        }
    }

    private static int[] render(AiBadge badge, AiState state, long time) {
        var image = new BufferedImage(92, 80, BufferedImage.TYPE_INT_ARGB_PRE);
        badge.setSize(46, 40);
        badge.display(state, time);
        var g = image.createGraphics();
        g.scale(2,2);
        badge.paint(g);
        g.dispose();
        return image.getRGB(0, 0, 92, 80, null, 0, 92);
    }

    private static void rendering() {
        var wheat = new AiBadge("wheat");
        var green = new AiBadge("celadon");
        for (AiState state : List.of(WORKING, ASKING, UNREAD)) {
            int period = state == ASKING ? 2000 : state == UNREAD ? 2400 : 1400;
            var pixels = render(wheat, state, period);
            check(pixels[0] == 0 && pixels[40*92+46] >>> 24 == 255, "Badge alpha");
            check(!Arrays.equals(pixels, render(green, state, period)), "Identical themes");
            check(!Arrays.equals(pixels, render(wheat, state, period + 320)), "Static badge");
            for (int t = 0; t < period; t += 40) {
                check(Arrays.equals(render(wheat, state, t + period), render(wheat, state, t + 2L*period)),
                        "Wrong period " + state);
            }
        }
    }

    private static JWindow visibleBadge() {
        for (Window window : Window.getWindows()) {
            if (window instanceof JWindow w && w.getContentPane() instanceof AiBadge && w.isShowing()) return w;
        }
        return null;
    }

    private static void live() throws Exception {
        var pet = new Mascot("Neuron");
        var indicator = new AiIndicator(pet.getImageSet());
        try {
            var display = pet.getEnvironment().getComplexScreen().getAreas().iterator().next();
            int x = display.getLeft() + display.getWidth()/2, y = display.getTop() + display.getHeight()/2;
            var image = new MascotImage(new BufferedImage(96, 96, BufferedImage.TYPE_INT_ARGB_PRE),
                    new Point(48, 96));
            pet.setImage(image);
            pet.setAnchor(new Point(display.getLeft(), y));
            check(AiIndicator.preferred(pet, display) == RIGHT, "Left edge");
            pet.setAnchor(new Point(display.getRight(), y));
            check(AiIndicator.preferred(pet, display) == LEFT, "Right edge");
            pet.setAnchor(new Point(x, display.getTop()));
            check(AiIndicator.preferred(pet, display) == BELOW, "Top edge");
            var frame = pet.getEnvironment().getActiveIE();
            frame.set(new Rectangle(x-100, y-120, 200, 260));
            frame.setVisible(true);
            pet.setAnchor(new Point(x+100, y));
            check(AiIndicator.preferred(pet, display) == RIGHT, "Right window side");
            pet.setAnchor(new Point(x-100, y));
            check(AiIndicator.preferred(pet, display) == LEFT, "Left window side");
            frame.setVisible(false);
            pet.setAnchor(new Point(x,y));
            var bounds = new ArrayList<Rectangle>();
            for (var state : List.of(ASKING, UNREAD, WORKING)) {
                bounds.clear();
                indicator.show(pet, state, pet.getBounds(), image, bounds);
                EventQueue.invokeAndWait(() -> {
                    var badge = visibleBadge();
                    check(badge != null && !badge.isFocusableWindow() && badge.isAlwaysOnTop(), "Overlay missing");
                    check(badge.getBounds().equals(bounds.get(0)), "Unexpected location " + badge.getBounds());
                });
                pet.setAnchor(new Point(pet.getAnchor().x+30, y));
            }
            NativeFactory.getInstance().foregroundClient();
        } finally {
            indicator.close();
            pet.dispose();
            EventQueue.invokeAndWait(() -> check(visibleBadge() == null, "Orphaned overlay"));
        }
    }

    public static void main(String[] args) throws Exception {
        monitor();
        positions();
        if (Boolean.getBoolean("mansui.test.live")) live();
        EventQueue.invokeAndWait(AiLinkTest::rendering);
        System.out.println("AI monitoring, foreground reads, placement, filters and animation periods passed");
    }
}
