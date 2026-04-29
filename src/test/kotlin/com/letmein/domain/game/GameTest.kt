package com.letmein.domain.game

import com.letmein.domain.game.aggregate.Game
import com.letmein.domain.game.vo.Decision
import com.letmein.domain.game.vo.GameStatus
import com.letmein.domain.game.vo.Judgment
import com.letmein.domain.game.vo.Result
import com.letmein.domain.game.vo.Scene
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GameTest {

    private fun startGame() = Game.start(visitorId = "v-1", scene = Scene("1951년 겨울"))

    private fun gameWithOneTurn(): Game {
        val game = startGame()
        game.incrementTurn()
        return game
    }

    @Test
    fun `게임을 시작하면 ONGOING 상태다`() {
        val game = startGame()
        assertEquals(GameStatus.ONGOING, game.status)
    }

    @Test
    fun `0턴에서는 결정할 수 없다`() {
        val game = startGame()

        assertThrows<IllegalStateException> {
            game.decide(Decision.OPEN)
        }
    }

    @Test
    fun `ONGOING이 아닌 게임에서 결정하면 실패한다`() {
        val game = gameWithOneTurn()
        game.decide(Decision.OPEN)

        assertThrows<IllegalStateException> {
            game.decide(Decision.REFUSE)
        }
    }

    @Test
    fun `결정하면 상태가 DECIDED로 바뀐다`() {
        val game = gameWithOneTurn()
        game.decide(Decision.OPEN)
        assertEquals(GameStatus.DECIDED, game.status)
    }

    @Test
    fun `방문자가 떠나면 VISITOR_LEFT 상태가 된다`() {
        val game = startGame()
        game.visitorLeft()
        assertEquals(GameStatus.VISITOR_LEFT, game.status)
    }

    @Test
    fun `결정 시 Decision이 기록된다`() {
        val game = gameWithOneTurn()
        assertNull(game.decision)

        game.decide(Decision.OPEN)
        assertEquals(Decision.OPEN, game.decision)
    }

    @Test
    fun `아군을 열어주면 SAFE_OPEN이다`() {
        val game = gameWithOneTurn()
        game.decide(Decision.OPEN)
        val result = game.resolve(Judgment(isFriendly = true))
        assertEquals(Result.SAFE_OPEN, result)
    }

    @Test
    fun `적군을 열어주면 DANGEROUS_OPEN이다`() {
        val game = gameWithOneTurn()
        game.decide(Decision.OPEN)
        val result = game.resolve(Judgment(isFriendly = false))
        assertEquals(Result.DANGEROUS_OPEN, result)
    }

    @Test
    fun `아군을 거부하면 GUILTY_REFUSE다`() {
        val game = gameWithOneTurn()
        game.decide(Decision.REFUSE)
        val result = game.resolve(Judgment(isFriendly = true))
        assertEquals(Result.GUILTY_REFUSE, result)
    }

    @Test
    fun `적군을 거부하면 SAFE_REFUSE다`() {
        val game = gameWithOneTurn()
        game.decide(Decision.REFUSE)
        val result = game.resolve(Judgment(isFriendly = false))
        assertEquals(Result.SAFE_REFUSE, result)
    }

    @Test
    fun `ask하면 턴 수가 증가한다`() {
        val game = startGame()
        assertEquals(0, game.turnCount)

        game.incrementTurn()
        assertEquals(1, game.turnCount)
    }

    @Test
    fun `종료된 게임에서 턴을 진행할 수 없다`() {
        val game = gameWithOneTurn()
        game.decide(Decision.OPEN)

        assertThrows<IllegalStateException> {
            game.incrementTurn()
        }
    }
}
