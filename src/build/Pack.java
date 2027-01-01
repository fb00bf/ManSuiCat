import com.group_finity.mascot.CharacterCatalog;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;

/** Use the same registry as the running app. Copy only referenced sprites. */
public final class Pack {
    private static final Pattern SPRITE = Pattern.compile("/[A-Za-z0-9_-]+[.]png");

    public static void main(String[] args) throws Exception {
        if (args.length != 3) throw new IllegalArgumentException("Pack.java <project> <legacyDir> <outputFolder>");
        Path project = Path.of(args[0]), legacy = Path.of(args[1]), output = Path.of(args[2]);
        Path pack = output.resolve("pack");
        Path sourceCharacters = legacy.resolve("characters");
        Path outputCharacters = Files.createDirectories(pack.resolve("characters"));
        Path commonSource = sourceCharacters.resolve("common/conf");
        Path commonOutput = Files.createDirectories(outputCharacters.resolve("common/conf"));
        var catalog = CharacterCatalog.load(sourceCharacters);
        copy(sourceCharacters.resolve("catalog.properties"), outputCharacters);

        var commonFrames = new TreeSet<String>();
        var oldCommonFrames = new TreeSet<String>();
        for (String name : List.of("actions.xml", "behaviors.xml")) {
            Path previous = commonOutput.resolve(name);
            if (Files.isRegularFile(previous)) collectFrames(previous, oldCommonFrames, false);
            collectFrames(commonSource.resolve(name), commonFrames, false);
            copy(commonSource.resolve(name), commonOutput);
        }

        for (var character : catalog.characters()) {
            Path source = sourceCharacters.resolve(character.id());
            Path target = Files.createDirectories(outputCharacters.resolve(character.id()));
            copy(source.resolve("character.properties"), target);
            var frames = new TreeSet<>(commonFrames);
            var actions = source.resolve("conf/actions.xml");
            var oldFrames = new TreeSet<>(oldCommonFrames);
            Path previous = target.resolve("conf/actions.xml");
            if (Files.isRegularFile(previous)) collectFrames(previous, oldFrames, false);
            collectFrames(actions, frames, true);
            if (!frames.contains(character.bannerImage())) {
                throw new IOException("Unregistered banner image for " + character.id());
            }
            for (String name : character.adjustedFrames()) {
                if (!frames.contains(name)) throw new IOException("Unknown adjusted frame for " + character.id() + ": " + name);
            }
            Path images = Files.createDirectories(pack.resolve("img").resolve(character.imageSet()));
            for (String name : frames) copy(source.resolve("img").resolve(name), images);
            // Incremental builds can retire overrides. Only prune previously packed poses.
            oldFrames.removeAll(frames);
            for (String name : oldFrames) {
                Path stale = images.resolve(name);
                if (Files.isRegularFile(stale)) Files.delete(stale);
            }
            copy(actions, Files.createDirectories(target.resolve("conf")));
            System.out.println(character.id() + " (" + character.imageSet() + "): " + frames.size() + " frames");
        }

        defaults(legacy.resolve("conf"), Files.createDirectories(pack.resolve("conf")));
        Path notices = Files.createDirectories(output.resolve("notices"));
        for (String name : List.of("licence.txt", "readme.txt", "readme2.txt")) copy(legacy.resolve(name), notices);
        copy(project.resolve("LICENSE"), notices);
        copy(project.resolve("src/SHIMEJI-LICENSE.txt"), notices);
        try (var files = Files.newDirectoryStream(project.resolve("src/notices"), "*.txt")) {
            for (Path file : files) copy(file, notices);
        }
    }

    private static void copy(Path source, Path directory) throws IOException {
        if (!Files.isRegularFile(source)) throw new IOException("Missing resource " + source);
        Files.write(directory.resolve(source.getFileName()), Files.readAllBytes(source));
    }

    private static void defaults(Path source, Path config) throws IOException {
        try (var files = Files.newDirectoryStream(source, "{language,schema}*.properties")) {
            for (Path file : files) {
                if (file.getFileName().toString().startsWith("schema")) {
                    copy(file, config);
                } else {
                    String text = Files.readString(file).replaceAll("(?m)^ShimejiEE=.*$", "ShimejiEE=ManSuiCat")
                            .replace("CallShimeji=召唤Shimeji", "CallShimeji=添加角色");
                    Files.writeString(config.resolve(file.getFileName()), text);
                }
            }
        }
        // A local copy of the original game may contain personal preferences and log paths.
        Files.writeString(config.resolve("settings.properties"), """
                Language=zh-CN
                Scaling=1.0
                MascotLimit=20
                Filter=nearest
                Breeding=true
                Throwing=true
                InteractiveWindows=/a/b/c/d/e/f/g/h/i/j/k/l/m/n/o/p/q/r/s/t/u/v/w/x/y/z
                """);
        Files.writeString(config.resolve("logging.properties"), """
                handlers=java.util.logging.ConsoleHandler
                .level=WARNING
                java.util.logging.ConsoleHandler.level=WARNING
                """);
    }

    private static void collectFrames(Path input, Set<String> frames, boolean characterActions) throws Exception {
        var factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        var document = factory.newDocumentBuilder().parse(input.toFile());
        var actions = document.getElementsByTagName("Action");
        if (characterActions) {
            int count = 0;
            for (int i = 0; i < actions.getLength(); i++) {
                var action = (Element) actions.item(i);
                if ("Exclusive".equals(action.getAttribute("Name"))) count++;
            }
            if (count != 1) throw new IOException("Expected one Exclusive action in " + input);
        }
        var poses = document.getElementsByTagName("Pose");
        for (int i = 0; i < poses.getLength(); i++) {
            var pose = (Element) poses.item(i);
            for (String attribute : List.of("Image", "ImageRight")) {
                if (attribute.equals("ImageRight") && !pose.hasAttribute(attribute)) continue;
                String image = pose.getAttribute(attribute);
                if (!SPRITE.matcher(image).matches()) throw new IOException("Unexpected sprite in " + input + " " + image);
                frames.add(image.substring(1));
            }
        }
    }
}
