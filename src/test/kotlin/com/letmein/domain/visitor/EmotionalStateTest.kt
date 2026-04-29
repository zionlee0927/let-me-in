package com.letmein.domain.visitor

import com.letmein.domain.visitor.vo.EmotionalState
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals

class EmotionalStateTest {

    @Test
    fun `인내심은 0에서 10 사이여야 한다`() {
        assertThrows<IllegalArgumentException> {
            EmotionalState(patience = -1, alertness = 5, desperation = 5)
        }
        assertThrows<IllegalArgumentException> {
            EmotionalState(patience = 11, alertness = 5, desperation = 5)
        }
    }

    @Test
    fun `경계심은 1에서 10 사이여야 한다`() {
        assertThrows<IllegalArgumentException> {
            EmotionalState(patience = 5, alertness = 0, desperation = 5)
        }
    }

    @Test
    fun `절박함은 1에서 10 사이여야 한다`() {
        assertThrows<IllegalArgumentException> {
            EmotionalState(patience = 5, alertness = 5, desperation = 0)
        }
    }

    @Test
    fun `apply는 범위를 넘지 않도록 클램핑한다`() {
        val state = EmotionalState(patience = 2, alertness = 9, desperation = 9)
        val result = state.withDelta(patienceDelta = -5, alertnessDelta = 3, desperationDelta = 3)

        assertEquals(0, result.patience)
        assertEquals(10, result.alertness)
        assertEquals(10, result.desperation)
    }
}
