package com.group_finity.mascot.ai;

import com.fasterxml.jackson.core.*;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Clock;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.*;

/** Incremental, read-only local Codex Desktop / CLI rollout observer. */
public final class CodexSource implements AiSource {
    private static final long WORK_TIMEOUT = 15 * 60_000L;
    private static final long QUESTION_TIMEOUT = 24 * 60 * 60_000L;
    private static final JsonFactory JSON = new JsonFactory();
    private final Map<Path, Rollout> files = new HashMap<>();
    private final Path sessions;
    private final Clock clock;
    private final byte[] buffer = new byte[2 * 1024 * 1024];
    private long nextScan;

    public CodexSource() {
        this(home().resolve("sessions"), Clock.systemUTC());
    }

    private static Path home() {
        String home = System.getenv("CODEX_HOME");
        return home == null || home.isBlank() ? Path.of(System.getProperty("user.home"), ".codex") : Path.of(home);
    }

    CodexSource(Path sessions, Clock clock) {
        this.sessions = sessions;
        this.clock = clock;
    }

    @Override public AiSample poll() throws IOException {
        long now = clock.millis();
        // Resumed conversations keep their original date directory. Check recent
        // files between scans, including conversations started before midnight.
        if (now >= nextScan) {
            if (Files.isDirectory(sessions)) {
                try (var paths = Files.find(sessions, 4, (path, attrs) -> {
                    String name = path.getFileName().toString();
                    return attrs.isRegularFile() && name.startsWith("rollout-") && name.endsWith(".jsonl")
                            && attrs.lastModifiedTime().toMillis() >= now - QUESTION_TIMEOUT;
                })) {
                    paths.forEach(path -> files.computeIfAbsent(path, ignored -> new Rollout()));
                }
            }
            nextScan = now + 2000;
        }
        AiState state = AiState.IDLE;
        long completed = 0;
        for (var it = files.entrySet().iterator(); it.hasNext();) {
            if (Thread.currentThread().isInterrupted()) break;
            var entry = it.next();
            Path path = entry.getKey();
            Rollout rollout = entry.getValue();
            try {
                var attrs = Files.readAttributes(path, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
                if (!attrs.isRegularFile() || attrs.lastModifiedTime().toMillis() < now - QUESTION_TIMEOUT) {
                    it.remove();
                    continue;
                }
                rollout.update(path, attrs, buffer);
            } catch (IOException e) {
                // A single inaccessible, rotated or archived conversation must not mask other tasks.
                it.remove();
                continue;
            }
            completed = Math.max(completed, rollout.completed);
            AiState current = rollout.state(now);
            if (current == AiState.ASKING || state == AiState.IDLE) state = current;
        }
        return new AiSample(state, completed);
    }

    private static final class Rollout {
        private BasicFileAttributes previous;
        private long offset, lastActivity, completed;
        private boolean child, running, asyncQuestion, truncated;
        private final Set<String> prompts = new HashSet<>();

        AiState state(long now) {
            if (!running) return AiState.IDLE;
            if (asyncQuestion || !prompts.isEmpty()) {
                return now - lastActivity <= QUESTION_TIMEOUT ? AiState.ASKING : AiState.IDLE;
            }
            return now - lastActivity <= WORK_TIMEOUT ? AiState.WORKING : AiState.IDLE;
        }

        void update(Path path, BasicFileAttributes attrs, byte[] buffer) throws IOException {
            boolean fresh = previous == null || !Objects.equals(previous.fileKey(), attrs.fileKey())
                    || attrs.size() < previous.size()
                    || (attrs.size() == previous.size() && !attrs.lastModifiedTime().equals(previous.lastModifiedTime()));
            if (!fresh && (child || attrs.size() == previous.size())) return;
            try (FileChannel channel = FileChannel.open(path, StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS)) {
                if (fresh) {
                    offset = lastActivity = completed = 0;
                    truncated = running = asyncQuestion = false;
                    prompts.clear();
                    // A forked subagent embeds a copy of the parent's events and
                    // metadata. Only the first header identifies this file.
                    int size = channel.read(ByteBuffer.wrap(buffer, 0, 32 * 1024));
                    if (size <= 0) return;
                    try {
                        child = isChild(buffer, size);
                    } finally {
                        Arrays.fill(buffer, 0, size, (byte) 0);
                    }
                }
                previous = attrs;
                if (child) return;
                long start = Math.max(offset, attrs.size() - buffer.length);
                boolean cut = start > offset;
                if (cut) {
                    // A complete turn, including its reply or cancellation, may
                    // have fallen outside our read window. Never resurrect it.
                    running = false;
                    answered();
                    truncated = true;
                }
                channel.position(start);
                var bytes = ByteBuffer.wrap(buffer, 0, (int) (attrs.size() - start));
                try {
                    while (bytes.hasRemaining() && channel.read(bytes) > 0) { /* bounded by snapshot */ }
                    int begin = 0;
                    for (int i = 0; i < bytes.position(); i++) {
                        if (buffer[i] != '\n') continue;
                        if (!cut && i > begin) {
                            try (JsonParser parser = JSON.createParser(buffer, begin, i - begin)) {
                                Event event = new Event();
                                if (event.read(parser)) accept(event);
                            } catch (IOException | DateTimeParseException badEvent) {
                                // Skip one corrupt row without logging a payload or losing the next event.
                            }
                        }
                        cut = false;
                        begin = i + 1;
                    }
                    offset = start + begin; // retry the last, possibly half-written, row
                } finally {
                    Arrays.fill(buffer, 0, bytes.position(), (byte) 0);
                }
            }
        }

        private static boolean isChild(byte[] bytes, int length) throws IOException {
            try (JsonParser p = JSON.createParser(bytes, 0, length)) {
                if (p.nextToken() != JsonToken.START_OBJECT) return false;
                while (p.nextToken() == JsonToken.FIELD_NAME) {
                    String field = p.currentName();
                    if (p.nextToken() == JsonToken.START_OBJECT && "payload".equals(field)) {
                        while (p.nextToken() == JsonToken.FIELD_NAME) {
                            String key = p.currentName();
                            JsonToken token = p.nextToken();
                            if ("source".equals(key)) {
                                if (token == JsonToken.VALUE_STRING) return "subagent".equals(p.getText());
                                if (token == JsonToken.START_OBJECT) return "subagent".equals(p.nextFieldName());
                            }
                            if ("type".equals(key)) return false;
                            p.skipChildren();
                        }
                        return false;
                    }
                    p.skipChildren();
                }
                return false;
            }
        }

        private void accept(Event event) {
            if (event.time <= 0) return;
            lastActivity = event.time;
            if (truncated && (event.kind.equals("response_item") || event.type.equals("token_count"))) {
                // The turn boundary can precede the bounded tail in a long-running session.
                running = true;
            }
            if (event.kind.equals("event_msg")) {
                switch (event.type) {
                    case "task_started", "turn_started", "task_complete", "turn_complete", "turn_aborted",
                            "turn_failed", "task_aborted" -> {
                        truncated = asyncQuestion = false;
                        prompts.clear();
                        running = event.type.endsWith("_started");
                        if (!event.failed && event.type.endsWith("_complete")) {
                            completed = Math.max(completed, event.time);
                        }
                    }
                    case "request_user_input", "exec_approval_request", "apply_patch_approval_request",
                            "request_permissions", "elicitation_request" -> ask(event.call);
                    case "user_message", "user_input_response", "approval_response" -> answered();
                    case "item_completed" -> {
                        if (event.item.equals("UserMessage")) answered();
                    }
                }
            } else if (event.kind.equals("response_item")) {
                switch (event.type) {
                    case "function_call", "custom_tool_call" -> {
                        if (event.name.equals("request_user_input_async")) {
                            // Its immediate function result only acknowledges delivery.
                            running = asyncQuestion = true;
                        } else if (event.name.equals("request_user_input")
                                || event.name.equals("mcp__message_user__request_user_input")) {
                            ask(event.call);
                        }
                    }
                    case "function_call_output", "custom_tool_call_output" -> prompts.remove(event.call);
                    case "message" -> {
                        if (event.role.equals("user")) answered();
                    }
                }
            }
        }

        private void ask(String call) {
            running = true;
            prompts.add(call);
        }

        private void answered() {
            prompts.clear();
            asyncQuestion = false;
        }
    }

    /** Select only lifecycle fields at their actual JSON depth. Text, arguments,
     * tool results, credentials and image strings are never decoded as events. */
    private static final class Event {
        long time;
        String kind = "", type = "", item = "", role = "", name = "", call = "";
        boolean failed;

        boolean read(JsonParser p) throws IOException {
            if (p.nextToken() != JsonToken.START_OBJECT) return false;
            while (p.nextToken() == JsonToken.FIELD_NAME) {
                String key = p.currentName();
                JsonToken token = p.nextToken();
                if (key.equals("payload") && token == JsonToken.START_OBJECT) payload(p);
                else if (token == JsonToken.VALUE_STRING && key.equals("timestamp")) time = Instant.parse(p.getText()).toEpochMilli();
                else if (token == JsonToken.VALUE_STRING && key.equals("type")) kind = p.getText();
                else p.skipChildren();
            }
            return kind.equals("event_msg") || kind.equals("response_item");
        }

        private void payload(JsonParser p) throws IOException {
            while (p.nextToken() == JsonToken.FIELD_NAME) {
                String key = p.currentName();
                JsonToken token = p.nextToken();
                if ("item".equals(key) && token == JsonToken.START_OBJECT) {
                    while (p.nextToken() == JsonToken.FIELD_NAME) {
                        String field = p.currentName();
                        if (p.nextToken() == JsonToken.VALUE_STRING && "type".equals(field)) item = p.getText();
                        else p.skipChildren();
                    }
                } else if ("error".equals(key) && token != JsonToken.VALUE_NULL) {
                    failed = true;
                    p.skipChildren();
                } else if (token == JsonToken.VALUE_STRING) {
                    switch (key) {
                        case "type" -> type = p.getText();
                        case "name" -> name = p.getText();
                        case "role" -> role = p.getText();
                        case "call_id" -> call = p.getText();
                    }
                } else p.skipChildren();
            }
        }
    }
}
