/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.image;

import java.util.Collection;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

public class ImagePairs {
    private static final Map<String, Entry> imagePairs = new HashMap<>();

    private static final class Entry {
        final ImagePairLoader.Source source;
        double scale;
        ImagePair pair;

        Entry(ImagePairLoader.Source source, double scale) {
            this.source = source;
            this.scale = scale;
        }

        ImagePair render() {
            if (pair == null) pair = source.render(scale);
            return pair;
        }
    }

    static synchronized void load(String filename, ImagePairLoader.Source source, double scale) {
        imagePairs.computeIfAbsent(filename, key -> new Entry(source, scale));
    }

    // Change all live poses together. Other frames are rebuilt once, on their first use.
    public static synchronized Map<MascotImage, MascotImage> rescale(double scale, Collection<MascotImage> live) {
        Map<MascotImage, MascotImage> changed = new IdentityHashMap<>();
        for (Entry entry : imagePairs.values()) {
            if (entry.scale == scale) continue;
            ImagePair old = entry.pair;
            entry.scale = scale;
            entry.pair = null;
            if (old != null && (live.contains(old.getImage(false)) || live.contains(old.getImage(true)))) {
                ImagePair next = entry.render();
                changed.put(old.getImage(false), next.getImage(false));
                changed.put(old.getImage(true), next.getImage(true));
            }
        }
        return changed;
    }

    public static synchronized ImagePair getImagePair(String filename) {
        Entry entry = imagePairs.get(filename);
        return entry == null ? null : entry.render();
    }

    public static synchronized boolean contains(String filename) {
        return imagePairs.containsKey(filename);
    }

    public static synchronized void clear() {
        imagePairs.clear();
    }

    public static synchronized void removeAll(String searchTerm) {
        imagePairs.keySet().removeIf(key -> key.startsWith("/" + searchTerm + "/"));
    }

    public static MascotImage getImage(String filename, boolean isLookRight) {
        ImagePair pair = getImagePair(filename);
        return pair == null ? null : pair.getImage(isLookRight);
    }
}
