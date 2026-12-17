package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.utils.constants.MessagesConstants;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Guards the translation bundles: both languages define exactly the same keys, keys follow the
 * naming convention, and every key used from code ({@code messages.get("some.key")}) exists in both.
 */
class MessageBundlesTest {

    private static final Pattern KEY_FORMAT = Pattern.compile("[a-z][a-zA-Z0-9]*(\\.[a-z][a-zA-Z0-9]*)+");
    private static final Pattern KEY_USAGE = Pattern.compile("\\bmessages\\s*\\.\\s*get\\(\\s*\"([^\"]+)\"");
    private static final String ENGLISH_SUFFIX = "_en.properties";
    private static final String SPANISH_SUFFIX = "_es.properties";

    @Test
    void everyBundleDefinesBothLanguagesWithTheSameKeys() throws IOException {
        List<Path> english = bundleFiles(ENGLISH_SUFFIX);
        assertThat(english).as("bundles found").isNotEmpty();
        for (Path file : english) {
            Path spanish = Path.of(file.toString().replace(ENGLISH_SUFFIX, SPANISH_SUFFIX));
            assertThat(spanish).as("Spanish pair of " + file.getFileName()).exists();
            Set<String> en = load(file).stringPropertyNames();
            Set<String> es = load(spanish).stringPropertyNames();
            assertThat(difference(en, es)).as("keys missing in " + spanish).isEmpty();
            assertThat(difference(es, en)).as("keys missing in " + file).isEmpty();
        }
    }

    @Test
    void keysFollowTheNamingConventionAndValuesAreNotBlank() throws IOException {
        for (Path file : allBundleFiles()) {
            Properties properties = load(file);
            for (String key : properties.stringPropertyNames()) {
                assertThat(key).as("key in " + file).matches(KEY_FORMAT);
                assertThat(properties.getProperty(key)).as(key + " in " + file).isNotBlank();
            }
        }
    }

    @Test
    void noKeyIsDefinedInTwoBundles() throws IOException {
        Map<String, Path> owners = new TreeMap<>();
        List<String> duplicates = new ArrayList<>();
        for (Path file : bundleFiles(ENGLISH_SUFFIX)) {
            for (String key : load(file).stringPropertyNames()) {
                Path previous = owners.put(key, file);
                if (previous != null) {
                    duplicates.add(key + " in " + previous + " and " + file);
                }
            }
        }

        assertThat(duplicates).as("keys defined in more than one bundle").isEmpty();
    }

    @Test
    void everyBundleOfAModuleIsRegisteredInItsRegistry() throws IOException {
        // The shared bundle is implicit; every other bundle must be listed in a META-INF/arqueo/message-bundles file.
        Set<String> shipped = new TreeSet<>();
        for (Path file : bundleFiles(ENGLISH_SUFFIX)) {
            String path = file.toString().replace('\\', '/');
            String resource = path.substring(path.indexOf("/src/main/resources/") + "/src/main/resources/".length());
            shipped.add(resource.replace(ENGLISH_SUFFIX, "").replace('/', '.'));
        }
        shipped.remove(MessagesConstants.BUNDLE_BASE_NAME);
        Set<String> registered = new TreeSet<>();
        try (Stream<Path> files = Files.walk(Path.of(".."))) {
            for (Path registry : files.filter(p -> p.toString().replace('\\', '/')
                    .endsWith("/src/main/resources/" + MessagesConstants.BUNDLE_REGISTRY)).toList()) {
                Files.readAllLines(registry, StandardCharsets.UTF_8).stream().map(String::strip)
                        .filter(line -> !line.isEmpty()).forEach(registered::add);
            }
        }

        assertThat(registered).containsExactlyInAnyOrderElementsOf(shipped);
    }

    @Test
    void everyKeyUsedInCodeExistsInBothLanguages() throws IOException {
        Set<String> english = keysOf(ENGLISH_SUFFIX);
        Set<String> spanish = keysOf(SPANISH_SUFFIX);
        Set<String> used = new TreeSet<>();
        // Every UI module of the entry points (the shell, the application and the view plugins) can use any bundle.
        try (Stream<Path> files = Files.walk(Path.of(".."))) {
            for (Path file : files.filter(p -> p.toString().endsWith(".java"))
                    .filter(p -> p.toString().replace('\\', '/').contains("/src/main/java/")).toList()) {
                used.addAll(extractKeys(Files.readString(file, StandardCharsets.UTF_8)));
            }
        }

        assertThat(difference(used, english)).as("keys used in code but missing in messages_en").isEmpty();
        assertThat(difference(used, spanish)).as("keys used in code but missing in messages_es").isEmpty();
    }

    @Test
    void keyExtractionFindsKeysPassedToMessagesGet() {
        String source = "label.setText(messages.get(\"import.button.selectFolder\"));\n"
                + "title = messages .get( \"app.title\", name );\n"
                + "other.get(\"not.a.message.key\");\n";

        assertThat(extractKeys(source)).containsExactlyInAnyOrder("import.button.selectFolder", "app.title");
    }

    @Test
    void messagesResolveTextsInTheRequestedLanguage() {
        assertThat(new Messages(SupportedLanguage.ENGLISH).get("import.button.selectFolder"))
                .isEqualTo("Select folder");
        assertThat(new Messages(SupportedLanguage.SPANISH).get("settings.language.option.es"))
                .isEqualTo("Español");
    }

    @Test
    void unsupportedLocalesFallBackToEnglish() {
        assertThat(SupportedLanguage.resolve(Locale.FRENCH)).isEqualTo(SupportedLanguage.ENGLISH);
        assertThat(SupportedLanguage.resolve(Locale.of("es", "CO"))).isEqualTo(SupportedLanguage.SPANISH);
    }

    private static Set<String> extractKeys(String source) {
        Set<String> keys = new TreeSet<>();
        Matcher matcher = KEY_USAGE.matcher(source);
        while (matcher.find()) {
            keys.add(matcher.group(1));
        }
        return keys;
    }

    private static Set<String> difference(Set<String> left, Set<String> right) {
        Set<String> result = new TreeSet<>(left);
        result.removeAll(right);
        return result;
    }

    private static List<Path> bundleFiles(String suffix) throws IOException {
        try (Stream<Path> files = Files.walk(Path.of(".."))) {
            return files.filter(p -> p.getFileName().toString().equals("messages" + suffix))
                    .filter(p -> p.toString().replace('\\', '/').contains("/src/main/resources/"))
                    .sorted().toList();
        }
    }

    private static List<Path> allBundleFiles() throws IOException {
        List<Path> all = new ArrayList<>(bundleFiles(ENGLISH_SUFFIX));
        all.addAll(bundleFiles(SPANISH_SUFFIX));
        return all;
    }

    private static Set<String> keysOf(String suffix) throws IOException {
        Set<String> keys = new TreeSet<>();
        for (Path file : bundleFiles(suffix)) {
            keys.addAll(load(file).stringPropertyNames());
        }
        return keys;
    }

    private static Properties load(Path file) throws IOException {
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            Properties properties = new Properties();
            properties.load(reader);
            return properties;
        }
    }
}
