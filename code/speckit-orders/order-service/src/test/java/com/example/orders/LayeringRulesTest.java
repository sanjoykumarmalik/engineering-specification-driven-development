package com.example.orders;

import com.tngtech.archunit.core.importer.*;
import org.junit.jupiter.api.Test;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class LayeringRulesTest {
    @Test void respectBoundaries() {
        var app = new ClassFileImporter().withImportOption(new ImportOption.DoNotIncludeTests())
                .importPackages("com.example.orders");
        noClasses().that().resideInAPackage("..api..").should()
                .dependOnClassesThat().resideInAPackage("..persistence..").check(app);
        noClasses().that().resideInAPackage("..domain..").should()
                .dependOnClassesThat().resideInAPackage("org.springframework.web..").check(app);
    }
}
