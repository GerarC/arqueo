package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.EvaluationResult;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Architecture rules for the presentation layer of the JavaFX entry point and for the UI kit. The rules are checked
 * on the production classes; the meta tests prove that each rule can fail, using fixtures in the test sources.
 */
class PresentationArchitectureTest {

    private static final String ARQUEO = "io.github.gerarc.arqueo..";
    private static final String KIT = "io.github.gerarc.arqueo.uikit..";
    private static final String KIT_DEMO = "io.github.gerarc.arqueo.uikit.demo..";

    private static final String FIXTURES = "io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.archfixture";
    private static final String KIT_FIXTURES = "io.github.gerarc.arqueo.uikit.util.archfixture";

    private static JavaClasses classes;

    @BeforeAll
    static void importProductionClasses() {
        classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("io.github.gerarc.arqueo");
    }

    /** Presenters, view models and mappers are plain Java: they must not reach into JavaFX. */
    private static ArchRule presentationDoesNotUseJavaFx() {
        return noClasses().that()
                .resideInAnyPackage("..entrypoints.javafx..presenter..",
                        "..entrypoints.javafx..viewmodel..", "..entrypoints.javafx..mapper..")
                .should().dependOnClassesThat().resideInAPackage("javafx..");
    }

    /** The kit is generic: it may use JavaFX, but no class of the application. */
    private static ArchRule kitDoesNotKnowTheApplication() {
        DescribedPredicate<JavaClass> applicationOutsideKit = JavaClass.Predicates.resideInAPackage(ARQUEO)
                .and(JavaClass.Predicates.resideOutsideOfPackage(KIT));
        return noClasses().that().resideInAPackage(KIT)
                .should().dependOnClassesThat(applicationOutsideKit);
    }

    /** Utilities and themes are the base of the kit; components are built on top of them. */
    private static ArchRule kitUtilitiesAndThemeDoNotUseComponents() {
        return noClasses().that().resideInAnyPackage("..uikit.util..", "..uikit.theme..")
                .should().dependOnClassesThat().resideInAPackage("..uikit.component..");
    }

    /** The gallery of the kit is a showcase: nothing may depend on it. */
    private static ArchRule kitDemoIsNotUsed() {
        return noClasses().that().resideOutsideOfPackage(KIT_DEMO)
                .should().dependOnClassesThat().resideInAPackage(KIT_DEMO);
    }

    @Test
    void presentersViewModelsAndMappersDoNotDependOnJavaFx() {
        presentationDoesNotUseJavaFx().check(classes);
    }

    @Test
    void theUiKitDoesNotDependOnAnyApplicationPackage() {
        kitDoesNotKnowTheApplication().check(classes);
    }

    @Test
    void kitUtilitiesAndThemeDoNotDependOnKitComponents() {
        kitUtilitiesAndThemeDoNotUseComponents().check(classes);
    }

    @Test
    void kitDemoIsNotUsedByAnyOtherClass() {
        kitDemoIsNotUsed().check(classes);
    }

    /** Guard against vacuous passes: each rule must have production classes to look at. */
    @Test
    void theRulesSeeTheProductionClassesTheyAreMeantFor() {
        assertThat(classes.that(JavaClass.Predicates.resideInAPackage("..entrypoints.javafx..mapper.."))).isNotEmpty();
        assertThat(classes.that(JavaClass.Predicates.resideInAPackage("..entrypoints.javafx..viewmodel.."))).isNotEmpty();
        assertThat(classes.that(JavaClass.Predicates.resideInAPackage("..uikit.util.."))).isNotEmpty();
        assertThat(classes.that(JavaClass.Predicates.resideInAPackage("..uikit.theme.."))).isNotEmpty();
        assertThat(classes.that(JavaClass.Predicates.resideInAPackage("..uikit.demo.."))).isNotEmpty();
    }

    @Test
    void metaPresenterRuleFailsOnAPresenterThatUsesJavaFx() {
        JavaClasses fixtures = new ClassFileImporter().importPackages(FIXTURES + ".presenter");

        EvaluationResult result = presentationDoesNotUseJavaFx().evaluate(fixtures);

        assertThat(result.hasViolation()).isTrue();
        assertThat(String.join("\n", result.getFailureReport().getDetails())).contains("LeakingPresenter");
    }

    @Test
    void metaPresenterRulePassesOnAPresenterThatDoesNotUseJavaFx() {
        JavaClasses fixtures = new ClassFileImporter().importPackages(FIXTURES + ".clean");
        assertThat(fixtures.that(JavaClass.Predicates.resideInAPackage("..presenter.."))).isNotEmpty();

        EvaluationResult result = presentationDoesNotUseJavaFx().evaluate(fixtures);

        assertThat(fixtures).isNotEmpty();
        assertThat(result.hasViolation()).isFalse();
    }

    @Test
    void metaKitUtilityRuleFailsOnAUtilityThatUsesAComponent() {
        JavaClasses fixtures = new ClassFileImporter().importPackages(KIT_FIXTURES);

        EvaluationResult result = kitUtilitiesAndThemeDoNotUseComponents().evaluate(fixtures);

        assertThat(result.hasViolation()).isTrue();
        assertThat(String.join("\n", result.getFailureReport().getDetails())).contains("LeakingUtility");
    }
}
