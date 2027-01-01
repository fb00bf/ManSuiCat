package com.group_finity.mascot;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

/** Character metadata and UTF-8 labels, independent of the current UI language. */
public final class CharacterDefinition {
    private final String id;
    private final String imageSet;
    private final double characterScale;
    private final int hugApproachOffset;
    private final Properties values;
    private final Map<String, FrameScale> frameScales = new HashMap<>();
    private final Map<String, ShadowTint> shadowTints = new HashMap<>();

    /** Signed RGB offsets for the dark tones of an individual drawing. */
    public record ShadowTint(int red, int green, int blue) {
        static ShadowTint parse(String text) {
            String[] parts = text.strip().split(",", -1);
            if (parts.length != 3) throw new IllegalArgumentException("Expected red,green,blue");
            return new ShadowTint(offset(parts[0]), offset(parts[1]), offset(parts[2]));
        }

        private static int offset(String value) {
            int n = Integer.parseInt(value.strip());
            if (n < -32 || n > 32) throw new IllegalArgumentException("Invalid shadow offset");
            return n;
        }
    }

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
        try {
            characterScale = Double.parseDouble(values.getProperty("characterScale", "1"));
        } catch (NumberFormatException e) {
            throw new IOException("Invalid characterScale in " + file, e);
        }
        if (!(characterScale > 0 && characterScale <= 2)) {
            throw new IOException("Expected characterScale in (0, 2] in " + file);
        }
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
            String value = values.getProperty(key);
            try {
                if (key.startsWith("frameScale.")) {
                    frameScales.put(key.substring("frameScale.".length()), FrameScale.parse(value));
                } else if (key.startsWith("frameShadow.")) {
                    shadowTints.put(key.substring("frameShadow.".length()), ShadowTint.parse(value));
                }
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
    public ShadowTint shadowTint(String name) { return shadowTints.get(name); }
    public Set<String> adjustedFrames() {
        var names = new HashSet<>(frameScales.keySet());
        names.addAll(shadowTints.keySet());
        return Set.copyOf(names);
    }

    /** Scale about the pose anchor unless the drawing has its own contact point. */
    public FrameScale frameScale(String name, int anchorX, int anchorY) {
        FrameScale frame = frameScales.get(name);
        if (frame == null) return new FrameScale(characterScale, anchorX, anchorY);
        return new FrameScale(characterScale * frame.factor(), frame.pivotX(), frame.pivotY());
    }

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
