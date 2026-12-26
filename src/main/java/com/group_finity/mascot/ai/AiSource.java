package com.group_finity.mascot.ai;

/** Accessed only by the background monitor. Sources never decide read status. */
public interface AiSource extends AutoCloseable {
    AiSample poll() throws Exception;
    @Override default void close() {}
}
