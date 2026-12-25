package com.group_finity.mascot;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

/** Character metadata and UTF-8 labels, independent of the current UI language. */
public final class CharacterDefinition {
    private final String id;
    private final String imageSet;
    private final int hugApproachOffset;
    private final Properties values;
    private final Map<String, FrameScale> frameScales = new HashMap<>();

    /** Uniform scale about a fixed point in the original 128 × 128 artwork. */
    public record FrameScale(double factor, int pivotX, int pivotY) {
        public static final FrameScale ORIGINAL = new FrameScale(1, 0, 0);

        static FrameScale parse(String text) {
            String[] parts = text.strip().split(",", -1);
            if (parts.length != 3) throw new IllegalArgumentException("Expected factor,x,y");
            double factor = Double.parseDouble(parts[0]);
            int x = Integer.parseInt(parts[1].strip()), y = Integer.parseInt(parts[2].strip());
            if (!(factor > 0 && factor <= 2) || x < 0 || x > 128 || y < 0 || y > 128) {
                throw new IllegalArgumentException("Invalid scale or pivot");
            }
            return new FrameScale(factor, x, y);
        }
    }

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
        for (String key : values.stringPropertyNames()) {
            if (!key.startsWith("frameScale.")) continue;
            String name = key.substring("frameScale.".length());
            try {
                frameScales.put(name, FrameScale.parse(values.getProperty(key)));
            } catch (IllegalArgumentException e) {
                throw new IOException("Invalid " + key + " in " + file, e);
            }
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
    public Set<String> scaledFrames() { return Set.copyOf(frameScales.keySet()); }
    public FrameScale frameScale(String name) { return frameScales.getOrDefault(name, FrameScale.ORIGINAL); }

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
