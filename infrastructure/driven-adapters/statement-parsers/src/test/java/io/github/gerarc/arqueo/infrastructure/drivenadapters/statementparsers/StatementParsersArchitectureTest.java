package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

/** Parsers depend only on the domain and know nothing about each other. */
class StatementParsersArchitectureTest {

    private static final String PARSERS = "io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers..";

    private static JavaClasses parserClasses;

    @BeforeAll
    static void importClasses() {
        parserClasses = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                // Nu has its own module (a system plugin); only its own architecture test looks at it.
                .importPackages("io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival",
                        "io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia",
                        "io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.certificate");
    }

    @Test
    void parsersDependOnlyOnTheDomainAndThePureJdk() {
        classes().that().resideInAPackage(PARSERS)
                .should().onlyDependOnClassesThat().resideInAnyPackage(
                        PARSERS,
                        "io.github.gerarc.arqueo.domain..", "io.github.gerarc.arqueo.domain.shared..",
                        "java.lang..", "java.util..", "java.math..", "java.time..",
                        "java.text..", "java.io..", "java.nio..", "java.security..")
                .check(parserClasses);
    }

    @Test
    void parsersOfDifferentInstitutionsDoNotDependOnEachOther() {
        slices().matching("io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.(*)..")
                .should().notDependOnEachOther()
                .check(parserClasses);
    }
}
