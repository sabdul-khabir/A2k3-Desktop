import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.spi.ToolProvider;
import java.util.stream.Stream;

/**
 * Builds the Algorithma desktop app with nothing but a JDK (17 or newer).
 * Run it from the repository root:
 *
 *   java Build.java                 compile and create build/libs/algorithma.jar
 *   java Build.java run             build, then open the app
 *   java Build.java package         build, then make a self-contained app in build/dist
 *                                   (bundles its own Java runtime; no install needed)
 *   java Build.java package msi     same, as an installer: msi or exe (Windows, needs WiX),
 *                                   dmg or pkg (macOS), deb or rpm (Linux)
 *   java Build.java clean           delete build/
 *
 * Replaces the 2002 makefile, which needed make, a hand-kept list of classes,
 * and a ../class directory outside the repository.
 */
public class Build {
  static final String APP_NAME = "Algorithma";
  static final String MAIN_CLASS = "AuthoringUI";
  /** Oldest Java the compiled app runs on. */
  static final String RELEASE = "17";

  static final Path SRC = Path.of("src");
  static final Path BUILD = Path.of("build");
  static final Path CLASSES = BUILD.resolve("classes");
  static final Path LIBS = BUILD.resolve("libs");
  static final Path JAR = LIBS.resolve("algorithma.jar");
  static final Path DIST = BUILD.resolve("dist");

  public static void main(String[] args) throws Exception {
    if (!Files.exists(SRC.resolve(MAIN_CLASS + ".java"))) {
      fail("Run this from the repository root: java Build.java " + String.join(" ", args));
    }
    String task = args.length == 0 ? "build" : args[0];
    switch (task) {
      case "build" -> build();
      case "run" -> {
        build();
        run();
      }
      case "package" -> {
        build();
        packageApp(args.length > 1 ? args[1] : "app-image");
      }
      case "clean" -> deleteRecursively(BUILD);
      default -> fail("Unknown task '" + task + "'. Use: build, run, package [type], clean");
    }
  }

  static void build() throws IOException {
    deleteRecursively(CLASSES);
    Files.createDirectories(CLASSES);
    Files.createDirectories(LIBS);

    List<String> sources;
    try (Stream<Path> files = Files.walk(SRC)) {
      sources = files.filter(p -> p.toString().endsWith(".java")).map(Path::toString).sorted().toList();
    }
    List<String> javacArgs = new ArrayList<>(List.of("--release", RELEASE, "-d", CLASSES.toString()));
    javacArgs.addAll(sources);
    System.out.println("Compiling " + sources.size() + " source files");
    tool("javac", javacArgs);

    copyResources();

    Files.deleteIfExists(JAR);
    tool("jar", List.of("--create", "--file", JAR.toString(), "--main-class", MAIN_CLASS, "-C", CLASSES.toString(), "."));
    System.out.println("Built " + JAR);
  }

  /** Copies images and other non-source files that the code loads with getResource(). */
  static void copyResources() throws IOException {
    try (Stream<Path> files = Files.walk(SRC)) {
      for (Path file : (Iterable<Path>) files.filter(Files::isRegularFile)::iterator) {
        String name = file.getFileName().toString();
        // .form files are NetBeans GUI-builder metadata, not runtime resources.
        if (name.endsWith(".java") || name.endsWith(".form")) continue;
        Path target = CLASSES.resolve(SRC.relativize(file).toString());
        Files.createDirectories(target.getParent());
        Files.copy(file, target);
      }
    }
  }

  static void run() throws IOException, InterruptedException {
    Path java = Path.of(System.getProperty("java.home"), "bin", "java");
    System.out.println("Starting " + APP_NAME);
    int exit = new ProcessBuilder(java.toString(), "-jar", JAR.toString()).inheritIO().start().waitFor();
    if (exit != 0) fail(APP_NAME + " exited with code " + exit);
  }

  static void packageApp(String type) throws IOException {
    deleteRecursively(DIST.resolve(APP_NAME)); // jpackage refuses to overwrite an app image
    tool("jpackage", List.of(
        "--type", type,
        "--name", APP_NAME,
        "--input", LIBS.toString(),
        "--main-jar", JAR.getFileName().toString(),
        "--main-class", MAIN_CLASS,
        // Swing/AWT is all the app uses; bundling only that keeps the runtime small.
        "--add-modules", "java.desktop",
        "--dest", DIST.toString()));
    System.out.println("Packaged " + APP_NAME + " (" + type + ") in " + DIST);
  }

  static void tool(String name, List<String> args) {
    ToolProvider tool = ToolProvider.findFirst(name)
        .orElseThrow(() -> new IllegalStateException(name + " not found. Is this a full JDK rather than a JRE?"));
    int exit = tool.run(System.out, System.err, args.toArray(String[]::new));
    if (exit != 0) fail(name + " failed with exit code " + exit);
  }

  static void deleteRecursively(Path dir) throws IOException {
    if (!Files.exists(dir)) return;
    try (Stream<Path> paths = Files.walk(dir)) {
      paths.sorted(Comparator.reverseOrder()).forEach(p -> {
        try {
          // jpackage marks its launcher read-only, which stops Windows deleting it.
          p.toFile().setWritable(true);
          Files.delete(p);
        } catch (IOException e) {
          throw new UncheckedIOException(e);
        }
      });
    }
  }

  static void fail(String message) {
    System.err.println(message);
    System.exit(1);
  }
}
