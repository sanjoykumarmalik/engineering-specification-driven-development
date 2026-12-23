package com.example.orderflow;

import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import org.junit.jupiter.api.Test;

class ArchitectureTest {
    @Test
    void noPersistenceFromApi() {
        var classes = new ClassFileImporter()
                .withImportOption(new ImportOption.DoNotIncludeTests())
                .importPackages("com.example.orderflow");
        noClasses().that().resideInAPackage("..api..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "..persistence..", "org.springframework.jdbc..", "java.sql..",
                        "jakarta.persistence..", "org.springframework.data..")
                .check(classes);
    }
}
