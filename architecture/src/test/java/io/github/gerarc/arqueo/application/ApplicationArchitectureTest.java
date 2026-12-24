package io.github.gerarc.arqueo.application;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/** Fails the build if {@code application} reaches into infrastructure or third-party libraries. */
class ApplicationArchitectureTest {

    private static final String APPLICATION = "io.github.gerarc.arqueo.application..";

    private static final String EXTENSIONS = "..application..extension..";
    private static final String CONTRACTS = "..domain..extension..";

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
                .check(applicationClasses);
    }

    @Test
    void applicationDoesNotDependOnSqlOrSqliteDrivers() {
        noClasses().that().resideInAPackage(APPLICATION)
                .should().dependOnClassesThat().resideInAnyPackage("java.sql..", "javax.sql..", "org.sqlite..")
                .because("the application talks to storage only through ports")
                .check(applicationClasses);
    }

    @Test
    void applicationDoesNotCallTheFilesApi() {
        // Reading and listing files is the job of the DocumentFileSource adapter; Path values are fine.
        noClasses().that().resideInAPackage(APPLICATION)
                .should().dependOnClassesThat().haveFullyQualifiedName("java.nio.file.Files")
                .because("file access goes through DocumentFileSource and PdfTextExtractor")
                .check(applicationClasses);
    }

    @Test
    void extensionPackagesHoldOnlyContributionsToOtherFeatures() {
        classes().that().resideInAPackage(EXTENSIONS)
                .should().implement(resideInAPackage(CONTRACTS))
                .check(applicationClasses);
    }

    @Test
    void contributionsToOtherFeaturesLiveInAnExtensionPackage() {
        classes().that().implement(resideInAPackage(CONTRACTS))
                .should().resideInAPackage(EXTENSIONS)
                .check(applicationClasses);
    }

    // Ports are for adapters; the only spi interface the application implements is the entry class of a plugin.
    @Test
    void applicationImplementsNoSpiPort() {
        classes().should(new ArchCondition<JavaClass>("implement no spi port") {
            @Override
            public void check(JavaClass type, ConditionEvents events) {
                type.getAllRawInterfaces().stream()
                        .filter(port -> port.getPackageName().startsWith("io.github.gerarc.arqueo.domain.")
                                && port.getPackageName().endsWith(".spi"))
                        .filter(port -> !port.getSimpleName().equals("Plugin"))
                        .forEach(port -> events.add(SimpleConditionEvent.violated(type,
                                type.getName() + " implements the port " + port.getName())));
            }
        }).check(applicationClasses);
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
