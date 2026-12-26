package com.group_finity.mascot.ai;

/** Current activity plus the most recent successful completion (epoch ms, or zero). */
public record AiSample(AiState state, long completedAt) {}
