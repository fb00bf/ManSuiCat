package com.group_finity.mascot.ai;

import java.util.Objects;

/** One per live pet, including newborns. Updated by the menu, read by the motion thread. */
public final class AiSettings {
    private volatile boolean enabled;
    private volatile AiClient client = AiClient.CODEX;
    private volatile int hidden;

    public boolean enabled() { return enabled; }
    public void setEnabled(boolean value) { enabled = value; }
    public AiClient client() { return client; }
    public void setClient(AiClient value) { client = Objects.requireNonNull(value); }
    public boolean shows(AiState state) {
        return state != AiState.IDLE && (hidden & (1 << state.ordinal())) == 0;
    }
    public void setShown(AiState state, boolean value) {
        int bit = 1 << state.ordinal();
        hidden = value ? hidden & ~bit : hidden | bit;
    }

    public AiState visible(AiState state) {
        return enabled && shows(state) ? state : AiState.IDLE;
    }
}
