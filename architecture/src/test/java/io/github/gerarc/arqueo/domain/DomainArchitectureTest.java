package io.github.gerarc.arqueo.domain;

import java.util.Set;
import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/** Fails the build if {@code domain} depends on anything but the pure JDK and itself. */
class DomainArchitectureTest {

    private static final String DOMAIN = "io.github.gerarc.arqueo.domain..";

    // What the kernel hands to a plugin is its contract, not a feature port: its shape is guarded by
    // KernelArchitectureTest.
    private static final Set<String> PLUGIN_CONTRACT =
            Set.of("Registry", "Binding", "Extensions", "Events", "LiveContributions");

    private static final DescribedPredicate<JavaClass> NOT_THE_PLUGIN_CONTRACT = DescribedPredicate.describe(
            "not the plugin contract", type -> !PLUGIN_CONTRACT.contains(type.getSimpleName()));

    private static JavaClasses domainClasses;

    @BeforeAll
    static void importClasses() {
        domainClasses = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("io.github.gerarc.arqueo.domain");
    }

    @Test
    void domainDoesNotDependOnApplicationOrInfrastructure() {
        noClasses().that().resideInAPackage(DOMAIN)
                .should().dependOnClassesThat().resideInAnyPackage(
                        "io.github.gerarc.arqueo.application..",
                        "io.github.gerarc.arqueo.infrastructure..")
                .check(domainClasses);
    }

    @Test
    void domainDependsOnlyOnItselfAndPureJdkPackages() {
        // Deliberately excludes java.sql, java.awt, javax.*, jakarta.* and every third-party library.
        classes().that().resideInAPackage(DOMAIN)
                .should().onlyDependOnClassesThat().resideInAnyPackage(
                        DOMAIN,
                        "java.lang..", "java.util..", "java.math..", "java.time..",
                        "java.text..", "java.io..", "java.nio..", "java.security..")
                .check(domainClasses);
    }

    @Test
    void domainDoesNotDependOnSqlOrSqliteDrivers() {
        // Persistence lives in an adapter module; the domain describes what it stores, never how.
        noClasses().that().resideInAPackage(DOMAIN)
                .should().dependOnClassesThat().resideInAnyPackage("java.sql..", "javax.sql..", "org.sqlite..")
                .because("the domain must not know about JDBC or SQLite (persistence is an adapter)")
                .check(domainClasses);
    }

    @Test
    void modelDoesNotDependOnPortsOrExceptionsOfTheFeature() {
        noClasses().that().resideInAPackage("..domain..model..").and(NOT_THE_PLUGIN_CONTRACT)
                .should().dependOnClassesThat().resideInAnyPackage(
                        "..domain..api..", "..domain..spi..", "..domain..extension..")
                .check(domainClasses);
    }

    @Test
    void extensionContractsAreInterfaces() {
        classes().that().resideInAPackage("..domain..extension..").and().doNotHaveSimpleName("package-info")
                .should().beInterfaces()
                .check(domainClasses);
    }

    @Test
    void servicePortsAreInterfacesInAnApiPackage() {
        classes().that().haveSimpleNameEndingWith("ServicePort")
                .should().beInterfaces()
                .andShould().resideInAPackage("..domain..api..")
                .allowEmptyShould(true) // no input ports exist yet
                .check(domainClasses);
    }

    @Test
    void classesInApiPackagesAreServicePorts() {
        classes().that().resideInAPackage("..domain..api..").and(NOT_THE_PLUGIN_CONTRACT)
                .should().haveSimpleNameEndingWith("ServicePort")
                .allowEmptyShould(true) // no input ports exist yet
                .check(domainClasses);
    }
}
