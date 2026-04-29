package com.letmein.domain.game

import com.letmein.domain.game.vo.Scene
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class GameVoTest {

    @Test
    fun `Scene은 빈 값일 수 없다`() {
        assertThrows<IllegalArgumentException> { Scene("") }
        assertThrows<IllegalArgumentException> { Scene("   ") }
    }
}
