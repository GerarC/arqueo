package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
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
    // The entry class of a UI plugin (UiAuditPlugin...) is the composition of its module: it implements the kernel Plugin spi.
    private static final String UI_PLUGIN = "io.github.gerarc.arqueo.infrastructure.entrypoints.javafx..plugin..";
    private static final String LAUNCHER = "io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app..";
    private static final String DOMAIN_SPI = "io.github.gerarc.arqueo.domain..spi..";
    private static final String DOMAIN_EXTENSION = "io.github.gerarc.arqueo.domain..extension..";
    private static final String DRIVEN_PREFIX = "io.github.gerarc.arqueo.infrastructure.drivenadapters.";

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
                .should().dependOnClassesThat(JavaClass.Predicates.resideInAPackage("io.github.gerarc.arqueo.domain..api..")
                        .and(DescribedPredicate.describe("not a kernel contract",
                                type -> !type.getPackageName().equals("io.github.gerarc.arqueo.domain.shared.api"))))
                .because("a driven adapter only implements spi ports; only entry points call api ports "
                        + "(the kernel contracts are what every adapter plugin declares itself with)")
                .check(classes);
    }

    @Test
    void entryPointsOutsideTheCompositionRootUseNeitherSpiPortsNorDrivenAdapters() {
        // Only the composition root, the launcher and the UI plugin entry classes wire adapters to ports; everything else drives use cases.
        noClasses().that().resideInAPackage(ENTRY_POINTS)
                .and().resideOutsideOfPackages(COMPOSITION, LAUNCHER, UI_PLUGIN)
                .should().dependOnClassesThat().resideInAnyPackage(DOMAIN_SPI, DOMAIN_EXTENSION, DRIVEN)
                .check(classes);
    }

    @Test
    void drivenAdaptersDoNotTakePartInContributionsBetweenFeatures() {
        noClasses().that().resideInAPackage(DRIVEN)
                .should().dependOnClassesThat().resideInAPackage(DOMAIN_EXTENSION)
                .because("an adapter implements spi ports; extension contracts are between features")
                .check(classes);
    }

    @Test
    void drivenAdaptersUseNoSpiPortButTheOnesTheirModuleImplements() {
        classes().that().resideInAPackage(DRIVEN)
                .should(new ArchCondition<JavaClass>("use only the spi ports their own adapter module implements") {
                    @Override
                    public void check(JavaClass type, ConditionEvents events) {
                        String module = moduleOf(type);
                        for (Dependency dependency : type.getDirectDependenciesFromSelf()) {
                            JavaClass target = dependency.getTargetClass();
                            if (target.getPackageName().startsWith("io.github.gerarc.arqueo.domain.")
                                    && target.getPackageName().contains(".spi") && !implementedIn(module, target)) {
                                events.add(SimpleConditionEvent.violated(dependency, dependency.getDescription()
                                        + " is an spi port that " + module + " does not implement"));
                            }
                        }
                    }
                })
                .check(classes);
    }

    private static String moduleOf(JavaClass type) {
        String rest = type.getPackageName().substring(DRIVEN_PREFIX.length());
        int dot = rest.indexOf('.');
        return dot < 0 ? rest : rest.substring(0, dot);
    }

    private static boolean implementedIn(String module, JavaClass port) {
        String modulePackage = DRIVEN_PREFIX + module;
        return classes.stream()
                .filter(type -> type.getPackageName().equals(modulePackage)
                        || type.getPackageName().startsWith(modulePackage + "."))
                .anyMatch(type -> type.getAllRawInterfaces().contains(port));
    }

    private static DescribedPredicate<JavaClass> servicePortIn(String packageIdentifier) {
        return DescribedPredicate.describe("a *ServicePort in " + packageIdentifier,
                type -> type.getSimpleName().endsWith("ServicePort") && type.getPackage().getName()
                        .startsWith(packageIdentifier.replace("..", "")));
    }
}
