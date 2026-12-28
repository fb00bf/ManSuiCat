package com.group_finity.mascot;

import com.group_finity.mascot.PetStore.Entry;
import com.group_finity.mascot.ai.AiClient;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class PetStoreTest {
    private static final Entry FIRST = new Entry("mansui", false, 100, 80, false,
            false, AiClient.CODEX, true, true, true, "", .5);
    private static final Entry COPY = new Entry("mansui", true, 50, 65, true,
            true, AiClient.DEEPSEEK, false, true, false, "显示器 \"左\" \\ 2", .145);
    private static final Entry LIN = new Entry("lin-pianpian", false, 10, 100, true,
            false, AiClient.DEEPSEEK, true, false, false, "Display 1", 1);

    private static void check(boolean value, String detail) {
        if (!value) throw new AssertionError(detail);
    }

    private static void saves(Path dir) throws IOException {
        var store = new PetStore(dir);
        check(store.load().isEmpty() && !Files.exists(dir), "A load should not write any files");
        var original = List.of(FIRST, COPY, LIN);
        store.save(original);
        var primary = dir.resolve("pets.json");
        var backup = dir.resolve("pets.json.bak");
        String saved = Files.readString(primary);
        check(saved.contains("显示器") && !saved.contains("null"), "UTF-8 preferences");
        check(new PetStore(dir).load().equals(original), "Lost copies, order or settings");
        store.save(List.of(LIN));
        store.save(List.of(LIN));
        store.save(List.of());
        check(store.load().equals(List.of(LIN)), "Empty save overwrote active pets");
        check(Files.readString(backup).equals(saved), "Repeated save lost previous snapshot");
        for (String invalid : List.of("{", saved + "{}", saved.replace("\"version\":1", "\"version\":2"),
                "{\"version\":1,\"pets\":[null,{}]}", "{\"version\":1,\"pets\":[]}", " ".repeat(65536) + saved)) {
            Files.writeString(primary, invalid);
            check(store.load().equals(original), "Expected recovery from the previous snapshot");
        }
        store.save(List.of(COPY));
        check(store.load().equals(List.of(COPY)), "Cannot save after recovery");
        check(Files.readString(backup).equals(saved), "Damaged file displaced valid backup");
        Files.delete(primary);
        check(store.load().equals(original), "Missing primary");
        Files.writeString(backup, "broken");
        check(store.load().isEmpty(), "Both snapshots unusable");
        try (var files = Files.list(dir)) {
            check(files.allMatch(backup::equals), "Save left temporary files behind");
        }
    }

    private static void fields(Path dir) throws IOException {
        var store = new PetStore(Files.createDirectories(dir));
        var file = dir.resolve("pets.json");
        Files.writeString(file, """
                {"pets":[null,3,{"character":"../bad"},{"other":{"character":"mansui"}},
                 {"character":"mansui","normalOpacity":9,"glassOpacity":101,
                  "aiEnabled":"true","client":"missing","working":0,"x":-1,
                  "follow":[true],"glass":null,"unknown":{"aiEnabled":true}},
                 {"character":"future-pet","normalOpacity":82,"glassOpacity":3.5,
                  "unread":false,"display":true,"x":0}],
                 "extra":[{"version":42}],"version":1}
                """);
        var future = new Entry("future-pet", false, 82, 80, false,
                false, AiClient.CODEX, true, true, false, "", 0);
        check(store.load().equals(List.of(FIRST, future)), "Invalid field leaked into other preferences");
        String rows = String.join(",", Collections.nCopies(51, "{\"character\":\"mansui\"}"));
        Files.writeString(file, "{\"version\":1,\"pets\":[" + rows + "]}");
        check(store.load().equals(Collections.nCopies(50, FIRST)), "Read limit");
        store.save(Collections.nCopies(51, LIN));
        check(store.load().equals(Collections.nCopies(50, LIN)), "Write limit");
    }

    private static void failedWrite(Path dir) throws IOException {
        var store = new PetStore(dir);
        store.save(List.of(FIRST));
        // A failed replacement must keep the existing snapshot and remove its temporary file.
        Files.createDirectory(dir.resolve("pets.json.bak"));
        try {
            store.save(List.of(COPY));
            throw new AssertionError("Replaced a directory with the backup");
        } catch (IOException expected) {
            check(store.load().equals(List.of(FIRST)), "Failed save lost original file");
            try (var files = Files.list(dir)) {
                check(files.count() == 2, "Failed save left temporary files behind");
            }
        }
    }

    public static void main(String[] args) throws IOException {
        Path dir = Files.createTempDirectory("mansui-pets-");
        try {
            saves(dir.resolve("conf"));
            fields(dir.resolve("fields"));
            failedWrite(dir.resolve("failed"));
            System.out.println("Pet snapshot round trips, recovery, defaults and limits passed");
        } finally {
            try (var files = Files.walk(dir)) {
                for (var path : files.sorted(Comparator.reverseOrder()).toList()) Files.delete(path);
            }
        }
    }
}
