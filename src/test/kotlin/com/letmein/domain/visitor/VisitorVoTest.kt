package com.letmein.domain.visitor

import com.letmein.domain.visitor.vo.ArrivalAction
import com.letmein.domain.visitor.vo.Backstory
import com.letmein.domain.visitor.vo.Personality
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class VisitorVoTest {

    @Test
    fun `Backstory는 빈 값일 수 없다`() {
        assertThrows<IllegalArgumentException> { Backstory("") }
        assertThrows<IllegalArgumentException> { Backstory("   ") }
    }

    @Test
    fun `Personality는 빈 값일 수 없다`() {
        assertThrows<IllegalArgumentException> { Personality("") }
        assertThrows<IllegalArgumentException> { Personality("   ") }
    }

    @Test
    fun `ArrivalAction은 빈 값일 수 없다`() {
        assertThrows<IllegalArgumentException> { ArrivalAction("") }
        assertThrows<IllegalArgumentException> { ArrivalAction("   ") }
    }
}
