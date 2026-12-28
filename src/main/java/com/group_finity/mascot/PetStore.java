package com.group_finity.mascot;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.StreamReadFeature;
import com.group_finity.mascot.ai.AiClient;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/** An ordered list keeps copies of the same character independent. */
final class PetStore {
    record Entry(String character, boolean glass, int normalOpacity, int glassOpacity, boolean follow,
                 boolean aiEnabled, AiClient client, boolean working, boolean asking, boolean unread,
                 String display, double x) {}

    private record Snapshot(List<Entry> pets, byte[] bytes) {}
    private static final Snapshot EMPTY = new Snapshot(List.of(), new byte[0]);
    private static final int VERSION = 1, MAX_BYTES = 64 * 1024;
    private static final JsonFactory JSON = JsonFactory.builder()
            .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION).build();
    private final Path file, backup;

    PetStore(Path directory) {
        file = directory.resolve("pets.json");
        backup = directory.resolve("pets.json.bak");
    }

    synchronized List<Entry> load() {
        var current = read(file);
        return current.pets.isEmpty() ? read(backup).pets : current.pets;
    }

    private static Snapshot read(Path path) {
        if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) return EMPTY;
        try (var input = Files.newInputStream(path, LinkOption.NOFOLLOW_LINKS)) {
            byte[] bytes = input.readNBytes(MAX_BYTES + 1);
            if (bytes.length > MAX_BYTES) return EMPTY;
            try (var p = JSON.createParser(bytes)) {
                if (p.nextToken() != JsonToken.START_OBJECT) return EMPTY;
                boolean supported = false;
                var pets = new ArrayList<Entry>();
                while (p.nextToken() == JsonToken.FIELD_NAME) {
                    String name = p.currentName();
                    var token = p.nextToken();
                    if ("version".equals(name) && token == JsonToken.VALUE_NUMBER_INT) {
                        supported = p.getIntValue() == VERSION;
                    } else if ("pets".equals(name) && token == JsonToken.START_ARRAY) {
                        while (p.nextToken() != JsonToken.END_ARRAY) {
                            if (p.currentToken() == JsonToken.START_OBJECT && pets.size() < Manager.MAX_PETS) {
                                var entry = entry(p);
                                if (entry != null) pets.add(entry);
                            } else p.skipChildren();
                        }
                    } else p.skipChildren();
                }
                if (!supported || pets.isEmpty() || p.nextToken() != null) return EMPTY;
                return new Snapshot(List.copyOf(pets), bytes);
            }
        } catch (IOException unavailable) {
            return EMPTY;
        }
    }

    private static Entry entry(JsonParser p) throws IOException {
        String character = "", display = "";
        boolean glass = false, follow = false, aiEnabled = false;
        boolean working = true, asking = true, unread = true;
        int normalOpacity = 100, glassOpacity = 80;
        AiClient client = AiClient.CODEX;
        double x = .5;
        while (p.nextToken() == JsonToken.FIELD_NAME) {
            String name = p.currentName();
            var token = p.nextToken();
            if (token == JsonToken.VALUE_STRING) {
                String value = p.getText();
                switch (name) {
                    case "character" -> character = value;
                    case "display" -> display = value;
                    case "client" -> {
                        for (var option : AiClient.values()) if (option.name().equals(value)) client = option;
                    }
                }
            } else if (token.isBoolean()) {
                boolean value = p.getBooleanValue();
                switch (name) {
                    case "glass" -> glass = value;
                    case "follow" -> follow = value;
                    case "aiEnabled" -> aiEnabled = value;
                    case "working" -> working = value;
                    case "asking" -> asking = value;
                    case "unread" -> unread = value;
                }
            } else if (token.isNumeric()) {
                double value = p.getDoubleValue();
                if ("x".equals(name) && value >= 0 && value <= 1) x = value;
                if (token == JsonToken.VALUE_NUMBER_INT && value >= 10 && value <= 100) {
                    if ("normalOpacity".equals(name)) normalOpacity = (int) value;
                    if ("glassOpacity".equals(name)) glassOpacity = (int) value;
                }
            } else p.skipChildren();
        }
        // The running app checks availability against its current character catalog.
        if (!character.matches("[a-z0-9-]+") || character.equals("common")) return null;
        return new Entry(character, glass, normalOpacity, glassOpacity, follow, aiEnabled, client,
                working, asking, unread, display, x);
    }

    synchronized void save(List<Entry> pets) throws IOException {
        if (pets.isEmpty()) return;
        pets = pets.subList(0, Math.min(Manager.MAX_PETS, pets.size()));
        var previous = read(file);
        // A damaged primary or a repeated exit save must not displace a usable backup.
        if (previous.pets.equals(pets)) return;
        var bytes = new ByteArrayOutputStream();
        try (var out = JSON.createGenerator(bytes)) {
            out.writeStartObject();
            out.writeNumberField("version", VERSION);
            out.writeArrayFieldStart("pets");
            for (var pet : pets) {
                out.writeStartObject();
                out.writeStringField("character", pet.character);
                out.writeBooleanField("glass", pet.glass);
                out.writeNumberField("normalOpacity", pet.normalOpacity);
                out.writeNumberField("glassOpacity", pet.glassOpacity);
                out.writeBooleanField("follow", pet.follow);
                out.writeBooleanField("aiEnabled", pet.aiEnabled);
                out.writeStringField("client", pet.client.name());
                out.writeBooleanField("working", pet.working);
                out.writeBooleanField("asking", pet.asking);
                out.writeBooleanField("unread", pet.unread);
                out.writeStringField("display", pet.display);
                out.writeNumberField("x", pet.x);
                out.writeEndObject();
            }
            out.writeEndArray();
            out.writeEndObject();
        }
        if (bytes.size() > MAX_BYTES) throw new IOException("Desktop pet snapshot too large");
        Files.createDirectories(file.getParent());
        if (!previous.pets.isEmpty()) replace(backup, previous.bytes);
        replace(file, bytes.toByteArray());
    }

    private static void replace(Path path, byte[] bytes) throws IOException {
        Path temp = Files.createTempFile(path.getParent(), "pets-", ".tmp");
        try {
            Files.write(temp, bytes);
            try {
                Files.move(temp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException unsupported) {
                Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
