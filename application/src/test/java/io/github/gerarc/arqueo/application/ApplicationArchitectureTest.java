package io.github.gerarc.arqueo.application;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Fails the build if {@code application} reaches into infrastructure or third-party libraries. */
class ApplicationArchitectureTest {

    private static final String APPLICATION = "io.github.gerarc.arqueo.application..";

    private static JavaClasses applicationClasses;

    @BeforeAll
    static void importClasses() {
        applicationClasses = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("io.github.gerarc.arqueo.application");
    }

    @Test
    void applicationDoesNotDependOnInfrastructure() {
        noClasses().that().resideInAPackage(APPLICATION)
                .should().dependOnClassesThat().resideInAPackage("io.github.gerarc.arqueo.infrastructure..")
                .allowEmptyShould(true) // the module is still empty in phase 0
                .check(applicationClasses);
    }

    @Test
    void applicationDependsOnlyOnDomainItselfAndPureJdkPackages() {
        classes().that().resideInAPackage(APPLICATION)
                .should().onlyDependOnClassesThat().resideInAnyPackage(
                        APPLICATION,
                        "io.github.gerarc.arqueo.domain..",
                        "java.lang..", "java.util..", "java.math..", "java.time..",
                        "java.text..", "java.io..", "java.nio..", "java.security..")
                .allowEmptyShould(true) // the module is still empty in phase 0
                .check(applicationClasses);
    }

    @Test
    void useCasesLiveInAUsecasePackage() {
        classes().that().haveSimpleNameEndingWith("UseCase")
                .should().resideInAPackage("..application..usecase..")
                .allowEmptyShould(true) // no use cases exist yet
                .check(applicationClasses);
    }

    @Test
    void classesInUsecasePackagesAreNamedAsUseCases() {
        classes().that().resideInAPackage("..application..usecase..")
                .should().haveSimpleNameEndingWith("UseCase")
                .allowEmptyShould(true) // no use cases exist yet
                .check(applicationClasses);
    }
}
