package io.github.gerarc.arqueo.pluginapi;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import io.github.gerarc.arqueo.pluginapi.domain.event.model.ArqueoEvent;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.RequiresPermission;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.RequiresScope;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * The plugin contract has the same shape as the rest of the project: feature first, then {@code api} (what a plugin
 * calls), {@code spi} (what a plugin implements), {@code model} (data) and {@code exception}. It depends on nothing
 * but the Java platform, so it can be published and used on its own.
 */
class PluginApiArchitectureTest {

    private static final JavaClasses CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("io.github.gerarc.arqueo.pluginapi");

    @Test
    void theContractDependsOnlyOnThePlatformAndItself() {
        classes().that().resideInAPackage("io.github.gerarc.arqueo.pluginapi..")
                .should().onlyDependOnClassesThat().resideInAnyPackage("io.github.gerarc.arqueo.pluginapi..", "java..")
                .check(CLASSES);
    }

    @Test
    void thePortsAPluginCallsAreInterfacesInApiPackages() {
        classes().that().haveSimpleNameEndingWith("ServicePort")
                .should().beInterfaces().andShould().resideInAPackage("..api..")
                .check(CLASSES);
    }

    @Test
    void everyPortAPluginCallsNamesThePermissionOrScopeItNeeds() {
        classes().that().haveSimpleNameEndingWith("ServicePort")
                .should().beAnnotatedWith(RequiresPermission.class)
                .orShould().beAnnotatedWith(RequiresScope.class)
                .check(CLASSES);
    }

    @Test
    void everyEventNamesThePermissionItNeeds() {
        classes().that().implement(ArqueoEvent.class)
                .should().beAnnotatedWith(RequiresPermission.class)
                .check(CLASSES);
    }

    @Test
    void apiAndSpiHoldInterfacesOnly() {
        // Data, contributions included, goes in model.
        classes().that().resideInAnyPackage("..api..", "..spi..")
                .should().beInterfaces()
                .check(CLASSES);
    }

    @Test
    void dataTypesDoNotDependOnThePortsAPluginCalls() {
        noClasses().that().resideInAPackage("..model..")
                .should().dependOnClassesThat().resideInAPackage("..api..")
                .check(CLASSES);
    }

    @Test
    void onlyAContributionCarriesWhatAPluginImplements() {
        // A contribution hands an implementation over (a parser contribution holds the plugin's StatementParser);
        // every other data type stays plain.
        noClasses().that().resideInAPackage("..model..").and().doNotImplement(Contribution.class)
                .should().dependOnClassesThat().resideInAPackage("..spi..")
                .check(CLASSES);
    }
}
