package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * The SQLite adapter depends only on the JDK, the SQLite driver and the domain. The rules are built by factory
 * methods so that the meta-tests at the bottom can run the very same rules against deliberate violations in the
 * {@code arch.fixture} package (test sources, excluded from the real import). Each rule is therefore proven to fail.
 */
class PersistenceSqliteArchitectureTest {

    private static final String SQLITE_PACKAGE = "io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite";
    private static final String SQLITE = SQLITE_PACKAGE + "..";
    private static final String DRIVEN_ADAPTERS = "io.github.gerarc.arqueo.infrastructure.drivenadapters..";
    private static final String FIXTURE = SQLITE_PACKAGE + ".arch.fixture";

    private static final ArchCondition<JavaClass> IMPLEMENT_A_SPI_INTERFACE =
            new ArchCondition<>("implement an interface declared in a spi package") {
                @Override
                public void check(JavaClass item, ConditionEvents events) {
                    boolean implementsSpi = item.getRawInterfaces().stream()
                            .anyMatch(type -> type.getPackageName().matches(".*\\.spi(\\..*)?"));
                    if (!implementsSpi) {
                        events.add(SimpleConditionEvent.violated(
                                item, item.getName() + " implements no interface of a spi package"));
                    }
                }
            };

    private static JavaClasses adapterClasses;

    @BeforeAll
    static void importClasses() {
        adapterClasses = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(SQLITE_PACKAGE);
    }

    @Test
    void adapterClassesDependOnlyOnTheJdkTheSqliteDriverAndTheDomain() {
        dependsOnlyOnJdkDriverAndDomain(SQLITE).check(adapterClasses);
    }

    @Test
    void adapterClassesDoNotDependOnApplicationOrEntryPoints() {
        noClasses().that().resideInAPackage(SQLITE)
                .should().dependOnClassesThat().resideInAnyPackage(
                        "io.github.gerarc.arqueo.application..", "io.github.gerarc.arqueo.infrastructure.entrypoints..")
                .allowEmptyShould(false)
                .check(adapterClasses);
    }

    @Test
    void adapterClassesDoNotDependOnOtherDrivenAdapters() {
        // The rule is structural: the other driven adapters are not on this module's classpath, so it cannot be
        // violated here without adding a dependency. It stays as a guard for future changes.
        noClasses().that().resideInAPackage(SQLITE)
                .should().dependOnClassesThat(resideInAPackage(DRIVEN_ADAPTERS).and(not(resideInAPackage(SQLITE))))
                .allowEmptyShould(false)
                .because("driven adapters are independent of each other")
                .check(adapterClasses);
    }

    @Test
    void commandAndQueryAdaptersResideInAnAdapterPackage() {
        classes().that().haveSimpleNameEndingWith("CommandAdapter")
                .or().haveSimpleNameEndingWith("QueryAdapter")
                .should().resideInAPackage("..adapter..")
                .allowEmptyShould(false)
                .check(adapterClasses);
    }

    @Test
    void commandAndQueryAdaptersImplementAnInterfaceOfASpiPackage() {
        adaptersImplementSpi().check(adapterClasses);
    }

    @Test
    void theDependencyRuleFailsForADependencyOnJavaxSql() {
        JavaClasses fixtures = importFixtures();

        assertThatThrownBy(() -> dependsOnlyOnJdkDriverAndDomain(FIXTURE + "..").check(fixtures))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("ForbiddenDependencyFixture");
    }

    @Test
    void theSpiRuleFailsForAnAdapterThatImplementsNoSpiInterface() {
        JavaClasses fixtures = importFixtures();

        assertThatThrownBy(() -> adaptersImplementSpi().check(fixtures))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("UnlinkedCommandAdapter");
    }

    private static ArchRule dependsOnlyOnJdkDriverAndDomain(String packageSelector) {
        return classes().that().resideInAPackage(packageSelector)
                .should().onlyDependOnClassesThat().resideInAnyPackage(
                        packageSelector, "java..", "org.sqlite..", "org.jdbi..", "io.github.gerarc.arqueo.domain..",
                        "io.github.gerarc.arqueo.kernelapi..")
                .allowEmptyShould(false)
                .because("persistence is a driven adapter: it may not depend on the application or the UI");
    }

    private static ArchRule adaptersImplementSpi() {
        return classes().that().haveSimpleNameEndingWith("CommandAdapter")
                .or().haveSimpleNameEndingWith("QueryAdapter")
                .should(IMPLEMENT_A_SPI_INTERFACE)
                .allowEmptyShould(false);
    }

    private static JavaClasses importFixtures() {
        JavaClasses fixtures = new ClassFileImporter().importPackages(FIXTURE);
        assertThat(fixtures).isNotEmpty();
        return fixtures;
    }
}
