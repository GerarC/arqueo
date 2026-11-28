package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Keeps driven adapters (implement domain output ports) apart from entry points (drive the use cases).
 * This module is the composition root, so every adapter is on its classpath and can be checked here.
 */
class InfrastructureArchitectureTest {

    private static final String DRIVEN = "io.github.gerarc.arqueo.infrastructure.drivenadapters..";
    private static final String ENTRY_POINTS = "io.github.gerarc.arqueo.infrastructure.entrypoints..";

    private static JavaClasses classes;

    @BeforeAll
    static void importClasses() {
        classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("io.github.gerarc.arqueo");
    }

    @Test
    void drivenAdaptersDoNotKnowEachOther() {
        slices().matching("io.github.gerarc.arqueo.infrastructure.drivenadapters.(*)..")
                .should().notDependOnEachOther()
                .check(classes);
    }

    @Test
    void drivenAdaptersDoNotDependOnEntryPoints() {
        noClasses().that().resideInAPackage(DRIVEN)
                .should().dependOnClassesThat().resideInAPackage(ENTRY_POINTS)
                .check(classes);
    }

    @Test
    void drivenAdaptersOnlyImplementDomainPortsAndNeverCallApplication() {
        noClasses().that().resideInAPackage(DRIVEN)
                .should().dependOnClassesThat().resideInAPackage("io.github.gerarc.arqueo.application..")
                .check(classes);
    }

    @Test
    void entryPointsDoNotReachIntoEachOther() {
        slices().matching("io.github.gerarc.arqueo.infrastructure.entrypoints.(*)..")
                .should().notDependOnEachOther()
                .allowEmptyShould(true) // a single entry point exists for now
                .check(classes);
    }
}
