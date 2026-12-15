package io.github.gerarc.arqueo.pluginapi;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/** The contract's own dependency rule: {@code infrastructure} (JavaFX) depends on {@code domain}, never the opposite. */
class PluginApiLayersTest {

    private static final JavaClasses CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("io.github.gerarc.arqueo.pluginapi");

    @Test
    void theDomainOfTheContractKnowsNeitherInfrastructureNorJavaFx() {
        noClasses().that().resideInAPackage("..pluginapi.domain..")
                .should().dependOnClassesThat().resideInAnyPackage("..pluginapi.infrastructure..", "javafx..")
                .check(CLASSES);
    }
}
