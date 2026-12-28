package com.group_finity.mascot.ai;

import java.util.Objects;

/** One per live pet, including newborns. Updated by the menu, read by the motion thread. */
public final class AiSettings {
    private final Runnable changed;
    private volatile boolean enabled;
    private volatile AiClient client = AiClient.CODEX;
    private volatile int hidden;

    public AiSettings() { this(() -> {}); }
    public AiSettings(Runnable changed) { this.changed = changed; }

    public boolean enabled() { return enabled; }
    public void setEnabled(boolean value) {
        if (enabled == value) return;
        enabled = value;
        changed.run();
    }
    public AiClient client() { return client; }
    public void setClient(AiClient value) {
        if (client == value) return;
        client = Objects.requireNonNull(value);
        changed.run();
    }
    public boolean shows(AiState state) {
        return state != AiState.IDLE && (hidden & (1 << state.ordinal())) == 0;
    }
    public void setShown(AiState state, boolean value) {
        if (state == AiState.IDLE || shows(state) == value) return;
        int bit = 1 << state.ordinal();
        hidden = value ? hidden & ~bit : hidden | bit;
        changed.run();
    }

    public AiState visible(AiState state) {
        return enabled && shows(state) ? state : AiState.IDLE;
    }
}
