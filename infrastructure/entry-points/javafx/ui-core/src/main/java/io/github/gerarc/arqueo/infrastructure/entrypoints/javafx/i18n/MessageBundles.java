package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Set;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.utils.constants.MessagesConstants.BUNDLE_BASE_NAME;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.utils.constants.MessagesConstants.BUNDLE_REGISTRY;

/**
 * Finds every translation bundle on the class path: the shared one of this module plus the ones the UI modules
 * register in {@code META-INF/arqueo/message-bundles} (one base name per line). A module adds its texts by shipping
 * its own bundle and that file, so a new screen never edits a bundle of another module.
 */
public final class MessageBundles {

    private MessageBundles() {
    }

    /** Base names of every registered bundle, the shared one first. */
    public static List<String> baseNames() {
        Set<String> names = new LinkedHashSet<>();
        names.add(BUNDLE_BASE_NAME);
        try {
            Enumeration<URL> registries = MessageBundles.class.getClassLoader().getResources(BUNDLE_REGISTRY);
            while (registries.hasMoreElements()) {
                names.addAll(read(registries.nextElement()));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return List.copyOf(names);
    }

    /** The bundles for a language, in the order of {@link #baseNames()}. */
    public static List<ResourceBundle> load(Locale locale) {
        List<ResourceBundle> bundles = new ArrayList<>();
        for (String name : baseNames()) {
            bundles.add(ResourceBundle.getBundle(name, locale, MessageBundles.class.getClassLoader()));
        }
        return bundles;
    }

    private static List<String> read(URL registry) throws IOException {
        List<String> names = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(registry.openStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String name = line.strip();
                if (!name.isEmpty() && !name.startsWith("#")) {
                    names.add(name);
                }
            }
        }
        return names;
    }
}
