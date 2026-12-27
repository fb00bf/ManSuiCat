package com.group_finity.mascot.ai;

import com.fasterxml.jackson.core.*;
import io.airlift.compress.zstd.ZstdDecompressor;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Clock;
import java.util.*;

/**
 * Harness writes independent Zstandard frames to its v4 session log. Its slower
 * projection cache omits untimed questions and the outcome of a completed turn.
 * Only keep lifecycle metadata, never prompts, arguments or response content.
 */
public final class DeepSeekSource implements AiSource {
    private static final long WORK_TIMEOUT = 15 * 60_000L;
    private static final long QUESTION_TIMEOUT = 12 * 60 * 60_000L;
    private static final int MAX_SESSIONS = 24;
    private static final int MAGIC = 0x28b52ffd;
    private static final JsonFactory JSON = new JsonFactory();
    private final Path sessions;
    private final Clock clock;
    private final Map<Path, Session> files = new HashMap<>();
    private final ByteBuffer input = ByteBuffer.allocate(512 * 1024);
    private final byte[] output = new byte[2 * 1024 * 1024];
    private final ZstdDecompressor decompressor = new ZstdDecompressor();
    private long nextScan;

    public DeepSeekSource() {
        this(home().resolve("sessions"), Clock.systemUTC());
    }

    private static Path home() {
        String home = System.getenv("DSH_HOME");
        return home == null || home.isBlank() ? Path.of(System.getProperty("user.home"), ".dsh") : Path.of(home);
    }

    DeepSeekSource(Path sessions, Clock clock) {
        this.sessions = sessions;
        this.clock = clock;
    }

    private void scan(long now) throws IOException {
        if (now < nextScan) return;
        record Found(Path path, long modified) {}
        var recent = new PriorityQueue<>(Comparator.comparingLong(Found::modified));
        if (Files.isDirectory(sessions)) {
            Files.walkFileTree(sessions, Set.of(), 3, new SimpleFileVisitor<>() {
                @Override public FileVisitResult visitFile(Path path, BasicFileAttributes attrs) {
                    if (Thread.currentThread().isInterrupted()) return FileVisitResult.TERMINATE;
                    if (attrs.isRegularFile() && path.endsWith("session.v4.jsonl.zstd")
                            && attrs.lastModifiedTime().toMillis() >= now - QUESTION_TIMEOUT) {
                        recent.add(new Found(path, attrs.lastModifiedTime().toMillis()));
                        if (recent.size() > MAX_SESSIONS) recent.remove();
                    }
                    return FileVisitResult.CONTINUE;
                }

                @Override public FileVisitResult visitFileFailed(Path path, IOException unavailable) {
                    return FileVisitResult.CONTINUE;
                }
            });
        }
        var selected = new HashSet<Path>();
        for (Found found : recent) {
            selected.add(found.path());
            files.computeIfAbsent(found.path(), ignored -> new Session());
        }
        files.keySet().retainAll(selected);
        nextScan = now + 2000;
    }

    @Override public AiSample poll() throws IOException {
        long now = clock.millis();
        scan(now);
        AiState state = AiState.IDLE;
        long completed = 0;
        for (var it = files.entrySet().iterator(); it.hasNext();) {
            if (Thread.currentThread().isInterrupted()) break;
            var entry = it.next();
            Session session = entry.getValue();
            try {
                session.update(entry.getKey());
            } catch (IOException unavailable) {
                it.remove();
                continue;
            }
            completed = Math.max(completed, session.completed);
            AiState current = session.state(now);
            if (current == AiState.ASKING || state == AiState.IDLE) state = current;
        }
        return new AiSample(state, completed);
    }

    private final class Session {
        private BasicFileAttributes previous;
        private long offset, activity, completed;
        private boolean running, child, inherited, truncated;
        private final Set<String> questions = new HashSet<>(), approvals = new HashSet<>();

        AiState state(long now) {
            if (!running) return AiState.IDLE;
            if (!questions.isEmpty() || !approvals.isEmpty()) {
                return now - activity <= QUESTION_TIMEOUT ? AiState.ASKING : AiState.IDLE;
            }
            return now - activity <= WORK_TIMEOUT ? AiState.WORKING : AiState.IDLE;
        }

        void update(Path path) throws IOException {
            var attrs = Files.readAttributes(path, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
            if (!attrs.isRegularFile()) throw new IOException("Not a session file");
            boolean fresh = previous == null || !Objects.equals(previous.fileKey(), attrs.fileKey())
                    || attrs.size() < previous.size()
                    || (attrs.size() == previous.size() && !attrs.lastModifiedTime().equals(previous.lastModifiedTime()));
            if (!fresh && (child || previous.size() == attrs.size())) return;
            try (var channel = FileChannel.open(path, StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS)) {
                if (fresh) {
                    offset = activity = completed = 0;
                    running = child = inherited = truncated = false;
                    questions.clear();
                    approvals.clear();
                    // The first frame identifies delegated agents, even in a large file.
                    if (attrs.size() > input.capacity()) read(channel, 0, 8192, true);
                }
                previous = attrs;
                if (child) return;
                long start = Math.max(offset, attrs.size() - input.capacity());
                if (start > offset) truncated = true;
                read(channel, start, (int) (attrs.size() - start), false);
            }
        }

        private void read(FileChannel channel, long start, int size, boolean headerOnly) throws IOException {
            channel.position(start);
            input.clear().limit(size);
            try {
                while (input.hasRemaining() && channel.read(input) > 0) { /* bounded snapshot */ }
                input.flip();
                int begin = 0;
                while (begin <= input.limit() - 4 && !child && !Thread.currentThread().isInterrupted()) {
                    if (input.getInt(begin) != MAGIC) { begin++; continue; }
                    int end = begin + 4;
                    while (end <= input.limit() - 4 && input.getInt(end) != MAGIC) end++;
                    if (end > input.limit() - 4) end = input.limit();
                    try {
                        int length = decompressor.decompress(input.array(), begin, end - begin,
                                output, 0, output.length);
                        parse(length);
                        offset = start + end;
                    } catch (IOException | RuntimeException invalidFrame) {
                        // A concurrent append may leave the final frame incomplete.
                        // Keep its offset for the next change. Ignore corrupt/oversized
                        // interior frames without logging any decompressed payload.
                        offset = start + (end == input.limit() ? begin : end);
                    }
                    if (headerOnly) break;
                    begin = end;
                }
            } finally {
                Arrays.fill(input.array(), 0, size, (byte) 0);
                Arrays.fill(output, (byte) 0);
            }
        }

        private void parse(int length) throws IOException {
            try (JsonParser parser = JSON.createParser(output, 0, length)) {
                while (!child && parser.nextToken() == JsonToken.START_OBJECT) {
                    var event = new Event();
                    event.read(parser);
                    accept(event);
                }
            }
        }

        private void accept(Event e) {
            if (e.type.equals("session")) {
                child = e.child;
                inherited = e.seeded;
                return;
            }
            if (e.type.equals("session/end-seed")) inherited = false;
            if (inherited || e.time <= 0) return;
            switch (e.type) {
                case "turn/start", "turn/end" -> {
                    truncated = false;
                    running = e.type.equals("turn/start");
                    questions.clear();
                    approvals.clear();
                    if (!running && e.reason.equals("completed")) completed = Math.max(completed, e.time);
                }
                case "step/start", "step/end", "tool/call" -> {
                    // A trailing step cannot reopen a finished turn. A bounded tail,
                    // however, can start midway through a turn whose header we missed.
                    if (e.type.equals("step/end") && !running && !truncated) return;
                    running = true;
                    if (e.type.equals("tool/call") && e.name.equals("ask_user_question")) questions.add(e.call);
                }
                case "tool/result" -> questions.remove(e.call);
                case "approval/asked" -> { running = true; approvals.add(e.id); }
                case "approval/decided" -> approvals.remove(e.id);
                default -> { return; }
            }
            activity = e.time;
        }
    }

    private static final class Event {
        private String type = "", name = "", call = "", id = "", reason = "";
        private long time;
        private boolean child, seeded;

        void read(JsonParser p) throws IOException {
            while (p.nextToken() == JsonToken.FIELD_NAME) {
                String key = p.currentName();
                JsonToken token = p.nextToken();
                switch (key) {
                    case "type" -> type = p.getValueAsString("");
                    case "time" -> time = p.getValueAsLong();
                    case "delegationDepth" -> child = p.getValueAsInt() > 0;
                    case "isSeeded" -> seeded = p.getValueAsBoolean();
                    case "data" -> { if (token == JsonToken.START_OBJECT) data(p); }
                }
                p.skipChildren();
            }
        }

        private void data(JsonParser p) throws IOException {
            String messageCall = "";
            while (p.nextToken() == JsonToken.FIELD_NAME) {
                String key = p.currentName();
                JsonToken token = p.nextToken();
                switch (key) {
                    case "name" -> name = p.getValueAsString("");
                    case "callId" -> call = p.getValueAsString("");
                    case "id" -> id = p.getValueAsString("");
                    case "message" -> {
                        if (token == JsonToken.START_OBJECT) messageCall = field(p, "toolCallId");
                    }
                    case "reason" -> {
                        if (token == JsonToken.START_OBJECT) reason = field(p, "kind");
                    }
                }
                p.skipChildren();
            }
            if (call.isEmpty()) call = messageCall;
        }

        private String field(JsonParser p, String wanted) throws IOException {
            String value = "";
            while (p.nextToken() == JsonToken.FIELD_NAME) {
                String key = p.currentName();
                p.nextToken();
                if (wanted.equals(key)) value = p.getValueAsString("");
                p.skipChildren();
            }
            return value;
        }
    }
}
