package com.letmein.architecture

import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import org.junit.jupiter.api.Test

class ModuleBoundaryTest {

    private val classes = ClassFileImporter().importPackages("com.letmein")

    // Aggregate 간 직접 참조 금지 (도메인 서비스는 예외)
    @Test
    fun `game aggregate는 visitor aggregate를 직접 참조하지 않는다`() {
        noClasses().that().resideInAPackage("..domain.game.aggregate..")
            .should().dependOnClassesThat().resideInAPackage("..domain.visitor.aggregate..")
            .check(classes)
    }

    @Test
    fun `game aggregate는 conversation aggregate를 직접 참조하지 않는다`() {
        noClasses().that().resideInAPackage("..domain.game.aggregate..")
            .should().dependOnClassesThat().resideInAPackage("..domain.conversation.aggregate..")
            .check(classes)
    }

    @Test
    fun `visitor aggregate는 game aggregate를 직접 참조하지 않는다`() {
        noClasses().that().resideInAPackage("..domain.visitor.aggregate..")
            .should().dependOnClassesThat().resideInAPackage("..domain.game.aggregate..")
            .check(classes)
    }

    @Test
    fun `visitor aggregate는 conversation aggregate를 직접 참조하지 않는다`() {
        noClasses().that().resideInAPackage("..domain.visitor.aggregate..")
            .should().dependOnClassesThat().resideInAPackage("..domain.conversation.aggregate..")
            .check(classes)
    }

    @Test
    fun `conversation aggregate는 game aggregate를 직접 참조하지 않는다`() {
        noClasses().that().resideInAPackage("..domain.conversation.aggregate..")
            .should().dependOnClassesThat().resideInAPackage("..domain.game.aggregate..")
            .check(classes)
    }

    @Test
    fun `conversation aggregate는 visitor aggregate를 직접 참조하지 않는다`() {
        noClasses().that().resideInAPackage("..domain.conversation.aggregate..")
            .should().dependOnClassesThat().resideInAPackage("..domain.visitor.aggregate..")
            .check(classes)
    }
}
