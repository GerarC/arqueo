package io.github.gerarc.arqueo.kernel;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/** The kernel knows plugins, not Arqueo: it depends on the Java platform and its own API, nothing else. */
class KernelArchitectureTest {

    private static final JavaClasses CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("io.github.gerarc.arqueo.kernel", "io.github.gerarc.arqueo.kernelapi");

    @Test
    void theKernelAndItsApiDependOnlyOnThePlatformAndEachOther() {
        classes().that().resideInAnyPackage("io.github.gerarc.arqueo.kernel..", "io.github.gerarc.arqueo.kernelapi..")
                .should().onlyDependOnClassesThat().resideInAnyPackage(
                        "io.github.gerarc.arqueo.kernel..", "io.github.gerarc.arqueo.kernelapi..", "java..")
                .check(CLASSES);
    }

    @Test
    void theApiNeverDependsOnTheImplementation() {
        noClasses().that().resideInAPackage("io.github.gerarc.arqueo.kernelapi..")
                .should().dependOnClassesThat().resideInAPackage("io.github.gerarc.arqueo.kernel..")
                .check(CLASSES);
    }
}
