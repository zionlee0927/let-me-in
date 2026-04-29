package com.letmein.application.game

import com.letmein.application.FakeConversationRepository
import com.letmein.application.FakeGameRepository
import com.letmein.application.FakeScenarioFactory
import com.letmein.application.FakeVisitorMind
import com.letmein.application.FakeVisitorRepository
import com.letmein.application.visitor.AskVisitorUseCase
import com.letmein.domain.game.vo.Decision
import com.letmein.domain.game.vo.GameStatus
import com.letmein.domain.game.vo.Result
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals

class DecideUseCaseTest {

    private val gameRepo = FakeGameRepository()
    private val visitorRepo = FakeVisitorRepository()
    private val conversationRepo = FakeConversationRepository()

    private val startGame = StartGameUseCase(gameRepo, visitorRepo, conversationRepo, FakeScenarioFactory())
    private val askVisitor = AskVisitorUseCase(gameRepo, visitorRepo, conversationRepo, FakeVisitorMind())
    private val sut = DecideUseCase(gameRepo, visitorRepo)

    @Test
    fun `최소 1턴 대화 후 결정할 수 있다`() {
        val gameId = startGame.execute().gameId
        askVisitor.execute(gameId, "누구요?")

        sut.execute(gameId, Decision.OPEN)

        assertEquals(GameStatus.DECIDED, gameRepo.findById(gameId)!!.status)
    }

    @Test
    fun `0턴에서는 결정할 수 없다`() {
        val gameId = startGame.execute().gameId

        assertThrows<IllegalStateException> {
            sut.execute(gameId, Decision.OPEN)
        }
    }

    @Test
    fun `결정하면 Result가 반환된다`() {
        val gameId = startGame.execute().gameId
        askVisitor.execute(gameId, "누구요?")

        val result = sut.execute(gameId, Decision.OPEN)

        assertEquals(Result.SAFE_OPEN, result)
    }
}
