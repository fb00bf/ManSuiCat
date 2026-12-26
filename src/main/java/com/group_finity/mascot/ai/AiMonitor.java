package com.group_finity.mascot.ai;

import com.group_finity.mascot.NativeFactory;
import java.util.function.Supplier;
import java.util.logging.Logger;

/** One reader per client, irrespective of how many pets are listening.
 * The motion thread only starts/stops the worker and reads published states. */
public final class AiMonitor implements AutoCloseable {
    private static final Logger LOG = Logger.getLogger(AiMonitor.class.getName());
    private final Supplier<AiSource> codex, deepSeek;
    private final Supplier<AiClient> foreground;
    private volatile Worker worker;

    public AiMonitor() {
        this(CodexSource::new, DeepSeekSource::new, () -> NativeFactory.getInstance().foregroundClient());
    }

    AiMonitor(Supplier<AiSource> codex, Supplier<AiSource> deepSeek, Supplier<AiClient> foreground) {
        this.codex = codex;
        this.deepSeek = deepSeek;
        this.foreground = foreground;
    }

    public synchronized void setActive(boolean enabled) {
        if (enabled == (worker != null)) return;
        if (enabled) {
            worker = new Worker();
            worker.start();
        } else {
            worker.interrupt();
            worker = null;
        }
    }

    public AiState state(AiClient client) {
        Worker current = worker;
        if (current == null) return AiState.IDLE;
        return (client == AiClient.CODEX ? current.first : current.second).visible;
    }

    @Override public void close() { setActive(false); }

    static final class Activity {
        private long readThrough;
        private long completed;
        private volatile AiState visible = AiState.IDLE;

        Activity(long since) { readThrough = since; }

        AiState update(AiSample sample, boolean front, long now) {
            // A completion can reach disk after the corresponding window lost focus.
            // Remember when it was last visible, including while another turn runs.
            if (front) readThrough = Math.max(readThrough, now);
            if (sample.completedAt() <= now) completed = Math.max(completed, sample.completedAt());
            return visible = sample.state() == AiState.IDLE && completed > readThrough
                    ? AiState.UNREAD : sample.state();
        }
    }

    private final class Worker extends Thread {
        final Activity first = new Activity(System.currentTimeMillis());
        final Activity second = new Activity(System.currentTimeMillis());

        Worker() {
            super("ManSuiCat-AI");
            setDaemon(true);
        }

        @Override public void run() {
            try (Reader a = new Reader(codex); Reader b = new Reader(deepSeek)) {
                while (!isInterrupted()) {
                    AiSample left = a.sample();
                    AiSample right = b.sample();
                    AiClient front = null;
                    try {
                        front = foreground.get();
                    } catch (RuntimeException | LinkageError unavailable) {
                        // An inaccessible foreground window is never evidence of a read.
                    }
                    long now = System.currentTimeMillis();
                    first.update(left, front == AiClient.CODEX, now);
                    second.update(right, front == AiClient.DEEPSEEK, now);
                    Thread.sleep(400);
                }
            } catch (InterruptedException stopped) {
                interrupt();
            }
        }
    }

    private static final class Reader implements AutoCloseable {
        final Supplier<AiSource> factory;
        AiSource source;
        boolean warned;

        Reader(Supplier<AiSource> factory) { this.factory = factory; }

        AiSample sample() {
            try {
                if (source == null) source = factory.get();
                AiSample sample = source.poll();
                warned = false;
                return sample;
            } catch (Exception | LinkageError unavailable) {
                // Do not log file paths, payloads or Jackson exception excerpts.
                if (!warned) LOG.warning("AI status unavailable: " + unavailable.getClass().getSimpleName());
                warned = true;
                return new AiSample(AiState.IDLE, 0);
            }
        }

        @Override public void close() {
            if (source != null) source.close();
        }
    }
}
