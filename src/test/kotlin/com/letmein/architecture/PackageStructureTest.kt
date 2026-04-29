package com.letmein.architecture

import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import org.junit.jupiter.api.Test

class PackageStructureTest {

    private val classes = ClassFileImporter().importPackages("com.letmein")

    @Test
    fun `VO는 Entity를 참조하지 않는다`() {
        noClasses().that().resideInAPackage("..vo..")
            .should().dependOnClassesThat().resideInAPackage("..entity..")
            .allowEmptyShould(true)
            .check(classes)
    }

    @Test
    fun `VO는 Repository를 참조하지 않는다`() {
        noClasses().that().resideInAPackage("..vo..")
            .should().dependOnClassesThat().resideInAPackage("..repository..")
            .allowEmptyShould(true)
            .check(classes)
    }

    @Test
    fun `Event는 Entity를 참조하지 않는다`() {
        noClasses().that().resideInAPackage("..event..")
            .should().dependOnClassesThat().resideInAPackage("..entity..")
            .allowEmptyShould(true)
            .check(classes)
    }

    @Test
    fun `Event는 Repository를 참조하지 않는다`() {
        noClasses().that().resideInAPackage("..event..")
            .should().dependOnClassesThat().resideInAPackage("..repository..")
            .allowEmptyShould(true)
            .check(classes)
    }

    @Test
    fun `Repository는 Event를 참조하지 않는다`() {
        noClasses().that().resideInAPackage("..repository..")
            .should().dependOnClassesThat().resideInAPackage("..event..")
            .allowEmptyShould(true)
            .check(classes)
    }

    @Test
    fun `VO는 Aggregate를 참조하지 않는다`() {
        noClasses().that().resideInAPackage("..vo..")
            .should().dependOnClassesThat().resideInAPackage("..aggregate..")
            .allowEmptyShould(true)
            .check(classes)
    }

    @Test
    fun `Entity는 Aggregate를 참조하지 않는다`() {
        noClasses().that().resideInAPackage("..entity..")
            .should().dependOnClassesThat().resideInAPackage("..aggregate..")
            .allowEmptyShould(true)
            .check(classes)
    }

    @Test
    fun `Event는 Aggregate를 참조하지 않는다`() {
        noClasses().that().resideInAPackage("..event..")
            .should().dependOnClassesThat().resideInAPackage("..aggregate..")
            .allowEmptyShould(true)
            .check(classes)
    }

    // --- port 제약 ---

    @Test
    fun `Port는 인터페이스만 허용한다`() {
        noClasses().that().resideInAPackage("..port..")
            .should().notBeInterfaces()
            .allowEmptyShould(true)
            .check(classes)
    }

    @Test
    fun `Port는 Service를 참조하지 않는다`() {
        noClasses().that().resideInAPackage("..port..")
            .should().dependOnClassesThat().resideInAPackage("..service..")
            .allowEmptyShould(true)
            .check(classes)
    }

    // --- service 제약 ---

    @Test
    fun `Service는 Infrastructure를 참조하지 않는다`() {
        noClasses().that().resideInAPackage("..service..")
            .should().dependOnClassesThat().resideInAPackage("..infrastructure..")
            .allowEmptyShould(true)
            .check(classes)
    }

    @Test
    fun `VO는 Service를 참조하지 않는다`() {
        noClasses().that().resideInAPackage("..vo..")
            .should().dependOnClassesThat().resideInAPackage("..service..")
            .allowEmptyShould(true)
            .check(classes)
    }

    @Test
    fun `Event는 Service를 참조하지 않는다`() {
        noClasses().that().resideInAPackage("..event..")
            .should().dependOnClassesThat().resideInAPackage("..service..")
            .allowEmptyShould(true)
            .check(classes)
    }
}
