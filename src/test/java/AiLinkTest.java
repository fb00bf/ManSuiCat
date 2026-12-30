package com.group_finity.mascot.ai;

import com.group_finity.mascot.menu.AiBadge;
import com.group_finity.mascot.Mascot;
import com.group_finity.mascot.NativeFactory;
import com.group_finity.mascot.image.MascotImage;
import javax.swing.JWindow;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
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
            foreground.set(null);
            harness.next = new AiSample(IDLE, System.currentTimeMillis() + 1);
            await(() -> observer.state(DEEPSEEK) == UNREAD);
            check(observer.state(CODEX) == UNREAD, "Other window cleared Codex");
            foreground.set(CODEX);
            await(() -> observer.state(CODEX) == IDLE);
            check(observer.state(DEEPSEEK) == UNREAD, "Codex cleared Harness");
            foreground.set(DEEPSEEK);
            await(() -> observer.state(DEEPSEEK) == IDLE);
            check(observer.state(CODEX) == IDLE, "Switching away restored Codex mail");
            codex.next = new AiSample(IDLE, System.currentTimeMillis() + 1);
            await(() -> observer.state(CODEX) == UNREAD);
            observer.setActive(false);
            check(observer.state(CODEX) == IDLE, "Old state after stop");
            await(() -> closes.get() == 2);
        }
    }

    // Drive both parsers with the same sequence, including turns that start
    // and end between polls. Each edge must reach the pet's display filter.
    private static void replay() throws Exception {
        var dir = Files.createTempDirectory("ai-transitions-");
        try {
            var rollout = Files.createFile(dir.resolve("rollout-desktop.jsonl"));
            var session = DeepSeekSourceTest.session(dir, "desktop", 0);
            var settings = new AiSettings();
            settings.setEnabled(true);
            long start = System.currentTimeMillis() - 10_000;
            class Pair {
                final CodexSource codex = new CodexSource(dir, Clock.systemUTC());
                final DeepSeekSource harness = new DeepSeekSource(dir, Clock.systemUTC());
                final AiMonitor.Activity first = new AiMonitor.Activity(start);
                final AiMonitor.Activity second = new AiMonitor.Activity(start);
                final EnumMap<AiState, EnumSet<AiState>> edges = new EnumMap<>(AiState.class);
                AiState previous = IDLE;
                long time = start;

                void step(AiState expected, boolean front, String... events) throws IOException {
                    time += 100;
                    for (String event : events) {
                        String cx = CodexSourceTest.event(time, event);
                        String ds = switch (event) {
                            case "task_started" -> DeepSeekSourceTest.row(time, "turn/start", "");
                            case "request_user_input" -> DeepSeekSourceTest.row(time, "tool/call",
                                    "\"name\":\"ask_user_question\",\"callId\":\"q\"");
                            case "user_input_response" -> DeepSeekSourceTest.row(time, "tool/result", "\"callId\":\"q\"");
                            case "task_complete" -> DeepSeekSourceTest.row(time, "turn/end", "\"reason\":{\"kind\":\"completed\"}");
                            case "turn_aborted" -> DeepSeekSourceTest.row(time, "turn/end", "\"reason\":{\"kind\":\"interrupted\"}");
                            case "task_failed" -> DeepSeekSourceTest.row(time, "turn/end", "\"reason\":{\"kind\":\"error\"}");
                            default -> throw new AssertionError(event);
                        };
                        Files.writeString(rollout, cx, StandardOpenOption.APPEND);
                        DeepSeekSourceTest.append(session, ds);
                    }
                    String edge = previous + " -> " + expected;
                    check(settings.visible(first.update(codex.poll(), front, time)) == expected, "Codex " + edge);
                    check(settings.visible(second.update(harness.poll(), front, time)) == expected, "Harness " + edge);
                    edges.computeIfAbsent(previous, key -> EnumSet.noneOf(AiState.class)).add(expected);
                    previous = expected;
                }
            }
            var pair = new Pair();
            pair.step(IDLE, false);
            pair.step(WORKING, false, "task_started");
            pair.step(WORKING, true);
            pair.step(ASKING, false, "request_user_input");
            pair.step(ASKING, true);
            pair.step(WORKING, false, "user_input_response");
            pair.step(IDLE, false, "task_failed");
            pair.step(ASKING, false, "task_started", "request_user_input");
            pair.step(IDLE, false, "turn_aborted");
            pair.step(UNREAD, false, "task_started", "task_complete");
            pair.step(UNREAD, false);
            pair.step(WORKING, false, "task_started");
            pair.step(UNREAD, false, "task_complete");
            pair.step(ASKING, false, "task_started", "request_user_input");
            pair.step(UNREAD, false, "task_complete");
            pair.step(IDLE, true);
            pair.step(IDLE, false);
            pair.step(WORKING, false, "task_started");
            pair.step(IDLE, true, "task_complete");
            pair.step(IDLE, false);
            for (AiState from : AiState.values()) {
                check(EnumSet.allOf(AiState.class).equals(pair.edges.get(from)), "Missing transitions from " + from);
            }
            System.out.println("Codex and Harness log replay: all 16 display transitions passed for each client");
        } finally {
            try (var files = Files.walk(dir)) {
                for (var file : files.sorted(Comparator.reverseOrder()).toList()) Files.delete(file);
            }
        }
    }

    private static void transitions() {
        var activity = new AiMonitor.Activity(100);
        check(activity.update(new AiSample(IDLE, 90), false, 120) == IDLE, "Historical completion");
        check(activity.update(new AiSample(WORKING, 125), false, 130) == WORKING, "Busy must win");
        check(activity.update(new AiSample(ASKING, 125), false, 140) == ASKING, "Question must win");
        check(activity.update(new AiSample(IDLE, 0), false, 150) == UNREAD, "Lost unread completion");
        check(activity.update(new AiSample(IDLE, 0), true, 160) == IDLE, "Automatic read");
        check(activity.update(new AiSample(IDLE, 155), false, 170) == IDLE, "Delayed completion resurfaced");
        check(activity.update(new AiSample(IDLE, 180), true, 180) == IDLE, "Finished in foreground");
        check(activity.update(new AiSample(IDLE, 180), false, 190) == IDLE, "Read message resurfaced");
        check(activity.update(new AiSample(ASKING, 195), false, 200) == ASKING, "Mail replaced a question");
        check(activity.update(new AiSample(WORKING, 195), true, 210) == WORKING, "Focus stopped work");
        check(activity.update(new AiSample(IDLE, 195), false, 220) == IDLE, "Read while busy resurfaced");
        check(activity.update(new AiSample(IDLE, 240), false, 230) == IDLE, "Future completion");
        check(activity.update(new AiSample(IDLE, 240), false, 240) == UNREAD, "New completion lost");
        var one = new AiSettings();
        var two = new AiSettings();
        two.setEnabled(true);
        for (var state : List.of(WORKING, ASKING, UNREAD)) {
            check(one.shows(state) && one.visible(state) == IDLE, "Default settings");
            one.setEnabled(true);
            one.setShown(state, false);
            check(one.visible(state) == IDLE && two.visible(state) == state, "Filter leaked across pets");
            for (var next : AiState.values()) {
                check(one.visible(next) == (state == next ? IDLE : next), "Filter hid another state");
            }
            one.setShown(state, true);
            check(one.visible(state) == state, "Restoring filter lost current state");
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
        var lilac = new AiBadge("lilac");
        for (AiState state : List.of(WORKING, ASKING, UNREAD)) {
            int period = state == ASKING ? 2000 : state == UNREAD ? 2400 : 1400;
            var pixels = render(wheat, state, period);
            check(pixels[0] == 0 && pixels[40*92+46] >>> 24 == 255, "Badge alpha");
            var greenPixels = render(green, state, period);
            var lilacPixels = render(lilac, state, period);
            check(!Arrays.equals(pixels, greenPixels) && !Arrays.equals(pixels, lilacPixels)
                    && !Arrays.equals(greenPixels, lilacPixels), "Identical themes");
            check(!Arrays.equals(pixels, render(wheat, state, period + 320)), "Static badge");
            for (int t = 0; t < period; t += 40) {
                var frame = render(wheat, state, t);
                check(Arrays.equals(frame, render(wheat, state, t + period)),
                        "Wrong period " + state);
                if (state == ASKING) {
                    check(!Arrays.equals(frame, render(wheat, state, t + 40)), "Question paused at " + t);
                }
            }
        }
        check(Arrays.stream(render(wheat, IDLE, 0)).allMatch(pixel -> pixel == 0), "Idle left stale pixels");
        for (var badge : List.of(wheat, green, lilac)) {
            // The closed envelope scales with its seal. Its two peaks have
            // different sizes, and the upper edge never swings away from the body.
            int rest = envelopeWidth(badge, 0);
            int first = envelopeWidth(badge, 520);
            int second = envelopeWidth(badge, 1040);
            check(envelopeWidth(badge, 192) < rest && first > second && second > rest
                    && envelopeWidth(badge, 760) < second && envelopeWidth(badge, 1800) < rest,
                    "Expected contraction, two beats and recovery");
        }
    }

    private static int envelopeWidth(AiBadge badge, long time) {
        int[] frame = render(badge, UNREAD, time);
        int left = 92, right = 0;
        for (int x = 0; x < 92; x++) {
            int pixel = frame[40 * 92 + x];
            if ((pixel >>> 24) == 255 && (pixel >> 8 & 255) < 120) {
                left = Math.min(left, x);
                right = Math.max(right, x);
            }
        }
        check(Math.abs(left + right - 91) <= 1, "Envelope shifted off center");
        return right - left + 1;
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
        replay();
        transitions();
        monitor();
        positions();
        if (Boolean.getBoolean("mansui.test.live")) live();
        EventQueue.invokeAndWait(AiLinkTest::rendering);
        System.out.println("AI monitoring, foreground reads, placement, filters and animation periods passed");
    }
}
