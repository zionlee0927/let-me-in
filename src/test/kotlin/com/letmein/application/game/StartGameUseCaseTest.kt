package com.letmein.application.game

import com.letmein.application.FakeConversationRepository
import com.letmein.application.FakeGameRepository
import com.letmein.application.FakeScenarioFactory
import com.letmein.application.FakeVisitorRepository
import com.letmein.domain.game.vo.GameStatus
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class StartGameUseCaseTest {

    private val gameRepo = FakeGameRepository()
    private val visitorRepo = FakeVisitorRepository()
    private val conversationRepo = FakeConversationRepository()

    private val sut = StartGameUseCase(gameRepo, visitorRepo, conversationRepo, FakeScenarioFactory())

    @Test
    fun `게임을 시작하면 Game, Visitor, Conversation이 생성된다`() {
        val result = sut.execute()

        assertNotNull(gameRepo.findById(result.gameId))
        assertEquals(GameStatus.ONGOING, gameRepo.findById(result.gameId)!!.status)
        assertNotNull(conversationRepo.findByGameId(result.gameId.value))
    }
}
