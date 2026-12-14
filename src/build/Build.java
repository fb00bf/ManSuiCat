import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.jar.*;
import javax.tools.*;
import static java.nio.charset.StandardCharsets.UTF_8;
import static javax.tools.StandardLocation.*;

/** JDK-only build. Compile one desktop adapter with the shared sources. */
public final class Build {
    public static void main(String[] args) throws Exception {
        if (args.length != 5 || !List.of("mac", "win").contains(args[1])) {
            throw new IllegalArgumentException("Build.java <project> mac|win <legacy> <deps> <output>");
        }
        Path project = Path.of(args[0]), platform = project.resolve(args[1]);
        Path dependencies = Path.of(args[3]);
        Path output = Files.createDirectories(Path.of(args[4]));
        Path stage = Files.createTempDirectory(output, "build-");
        try {
            Path classes = Files.createDirectory(stage.resolve("classes"));
            var classpath = new ArrayList<Path>();
            if (args[1].equals("win")) classpath.add(dependencies.resolve("jna-5.13.0.jar"));
            for (var line : Files.readAllLines(project.resolve("src/dependencies.sha256"))) {
                if (!line.isBlank()) classpath.add(dependencies.resolve(line.split("\\s+")[1]));
            }
            var compiler = ToolProvider.getSystemJavaCompiler();
            try (var fm = compiler.getStandardFileManager(null, null, UTF_8)) {
                fm.setLocationFromPaths(CLASS_PATH, classpath);
                fm.setLocationFromPaths(CLASS_OUTPUT, List.of(classes));
                var files = new ArrayList<Path>();
                for (Path root : List.of(project.resolve("src/main/java"), platform.resolve("src"))) {
                    try (var walk = Files.walk(root)) {
                        files.addAll(walk.filter(p -> p.toString().endsWith(".java")).toList());
                    }
                }
                if (!compiler.getTask(null, fm, null, List.of("--release", "17", "-proc:none"), null,
                        fm.getJavaFileObjectsFromPaths(files)).call()) {
                    throw new IllegalStateException("Engine compilation failed");
                }
            }
            Path built = stage.resolve("ManSuiCat.jar");
            try (var jar = new JarOutputStream(Files.newOutputStream(built))) {
                for (Path dir : List.of(classes, platform.resolve("resources"))) {
                    try (var walk = Files.walk(dir)) {
                        for (Path path : walk.filter(Files::isRegularFile).sorted().toList()) {
                            String key = dir.relativize(path).toString().replace('\\', '/');
                            if (!key.endsWith(".class") && !key.startsWith("META-INF/services/")) continue;
                            jar.putNextEntry(new JarEntry(key));
                            Files.copy(path, jar);
                            jar.closeEntry();
                        }
                    }
                }
                jar.putNextEntry(new JarEntry("META-INF/SHIMEJI-LICENSE.txt"));
                Files.copy(project.resolve("src/SHIMEJI-LICENSE.txt"), jar);
                jar.closeEntry();
            }
            Files.move(built, output.resolve("ManSuiCat.jar"), StandardCopyOption.REPLACE_EXISTING);
        } finally {
            try (var walk = Files.walk(stage)) {
                for (var path : walk.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(path);
            }
        }
    }
}
