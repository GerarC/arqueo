package io.github.gerarc.arqueo.application.shared;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

/**
 * The kernel knows plugins, not Arqueo. The plugin contracts live in {@code domain.shared} next to the financial
 * vocabulary (Money, DateRange...), so this test is what keeps the engine and those contracts free of it.
 */
class KernelArchitectureTest {

    private static final Set<String> CONTRACTS = Set.of(
            "Plugin", "Registry", "Binding", "Extensions", "Events", "PluginDescriptor", "PluginState", "PluginStatus", "TrustLevel",
            "ExtensionPoint", "LiveContributions", "ContributionListener", "ServicePolicy",
            "KernelException", "KernelErrorCodes");

    private static final DescribedPredicate<JavaClass> A_CONTRACT = DescribedPredicate.describe(
            "a plugin contract", type -> CONTRACTS.contains(outermost(type).getSimpleName()));

    private static final JavaClasses CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("io.github.gerarc.arqueo.application.shared", "io.github.gerarc.arqueo.domain.shared");

    @Test
    void theEngineDependsOnlyOnThePlatformAndThePluginContracts() {
        classes().that().resideInAPackage("..application.shared..")
                .should().onlyDependOnClassesThat(resideInAPackage("..application.shared..")
                        .or(resideInAPackage("java.."))
                        .or(A_CONTRACT))
                .check(CLASSES);
    }

    @Test
    void thePluginContractsDependOnlyOnThePlatformAndEachOther() {
        classes().that(A_CONTRACT)
                .should().onlyDependOnClassesThat(resideInAPackage("java..").or(A_CONTRACT))
                .check(CLASSES);
    }

    @Test
    void theContractsNeverDependOnTheEngine() {
        classes().that(A_CONTRACT)
                .should().onlyDependOnClassesThat(DescribedPredicate.not(resideInAPackage("..application.shared..")))
                .check(CLASSES);
    }

    private static JavaClass outermost(JavaClass type) {
        JavaClass outer = type.getBaseComponentType();
        while (outer.getEnclosingClass().isPresent()) {
            outer = outer.getEnclosingClass().get();
        }
        return outer;
    }
}
