package com.group_finity.mascot;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/** One-shot saves only. The motion thread never does file I/O or waits for the writer. */
final class PetSession implements AutoCloseable {
    private static final Logger LOG = Logger.getLogger(PetSession.class.getName());
    private final PetStore store;
    private final Supplier<List<PetStore.Entry>> snapshot;
    private final ScheduledThreadPoolExecutor writer = new ScheduledThreadPoolExecutor(1, task -> {
        var thread = new Thread(task, "ManSuiCat-pets");
        thread.setDaemon(true);
        return thread;
    });
    private ScheduledFuture<?> pending;
    private boolean closed;

    PetSession(PetStore store, Supplier<List<PetStore.Entry>> snapshot) {
        this.store = store;
        this.snapshot = snapshot;
        writer.setRemoveOnCancelPolicy(true);
    }

    synchronized void changed() {
        if (closed) return;
        if (pending != null) pending.cancel(false);
        pending = writer.schedule(this::save, 500, TimeUnit.MILLISECONDS);
    }

    private void save() {
        try {
            store.save(snapshot.get());
        } catch (IOException | RuntimeException failure) {
            LOG.log(Level.WARNING, "Cannot save desktop pets", failure);
        }
    }

    /** Queue the final snapshot behind any in-flight write. A shutdown hook and
     * a regular quit may race, so both wait for the same final write. */
    @Override public void close() {
        synchronized (this) {
            if (!closed) {
                closed = true;
                if (pending != null) pending.cancel(false);
                writer.execute(this::save);
                writer.shutdown();
            }
        }
        try {
            if (!writer.awaitTermination(4, TimeUnit.SECONDS)) LOG.warning("Timed out saving desktop pets");
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }
}
