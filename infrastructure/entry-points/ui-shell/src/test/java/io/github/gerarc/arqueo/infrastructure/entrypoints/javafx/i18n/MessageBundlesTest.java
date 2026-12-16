package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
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

    private static final String RESOURCE_DIR = "/io/github/gerarc/arqueo/infrastructure/entrypoints/javafx/i18n/";
    private static final List<String> BUNDLE_FILES = List.of("messages_en.properties", "messages_es.properties");
    private static final Pattern KEY_FORMAT = Pattern.compile("[a-z][a-zA-Z0-9]*(\\.[a-z][a-zA-Z0-9]*)+");
    private static final Pattern KEY_USAGE = Pattern.compile("\\bmessages\\s*\\.\\s*get\\(\\s*\"([^\"]+)\"");

    @Test
    void bothLanguagesDefineExactlyTheSameKeys() throws IOException {
        Set<String> english = load("messages_en.properties").stringPropertyNames();
        Set<String> spanish = load("messages_es.properties").stringPropertyNames();

        assertThat(difference(english, spanish)).as("keys missing in messages_es").isEmpty();
        assertThat(difference(spanish, english)).as("keys missing in messages_en").isEmpty();
    }

    @Test
    void keysFollowTheNamingConventionAndValuesAreNotBlank() throws IOException {
        for (String file : BUNDLE_FILES) {
            Properties properties = load(file);
            for (String key : properties.stringPropertyNames()) {
                assertThat(key).as("key in " + file).matches(KEY_FORMAT);
                assertThat(properties.getProperty(key)).as(key + " in " + file).isNotBlank();
            }
        }
    }

    @Test
    void everyKeyUsedInCodeExistsInBothLanguages() throws IOException {
        Set<String> english = load("messages_en.properties").stringPropertyNames();
        Set<String> spanish = load("messages_es.properties").stringPropertyNames();
        Set<String> used = new TreeSet<>();
        // Every UI module of the entry points (the shell, the application and the view plugins) shares these bundles.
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

    private static Properties load(String fileName) throws IOException {
        try (InputStream in = MessageBundlesTest.class.getResourceAsStream(RESOURCE_DIR + fileName)) {
            assertThat(in).as(fileName).isNotNull();
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                Properties properties = new Properties();
                properties.load(reader);
                return properties;
            }
        }
    }
}
