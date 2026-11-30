package io.github.gerarc.arqueo.tools.fixtures.utils.constants;

import java.nio.file.Path;

/** Constants of {@link AnonymizeFixtureTool}. */
public final class AnonymizeFixtureToolConstants {

    private AnonymizeFixtureToolConstants() {
    }

    public static final Path LOCAL_FOLDER = Path.of("local-examples");

    public static final Path DEFAULT_TERMS = LOCAL_FOLDER.resolve("anonymize-terms.txt");
}
