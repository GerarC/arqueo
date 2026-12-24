package io.github.gerarc.arqueo.application;

import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import org.junit.jupiter.api.Test;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

/**
 * A feature is used through its {@code api} and {@code extension} contracts, the models that travel through them and
 * its constants; its ports ({@code spi}), helpers, services and use cases are its own. {@code shared} is not a feature.
 */
class FeatureBoundaryTest {

    private static final Pattern FEATURE =
            Pattern.compile("io\\.github\\.gerarc\\.arqueo\\.(?:domain|application)\\.(\\w+)(\\..*)?");
    private static final Pattern PUBLIC = Pattern.compile("\\.(api|extension|model|exception|utils\\.constants)(\\..*)?");

    private static final JavaClasses CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("io.github.gerarc.arqueo.domain", "io.github.gerarc.arqueo.application");

    @Test
    void aFeatureUsesAnotherOnlyThroughItsPublicContracts() {
        classes().should(new ArchCondition<JavaClass>("use only the public contracts of other features") {
            @Override
            public void check(JavaClass type, ConditionEvents events) {
                String own = feature(type);
                for (Dependency dependency : type.getDirectDependenciesFromSelf()) {
                    JavaClass target = dependency.getTargetClass().getBaseComponentType();
                    Matcher matcher = FEATURE.matcher(target.getPackageName());
                    if (matcher.matches() && !matcher.group(1).equals("shared") && !matcher.group(1).equals(own)
                            && !(matcher.group(2) != null && PUBLIC.matcher(matcher.group(2)).matches())) {
                        events.add(SimpleConditionEvent.violated(dependency, dependency.getDescription()));
                    }
                }
            }
        }).check(CLASSES);
    }

    private static String feature(JavaClass type) {
        Matcher matcher = FEATURE.matcher(type.getPackageName());
        return matcher.matches() ? matcher.group(1) : "";
    }
}
