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
                + "import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginContext;\n"
                + "import io.github.gerarc.arqueo.pluginapi.domain.plugin.spi.ArqueoPlugin;\n"
                + "import io.github.gerarc.arqueo.pluginapi.domain.parser.model.*;\n"
                + "import io.github.gerarc.arqueo.pluginapi.domain.parser.spi.*;\n"
                + "import java.util.List;\n"
                + "public class Entry implements ArqueoPlugin {\n"
                + "  public void register(PluginContext context) {\n"
                + "    " + extraBody + "\n"
                + "    context.contribute(new ParserContribution(new StatementParser() {\n"
                + "      public String id() { return \"" + parserId + "\"; }\n"
                + "      public boolean supports(DocumentText document) { return false; }\n"
                + "      public List<ParsedStatement> parse(DocumentText document) { throw new UnsupportedOperationException(); }\n"
                + "    }));\n"
                + "  }\n"
                + "}\n";
    }

    /**
     * A plugin folder named after {@code fileName} (without {@code .jar}) inside {@code folder}: a JAR with the
     * compiled entry class and a {@code plugin.json} made from these manifest attributes. Returns the plugin folder.
     */
    public static Path build(Path folder, String fileName, String source, Map<String, String> manifest) {
        try {
            Path work = Files.createTempDirectory("arqueo-plugin-build");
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
            String id = fileName.endsWith(".jar") ? fileName.substring(0, fileName.length() - 4) : fileName;
            Path pluginFolder = folder.resolve(id);
            Files.createDirectories(pluginFolder);
            Path jar = pluginFolder.resolve("plugin.jar");
            try (OutputStream out = Files.newOutputStream(jar); JarOutputStream jarOut = new JarOutputStream(out, jarManifest)) {
                try (Stream<Path> files = Files.walk(work)) {
                    for (Path file : files.filter(f -> f.toString().endsWith(".class")).toList()) {
                        jarOut.putNextEntry(new JarEntry(work.relativize(file).toString().replace('\\', '/')));
                        Files.copy(file, jarOut);
                        jarOut.closeEntry();
                    }
                }
            }
            Files.writeString(pluginFolder.resolve("plugin.json"), json(id, manifest), StandardCharsets.UTF_8);
            return pluginFolder;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String json(String id, Map<String, String> manifest) {
        StringBuilder json = new StringBuilder("{\"id\":\"" + id + "\"");
        Map<String, String> keys = Map.of("Arqueo-Plugin-Api", "api", "Arqueo-Plugin-Class", "class",
                "Arqueo-Plugin-Name", "name", "Arqueo-Plugin-Version", "version", "Arqueo-Plugin-Isolation", "isolation");
        keys.forEach((attribute, key) -> {
            if (manifest.containsKey(attribute)) {
                json.append(",\"").append(key).append("\":\"").append(manifest.get(attribute)).append('"');
            }
        });
        Map<String, String> lists = Map.of("Arqueo-Plugin-Permissions", "permissions", "Arqueo-Plugin-Scopes", "scopes",
                "Arqueo-Plugin-Requires", "requires", "Arqueo-Plugin-Optional", "optional");
        lists.forEach((attribute, key) -> {
            if (manifest.containsKey(attribute)) {
                String items = String.join(",", java.util.Arrays.stream(manifest.get(attribute).split(","))
                        .filter(item -> !item.isBlank()).map(item -> "\"" + item.strip() + "\"").toList());
                json.append(",\"").append(key).append("\":[").append(items).append(']');
            }
        });
        return json.append('}').toString();
    }
}
