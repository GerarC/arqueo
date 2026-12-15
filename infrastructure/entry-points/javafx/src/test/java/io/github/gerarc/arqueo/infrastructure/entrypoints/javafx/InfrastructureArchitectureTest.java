package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

/**
 * Keeps driven adapters (implement domain output ports) apart from entry points (drive the use cases).
 * This module is the composition root, so every adapter is on its classpath and can be checked here.
 */
class InfrastructureArchitectureTest {

    private static final String DRIVEN = "io.github.gerarc.arqueo.infrastructure.drivenadapters..";
    private static final String ENTRY_POINTS = "io.github.gerarc.arqueo.infrastructure.entrypoints..";
    private static final String COMPOSITION = "io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition..";
    private static final String PLUGIN_GATEWAY = "io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway..";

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
        // The composition root wires every module; it builds the plugin gateway and touches nothing else of it.
        slices().matching("io.github.gerarc.arqueo.infrastructure.entrypoints.(*)..")
                .should().notDependOnEachOther()
                .ignoreDependency(resideInAPackage(COMPOSITION), resideInAPackage(PLUGIN_GATEWAY))
                .check(classes);
    }

    @Test
    void portsOfTheDomainAreImplementedOnlyByUseCases() {
        classes().that().implement(servicePortIn("io.github.gerarc.arqueo.domain.."))
                .should().resideInAPackage("io.github.gerarc.arqueo.application..usecase..")
                .check(classes);
    }

    @Test
    void portsOfThePluginContractAreImplementedOnlyByThePluginGateway() {
        classes().that().implement(servicePortIn("io.github.gerarc.arqueo.pluginapi.."))
                .should().resideInAPackage(PLUGIN_GATEWAY)
                .check(classes);
    }

    @Test
    void drivenAdaptersDoNotCallTheApplicationPorts() {
        noClasses().that().resideInAPackage(DRIVEN)
                .should().dependOnClassesThat().resideInAPackage("io.github.gerarc.arqueo.domain..api..")
                .because("a driven adapter only implements spi ports; only entry points call api ports")
                .check(classes);
    }

    private static DescribedPredicate<JavaClass> servicePortIn(String packageIdentifier) {
        return DescribedPredicate.describe("a *ServicePort in " + packageIdentifier,
                type -> type.getSimpleName().endsWith("ServicePort") && type.getPackage().getName()
                        .startsWith(packageIdentifier.replace("..", "")));
    }
}
