package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

/** A parser plugin depends on the domain and the kernel API only; it never sees another plugin's implementation. */
class NuParsersArchitectureTest {

    private static final JavaClasses CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu");

    @Test
    void theNuPluginDependsOnlyOnTheDomainTheKernelApiAndThePureJdk() {
        classes().should().onlyDependOnClassesThat().resideInAnyPackage(
                        "io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu..",
                        "io.github.gerarc.arqueo.domain..",
                        "io.github.gerarc.arqueo.domain.shared..",
                        "java.lang..", "java.util..", "java.math..", "java.time..",
                        "java.text..", "java.io..", "java.nio..", "java.security..")
                .check(CLASSES);
    }
}
