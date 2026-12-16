package com.group_finity.mascot;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

/** One ordered registry for packaging, startup and the Add menu. */
public final class CharacterCatalog {
    private final List<CharacterDefinition> characters;

    private CharacterCatalog(List<CharacterDefinition> characters) {
        this.characters = List.copyOf(characters);
    }

    public static CharacterCatalog load(Path root) throws IOException {
        var catalog = CharacterDefinition.read(root.resolve("catalog.properties"));
        var definitions = new ArrayList<CharacterDefinition>();
        var ids = new HashSet<String>();
        var imageSets = new HashSet<String>();
        for (String entry : catalog.getProperty("characters", "").split(",", -1)) {
            String id = entry.strip();
            if (!id.matches("[a-z0-9-]+") || id.equals("common") || !ids.add(id)) {
                throw new IOException("Invalid or duplicate character id in " + root + ": " + id);
            }
            var character = new CharacterDefinition(id, root.resolve(id).resolve("character.properties"));
            // Windows and most macOS volumes treat differently cased folders as the same one.
            if (!imageSets.add(character.imageSet().toLowerCase(Locale.ROOT))) {
                throw new IOException("Duplicate image set " + character.imageSet());
            }
            definitions.add(character);
        }
        return new CharacterCatalog(definitions);
    }

    public List<CharacterDefinition> characters() { return characters; }
    public CharacterDefinition defaultCharacter() { return characters.get(0); }

    public CharacterDefinition byId(String id) {
        return characters.stream().filter(c -> c.id().equals(id)).findFirst().orElse(null);
    }

    public CharacterDefinition byImageSet(String imageSet) {
        return characters.stream().filter(c -> c.imageSet().equals(imageSet)).findFirst().orElse(null);
    }
}
