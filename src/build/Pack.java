import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Element;

/** Build the same single-character resource tree on both desktops with JDK 17. */
public final class Pack {
    // ManSuiCat animates two real pets through CompanionActions. The old Cuddlex
    // behaviors reference a different pair of characters and eleven extra images.
    private static final Set<String> LEGACY_PAIR = Set.of(
            "SitAffordance", "RunAffordance", "RunAffordance2", "BroadcastAffordance",
            "HugAction", "HuggedAction", "HugEvil", "IHugYou", "IAmHugged",
            "HurlAction", "HurledAction", "HurlEvil", "IHurlYou", "IAmHurled",
            "HurlKnockback", "HurledKnockback", "HurledKnockback2");
    private static final Pattern SPRITE = Pattern.compile(
            "/(run[1-4]|shime([1-9]|[1-3][0-9]|4[0-6]|1a|5[ab]|29a))[.]png");

    public static void main(String[] args) throws Exception {
        if (args.length != 3) throw new IllegalArgumentException("Pack.java <project> <legacyDir> <outputFolder>");
        Path project = Path.of(args[0]), legacy = Path.of(args[1]), output = Path.of(args[2]);
        Path pack = output.resolve("pack");
        Path source = legacy.resolve("img/Neuron");
        Path images = pack.resolve("img/Neuron");
        Path config = Files.createDirectories(images.resolve("conf"));

        var frames = new TreeSet<String>();
        for (String name : List.of("actions.xml", "behaviors.xml")) {
            convert(source.resolve("conf").resolve(name), config.resolve(name), frames);
        }
        if (frames.size() != 54) throw new IOException("Expected 54 ManSuiCat frames, found " + frames.size());
        for (String name : frames) copy(source.resolve(name), images);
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
        Files.write(directory.resolve(source.getFileName()), Files.readAllBytes(source));
    }

    private static void defaults(Path source, Path config) throws IOException {
        try (var files = Files.newDirectoryStream(source, "{language,schema}*.properties")) {
            for (Path file : files) {
                if (file.getFileName().toString().startsWith("schema")) {
                    copy(file, config);
                } else {
                    String text = Files.readString(file).replaceAll("(?m)^ShimejiEE=.*$", "ShimejiEE=ManSuiCat")
                            .replace("CallShimeji=召唤Shimeji", "CallShimeji=添加满穗");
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

    private static void convert(Path input, Path output, Set<String> frames) throws Exception {
        var factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setIgnoringComments(true);
        var document = factory.newDocumentBuilder().parse(input.toFile());
        for (String tag : List.of("Action", "Behavior")) {
            var nodes = document.getElementsByTagName(tag);
            for (int i = nodes.getLength() - 1; i >= 0; i--) {
                Element node = (Element) nodes.item(i);
                if (LEGACY_PAIR.contains(node.getAttribute("Name"))) node.getParentNode().removeChild(node);
            }
        }

        var references = document.getElementsByTagName("ActionReference");
        for (int i = 0; i < references.getLength(); i++) {
            Element node = (Element) references.item(i);
            if (node.hasAttribute("TargetX")) {
                node.setAttribute("TargetX", node.getAttribute("TargetX")
                        .replace("Math.random*100", "Math.random()*100")
                        .replace("(Math.random()*mascot.environment.activeIE.width-128)",
                                "Math.random()*(mascot.environment.activeIE.width-128)"));
            }
        }
        var poses = document.getElementsByTagName("Pose");
        for (int i = 0; i < poses.getLength(); i++) {
            String image = ((Element) poses.item(i)).getAttribute("Image");
            if (!SPRITE.matcher(image).matches()) throw new IOException("Unexpected sprite in " + input + " " + image);
            frames.add(image.substring(1));
        }
        try (var stream = Files.newOutputStream(output)) {
            TransformerFactory.newInstance().newTransformer().transform(new DOMSource(document), new StreamResult(stream));
        }
    }
}
