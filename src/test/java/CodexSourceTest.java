package com.group_finity.mascot.ai;

import java.io.IOException;
import java.nio.file.*;
import java.time.*;
import java.util.Comparator;

/** Synthetic rollout fixtures only. Does not use the installed Codex account. */
public final class CodexSourceTest {
    private static final long NOW = System.currentTimeMillis();
    private static final Clock CLOCK = Clock.fixed(Instant.ofEpochMilli(NOW), ZoneOffset.UTC);

    private static String row(long time, String type, String fields) {
        return "{\"timestamp\":\"" + Instant.ofEpochMilli(time) + "\",\"type\":\"" + type
                + "\",\"payload\":{" + fields + "}}\n";
    }

    private static String event(long time, String type) {
        return row(time, "event_msg", "\"type\":\"" + type + "\"");
    }

    private static String response(String fields) {
        return row(NOW, "response_item", fields);
    }

    private static void append(Path path, String lines) throws IOException {
        Files.writeString(path, lines, StandardOpenOption.APPEND);
    }

    private static void expect(CodexSource source, AiState state, long completed) throws IOException {
        AiSample actual = source.poll();
        if (actual.state() != state || actual.completedAt() != completed) {
            throw new AssertionError("Expected " + state + " / " + completed + ", found " + actual);
        }
    }

    private static void lifecycle(Path dir) throws IOException {
        String meta = row(NOW, "session_meta", "\"source\":\"vscode\"");
        String start = event(NOW, "task_started");
        // Newer subagents can contain the parent's session_meta and full history.
        Files.writeString(dir.resolve("rollout-child.jsonl"),
                row(NOW, "session_meta", "\"source\":{\"subagent\":{\"thread_spawn\":{}}}")
                + meta + start + event(NOW, "task_complete") + start);
        Path first = Files.writeString(dir.resolve("rollout-first.jsonl"), meta + start);
        Path second = Files.writeString(dir.resolve("rollout-second.jsonl"), meta + start);
        CodexSource source = new CodexSource(dir, CLOCK);
        expect(source, AiState.WORKING, 0);
        append(first, response("\"type\":\"function_call\",\"name\":\"request_user_input_async\",\"call_id\":\"a\"")
                + response("\"type\":\"function_call_output\",\"call_id\":\"a\""));
        expect(source, AiState.ASKING, 0);
        append(second, event(NOW - 400, "task_complete"));
        expect(source, AiState.ASKING, NOW - 400);
        append(first, row(NOW, "event_msg", "\"type\":\"item_completed\",\"item\":{\"type\":\"UserMessage\"}"));
        expect(source, AiState.WORKING, NOW - 400);
        append(first, response("\"type\":\"message\",\"role\":\"assistant\",\"content\":["
                + "{\"name\":\"request_user_input_async\",\"type\":\"function_call\"}]"));
        expect(source, AiState.WORKING, NOW - 400);
        append(first, response("\"name\":\"request_user_input\",\"type\":\"function_call\",\"call_id\":\"b\"")
                + response("\"type\":\"function_call_output\",\"call_id\":\"a\""));
        expect(source, AiState.ASKING, NOW - 400);
        append(first, response("\"type\":\"function_call_output\",\"call_id\":\"b\""));
        expect(source, AiState.WORKING, NOW - 400);
        append(first, row(NOW, "event_msg", "\"type\":\"exec_approval_request\",\"call_id\":\"c\""));
        expect(source, AiState.ASKING, NOW - 400);
        append(first, event(NOW, "turn_aborted"));
        expect(source, AiState.IDLE, NOW - 400);
        append(first, start + row(NOW, "event_msg", "\"type\":\"task_complete\",\"error\":{\"message\":\"failed\"}"));
        expect(source, AiState.IDLE, NOW - 400);
        append(first, "not-json\n" + start);
        String end = event(NOW, "task_complete");
        append(first, end.substring(0, end.length() - 3));
        expect(source, AiState.WORKING, NOW - 400);
        append(first, end.substring(end.length() - 3));
        expect(source, AiState.IDLE, NOW);
        expect(source, AiState.IDLE, NOW);
        Files.writeString(first, meta + start);
        expect(source, AiState.WORKING, NOW - 400);
        Files.delete(first);
        expect(source, AiState.IDLE, NOW - 400);
    }

    private static void staleAndLarge(Path dir) throws IOException {
        Path date = Files.createDirectories(dir.resolve("2023/11/23"));
        String meta = row(NOW, "session_meta", "\"source\":\"exec\"");
        long then = NOW - Duration.ofMinutes(30).toMillis();
        Path file = Files.writeString(date.resolve("rollout-long.jsonl"), meta + event(then, "task_started"));
        CodexSource source = new CodexSource(dir, CLOCK);
        expect(source, AiState.IDLE, 0);
        append(file, event(then, "request_user_input"));
        expect(source, AiState.ASKING, 0);
        append(file, event(NOW - Duration.ofDays(2).toMillis(), "request_user_input"));
        expect(source, AiState.IDLE, 0);
        append(file, event(NOW, "task_started") + response("\"type\":\"function_call_output\",\"output\":\""
                + "x".repeat(3 * 1024 * 1024) + "\"") + event(NOW, "token_count"));
        expect(new CodexSource(dir, CLOCK), AiState.WORKING, 0);
        expect(source, AiState.WORKING, 0);
        append(file, event(NOW, "task_complete"));
        expect(source, AiState.IDLE, NOW);
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("codex-source-");
        try {
            expect(new CodexSource(root.resolve("missing"), CLOCK), AiState.IDLE, 0);
            lifecycle(Files.createDirectory(root.resolve("sessions")));
            staleAndLarge(Files.createDirectory(root.resolve("archived")));
        } finally {
            try (var files = Files.walk(root)) {
                for (Path file : files.sorted(Comparator.reverseOrder()).toList()) Files.delete(file);
            }
        }
        System.out.println("Codex source passed");
    }
}
