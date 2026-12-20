package com.group_finity.mascot;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Character metadata and UTF-8 labels, independent of the current UI language. */
public final class CharacterDefinition {
    private final String id;
    private final String imageSet;
    private final int hugApproachOffset;
    private final Properties values;

    CharacterDefinition(String id, Path file) throws IOException {
        this.id = id;
        values = read(file);
        imageSet = values.getProperty("imageSet", "").strip();
        if (!imageSet.matches("[A-Za-z0-9_-]+")) throw new IOException("Invalid imageSet in " + file);
        // Half the separation at the end of the reach, in unscaled sprite coordinates.
        try {
            hugApproachOffset = Integer.parseInt(values.getProperty("hugApproachOffset", "23").strip());
        } catch (NumberFormatException e) {
            throw new IOException("Invalid hugApproachOffset in " + file, e);
        }
        if (hugApproachOffset < 1 || hugApproachOffset > 40) {
            throw new IOException("Expected hugApproachOffset from 1 to 40 in " + file);
        }
        for (String prefix : new String[]{"displayName.", "exclusiveActionName."}) {
            for (String tag : new String[]{"zh-CN", "zh-TW", "ja-JP", "default"}) {
                if (values.getProperty(prefix + tag, "").isBlank()) {
                    throw new IOException("Missing " + prefix + tag + " in " + file);
                }
            }
        }
    }

    static Properties read(Path file) throws IOException {
        var properties = new Properties();
        try (var reader = Files.newBufferedReader(file)) {
            properties.load(reader);
        }
        return properties;
    }

    public String id() { return id; }
    public String imageSet() { return imageSet; }
    public String menuTheme() { return values.getProperty("menuTheme", "wheat").strip(); }
    public int hugApproachOffset() { return hugApproachOffset; }

    public String displayName(String tag) {
        return switch (tag) {
            case "zh-CN", "zh-TW", "ja-JP" -> values.getProperty("displayName." + tag);
            default -> values.getProperty("displayName.default");
        };
    }

    public String exclusiveActionName(String tag) {
        return values.getProperty("exclusiveActionName." + tag, values.getProperty("exclusiveActionName.default"));
    }

    public String bannerImage() { return values.getProperty("bannerImage", "shime1.png"); }
}
