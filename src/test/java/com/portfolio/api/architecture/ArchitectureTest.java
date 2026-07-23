package com.portfolio.api.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

@AnalyzeClasses(packages = "com.portfolio.api", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule domainMustNotDependOnSpring =
            noClasses().that().resideInAPackage("..domain..")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage("org.springframework..", "jakarta.persistence..")
                    .because("Domain layer must be framework-agnostic");

    @ArchTest
    static final ArchRule domainMustNotDependOnInfrastructure =
            noClasses().that().resideInAPackage("..domain..")
                    .should().dependOnClassesThat()
                    .resideInAPackage("..infrastructure..")
                    .because("Domain must not depend on infrastructure");

    @ArchTest
    static final ArchRule applicationMustNotDependOnInfrastructure =
            noClasses().that().resideInAPackage("..application..")
                    .should().dependOnClassesThat()
                    .resideInAPackage("..infrastructure..")
                    .because("Application layer must not depend on infrastructure");

    @ArchTest
    static final ArchRule controllersMustNotAccessRepositoriesDirectly =
            noClasses().that().resideInAPackage("..web.controller..")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage("..persistence..", "..application.port.out..")
                    .because("Controllers must only depend on input ports, not repositories");

    @ArchTest
    static final ArchRule persistenceEntityMustNotBeUsedInWeb =
            noClasses().that().resideInAPackage("..web..")
                    .should().dependOnClassesThat()
                    .resideInAPackage("..persistence.entity..")
                    .because("JPA entities must not be exposed through the web layer");
}
