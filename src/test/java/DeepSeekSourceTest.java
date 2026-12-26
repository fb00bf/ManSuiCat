package com.group_finity.mascot.ai;

import io.airlift.compress.zstd.ZstdOutputStream;
import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import static java.nio.charset.StandardCharsets.UTF_8;

/** Isolated v4 Harness fixtures. No local accounts, sessions or network. */
public final class DeepSeekSourceTest {
    private static final long NOW = System.currentTimeMillis();
    private static final Clock CLOCK = Clock.fixed(Instant.ofEpochMilli(NOW), ZoneOffset.UTC);

    private static String row(long time, String type, String fields) {
        return "{\"time\":" + time + ",\"type\":\"" + type + "\",\"data\":{" + fields + "}}\n";
    }

    private static String turn(String kind) {
        return row(NOW, "turn/end", "\"reason\":{\"kind\":\"" + kind + "\"}");
    }

    private static byte[] frame(String rows) throws IOException {
        var bytes = new ByteArrayOutputStream();
        try (var stream = new ZstdOutputStream(bytes)) {
            stream.write(rows.getBytes(UTF_8));
        }
        return bytes.toByteArray();
    }

    private static void append(Path path, String rows) throws IOException {
        Files.write(path, frame(rows), StandardOpenOption.APPEND);
    }

    private static Path session(Path root, String id, int depth) throws IOException {
        Path dir = Files.createDirectories(root.resolve("project").resolve("session-" + id));
        return Files.write(dir.resolve("session.v4.jsonl.zstd"),
                frame("{\"type\":\"session\",\"version\":4,\"delegationDepth\":" + depth + "}\n"));
    }

    private static void expect(DeepSeekSource source, AiState state, long completed) throws IOException {
        AiSample sample = source.poll();
        if (!sample.equals(new AiSample(state, completed))) {
            throw new AssertionError("Expected " + state + " / " + completed + ", found " + sample);
        }
    }

    private static void lifecycle(Path root) throws IOException {
        Path first = session(root, "first", 0);
        Path second = session(root, "second", 0);
        Path child = session(root, "child", 1);
        String start = row(NOW, "turn/start", "\"turn\":1");
        String question = row(NOW, "tool/call", "\"callId\":\"x\",\"name\":\"ask_user_question\"");
        append(child, start + question + turn("completed") + start);
        var source = new DeepSeekSource(root, CLOCK);
        expect(source, AiState.IDLE, 0);
        append(first, start + row(NOW, "assistant/message",
                "\"message\":{\"content\":[{\"type\":\"tool/call\",\"name\":\"ask_user_question\"}]}"));
        append(second, start);
        expect(source, AiState.WORKING, 0);
        append(first, question);
        expect(source, AiState.ASKING, 0);
        append(second, row(NOW - 50, "turn/end", "\"reason\":{\"kind\":\"completed\"}"));
        expect(source, AiState.ASKING, NOW - 50);
        append(first, row(NOW, "tool/result", "\"message\":{\"toolCallId\":\"y\"}"));
        expect(source, AiState.ASKING, NOW - 50);
        append(first, row(NOW, "tool/result", "\"message\":{\"toolCallId\":\"x\"}"));
        expect(source, AiState.WORKING, NOW - 50);
        append(first, row(NOW, "approval/asked", "\"id\":\"a\"")
                + row(NOW, "approval/asked", "\"id\":\"b\"")
                + row(NOW, "approval/decided", "\"id\":\"a\""));
        expect(source, AiState.ASKING, NOW - 50);
        append(first, row(NOW, "approval/decided", "\"id\":\"b\""));
        expect(source, AiState.WORKING, NOW - 50);
        append(first, turn("error") + start + question + turn("interrupted"));
        expect(source, AiState.IDLE, NOW - 50);
        append(first, start);
        byte[] end = frame(turn("completed"));
        Files.write(first, Arrays.copyOf(end, end.length - 1), StandardOpenOption.APPEND);
        expect(source, AiState.WORKING, NOW - 50);
        Files.write(first, new byte[]{end[end.length - 1]}, StandardOpenOption.APPEND);
        expect(source, AiState.IDLE, NOW);
        expect(source, AiState.IDLE, NOW);
        Files.write(first, frame(start));
        expect(source, AiState.WORKING, NOW - 50);
        Files.delete(first);
        expect(source, AiState.IDLE, NOW - 50);
    }

    private static void bounds(Path root) throws IOException {
        Path first = session(root, "first", 0);
        byte[] padding = new byte[600_000];
        Arrays.fill(padding, (byte) 1);
        Files.write(first, padding, StandardOpenOption.APPEND);
        append(first, row(NOW - 16 * 60_000L, "step/start", ""));
        var source = new DeepSeekSource(root, CLOCK);
        expect(source, AiState.IDLE, 0);
        append(first, row(NOW, "step/start", ""));
        expect(source, AiState.WORKING, 0);
        append(first, "not json\n");
        append(first, row(NOW, "user/message", "\"content\":\"" + "x".repeat(2_200_000) + "\""));
        append(first, turn("completed"));
        expect(source, AiState.IDLE, NOW);
        append(first, row(NOW - 13 * 60 * 60_000L, "tool/call", "\"name\":\"ask_user_question\""));
        expect(source, AiState.IDLE, NOW);
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("mansui-harness-");
        try {
            expect(new DeepSeekSource(root.resolve("missing"), CLOCK), AiState.IDLE, 0);
            lifecycle(root.resolve("lifecycle"));
            bounds(root.resolve("bounds"));
            System.out.println("DeepSeek Harness status tests passed");
        } finally {
            try (var files = Files.walk(root)) {
                for (Path path : files.sorted(Comparator.reverseOrder()).toList()) Files.delete(path);
            }
        }
    }
}
