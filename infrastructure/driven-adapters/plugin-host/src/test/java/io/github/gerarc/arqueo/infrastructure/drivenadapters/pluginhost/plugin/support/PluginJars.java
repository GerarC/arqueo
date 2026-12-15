package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.support;

import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.stream.Stream;

/** Builds tiny plugin JARs for the tests: compiles one entry class and writes it with the given manifest. */
public final class PluginJars {

    private PluginJars() {
    }

    /**
     * The source of an entry class that contributes one parser with the given id; {@code extraBody} runs first in
     * {@code register} (for example to throw or to ask for a port).
     */
    public static String entrySource(String parserId, String extraBody) {
        return "package synthetic;\n"
                + "import io.github.gerarc.arqueo.pluginapi.*;\n"
                + "import io.github.gerarc.arqueo.pluginapi.contribution.ParserContribution;\n"
                + "import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;\n"
                + "import io.github.gerarc.arqueo.domain.statement.model.Statement;\n"
                + "import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;\n"
                + "import java.util.List;\n"
                + "public class Entry implements ArqueoPlugin {\n"
                + "  public void register(PluginContext context) {\n"
                + "    " + extraBody + "\n"
                + "    context.contribute(new ParserContribution(new StatementParser() {\n"
                + "      public String id() { return \"" + parserId + "\"; }\n"
                + "      public boolean supports(ExtractedDocument document) { return false; }\n"
                + "      public List<Statement> parse(ExtractedDocument document) { throw new UnsupportedOperationException(); }\n"
                + "    }));\n"
                + "  }\n"
                + "}\n";
    }

    /** A JAR with the compiled entry class and these manifest attributes; returns its path inside {@code folder}. */
    public static Path build(Path folder, String fileName, String source, Map<String, String> manifest) {
        try {
            Path work = Files.createTempDirectory(folder, "build");
            Path src = work.resolve("synthetic/Entry.java");
            Files.createDirectories(src.getParent());
            Files.writeString(src, source, StandardCharsets.UTF_8);
            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            int result = compiler.run(null, null, null, "-classpath", System.getProperty("java.class.path"),
                    "-d", work.toString(), src.toString());
            if (result != 0) {
                throw new IllegalStateException("The synthetic plugin did not compile");
            }
            Manifest jarManifest = new Manifest();
            jarManifest.getMainAttributes().put(Attributes.Name.MANIFEST_VERSION, "1.0");
            manifest.forEach((name, value) -> jarManifest.getMainAttributes().putValue(name, value));
            Path jar = folder.resolve(fileName);
            try (OutputStream out = Files.newOutputStream(jar); JarOutputStream jarOut = new JarOutputStream(out, jarManifest)) {
                try (Stream<Path> files = Files.walk(work)) {
                    for (Path file : files.filter(f -> f.toString().endsWith(".class")).toList()) {
                        jarOut.putNextEntry(new JarEntry(work.relativize(file).toString().replace('\\', '/')));
                        Files.copy(file, jarOut);
                        jarOut.closeEntry();
                    }
                }
            }
            return jar;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
